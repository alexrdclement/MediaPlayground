package com.alexrdclement.mediaplayground.database.mapping

import com.alexrdclement.mediaplayground.database.model.CompleteAudioAsset
import com.alexrdclement.mediaplayground.database.model.MediaItem
import com.alexrdclement.mediaplayground.database.model.MediaItemType
import com.alexrdclement.mediaplayground.media.model.ClipId
import com.alexrdclement.mediaplayground.media.model.TimeUnit
import com.alexrdclement.mediaplayground.media.model.TrackClip
import com.alexrdclement.mediaplayground.media.model.TrackClipId
import com.alexrdclement.mediaplayground.database.model.AudioClip as AudioClipEntity
import com.alexrdclement.mediaplayground.database.model.Clip as ClipEntity
import com.alexrdclement.mediaplayground.database.model.CompleteAudioClip as CompleteAudioClipEntity
import com.alexrdclement.mediaplayground.database.model.CompleteTrackClip as CompleteTrackClipEntity
import com.alexrdclement.mediaplayground.media.model.AudioAsset as DomainAudioAsset
import com.alexrdclement.mediaplayground.media.model.AudioClip as DomainAudioClip

fun DomainAudioClip.toClipEntity(): ClipEntity {
    return ClipEntity(
        id = id.value,
        assetId = mediaAsset.id.value,
    )
}

fun DomainAudioClip.toMediaItemEntity(): MediaItem {
    return MediaItem(
        id = id.value,
        itemType = MediaItemType.CLIP,
        title = title,
        createdAt = createdAt,
        modifiedAt = modifiedAt,
    )
}

fun DomainAudioClip.toAudioClipEntity(): AudioClipEntity {
    return AudioClipEntity(
        id = id.value,
        startSampleInAsset = assetOffset.samples,
        durationSamples = duration.samples,
    )
}

fun ClipEntity.toAudioClip(
    mediaItem: MediaItem,
    audioClipEntity: AudioClipEntity,
    audioAsset: DomainAudioAsset,
): DomainAudioClip {
    val sampleRate = audioAsset.metadata.sampleRate
    return DomainAudioClip(
        id = ClipId(id),
        title = mediaItem.title,
        mediaAsset = audioAsset,
        assetOffset = TimeUnit.Samples(samples = audioClipEntity.startSampleInAsset, sampleRate = sampleRate),
        duration = TimeUnit.Samples(samples = audioClipEntity.durationSamples, sampleRate = sampleRate),
        createdAt = mediaItem.createdAt,
        modifiedAt = mediaItem.modifiedAt,
    )
}

fun CompleteAudioClipEntity.toAudioClip(): DomainAudioClip = clip.toAudioClip(
    mediaItem = clipMediaItem,
    audioClipEntity = audioClip,
    audioAsset = toAudioAsset(),
)

fun CompleteAudioClipEntity.toAudioAsset(): DomainAudioAsset = CompleteAudioAsset(
    audioAsset = audioAsset,
    mediaItem = assetMediaItem,
    mediaAsset = mediaAsset,
    artists = artists,
    images = images,
).toAudioAsset()

fun CompleteTrackClipEntity.toTrackClip(): TrackClip<TimeUnit.Samples> = toTrackClip(completeAudioClip.toAudioAsset())

private fun CompleteTrackClipEntity.toTrackClip(audioAsset: DomainAudioAsset): TrackClip<TimeUnit.Samples> {
    val sampleRate = audioAsset.metadata.sampleRate
    return TrackClip(
        id = TrackClipId(trackClipCrossRef.id),
        clip = completeAudioClip.clip.toAudioClip(
            mediaItem = completeAudioClip.clipMediaItem,
            audioClipEntity = completeAudioClip.audioClip,
            audioAsset = audioAsset,
        ),
        trackOffset = TimeUnit.Samples(samples = trackClipCrossRef.startSampleInTrack, sampleRate = sampleRate),
        createdAt = trackClipCrossRef.createdAt,
        modifiedAt = trackClipCrossRef.modifiedAt,
    )
}
