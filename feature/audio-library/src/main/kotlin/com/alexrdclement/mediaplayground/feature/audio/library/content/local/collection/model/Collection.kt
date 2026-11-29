package com.alexrdclement.mediaplayground.feature.audio.library.content.local.collection.model

import androidx.paging.PagingData
import kotlinx.coroutines.flow.Flow

interface CollectionId : CollectionItemId

interface Collection<Item : CollectionItem> : CollectionItem {
    override val id: CollectionId
    val items: Flow<PagingData<Item>>
}
