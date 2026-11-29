package com.alexrdclement.mediaplayground.feature.media.control

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.statusBars
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.DpSize
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.alexrdclement.mediaplayground.feature.media.control.theme.component.media.mediaControlSheetContent
import com.alexrdclement.mediaplayground.media.engine.PlaybackRateState
import com.alexrdclement.mediaplayground.media.engine.PlayheadState
import com.alexrdclement.mediaplayground.media.engine.TimelineState
import com.alexrdclement.mediaplayground.media.engine.TransportState
import com.alexrdclement.mediaplayground.media.model.AudioItem
import com.alexrdclement.mediaplayground.media.model.MediaItem
import com.alexrdclement.mediaplayground.media.model.largeImageUri
import com.alexrdclement.mediaplayground.media.model.thumbnailImageUri
import com.alexrdclement.mediaplayground.ui.model.MediaItemUi
import com.embarrasdf.palette.components.layout.PeekSheetState
import com.embarrasdf.palette.components.media.model.Artist
import com.embarrasdf.palette.components.util.calculateHorizontalPaddingValues
import com.embarrasdf.palette.components.util.copy
import com.embarrasdf.palette.components.util.plus
import com.embarrasdf.palette.theme.PaletteTheme
import dev.zacsweers.metrox.viewmodel.metroViewModel
import kotlinx.collections.immutable.PersistentList
import kotlinx.coroutines.launch
import kotlin.math.roundToInt
import kotlin.time.Duration
import com.alexrdclement.mediaplayground.ui.R as UiR
import com.embarrasdf.palette.components.media.MediaControlSheet as MediaControlSheetComponent
import com.embarrasdf.palette.components.media.model.MediaItem as UiMediaItem

@Composable
fun MediaControlSheet(
    mediaControlSheetState: PeekSheetState,
    viewModel: MediaControlSheetViewModel = metroViewModel(),
    onNavigateToTrackMetadata: (trackId: String) -> Unit = {},
    onNavigateToTrackDelete: (trackId: String, displayName: String) -> Unit = { _, _ -> },
    onNavigateToArtistMetadata: (artistId: String) -> Unit = {},
    onNavigateToArtistDelete: (artistId: String, displayName: String) -> Unit = { _, _ -> },
    onNavigateToPlaybackControl: () -> Unit = {},
) {
    val loadedMediaItem by viewModel.loadedMediaItem.collectAsStateWithLifecycle()
    val playlist by viewModel.playlist.collectAsStateWithLifecycle()
    val transportState by viewModel.transportState.collectAsStateWithLifecycle()
    val playheadState by viewModel.playheadState.collectAsStateWithLifecycle()
    val timelineState by viewModel.timelineState.collectAsStateWithLifecycle()
    val playbackRateState by viewModel.playbackRateState.collectAsStateWithLifecycle()

    MediaControlSheet(
        mediaControlSheetState = mediaControlSheetState,
        loadedMediaItem = loadedMediaItem,
        playlist = playlist,
        transportState = transportState,
        playheadState = playheadState,
        timelineState = timelineState,
        playbackRateState = playbackRateState,
        onPlayPauseClick = viewModel::onPlayPauseClick,
        onPlayPauseLongClick = onNavigateToPlaybackControl,
        onSkipClick = viewModel::onSkipClick,
        onSkipBackClick = viewModel::onSkipBackClick,
        onSeek = viewModel::onSeek,
        onItemClick = viewModel::onItemClick,
        onItemPlayPauseClick = viewModel::onItemPlayPauseClick,
        onNavigateToTrackMetadata = onNavigateToTrackMetadata,
        onNavigateToTrackDelete = onNavigateToTrackDelete,
        onNavigateToArtistMetadata = onNavigateToArtistMetadata,
        onNavigateToArtistDelete = onNavigateToArtistDelete,
    )
}

