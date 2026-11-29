package com.alexrdclement.mediaplayground.database.dao

import com.alexrdclement.mediaplayground.database.MediaPlaygroundDatabase
import com.alexrdclement.mediaplayground.database.fakes.FakeAlbumMediaItem1
import com.alexrdclement.mediaplayground.database.fakes.FakeAlbumMediaItem2
import com.alexrdclement.mediaplayground.database.fakes.FakeAudioAssetMediaItem1
import com.alexrdclement.mediaplayground.database.fakes.FakeAudioAssetMediaItem2
import com.alexrdclement.mediaplayground.database.fakes.FakeAudioAssetMediaItem3
import com.alexrdclement.mediaplayground.database.fakes.FakeClipMediaItem1
import com.alexrdclement.mediaplayground.database.fakes.FakeClipMediaItem2
import com.alexrdclement.mediaplayground.database.fakes.FakeClipMediaItem3
import com.alexrdclement.mediaplayground.database.fakes.FakeImageMediaItem1
import com.alexrdclement.mediaplayground.database.fakes.FakeImageMediaItem2
import com.alexrdclement.mediaplayground.database.fakes.FakeImageMediaItem3
import com.alexrdclement.mediaplayground.database.fakes.FakeTrackMediaCollection1
import com.alexrdclement.mediaplayground.database.fakes.FakeTrackMediaCollection2
import com.alexrdclement.mediaplayground.database.fakes.FakeTrackMediaCollection3
import com.alexrdclement.mediaplayground.database.fakes.FakeTrackMediaItem1
import com.alexrdclement.mediaplayground.database.fakes.FakeTrackMediaItem2
import com.alexrdclement.mediaplayground.database.fakes.FakeTrackMediaItem3

/**
 * Inserts the media_items rows every fake entity hangs off, plus the media_collections rows the
 * fake tracks need, so a test only inserts the rows it is about.
 *
 * Album collections, albums, assets and clips are left to each test, so tests that check a
 * missing parent (an album, a media asset) still can.
 */
internal suspend fun MediaPlaygroundDatabase.insertFakeParents() {
    mediaItemDao().insert(
        FakeAlbumMediaItem1,
        FakeAlbumMediaItem2,
        FakeTrackMediaItem1,
        FakeTrackMediaItem2,
        FakeTrackMediaItem3,
        FakeClipMediaItem1,
        FakeClipMediaItem2,
        FakeClipMediaItem3,
        FakeAudioAssetMediaItem1,
        FakeAudioAssetMediaItem2,
        FakeAudioAssetMediaItem3,
        FakeImageMediaItem1,
        FakeImageMediaItem2,
        FakeImageMediaItem3,
    )
    mediaCollectionDao().insert(
        FakeTrackMediaCollection1,
        FakeTrackMediaCollection2,
        FakeTrackMediaCollection3,
    )
}
