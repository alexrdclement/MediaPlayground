package com.alexrdclement.mediaplayground.media.mediaimport

import android.net.Uri
import com.alexrdclement.mediaplayground.media.mediaimport.factory.makeTrack
import com.alexrdclement.mediaplayground.media.mediaimport.model.MediaImportError
import com.alexrdclement.mediaplayground.media.mediaimport.util.catchingUnknownImportErrors
import com.alexrdclement.mediaplayground.media.metadata.MediaMetadataRetriever
import com.alexrdclement.mediaplayground.media.model.AlbumTrack
import com.alexrdclement.mediaplayground.media.model.AudioAsset
import com.alexrdclement.mediaplayground.media.model.AudioClip
import com.alexrdclement.mediaplayground.media.model.MediaMetadata
import com.alexrdclement.mediaplayground.media.model.SimpleAlbum
import com.alexrdclement.mediaplayground.media.model.TimeUnit
import com.alexrdclement.mediaplayground.media.model.TrackClip
import com.alexrdclement.mediaplayground.media.model.TrackClipId
import com.alexrdclement.mediaplayground.media.store.MediaStoreTransactionRunner
import com.alexrdclement.mediaplayground.media.store.MediaStoreTransactionScope
import com.alexrdclement.mediaplayground.media.store.TrackMediaStore
import com.alexrdclement.mediaplayground.model.result.Result
import com.alexrdclement.mediaplayground.model.result.guardSuccess
import dev.zacsweers.metro.Inject
import kotlinx.collections.immutable.toPersistentSet
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.io.files.Path
import java.util.UUID
import kotlin.time.Clock

@Inject
class AlbumTrackImporterImpl(
    private val trackMediaStore: TrackMediaStore,
    private val audioAssetImporter: Lazy<AudioAssetImporter>,
    private val clipImporter: Lazy<ClipImporterImpl>,
    private val mediaMetadataRetriever: MediaMetadataRetriever,
    private val transactionRunner: MediaStoreTransactionRunner,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO,
) : AlbumTrackImporter {

    override suspend fun import(uri: Uri): Result<AlbumTrack, MediaImportError> = withContext(ioDispatcher) {
        catchingUnknownImportErrors {
            val metadata = mediaMetadataRetriever.getMediaMetadata(contentUri = uri) as? MediaMetadata.Audio
                ?: return@withContext Result.Failure(MediaImportError.InputFileError)

            val assetImportResult = audioAssetImporter.value.import(
                uri = uri,
                metadata = metadata,
            ).guardSuccess { return@withContext Result.Failure(it) }

            transactionRunner.run {
                importToAlbum(
                    filePath = assetImportResult.filePath,
                    mediaMetadata = metadata,
                    audioAsset = assetImportResult.audioAsset,
                    simpleAlbum = assetImportResult.simpleAlbum,
                )
            }
        }
    }

    override suspend fun import(uris: List<Uri>): Map<Uri, Result<AlbumTrack, MediaImportError>> {
        // Album directory is only correct after a track has been saved. Import sequentially.
        return uris.associateWith { import(uri = it) }
    }

    context(scope: MediaStoreTransactionScope)
    internal suspend fun importToAlbum(
        filePath: Path,
        mediaMetadata: MediaMetadata.Audio,
        audioAsset: AudioAsset,
        simpleAlbum: SimpleAlbum,
    ): Result<AlbumTrack, MediaImportError> {
        val clip = clipImporter.value.importTransaction(
            filePath = filePath,
            metadata = mediaMetadata,
            audioFile = audioAsset,
        ).guardSuccess { return Result.Failure(it) }
        return importSimpleAudioTrack(
            metadata = mediaMetadata,
            simpleAlbum = simpleAlbum,
            clips = setOf(clip),
        )
    }

    context(scope: MediaStoreTransactionScope)
    internal suspend fun importSimpleTrack(
        metadata: MediaMetadata.Audio,
        simpleAlbum: SimpleAlbum,
        clips: Set<AudioClip>,
    ): Result<AlbumTrack, MediaImportError> = importSimpleAudioTrack(metadata, simpleAlbum, clips)

    context(scope: MediaStoreTransactionScope)
    internal suspend fun importSimpleAudioTrack(
        metadata: MediaMetadata.Audio,
        simpleAlbum: SimpleAlbum,
        clips: Set<AudioClip>,
    ): Result<AlbumTrack, MediaImportError> {
        val now = Clock.System.now()
        val trackClips = clips.map { clip ->
            val sampleRate = clip.assetOffset.sampleRate
            TrackClip(
                id = TrackClipId(UUID.randomUUID().toString()),
                clip = clip,
                trackOffset = TimeUnit.Samples(samples = 0L, sampleRate = sampleRate),
                createdAt = now,
                modifiedAt = now,
            )
        }.toPersistentSet()
        val albumTrack = makeTrack(
            id = UUID.randomUUID(),
            trackClips = trackClips,
            mediaMetadata = metadata,
            simpleAlbum = simpleAlbum,
        )
        trackMediaStore.put(albumTrack)
        return Result.Success(albumTrack)
    }
}
