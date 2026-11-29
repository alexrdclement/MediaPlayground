package com.alexrdclement.mediaplayground.database.transaction

import com.alexrdclement.mediaplayground.database.dao.AlbumArtistDao
import com.alexrdclement.mediaplayground.database.dao.AlbumDao
import com.alexrdclement.mediaplayground.database.dao.AlbumTrackDao
import com.alexrdclement.mediaplayground.database.dao.ArtistDao
import com.alexrdclement.mediaplayground.database.dao.AudioAssetArtistDao
import com.alexrdclement.mediaplayground.database.dao.AudioAssetDao
import com.alexrdclement.mediaplayground.database.dao.AudioClipDao
import com.alexrdclement.mediaplayground.database.dao.ClipDao
import com.alexrdclement.mediaplayground.database.dao.CompleteAlbumDao
import com.alexrdclement.mediaplayground.database.dao.CompleteAudioClipDao
import com.alexrdclement.mediaplayground.database.dao.CompleteTrackDao
import com.alexrdclement.mediaplayground.database.dao.ImageAssetDao
import com.alexrdclement.mediaplayground.database.dao.MediaAssetDao
import com.alexrdclement.mediaplayground.database.dao.MediaAssetSyncStateDao
import com.alexrdclement.mediaplayground.database.dao.MediaCollectionDao
import com.alexrdclement.mediaplayground.database.dao.MediaItemDao
import com.alexrdclement.mediaplayground.database.dao.MediaItemImageDao
import com.alexrdclement.mediaplayground.database.dao.SimpleAlbumDao
import com.alexrdclement.mediaplayground.database.dao.TrackClipDao
import com.alexrdclement.mediaplayground.database.dao.TrackDao
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.SingleIn

@SingleIn(AppScope::class)
class DatabaseTransactionScopeImpl @Inject constructor(
    override val albumDao: AlbumDao,
    override val albumArtistDao: AlbumArtistDao,
    override val albumTrackDao: AlbumTrackDao,
    override val artistDao: ArtistDao,
    override val audioAssetArtistDao: AudioAssetArtistDao,
    override val audioAssetDao: AudioAssetDao,
    override val audioClipDao: AudioClipDao,
    override val mediaItemImageDao: MediaItemImageDao,
    override val clipDao: ClipDao,
    override val completeAlbumDao: CompleteAlbumDao,
    override val completeAudioClipDao: CompleteAudioClipDao,
    override val completeTrackDao: CompleteTrackDao,
    override val imageAssetDao: ImageAssetDao,
    override val mediaAssetDao: MediaAssetDao,
    override val mediaAssetSyncStateDao: MediaAssetSyncStateDao,
    override val mediaCollectionDao: MediaCollectionDao,
    override val mediaItemDao: MediaItemDao,
    override val simpleAlbumDao: SimpleAlbumDao,
    override val trackClipDao: TrackClipDao,
    override val trackDao: TrackDao,
) : DatabaseTransactionScope
