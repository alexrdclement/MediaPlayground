package com.alexrdclement.mediaplayground.feature.audio.library.content.local.collection.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.alexrdclement.mediaplayground.feature.audio.library.content.local.collection.model.CollectionDisplay
import com.alexrdclement.mediaplayground.feature.audio.library.content.local.collection.model.CollectionItem
import com.alexrdclement.mediaplayground.feature.audio.library.content.local.collection.model.CollectionItemDisplay

@Composable
fun <Item : CollectionItem, CollectionItemDisplayType : CollectionItemDisplay<Item>> CollectionItemLayout(
    state: CollectionItemLayoutState<Item, CollectionItemDisplayType>,
    modifier: Modifier = Modifier,
    itemContent: @Composable (item: Item, display: CollectionItemDisplayType) -> Unit,
) {
    Box(
        modifier = modifier,
    ) {
        itemContent(state.collectionItem, state.display)
    }
}

interface CollectionItemLayoutState<Item : CollectionItem, CollectionDisplayType : CollectionItemDisplay<Item>> {
    val collectionItem: Item
    val display: CollectionDisplayType
}

class CollectionItemLayoutStateImpl<Item : CollectionItem, DisplayType : CollectionItemDisplay<Item>>(
    override val collectionItem: Item,
    initialDisplay: DisplayType,
) : CollectionItemLayoutState<Item, DisplayType> {
    override var display by mutableStateOf(initialDisplay)
        internal set
}

@Composable
fun <Item : CollectionItem, DisplayType : CollectionDisplay<Item>> rememberCollectionItemLayoutState(
    collectionItem: Item,
    initialDisplay: DisplayType,
): CollectionItemLayoutState<Item, DisplayType> {
    return remember(collectionItem, initialDisplay) {
        CollectionItemLayoutStateImpl(
            collectionItem = collectionItem,
            initialDisplay = initialDisplay,
        )
    }
}
