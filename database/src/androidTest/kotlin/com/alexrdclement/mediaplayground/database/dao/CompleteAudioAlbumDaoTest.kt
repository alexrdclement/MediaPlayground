package com.alexrdclement.mediaplayground.database.dao

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.alexrdclement.mediaplayground.database.MediaPlaygroundDatabase
import com.alexrdclement.mediaplayground.database.fakes.FakeCompleteAlbum1
import com.alexrdclement.mediaplayground.database.model.AlbumArtistCrossRef
import com.alexrdclement.mediaplayground.database.model.CompleteAlbum
import com.alexrdclement.mediaplayground.database.model.MediaItemImageCrossRef
import com.alexrdclement.mediaplayground.database.model.TrackClipCrossRef
import com.alexrdclement.mediaplayground.database.model.id
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Before
import org.junit.Test
import kotlin.test.assertNull

class CompleteAudioAlbumDaoTest {

    private lateinit var db: MediaPlaygroundDatabase
    private lateinit var albumDao: AlbumDao
    private lateinit var mediaCollectionDao: MediaCollectionDao
    private lateinit var albumTrackDao: AlbumTrackDao
    private lateinit var artistDao: ArtistDao
    private lateinit var albumArtistDao: AlbumArtistDao
    private lateinit var mediaItemImageDao: MediaItemImageDao
    private lateinit var imageAssetDao: ImageAssetDao
    private lateinit var trackDao: TrackDao
    private lateinit var audioAssetDao: AudioAssetDao
    private lateinit var clipDao: ClipDao
    private lateinit var trackClipDao: TrackClipDao
    private lateinit var completeAlbumDao: CompleteAlbumDao
    private lateinit var mediaAssetDao: MediaAssetDao
    private lateinit var mediaItemDao: MediaItemDao
    private lateinit var audioClipDao: AudioClipDao

    @Before
    fun create() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room
            .inMemoryDatabaseBuilder(context, MediaPlaygroundDatabase::class.java)
            .build()
        albumDao = db.albumDao()
        mediaCollectionDao = db.mediaCollectionDao()
        albumTrackDao = db.albumTrackDao()
        artistDao = db.artistDao()
        albumArtistDao = db.albumArtistDao()
        mediaItemImageDao = db.mediaItemImageDao()
        imageAssetDao = db.imageAssetDao()
        trackDao = db.trackDao()
        audioAssetDao = db.audioAssetDao()
        clipDao = db.clipDao()
        trackClipDao = db.trackClipDao()
        completeAlbumDao = db.completeAlbumDao()
        mediaAssetDao = db.mediaAssetDao()
        mediaItemDao = db.mediaItemDao()
        audioClipDao = db.audioClipDao()
    }

    @After
    fun cleanup() {
        db.close()
    }

    private suspend fun insertCompleteAlbum(completeAlbum: CompleteAlbum) {
        val simpleAlbum = completeAlbum.simpleAlbum
        mediaItemDao.insert(simpleAlbum.mediaItem)
        mediaCollectionDao.insert(simpleAlbum.mediaCollection)
        albumDao.insert(simpleAlbum.album)
        artistDao.insert(*simpleAlbum.artists.toTypedArray())
        val albumArtists = simpleAlbum.artists.map { artist ->
            AlbumArtistCrossRef(albumId = simpleAlbum.album.id, artistId = artist.id)
        }
        albumArtistDao.insert(*albumArtists.toTypedArray())
        for (completeImage in simpleAlbum.images) {
            mediaItemDao.insert(completeImage.mediaItem)
            mediaAssetDao.insert(completeImage.mediaAsset)
            imageAssetDao.insert(completeImage.imageAsset)
            mediaItemImageDao.insert(
                MediaItemImageCrossRef(itemId = simpleAlbum.album.id, imageAssetId = completeImage.imageAsset.id),
            )
        }
        for (completeTrack in completeAlbum.tracks) {
            mediaItemDao.insert(completeTrack.mediaItem)
            mediaCollectionDao.insert(completeTrack.mediaCollection)
            trackDao.insert(completeTrack.track)
            for (albumRef in completeTrack.albumRefs) {
                albumTrackDao.insert(albumRef.albumTrackCrossRef)
            }
            for (completeTrackClip in completeTrack.clips) {
                val completeAudioClip = completeTrackClip.completeAudioClip
                mediaItemDao.insert(completeAudioClip.assetMediaItem, completeAudioClip.clipMediaItem)
                mediaAssetDao.insert(completeAudioClip.mediaAsset)
                audioAssetDao.insert(completeAudioClip.audioAsset)
                clipDao.insert(completeAudioClip.clip)
                audioClipDao.insert(completeAudioClip.audioClip)
                trackClipDao.insert(
                    TrackClipCrossRef(
                        id = completeTrackClip.trackClipCrossRef.id,
                        trackId = completeTrack.track.id,
                        clipId = completeTrackClip.completeAudioClip.clip.id,
                        startSampleInTrack = completeTrackClip.trackClipCrossRef.startSampleInTrack,
                        createdAt = completeTrackClip.trackClipCrossRef.createdAt,
                        modifiedAt = completeTrackClip.trackClipCrossRef.modifiedAt,
                    ),
                )
            }
        }
    }

    @Test
    fun getAlbum_returnsInserted() = runTest {
        val completeAlbum = FakeCompleteAlbum1
        insertCompleteAlbum(completeAlbum)

        val result = completeAlbumDao.getAlbum(completeAlbum.id)

        assertCompleteAlbumEquals(completeAlbum, result)
    }

    @Test
    fun getAlbum_returnsNullForNonExistent() = runTest {
        val result = completeAlbumDao.getAlbum("nonexistent")
        assertNull(result)
    }
}