@Composable
fun MediaControlSheet(
    mediaControlSheetState: PeekSheetState,
    loadedMediaItem: MediaItem?,
    playlist: PersistentList<MediaItemUi>,
    transportState: TransportState,
    playheadState: PlayheadState?,
    timelineState: TimelineState?,
    onPlayPauseClick: () -> Unit,
    onSkipClick: () -> Unit,
    onSkipBackClick: () -> Unit,
    onSeek: (Duration) -> Unit,
    onItemClick: (MediaItemUi) -> Unit,
    onItemPlayPauseClick: (MediaItemUi) -> Unit,
    modifier: Modifier = Modifier,
    playbackRateState: PlaybackRateState? = null,
    onPlayPauseLongClick: (() -> Unit)? = null,
    onNavigateToTrackMetadata: (trackId: String) -> Unit = {},
    onNavigateToTrackDelete: (trackId: String, displayName: String) -> Unit = { _, _ -> },
    onNavigateToArtistMetadata: (artistId: String) -> Unit = {},
    onNavigateToArtistDelete: (artistId: String, displayName: String) -> Unit = { _, _ -> },
) {
    val coroutineScope = rememberCoroutineScope()
    val isPlaying = transportState == TransportState.Playing

    AnimatedVisibility(
        visible = loadedMediaItem != null,
        enter = slideInVertically(initialOffsetY = { it }),
        exit = slideOutVertically(targetOffsetY = { it }),
        modifier = modifier,
    ) {
        loadedMediaItem?.let { mediaItem ->
            val fallbackArtistName = stringResource(id = UiR.string.artist_name_fallback)
            val artists by remember(mediaItem, fallbackArtistName) {
                derivedStateOf {
                    (mediaItem as? AudioItem)?.artists?.map {
                        Artist(
                            name = it.name ?: fallbackArtistName,
                        )
                    }.orEmpty()
                }
            }
            val uiMediaItem by remember(mediaItem, fallbackArtistName) {
                derivedStateOf {
                    UiMediaItem(
                        artworkLargeUrl = mediaItem.largeImageUri?.toUriString(),
                        artworkThumbnailUrl = mediaItem.thumbnailImageUri?.toUriString(),
                        title = mediaItem.title,
                        artists = artists,
                    )
                }
            }

            val navigationBarsPadding = WindowInsets.navigationBars.asPaddingValues()
            val navBarBottomPadding = navigationBarsPadding.calculateBottomPadding()
            val yOffset by remember(navBarBottomPadding, mediaControlSheetState) {
                derivedStateOf {
                    navBarBottomPadding * (1f - mediaControlSheetState.partialToFullProgress)
                }
            }

            BoxWithConstraints {
                val maxHeight = this@BoxWithConstraints.maxHeight
                val maxWidth = this@BoxWithConstraints.maxWidth

                val maxContentSize = when {
                    maxHeight < maxWidth -> DpSize(
                        width = maxWidth,
                        height = maxHeight / 2f,
                    )
                    else -> DpSize(
                        width = maxWidth,
                        height = maxWidth,
                    )
                }
                val artworkHeightPx = with(LocalDensity.current) { maxContentSize.height.toPx() }
                val overlapState = remember(artworkHeightPx) { MediaControlOverlapState(artworkHeightPx) }

                val contentPadding = WindowInsets.safeDrawing.asPaddingValues()
                val sheetStyle = PaletteTheme.component.media.mediaControlSheet
                val sheetContentStyle = PaletteTheme.component.media.mediaControlSheetContent
                MediaControlSheetComponent(
                    mediaItem = uiMediaItem,
                    isPlaying = isPlaying,
                    onPlayPauseClick = onPlayPauseClick,
                    state = mediaControlSheetState,
                    style = sheetStyle.copy(
                        contentPadding = sheetStyle.contentPadding
                            .plus(contentPadding.calculateHorizontalPaddingValues()),
                    ),
                    onControlBarClick = {
                        coroutineScope.launch {
                            if (mediaControlSheetState.isExpanded) {
                                mediaControlSheetState.peek()
                            } else {
                                mediaControlSheetState.expand()
                            }
                        }
                    },
                    expandedContentSize = maxContentSize,
                    aboveControlBar = {
                        val statusBarsPadding = WindowInsets.statusBars.asPaddingValues()
                        val statusBarTopPadding = statusBarsPadding.calculateTopPadding()
                        Box(
                            modifier = Modifier
                                .background(PaletteTheme.semantic.color.surface)
                                .fillMaxWidth()
                                .layout { measureables, constraints ->
                                    val placeables = measureables.measure(constraints)
                                    val progress = mediaControlSheetState.partialToFullProgress
                                    val topPadding = statusBarTopPadding * progress
                                    layout(
                                        width = constraints.maxWidth,
                                        height = topPadding.toPx().roundToInt(),
                                    ) {
                                        placeables.place(0, 0)
                                    }
                                },
                        )
                    },
                    modifier = Modifier
                        .graphicsLayer {
                            translationY = -yOffset.toPx()
                        },
                ) {
                    Box(
                        modifier = Modifier
                            .graphicsLayer {
                                alpha = mediaControlSheetState.partialToFullProgress
                            }
                            .background(PaletteTheme.semantic.color.surface),
                    ) {
                        MediaControlSheetContent(
                            overlapState = overlapState,
                            loadedMediaItem = uiMediaItem,
                            playlist = playlist,
                            transportState = transportState,
                            playheadState = playheadState,
                            timelineState = timelineState,
                            playbackRateState = playbackRateState,
                            onPlayPauseClick = onPlayPauseClick,
                            onPlayPauseLongClick = onPlayPauseLongClick,
                            onSkipClick = onSkipClick,
                            onSkipBackClick = onSkipBackClick,
                            onSeek = onSeek,
                            onItemClick = onItemClick,
                            onItemPlayPauseClick = onItemPlayPauseClick,
                            onNavigateToTrackMetadata = onNavigateToTrackMetadata,
                            onNavigateToTrackDelete = onNavigateToTrackDelete,
                            onNavigateToLoadedItemMetadata = { onNavigateToTrackMetadata(mediaItem.id.value) },
                            onNavigateToLoadedItemDelete = {
                                onNavigateToTrackDelete(mediaItem.id.value, mediaItem.title)
                            },
                            onNavigateToArtistMetadata = {
                                (mediaItem as? AudioItem)?.artists?.firstOrNull()?.let {
                                    onNavigateToArtistMetadata(it.id.value)
                                }
                            },
                            onNavigateToArtistDelete = {
                                (mediaItem as? AudioItem)?.artists?.firstOrNull()?.let {
                                    onNavigateToArtistDelete(
                                        it.id.value,
                                        it.name.orEmpty(),
                                    )
                                }
                            },
                            // The sheet's own top edge is the control bar, so drop the top inset
                            // before laying it over the style's padding.
                            style = sheetContentStyle.copy(
                                contentPadding = sheetContentStyle.contentPadding.plus(
                                    contentPadding.copy(
                                        top = PaletteTheme.semantic.dimension.spacing.none,
                                    ),
                                ),
                            ),
                        )
                    }
                }
            }
        }
    }
}
