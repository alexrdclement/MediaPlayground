package com.alexrdclement.mediaplayground.feature.audio.library.content.local

import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.paging.PagingData
import com.alexrdclement.mediaplayground.feature.audio.library.content.local.collection.model.Collection
import com.alexrdclement.mediaplayground.feature.audio.library.content.local.collection.model.CollectionDisplay
import com.alexrdclement.mediaplayground.feature.audio.library.content.local.collection.model.CollectionId
import com.alexrdclement.mediaplayground.feature.audio.library.content.local.collection.model.CollectionItem
import com.alexrdclement.mediaplayground.feature.audio.library.content.local.collection.model.CollectionItemDisplay
import com.alexrdclement.mediaplayground.feature.audio.library.content.local.collection.model.CollectionItemId
import com.alexrdclement.mediaplayground.feature.audio.library.content.local.collection.ui.CollectionItemLayout
import com.alexrdclement.mediaplayground.feature.audio.library.content.local.collection.ui.CollectionItemLayoutState
import com.alexrdclement.mediaplayground.feature.audio.library.content.local.collection.ui.CollectionLayout
import com.alexrdclement.mediaplayground.feature.audio.library.content.local.collection.ui.CollectionLayoutState
import com.alexrdclement.mediaplayground.feature.audio.library.content.local.collection.ui.core.CollectionListState
import com.alexrdclement.mediaplayground.feature.audio.library.content.local.collection.ui.core.CollectionRow
import com.alexrdclement.mediaplayground.feature.audio.library.content.local.collection.ui.core.rememberCollectionListState
import com.alexrdclement.mediaplayground.feature.audio.library.content.local.collection.ui.rememberCollectionItemLayoutState
import com.alexrdclement.mediaplayground.feature.audio.library.content.local.collection.ui.rememberCollectionLayoutState
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf

// TODO: temp model
sealed interface AudioCollectionItem : CollectionItem {
    data class Track(
        val mediaItem: MediaItem,
    ) : AudioCollectionItem {
        override val id = object : CollectionItemId {
            override val key = mediaItem.id
        }
    }

    data class Album(
        override val id: CollectionId,
        val mediaItem: MediaItem,
        val tracks: List<Track>,
    ) : AudioCollectionItem, Collection<Track> {
        override val items: Flow<PagingData<Track>> = flowOf(PagingData.from(tracks))
    }
}

sealed interface AudioCollectionDisplay : CollectionDisplay<AudioCollectionItem> {
    sealed interface Collection : AudioCollectionDisplay {
        object Row : Collection
    }

    sealed interface Item : CollectionItemDisplay<AudioCollectionItem>, AudioCollectionDisplay {
        object InRow : Item
    }
}

@Composable
fun AudioCollection(
    collection: Collection<AudioCollectionItem>,
    modifier: Modifier = Modifier,
    initialDisplay: AudioCollectionDisplay.Collection = AudioCollectionDisplay.Collection.Row,
) {
    AudioCollection(
        state = rememberCollectionLayoutState(
            collection = collection,
            initialDisplay = initialDisplay,
        ),
        modifier = modifier,
    )
}

@Composable
fun AudioCollection(
    state: CollectionLayoutState<AudioCollectionItem, AudioCollectionDisplay.Collection>,
    modifier: Modifier = Modifier,
) {
    CollectionLayout(
        state = state,
        modifier = modifier,
    ) { collection, displayType ->
        when (displayType) {
            is AudioCollectionDisplay.Collection.Row -> {
                AudioCollectionRow(
                    collection = collection,
                )
            }
        }
    }
}

@Composable
fun AudioCollectionRow(
    collection: Collection<AudioCollectionItem>,
    modifier: Modifier = Modifier,
    state: CollectionListState<AudioCollectionItem, AudioCollectionDisplay.Collection.Row> = rememberCollectionListState(
        collectionLayoutState = rememberCollectionLayoutState(
            collection = collection,
            initialDisplay = AudioCollectionDisplay.Collection.Row,
        ),
        lazyListState = rememberLazyListState(),
    ),
) {
    CollectionRow(
        state = state,
        modifier = modifier,
    ) { item, _, parentDisplay ->
        AudioCollectionItem(
            item = item,
            parentDisplay = parentDisplay,
        )
    }
}

@Composable
fun AudioCollectionItem(
    item: AudioCollectionItem,
    parentDisplay: AudioCollectionDisplay.Collection,
    modifier: Modifier = Modifier,
) {
    AudioCollectionItem(
        modifier = modifier,
        state = rememberCollectionItemLayoutState(
            collectionItem = item,
            initialDisplay = when (parentDisplay) {
                is AudioCollectionDisplay.Collection.Row -> AudioCollectionDisplay.Item.InRow
            },
        )
    )
}

@Composable
fun AudioCollectionItem(
    modifier: Modifier = Modifier,
    state: CollectionItemLayoutState<AudioCollectionItem, AudioCollectionDisplay.Item>,
) {
    CollectionItemLayout(
        state = state,
        modifier = modifier,
    ) { collectionItem, displayType ->
        when (displayType) {
            is AudioCollectionDisplay.Item.InRow -> {
                AudioCollectionItemInRow(
                    collectionItem = collectionItem,
                )
            }
        }
    }
}

@Composable
fun AudioCollectionItemInRow(
    collectionItem: AudioCollectionItem,
    modifier: Modifier = Modifier,
) {
    when (collectionItem) {
        is AudioCollectionItem.Track -> {
            MediaItemCollectionItem(
                item = collectionItem.mediaItem,
                modifier = modifier,
            )
        }
        is AudioCollectionItem.Album -> {
            MediaItemCollectionItem(
                item = collectionItem.mediaItem,
                modifier = modifier,
            )
        }
    }
}