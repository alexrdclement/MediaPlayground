package com.alexrdclement.mediaplayground.feature.audio.library.content.local

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.alexrdclement.mediaplayground.feature.audio.library.content.local.collection.model.Collection
import com.alexrdclement.mediaplayground.feature.audio.library.content.local.collection.model.CollectionDisplay
import com.alexrdclement.mediaplayground.feature.audio.library.content.local.collection.model.CollectionId
import com.alexrdclement.mediaplayground.feature.audio.library.content.local.collection.model.CollectionItem
import com.alexrdclement.mediaplayground.feature.audio.library.content.local.collection.ui.CollectionLayout
import com.alexrdclement.mediaplayground.feature.audio.library.content.local.collection.ui.core.CollectionColumn
import com.alexrdclement.mediaplayground.feature.audio.library.content.local.collection.ui.core.CollectionListState
import com.alexrdclement.mediaplayground.feature.audio.library.content.local.collection.ui.core.rememberCollectionListState
import com.alexrdclement.mediaplayground.feature.audio.library.content.local.collection.ui.rememberCollectionLayoutState

sealed interface LocalContentCollectionItem : CollectionItem {
    data class Audio(
        override val id: CollectionId,
        val collection: Collection<AudioCollectionItem>,
    ) : LocalContentCollectionItem
}

sealed interface LocalContentCollectionDisplay : CollectionDisplay<LocalContentCollectionItem> {
    sealed interface Collection : LocalContentCollectionDisplay {
        object Column : Collection
    }
}

@Composable
fun LocalContentCollection(
    collection: Collection<LocalContentCollectionItem>,
    modifier: Modifier = Modifier,
    initialDisplay: LocalContentCollectionDisplay = LocalContentCollectionDisplay.Collection.Column,
) {
    val state = rememberCollectionLayoutState(
        collection = collection,
        initialDisplay = initialDisplay,
    )
    CollectionLayout(
        state = state,
        modifier = modifier,
    ) { collection, displayType ->
        when (displayType) {
            LocalContentCollectionDisplay.Collection.Column -> {
                LocalContentCollectionColumn(
                    collection = collection,
                )
            }
        }
    }
}

@Composable
fun LocalContentCollectionColumn(
    collection: Collection<LocalContentCollectionItem>,
    modifier: Modifier = Modifier,
    state: CollectionListState<LocalContentCollectionItem, LocalContentCollectionDisplay.Collection.Column> = rememberCollectionListState(
        collectionLayoutState = rememberCollectionLayoutState(
            collection = collection,
            initialDisplay = LocalContentCollectionDisplay.Collection.Column,
        ),
    )
) {
    CollectionColumn(
        state = state,
        modifier = modifier,
    ) { item, _, parentDisplay ->
        LocalContentCollectionItem(
            item = item,
            parentDisplay = parentDisplay,
        )
    }
}

@Composable
fun LocalContentCollectionItem(
    item: LocalContentCollectionItem,
    parentDisplay: LocalContentCollectionDisplay,
    modifier: Modifier = Modifier,
) {
    when (item) {
        is LocalContentCollectionItem.Audio -> AudioCollection(
            collection = item.collection,
            modifier = modifier,
            initialDisplay = when (parentDisplay) {
                LocalContentCollectionDisplay.Collection.Column -> AudioCollectionDisplay.Collection.Row
            }
        )
    }
}