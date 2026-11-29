package com.alexrdclement.mediaplayground.database.dao

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.alexrdclement.mediaplayground.database.MediaPlaygroundDatabase
import com.alexrdclement.mediaplayground.database.fakes.FakeAudioAsset1
import com.alexrdclement.mediaplayground.database.fakes.FakeAudioAsset2
import com.alexrdclement.mediaplayground.database.fakes.FakeAudioAssetMediaItem1
import com.alexrdclement.mediaplayground.database.fakes.FakeAudioAssetMediaItem2
import com.alexrdclement.mediaplayground.database.fakes.FakeClip1
import com.alexrdclement.mediaplayground.database.fakes.FakeClip2
import com.alexrdclement.mediaplayground.database.fakes.FakeClipMediaItem1
import com.alexrdclement.mediaplayground.database.fakes.FakeClipMediaItem2
import com.alexrdclement.mediaplayground.database.fakes.FakeMediaAssetRecord1
import com.alexrdclement.mediaplayground.database.fakes.FakeMediaAssetRecord2
import com.alexrdclement.mediaplayground.database.model.Clip
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Before
import org.junit.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull

class ClipDaoTest {

    private lateinit var db: MediaPlaygroundDatabase
    private lateinit var audioAssetDao: AudioAssetDao
    private lateinit var clipDao: ClipDao
    private lateinit var mediaAssetDao: MediaAssetDao
    private lateinit var mediaItemDao: MediaItemDao

    @Before
    fun create() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room
            .inMemoryDatabaseBuilder(context, MediaPlaygroundDatabase::class.java)
            .build()
        audioAssetDao = db.audioAssetDao()
        clipDao = db.clipDao()
        mediaAssetDao = db.mediaAssetDao()
        mediaItemDao = db.mediaItemDao()
    }

    @After
    fun cleanup() {
        db.close()
    }

    private suspend fun insertAssets() {
        mediaItemDao.insert(FakeAudioAssetMediaItem1, FakeAudioAssetMediaItem2)
        mediaAssetDao.insert(FakeMediaAssetRecord1, FakeMediaAssetRecord2)
        audioAssetDao.insert(FakeAudioAsset1, FakeAudioAsset2)
        mediaItemDao.insert(FakeClipMediaItem1, FakeClipMediaItem2)
    }

    private fun assertClipEquals(
        expected: Clip,
        actual: Clip?,
    ) {
        assertNotNull(actual)
        assertEquals(expected, actual)
    }

    @Test
    fun getClip_returnsInserted() = runTest {
        insertAssets()
        clipDao.insert(FakeClip1)

        val result = clipDao.getClip(FakeClip1.id)

        assertClipEquals(FakeClip1, result)
    }

    @Test
    fun getClip_returnsNullForNonExistent() = runTest {
        val result = clipDao.getClip("nonexistent")
        assertNull(result)
    }

    @Test
    fun getClipFlow_emitsInserted() = runTest {
        insertAssets()
        clipDao.insert(FakeClip1)

        val result = clipDao.getClipFlow(FakeClip1.id).first()

        assertClipEquals(FakeClip1, result)
    }

    @Test
    fun getClipCountFlow_isZeroInitially() = runTest {
        val count = clipDao.getClipCountFlow().first()
        assertEquals(0, count)
    }

    @Test
    fun getClipCountFlow_incrementsOnInsert() = runTest {
        insertAssets()
        clipDao.insert(FakeClip1, FakeClip2)

        val count = clipDao.getClipCountFlow().first()
        assertEquals(2, count)
    }

    @Test
    fun delete_removesClip() = runTest {
        insertAssets()
        clipDao.insert(FakeClip1)

        clipDao.delete(FakeClip1.id)

        assertNull(clipDao.getClip(FakeClip1.id))
    }

    @Test
    fun insert_ignoresExisting() = runTest {
        insertAssets()
        clipDao.insert(FakeClip1)
        clipDao.insert(FakeClip1.copy(assetId = FakeAudioAsset2.id))

        val result = clipDao.getClip(FakeClip1.id)
        assertClipEquals(FakeClip1, result)
    }

    @Test
    fun update_updatesClip() = runTest {
        insertAssets()
        clipDao.insert(FakeClip1)

        clipDao.update(FakeClip1.copy(assetId = FakeAudioAsset2.id))

        val result = clipDao.getClip(FakeClip1.id)
        assertNotNull(result)
        assertEquals(FakeAudioAsset2.id, result.assetId)
    }

    @Test
    fun getClipIdsByAssetId_returnsClipsForAsset() = runTest {
        insertAssets()
        clipDao.insert(FakeClip1, FakeClip2)

        val result = clipDao.getClipIdsByAssetId(FakeAudioAsset1.id)

        assertEquals(listOf(FakeClip1.id), result)
    }
}
