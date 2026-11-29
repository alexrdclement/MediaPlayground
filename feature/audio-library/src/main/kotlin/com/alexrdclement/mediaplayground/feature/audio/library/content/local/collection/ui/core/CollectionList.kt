package com.alexrdclement.mediaplayground.feature.audio.library.content.local.collection.ui.core

import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import com.alexrdclement.mediaplayground.feature.audio.library.content.local.collection.model.CollectionDisplay
import com.alexrdclement.mediaplayground.feature.audio.library.content.local.collection.model.CollectionItem
import com.alexrdclement.mediaplayground.feature.audio.library.content.local.collection.ui.CollectionLayoutState

interface CollectionListState<Item : CollectionItem, CollectionDisplayType : CollectionDisplay<Item>> :
    CollectionLayoutState<Item, CollectionDisplayType> {
    val lazyListState: LazyListState
}

class CollectionListStateImpl<Item : CollectionItem, CollectionDisplayType : CollectionDisplay<Item>>(
    val collectionLayoutState: CollectionLayoutState<Item, CollectionDisplayType>,
    override val lazyListState: LazyListState,
) : CollectionListState<Item, CollectionDisplayType>,
    CollectionLayoutState<Item, CollectionDisplayType> by collectionLayoutState

@Composable
fun <Item : CollectionItem, CollectionDisplayType : CollectionDisplay<Item>> rememberCollectionListState(
    collectionLayoutState: CollectionLayoutState<Item, CollectionDisplayType>,
    lazyListState: LazyListState = rememberLazyListState(),
): CollectionListState<Item, CollectionDisplayType> {
    return remember(
        collectionLayoutState,
        lazyListState,
    ) {
        CollectionListStateImpl(
            collectionLayoutState = collectionLayoutState,
            lazyListState = lazyListState,
        )
    }
}
