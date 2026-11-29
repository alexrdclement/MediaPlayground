package com.alexrdclement.mediaplayground.feature.audio.library.content.local

import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.alexrdclement.mediaplayground.feature.audio.library.content.local.collection.model.Collection
import com.alexrdclement.mediaplayground.feature.audio.library.content.local.collection.model.CollectionDisplay
import com.alexrdclement.mediaplayground.feature.audio.library.content.local.collection.model.CollectionItem
import com.alexrdclement.mediaplayground.feature.audio.library.content.local.collection.model.CollectionItemDisplay
import com.alexrdclement.mediaplayground.feature.audio.library.content.local.collection.ui.CollectionItemLayout
import com.alexrdclement.mediaplayground.feature.audio.library.content.local.collection.ui.CollectionItemLayoutState
import com.alexrdclement.mediaplayground.feature.audio.library.content.local.collection.ui.CollectionLayout
import com.alexrdclement.mediaplayground.feature.audio.library.content.local.collection.ui.core.CollectionListState
import com.alexrdclement.mediaplayground.feature.audio.library.content.local.collection.ui.core.CollectionRow
import com.alexrdclement.mediaplayground.feature.audio.library.content.local.collection.ui.core.rememberCollectionListState
import com.alexrdclement.mediaplayground.feature.audio.library.content.local.collection.ui.rememberCollectionItemLayoutState
import com.alexrdclement.mediaplayground.feature.audio.library.content.local.collection.ui.rememberCollectionLayoutState
import com.alexrdclement.mediaplayground.media.model.Album
import com.alexrdclement.mediaplayground.media.model.Track
import com.alexrdclement.mediaplayground.ui.model.MediaItemUi

// TODO: temp model
interface MediaItem : CollectionItem {
    val mediaItemUi: MediaItemUi
}

sealed interface MediaItemCollectionDisplay : CollectionDisplay<MediaItem>{
    sealed interface Collection : MediaItemCollectionDisplay {
        object Row : Collection
    }

    sealed interface Item : CollectionItemDisplay<MediaItem>, MediaItemCollectionDisplay {
        object InRow : Item
    }
}

@Composable
fun MediaItemCollection(
    collection: Collection<MediaItem>,
    modifier: Modifier = Modifier,
    initialDisplay: MediaItemCollectionDisplay.Collection = MediaItemCollectionDisplay.Collection.Row,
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
            MediaItemCollectionDisplay.Collection.Row -> {
                MediaItemCollectionRow(
                    collection = collection,
                )
            }
        }
    }
}

@Composable
fun MediaItemCollectionRow(
    collection: Collection<MediaItem>,
    modifier: Modifier = Modifier,
) {
    MediaItemCollectionRow(
        state = rememberCollectionListState(
            collectionLayoutState = rememberCollectionLayoutState(
                collection = collection,
                initialDisplay = MediaItemCollectionDisplay.Item.InRow,
            ),
            lazyListState = rememberLazyListState(),
        ),
        modifier = modifier,
    )
}

@Composable
fun MediaItemCollectionRow(
    state: CollectionListState<MediaItem, MediaItemCollectionDisplay.Item.InRow>,
    modifier: Modifier = Modifier,
) {
    CollectionRow(
        state = state,
        modifier = modifier,
    ) { item, _, _ ->
        when (item) {
            MediaItemCollectionDisplay.Collection.Row -> {
                MediaItemCollectionItem(
                    item = item,
                    initialDisplay = MediaItemCollectionDisplay.Item.InRow,
                )
            }
        }
    }
}

@Composable
fun MediaItemCollectionItem(
    item: MediaItem,
    modifier: Modifier = Modifier,
    initialDisplay: MediaItemCollectionDisplay.Item = MediaItemCollectionDisplay.Item.InRow,
) {
    MediaItemCollectionItem(
        state = rememberCollectionItemLayoutState(
            collectionItem = item,
            initialDisplay = initialDisplay,
        ),
        modifier = modifier,
    )
}

@Composable
fun MediaItemCollectionItem(
    state: CollectionItemLayoutState<MediaItem, MediaItemCollectionDisplay.Item>,
    modifier: Modifier = Modifier,
) {
    CollectionItemLayout(
        state = state,
        modifier = modifier,
    ) { item, displayType ->
        when (displayType) {
            MediaItemCollectionDisplay.Item.InRow -> {
                MediaItemInRow(
                    item = item,
                )
            }
        }
    }
}

@Composable
fun MediaItemInRow(
    item: MediaItem,
    modifier: Modifier = Modifier,
) {
    when (item.mediaItemUi.mediaItem) {
        is Album -> {
            // TODO
        }
        is Track -> {
            // TODO
        }
    }
}