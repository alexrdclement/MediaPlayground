package com.alexrdclement.mediaplayground.database.fakes

import com.alexrdclement.mediaplayground.database.dao.MediaItemDao
import com.alexrdclement.mediaplayground.database.model.MediaItem
import kotlinx.coroutines.flow.MutableStateFlow

class FakeMediaItemDao : MediaItemDao {

    private val items = MutableStateFlow(emptyMap<String, MediaItem>())

    override suspend fun getMediaItem(id: String): MediaItem? = items.value[id]

    fun getMediaItemSync(id: String): MediaItem? = items.value[id]

    override suspend fun insert(vararg mediaItem: MediaItem) {
        val current = items.value.toMutableMap()
        for (item in mediaItem) {
            if (!current.containsKey(item.id)) {
                current[item.id] = item
            }
        }
        items.value = current
    }

    override suspend fun update(vararg mediaItem: MediaItem) {
        val current = items.value.toMutableMap()
        for (item in mediaItem) {
            current[item.id] = item
        }
        items.value = current
    }

    override suspend fun delete(id: String) {
        items.value = items.value - id
    }
}
