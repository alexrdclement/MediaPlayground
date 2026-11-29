package com.alexrdclement.mediaplayground.feature.audio.library.content.local.collection.model

interface CollectionItemId {
    val key: Any
}

interface CollectionItem {
    val id: CollectionItemId
}
