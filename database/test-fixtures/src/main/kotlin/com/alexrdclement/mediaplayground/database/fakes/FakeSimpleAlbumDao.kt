package com.alexrdclement.mediaplayground.database.fakes

import com.alexrdclement.mediaplayground.database.dao.SimpleAlbumDao
import com.alexrdclement.mediaplayground.database.model.AlbumArtistCrossRef
import com.alexrdclement.mediaplayground.database.model.CompleteImageAsset
import com.alexrdclement.mediaplayground.database.model.SimpleAlbum
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.firstOrNull

class FakeSimpleAlbumDao(
    private val albumDao: FakeAlbumDao,
    private val mediaCollectionDao: FakeMediaCollectionDao,
    private val mediaItemDao: FakeMediaItemDao,
    private val artistDao: FakeArtistDao,
    private val imageDao: FakeImageAssetDao,
    private val albumArtistDao: FakeAlbumArtistDao,
    private val mediaItemImageDao: FakeMediaItemImageDao = FakeMediaItemImageDao(),
) : SimpleAlbumDao {

    val albums = combine(
        albumDao.albums,
        mediaCollectionDao.mediaCollections,
        artistDao.artists,
    ) { albums, mediaCollections, artists ->
        val albumArtists = albumArtistDao.albumArtists
        albums.mapNotNull { album ->
            val mediaCollection = mediaCollections.find { it.id == album.id }
                ?: return@mapNotNull null
            val mediaItem = mediaItemDao.getMediaItem(album.id) ?: return@mapNotNull null
            val albumImageIds = mediaItemImageDao.crossRefs
                .filter { it.itemId == album.id }
                .map { it.imageAssetId }
            SimpleAlbum(
                album = album,
                mediaItem = mediaItem,
                mediaCollection = mediaCollection,
                artists = artists.filter { artist ->
                    albumArtists.contains(
                        AlbumArtistCrossRef(albumId = album.id, artistId = artist.id),
                    )
                },
                images = imageDao.images.value
                    .filter { it.id in albumImageIds }
                    .mapNotNull { imageAsset ->
                        val mediaAsset = imageDao.mediaAssetDao.mediaAssets[imageAsset.id]
                            ?: return@mapNotNull null
                        val imageMediaItem = mediaItemDao.getMediaItemSync(imageAsset.id)
                            ?: return@mapNotNull null
                        CompleteImageAsset(imageAsset = imageAsset, mediaItem = imageMediaItem, mediaAsset = mediaAsset)
                    },
            )
        }
    }

    override suspend fun getAlbumByTitleAndArtistId(
        title: String,
        artistId: String,
    ): SimpleAlbum? {
        return albums.firstOrNull()?.find {
            it.mediaItem.title == title && it.artists.any { it.id == artistId }
        }
    }
}
