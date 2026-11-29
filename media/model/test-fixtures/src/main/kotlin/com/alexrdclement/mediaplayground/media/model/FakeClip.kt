package com.alexrdclement.mediaplayground.media.model

import kotlin.time.Instant

val FakeClip1 = AudioClip(
    id = ClipId("clip-1"),
    title = "Pioneer Spine",
    mediaAsset = FakeAudioAsset1,
    assetOffset = TimeUnit.Samples(samples = 0L, sampleRate = 44100),
    duration = TimeUnit.Samples(samples = 9569700L, sampleRate = 44100),
    createdAt = Instant.DISTANT_PAST,
    modifiedAt = Instant.DISTANT_PAST,
)

val FakeClip2 = AudioClip(
    id = ClipId("clip-2"),
    title = "Tiger Tank",
    mediaAsset = FakeAudioAsset2,
    assetOffset = TimeUnit.Samples(samples = 0L, sampleRate = 44100),
    duration = TimeUnit.Samples(samples = 7320600L, sampleRate = 44100),
    createdAt = Instant.DISTANT_PAST,
    modifiedAt = Instant.DISTANT_PAST,
)

val FakeClip3 = AudioClip(
    id = ClipId("clip-3"),
    title = "Hitch",
    mediaAsset = FakeAudioAsset3,
    assetOffset = TimeUnit.Samples(samples = 0L, sampleRate = 44100),
    duration = TimeUnit.Samples(samples = 6835500L, sampleRate = 44100),
    createdAt = Instant.DISTANT_PAST,
    modifiedAt = Instant.DISTANT_PAST,
)

val FakeLocalClip1 = FakeClip1.copy(mediaAsset = FakeLocalAudioAsset1)
val FakeLocalClip2 = FakeClip2.copy(mediaAsset = FakeLocalAudioAsset2)
val FakeLocalClip3 = FakeClip3.copy(mediaAsset = FakeLocalAudioAsset3)

val FakeTrackClip1 =
    TrackClip(
        id = TrackClipId("track-clip-1"),
        clip = FakeClip1,
        trackOffset = TimeUnit.Samples(samples = 0L, sampleRate = 44100),
        createdAt = Instant.DISTANT_PAST,
        modifiedAt = Instant.DISTANT_PAST,
    )
val FakeTrackClip2 =
    TrackClip(
        id = TrackClipId("track-clip-2"),
        clip = FakeClip2,
        trackOffset = TimeUnit.Samples(samples = 0L, sampleRate = 44100),
        createdAt = Instant.DISTANT_PAST,
        modifiedAt = Instant.DISTANT_PAST,
    )
val FakeTrackClip3 =
    TrackClip(
        id = TrackClipId("track-clip-3"),
        clip = FakeClip3,
        trackOffset = TimeUnit.Samples(samples = 0L, sampleRate = 44100),
        createdAt = Instant.DISTANT_PAST,
        modifiedAt = Instant.DISTANT_PAST,
    )
val FakeLocalTrackClip1 =
    TrackClip(
        id = TrackClipId("track-clip-local-1"),
        clip = FakeLocalClip1,
        trackOffset = TimeUnit.Samples(samples = 0L, sampleRate = 44100),
        createdAt = Instant.DISTANT_PAST,
        modifiedAt = Instant.DISTANT_PAST,
    )
val FakeLocalTrackClip2 =
    TrackClip(
        id = TrackClipId("track-clip-local-2"),
        clip = FakeLocalClip2,
        trackOffset = TimeUnit.Samples(samples = 0L, sampleRate = 44100),
        createdAt = Instant.DISTANT_PAST,
        modifiedAt = Instant.DISTANT_PAST,
    )
val FakeLocalTrackClip3 =
    TrackClip(
        id = TrackClipId("track-clip-local-3"),
        clip = FakeLocalClip3,
        trackOffset = TimeUnit.Samples(samples = 0L, sampleRate = 44100),
        createdAt = Instant.DISTANT_PAST,
        modifiedAt = Instant.DISTANT_PAST,
    )
