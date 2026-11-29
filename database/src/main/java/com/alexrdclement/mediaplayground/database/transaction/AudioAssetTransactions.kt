package com.alexrdclement.mediaplayground.database.transaction

import com.alexrdclement.mediaplayground.database.model.AudioAsset
import com.alexrdclement.mediaplayground.database.model.AudioAssetArtistCrossRef
import com.alexrdclement.mediaplayground.database.model.MediaAsset
import com.alexrdclement.mediaplayground.database.model.MediaItem
import com.alexrdclement.mediaplayground.database.model.MediaItemImageCrossRef

context(scope: DatabaseTransactionScope)
suspend fun insertAudioAsset(
    mediaItem: MediaItem,
    mediaAsset: MediaAsset,
    audioAsset: AudioAsset,
    artistIds: Set<String> = emptySet(),
    imageIds: Set<String> = emptySet(),
) {
    insertMediaAsset(mediaItem = mediaItem, mediaAsset = mediaAsset)
    scope.audioAssetDao.insert(audioAsset)
    artistIds.forEach { artistId ->
        scope.audioAssetArtistDao.insert(AudioAssetArtistCrossRef(audioAssetId = audioAsset.id, artistId = artistId))
    }
    imageIds.forEach { imageId ->
        scope.mediaItemImageDao.insert(MediaItemImageCrossRef(itemId = audioAsset.id, imageAssetId = imageId))
    }
}

context(scope: DatabaseTransactionScope)
suspend fun deleteAudioAsset(id: String) {
    val clipIds = scope.clipDao.getClipIdsByAssetId(id)
    for (clipId in clipIds) {
        deleteClip(clipId)
    }
    scope.audioAssetArtistDao.deleteForAudioAsset(id)
    scope.mediaItemImageDao.deleteForItem(id)
    scope.audioAssetDao.delete(id)
    deleteMediaAsset(id)
}
