package com.alexrdclement.mediaplayground.feature.audio.library.content.local.collection.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.alexrdclement.mediaplayground.feature.audio.library.content.local.collection.model.Collection
import com.alexrdclement.mediaplayground.feature.audio.library.content.local.collection.model.CollectionDisplay
import com.alexrdclement.mediaplayground.feature.audio.library.content.local.collection.model.CollectionItem

@Composable
fun <Item : CollectionItem, CollectionDisplayType : CollectionDisplay<Item>> CollectionLayout(
    state: CollectionLayoutState<Item, CollectionDisplayType>,
    modifier: Modifier = Modifier,
    itemContent: @Composable (item: Collection<Item>, display: CollectionDisplayType) -> Unit,
) {
    Box(
        modifier = modifier,
    ) {
        itemContent(state.collection, state.display)
    }
}

interface CollectionLayoutState<Item : CollectionItem, CollectionDisplayType : CollectionDisplay<Item>> {
    val collection: Collection<Item>
    val display: CollectionDisplayType
}

class CollectionLayoutStateImpl<Item : CollectionItem, DisplayType : CollectionDisplay<Item>>(
    override val collection: Collection<Item>,
    initialDisplay: DisplayType,
) : CollectionLayoutState<Item, DisplayType> {
    override var display by mutableStateOf(initialDisplay)
        internal set
}

@Composable
fun <Item : CollectionItem, DisplayType : CollectionDisplay<Item>> rememberCollectionLayoutState(
    collection: Collection<Item>,
    initialDisplay: DisplayType,
): CollectionLayoutState<Item, DisplayType> {
    return remember(collection, initialDisplay) {
        CollectionLayoutStateImpl(
            collection = collection,
            initialDisplay = initialDisplay,
        )
    }
}
