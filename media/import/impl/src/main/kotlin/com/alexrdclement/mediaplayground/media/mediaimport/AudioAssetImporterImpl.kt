package com.alexrdclement.mediaplayground.media.mediaimport

import android.net.Uri
import com.alexrdclement.mediaplayground.media.mediaimport.factory.makeAudioAsset
import com.alexrdclement.mediaplayground.media.mediaimport.mapper.toMediaImportError
import com.alexrdclement.mediaplayground.media.mediaimport.model.MediaImportError
import com.alexrdclement.mediaplayground.media.mediaimport.util.catchingUnknownImportErrors
import com.alexrdclement.mediaplayground.media.mediaimport.util.runTrackedImport
import com.alexrdclement.mediaplayground.media.mediaimport.util.sha256
import com.alexrdclement.mediaplayground.media.model.Artist
import com.alexrdclement.mediaplayground.media.model.AudioAsset
import com.alexrdclement.mediaplayground.media.model.AudioAssetId
import com.alexrdclement.mediaplayground.media.model.Image
import com.alexrdclement.mediaplayground.media.model.ImageId
import com.alexrdclement.mediaplayground.media.model.MediaAssetOriginUri
import com.alexrdclement.mediaplayground.media.model.MediaAssetSyncState
import com.alexrdclement.mediaplayground.media.model.MediaAssetUri
import com.alexrdclement.mediaplayground.media.model.MediaMetadata
import com.alexrdclement.mediaplayground.media.model.SimpleAlbum
import com.alexrdclement.mediaplayground.media.store.AlbumMediaStore
import com.alexrdclement.mediaplayground.media.store.AudioAssetStore
import com.alexrdclement.mediaplayground.media.store.ContentUriReader
import com.alexrdclement.mediaplayground.media.store.FileWriter
import com.alexrdclement.mediaplayground.media.store.MediaAssetStore
import com.alexrdclement.mediaplayground.media.store.MediaAssetSyncStateStore
import com.alexrdclement.mediaplayground.media.store.MediaStoreTransactionRunner
import com.alexrdclement.mediaplayground.media.store.MediaStoreTransactionScope
import com.alexrdclement.mediaplayground.media.store.PathProvider
import com.alexrdclement.mediaplayground.model.result.Result
import com.alexrdclement.mediaplayground.model.result.guardSuccess
import com.alexrdclement.mediaplayground.model.result.successOrNull
import dev.zacsweers.metro.Inject
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toPersistentList
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.io.files.Path
import kotlinx.io.files.SystemFileSystem

@Inject
class AudioAssetImporterImpl(
    private val audioAssetStore: AudioAssetStore,
    private val mediaAssetStore: MediaAssetStore,
    private val syncStateStore: MediaAssetSyncStateStore,
    private val artistImporter: ArtistImporterImpl,
    private val albumImporter: AlbumImporterImpl,
    private val albumMediaStore: AlbumMediaStore,
    private val pathProvider: PathProvider,
    private val fileWriter: FileWriter,
    private val imageImporter: ImageImporterImpl,
    private val transactionRunner: MediaStoreTransactionRunner,
    private val contentUriReader: ContentUriReader,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO,
) : AudioAssetImporter {

    override suspend fun import(
        uri: Uri,
        metadata: MediaMetadata.Audio,
    ): Result<MediaAssetImportResult.Audio, MediaImportError> = withContext(ioDispatcher) {
        val copyResult = copyFiles(
            uri = uri,
            mediaMetadata = metadata,
        ).guardSuccess { return@withContext Result.Failure(it) }

        val audioAsset = syncStateStore.runTrackedImport(
            asset = copyResult.audioAsset,
            mediaAssetStore = mediaAssetStore,
            transactionRunner = transactionRunner,
        ) {
            importTransaction(
                audioAsset = copyResult.audioAsset,
                filePath = copyResult.path,
            )
        }.guardSuccess { return@withContext Result.Failure(it) }

        Result.Success(
            MediaAssetImportResult.Audio(
                filePath = copyResult.path,
                audioAsset = audioAsset,
                simpleAlbum = copyResult.simpleAlbum,
            ),
        )
    }

    internal data class AudioCopyResult(
        val path: Path,
        val id: AudioAssetId,
        val simpleAlbum: SimpleAlbum,
        val audioAsset: AudioAsset,
    )

    internal suspend fun copyFiles(
        uri: Uri,
        mediaMetadata: MediaMetadata.Audio,
    ): Result<AudioCopyResult, MediaImportError> = withContext(ioDispatcher) {
        val (simpleAlbum, trackArtist) = importAlbumAndTrackArtist(mediaMetadata = mediaMetadata)
            .guardSuccess { return@withContext Result.Failure(it) }
        val embeddedImage = copyEmbeddedImage(mediaMetadata = mediaMetadata, simpleAlbum = simpleAlbum)

        catchingUnknownImportErrors {
            val bytes = contentUriReader.readBytes(uri)
                .guardSuccess { return@withContext Result.Failure(it.toMediaImportError()) }
            val id = AudioAssetId(bytes.sha256())
            val assetUri = MediaAssetUri.Album(
                albumId = simpleAlbum.id,
                fileName = "${id.value}.${mediaMetadata.extension}",
            )
            val destination = pathProvider.getPath(assetUri)
            val images = embeddedImage?.let { simpleAlbum.images.plus(it).toPersistentList() } ?: simpleAlbum.images
            val audioAsset = makeAudioAsset(
                id = id,
                uri = assetUri,
                originUri = MediaAssetOriginUri.AndroidContentUri(uri.toString()),
                mediaMetadata = mediaMetadata,
                artists = persistentListOf(trackArtist),
                images = images,
            )

            val path = if (SystemFileSystem.exists(destination)) {
                destination
            } else {
                fileWriter.write(
                    byteArray = bytes,
                    destination = destination,
                ).guardSuccess { return@withContext Result.Failure(it.toMediaImportError()) }
            }

            Result.Success(
                AudioCopyResult(
                    path = path,
                    id = id,
                    simpleAlbum = simpleAlbum,
                    audioAsset = audioAsset,
                ),
            )
        }
    }

    /**
     * Finds or creates the album (under its album artist) and the track's own artist.
     */
    private suspend fun importAlbumAndTrackArtist(
        mediaMetadata: MediaMetadata.Audio,
    ): Result<Pair<SimpleAlbum, Artist>, MediaImportError> = transactionRunner.run {
        val albumArtist = artistImporter.importTransaction(
            metadata = mediaMetadata,
        ).guardSuccess { return@run Result.Failure(it) }
        val album = albumImporter.importSimpleAlbum(
            metadata = mediaMetadata,
            artist = albumArtist,
        ).guardSuccess { return@run Result.Failure(it) }
        val trackArtist = artistImporter.importTransaction(
            metadata = mediaMetadata.copy(albumArtistName = null),
        ).guardSuccess { return@run Result.Failure(it) }
        Result.Success(Pair(album, trackArtist))
    }

    private suspend fun copyEmbeddedImage(
        mediaMetadata: MediaMetadata.Audio,
        simpleAlbum: SimpleAlbum,
    ): Image? {
        val embeddedPicture = mediaMetadata.embeddedPicture ?: return null
        val imageId = ImageId(embeddedPicture.sha256())
        return imageImporter.copyBitmap(
            byteArray = embeddedPicture,
            uri = MediaAssetUri.Album(albumId = simpleAlbum.id, fileName = "${imageId.value}.png"),
            imageId = imageId,
        ).successOrNull()
    }

    context(scope: MediaStoreTransactionScope)
    internal suspend fun importTransaction(
        audioAsset: AudioAsset,
        filePath: Path,
    ): Result<AudioAsset, MediaImportError> {
        val existing = audioAssetStore.getByFileName(filePath.name)

        if (existing == null) {
            imageImporter.importImagesTransaction(audioAsset.images.toSet())
            audioAsset.images.forEach { image ->
                syncStateStore.upsert(id = image.id, syncState = MediaAssetSyncState.Synced)
            }
            audioAssetStore.put(audioAsset)
        }

        val albumId = (audioAsset.uri as? MediaAssetUri.Album)?.albumId
        if (albumId != null && audioAsset.images.isNotEmpty()) {
            albumMediaStore.addImagesToAlbum(albumId = albumId, imageIds = audioAsset.images.map { it.id }.toSet())
        }

        return Result.Success(existing ?: audioAsset)
    }
}
