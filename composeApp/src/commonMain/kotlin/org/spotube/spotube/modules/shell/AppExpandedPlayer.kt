/*
 * Copyright (C) 2026 Kingkor Roy Tirtho and Spotube Contributors
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU Affero General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU Affero General Public License for more details.
 *
 * You should have received a copy of the GNU Affero General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/>.
 */

package org.spotube.spotube.modules.shell


import org.spotube.spotube.core.ui.theming.appBackground
import org.spotube.spotube.core.ui.theming.AppIcon
import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll

import org.spotube.spotube.core.ui.theming.AppTheme
import org.spotube.spotube.core.ui.theming.engine.AppComponents
import org.spotube.spotube.core.ui.theming.engine.AppState
import org.spotube.spotube.core.ui.theming.engine.PlayersSlots
import org.spotube.millennium.composables.MillenniumSnackbarHost
import org.spotube.millennium.composables.MillenniumSnackbarHostState
import org.spotube.millennium.composables.MillenniumIconButton
import org.spotube.millennium.composables.MillenniumIconButtonStyle
import org.spotube.millennium.composables.MillenniumModalBottomSheet
import org.spotube.millennium.composables.MillenniumCard
import org.spotube.millennium.composables.MillenniumSlider
import org.spotube.millennium.theme.MillenniumTheme
import org.spotube.millennium.theme.millenniumSurface
import com.composeunstyled.SheetDetent
import com.composeunstyled.rememberModalBottomSheetState

import com.composeunstyled.Text
import com.composeunstyled.LocalTextStyle
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.*
import androidx.compose.ui.unit.sp
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.runtime.saveable.rememberSaveable
import org.spotube.spotube.core.ui.theming.engine.dislikeIcon
import org.spotube.spotube.core.ui.theming.engine.queueIcon
import org.spotube.spotube.core.ui.theming.engine.timerIcon
import org.spotube.spotube.resources.iconsax.IconsaxTextalignLeft
import org.spotube.spotube.core.audioplayer.QueueCollectionEntry
import org.spotube.spotube.core.audioplayer.PlayerState
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import org.spotube.spotube.core.audioplayer.AudioPlayerInterface
import org.spotube.spotube.core.audioplayer.AudioPlayerQueue
import com.composeunstyled.AnchorAlignment
import com.composeunstyled.AnchorSide
import org.spotube.spotube.modules.shell.output.AudioOutputButton
import org.spotube.spotube.core.audioplayer.LoopState
import org.spotube.spotube.core.audioplayer.QueueEntry
import org.spotube.spotube.core.jam.JamRole
import org.spotube.spotube.core.jam.JamRoomService
import org.spotube.spotube.core.navigation.NavigationCommands
import org.spotube.spotube.core.navigation.Routes
import org.spotube.plugin_interfaces.plugin_apis.metadata.track.MetadataTrack
import org.spotube.spotube.modules.downloads.DownloadProgressIcon
import org.spotube.spotube.modules.downloads.DownloadStatus
import org.spotube.spotube.modules.downloads.DownloadsViewModel
import org.spotube.spotube.modules.lyrics.LyricsViewModel
import org.spotube.spotube.modules.lyrics.SyncedLyricsList
import org.spotube.spotube.modules.saved_tracks.SAVED_TRACKS_COLLECTION_ID
import org.spotube.spotube.modules.saved_tracks.SavedTracksViewModel
import org.spotube.spotube.resources.iconsax.Iconsax
import org.spotube.spotube.resources.iconsax.Iconsax3DotsMore
import org.spotube.spotube.resources.iconsax.IconsaxArrowDown4
import org.spotube.spotube.resources.iconsax.IconsaxArrowSquareUp
import org.spotube.spotube.resources.iconsax.IconsaxCd
import org.spotube.spotube.resources.iconsax.IconsaxCheckCircle
import org.spotube.spotube.resources.iconsax.IconsaxCloseSquare
import org.spotube.spotube.resources.iconsax.IconsaxDirectboxReceive
import org.spotube.spotube.resources.iconsax.IconsaxMusicFilter
import org.spotube.spotube.resources.iconsax.IconsaxNext
import org.spotube.spotube.resources.iconsax.IconsaxPause
import org.spotube.spotube.resources.iconsax.IconsaxPlay
import org.spotube.spotube.resources.iconsax.IconsaxPrevious
import org.spotube.spotube.resources.iconsax.IconsaxRefreshRight
import org.spotube.spotube.resources.iconsax.IconsaxRepeatMusic
import org.spotube.spotube.resources.iconsax.IconsaxRepeateMusic
import org.spotube.spotube.resources.iconsax.IconsaxRepeateOne
import org.spotube.spotube.resources.iconsax.IconsaxShuffle
import org.spotube.spotube.resources.iconsax.InconsaxClock
import org.spotube.spotube.resources.iconsax.IconsaxVerticalSetting
import org.spotube.spotube.resources.iconsax.SwapHorizontal2
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import org.koin.compose.koinInject
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf
import kotlin.time.Duration.Companion.milliseconds
import org.spotube.spotube.core.i18n.getString
import org.jetbrains.compose.resources.stringResource
import spotube.composeapp.generated.resources.Res
import spotube.composeapp.generated.resources.downloads_status_cancelled
import spotube.composeapp.generated.resources.downloads_status_downloading
import spotube.composeapp.generated.resources.downloads_status_failed
import spotube.composeapp.generated.resources.downloads_status_failed_error
import spotube.composeapp.generated.resources.downloads_status_queued
import spotube.composeapp.generated.resources.player_alternative_source
import spotube.composeapp.generated.resources.player_collapse_content_description
import spotube.composeapp.generated.resources.player_disable_shuffle_content_description
import spotube.composeapp.generated.resources.player_download
import spotube.composeapp.generated.resources.player_download_already_downloaded
import spotube.composeapp.generated.resources.player_download_completed
import spotube.composeapp.generated.resources.player_download_in_progress
import spotube.composeapp.generated.resources.player_download_retrying
import spotube.composeapp.generated.resources.player_download_started
import spotube.composeapp.generated.resources.player_download_status_downloaded
import spotube.composeapp.generated.resources.player_download_status_downloading
import spotube.composeapp.generated.resources.player_enable_shuffle_content_description
import spotube.composeapp.generated.resources.player_expand_lyrics_content_description
import spotube.composeapp.generated.resources.player_go_to_album
import spotube.composeapp.generated.resources.player_loop_mode_all
import spotube.composeapp.generated.resources.player_loop_mode_none
import spotube.composeapp.generated.resources.player_loop_mode_one
import spotube.composeapp.generated.resources.player_lyrics
import spotube.composeapp.generated.resources.player_next_content_description
import spotube.composeapp.generated.resources.player_now_playing
import spotube.composeapp.generated.resources.player_options_content_description
import spotube.composeapp.generated.resources.player_pause_content_description
import spotube.composeapp.generated.resources.player_play_content_description
import spotube.composeapp.generated.resources.player_previous_content_description
import spotube.composeapp.generated.resources.player_seek_label
import spotube.composeapp.generated.resources.player_sleep_timer
import spotube.composeapp.generated.resources.player_equalizer
import spotube.composeapp.generated.resources.player_track_details
import spotube.composeapp.generated.resources.queue_title

// The expanded player on small screens
// on the top left it has a angle/chevron down that can be used to collapse the player back to the
// floating player
// on the top right it has a three dots for options
// The top bar can be used to swipe down and close the player back to the floating player. It should
// follow the user's finger while swiping down and should have a nice animation when collapsing back
// to the floating player
// On the middle the album art stays rounded, centered and takes up most of the space
// Below the album art, on the left the song title and artists are shown and on the right the like
// button is shown
// below that we have the playback controls and the progress bar, which should be similar to the
// large player but with a different layout to fit the smaller screen
// And at the very end we will have the volume slider
@Composable
fun AppExpandedPlayer(
    modifier: Modifier = Modifier,
    sharedTransitionScope: SharedTransitionScope? = null,
    animatedVisibilityScope: AnimatedVisibilityScope? = null,
    onCollapse: () -> Unit = {},
    onQueue: () -> Unit = {},
    onAlternativeSource: () -> Unit = {},
    onExpandLyrics: () -> Unit = {},
    onDownloadTrack: () -> Unit = {},
    onGoToAlbum: () -> Unit = {},
    onSleepTimer: () -> Unit = {},
    audioPlayer: AudioPlayerInterface = koinInject(),
    audioPlayerQueue: AudioPlayerQueue = koinInject(),
    playerOptionsViewModel: PlayerOptionsViewModel = koinViewModel(),
    savedTracksViewModel: SavedTracksViewModel = koinViewModel<SavedTracksViewModel>(
        key = SAVED_TRACKS_COLLECTION_ID,
        parameters = { parametersOf() }
    )
) {
    val playerUiState = rememberPlayerUiState(audioPlayer, audioPlayerQueue)
    val jamRoomService: JamRoomService = koinInject()
    val isJamGuest by jamRoomService.role
        .map { it == JamRole.Guest }
        .collectAsStateWithLifecycle(initialValue = false)
    val scope = rememberCoroutineScope()
    val downloadsViewModel: DownloadsViewModel = koinViewModel()
    val navigationCommands: NavigationCommands = koinInject()
    // What the player shows: during a crossfade's first half, still the outgoing track.
    val currentEntry = playerUiState.currentQueueEntry
    val playerOptionsUiState by playerOptionsViewModel.uiState.collectAsStateWithLifecycle()
    val currentTrack = remember(currentEntry) {
        (currentEntry as? QueueEntry.StreamingTrack)?.track
    }
    val downloads by downloadsViewModel.downloads.collectAsStateWithLifecycle()
    val currentDownload = remember(currentTrack, downloads) {
        currentTrack?.let { t ->
            downloads.firstOrNull { it.track?.id == t.id }
        }
    }
    val snackbarHostState = remember { MillenniumSnackbarHostState() }
    var previousDownloadStatus by remember(currentTrack?.id) {
        mutableStateOf(currentDownload?.status)
    }
    val albumArtModifier =
        rememberSharedAlbumArtModifier(sharedTransitionScope, animatedVisibilityScope)
    val coverModel = playerUiState.coverModel
    var isSeeking by remember { mutableStateOf(false) }
    var seekProgress by remember { mutableFloatStateOf(playerUiState.progress) }
    val moreOptionsSheetState = rememberModalBottomSheetState(
        initialDetent = SheetDetent.Hidden,
        detents = listOf(SheetDetent.Hidden, SheetDetent.FullyExpanded)
    )
    var moreOptionsWasExpanded by remember { mutableStateOf(false) }
    LaunchedEffect(playerOptionsUiState.isMoreOptionsSheetOpen) {
        moreOptionsSheetState.targetDetent =
            if (playerOptionsUiState.isMoreOptionsSheetOpen) SheetDetent.FullyExpanded else SheetDetent.Hidden
    }
    LaunchedEffect(moreOptionsSheetState.currentDetent) {
        if (moreOptionsSheetState.currentDetent != SheetDetent.Hidden) {
            moreOptionsWasExpanded = true
        } else if (moreOptionsWasExpanded) {
            moreOptionsWasExpanded = false
            if (playerOptionsUiState.isMoreOptionsSheetOpen) {
                playerOptionsViewModel.dismissMoreOptionsSheet()
            }
        }
    }

    PlayerOptionDialogs(viewModel = playerOptionsViewModel)

    LaunchedEffect(playerUiState.progress, isSeeking) {
        if (!isSeeking) {
            seekProgress = playerUiState.progress
        }
    }

    fun onPlayPause() {
        scope.launch {
            if (playerUiState.isPlaying) {
                audioPlayer.pause()
            } else {
                audioPlayer.play()
            }
        }
    }

    fun onSkipPrevious() {
        if (isJamGuest) return
        scope.launch { audioPlayer.skipToPrevious() }
    }

    fun onSkipNext() {
        if (isJamGuest) return
        scope.launch { audioPlayer.skipToNext() }
    }

    fun onShuffleToggle() {
        if (isJamGuest) return
        scope.launch { audioPlayer.shuffle(!playerUiState.isShuffling) }
    }

    fun onLoopToggle() {
        if (isJamGuest) return
        scope.launch { audioPlayer.loop(playerUiState.loopState.next()) }
    }

    fun onSeekFinished() {
        val durationMillis = playerUiState.seekDuration.inWholeMilliseconds
        if (durationMillis <= 0L) return
        scope.launch {
            audioPlayer.seekTo(
                (durationMillis * seekProgress.coerceIn(
                    0f,
                    1f
                )).toLong().milliseconds
            )
        }
    }

    LaunchedEffect(moreOptionsSheetState.bottomSheetState.currentDetent) {
        if (moreOptionsSheetState.bottomSheetState.currentDetent == SheetDetent.Hidden) {
            playerOptionsViewModel.dismissMoreOptionsSheet()
        }
    }

    LaunchedEffect(playerOptionsUiState.isMoreOptionsSheetOpen) {
        if (playerOptionsUiState.isMoreOptionsSheetOpen) {
            moreOptionsSheetState.animateTo(SheetDetent.FullyExpanded)
        }
    }

    LaunchedEffect(currentTrack?.id, currentDownload?.status) {
        val status = currentDownload?.status ?: return@LaunchedEffect
        if (status == previousDownloadStatus) return@LaunchedEffect
        previousDownloadStatus = status
        when (status) {
            DownloadStatus.Completed -> snackbarHostState.showSnackbar(
                getString(Res.string.player_download_completed, currentTrack?.title.orEmpty())
            )
            is DownloadStatus.Failed -> snackbarHostState.showSnackbar(
                getString(Res.string.downloads_status_failed_error, currentDownload.errorMessage ?: status.error)
            )
            else -> Unit
        }
    }

    var showLyrics by rememberSaveable { mutableStateOf(false) }
    var image by remember(coverModel) { mutableStateOf<coil3.Image?>(null) }
    val tone = rememberCoverColor(coverModel, image)
    val collection by audioPlayerQueue.currentCollectionEntryFlow.collectAsState()
    val blocked by savedTracksViewModel.blacklistedTrackIds.collectAsStateWithLifecycle()
    Box(modifier = modifier.fillMaxSize().background(Brush.verticalGradient(
        listOf(tone, lerp(tone, Color.Black, 0.62f))
    ))) {
        MillenniumModalBottomSheet(
            state = moreOptionsSheetState,
            modifier = Modifier.statusBarsPadding(),
            contentPadding = PaddingValues(horizontal = 0.dp, vertical = 8.dp),
            contentSpacing = 4.dp
        ) {
            // Grid of Options
            AudioOutputButton(side = AnchorSide.Bottom, alignment = AnchorAlignment.End)
            LazyVerticalGrid(
                columns = GridCells.Fixed(3),
                contentPadding = PaddingValues(16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth().navigationBarsPadding()
            ) {
                    item {
                        OptionTile(
                            icon = Iconsax.SwapHorizontal2,
                            label = stringResource(Res.string.player_alternative_source),
                            onClick = {
                                playerOptionsViewModel.dismissMoreOptionsSheet()
                                onAlternativeSource()
                            })
                    }
                    item {
                        val download = currentDownload
                        val status = download?.status
                        val statusLabel = when (status) {
                            is DownloadStatus.Completed -> stringResource(Res.string.player_download_status_downloaded)
                            is DownloadStatus.Failed -> if (download.errorMessage != null) {
                                stringResource(Res.string.downloads_status_failed_error, download.errorMessage)
                            } else stringResource(Res.string.downloads_status_failed)
                            is DownloadStatus.Cancelled -> stringResource(Res.string.downloads_status_cancelled)
                            is DownloadStatus.Queued -> stringResource(Res.string.downloads_status_queued)
                            is DownloadStatus.Downloading -> stringResource(
                                Res.string.downloads_status_downloading,
                                (download.progress.coerceIn(0f, 1f) * 100).toInt()
                            )
                            null -> stringResource(Res.string.player_download)
                        }
                        DownloadOptionTile(
                            track = currentTrack,
                            status = status,
                            statusLabel = statusLabel,
                            onClick = {
                                when (status) {
                                    DownloadStatus.Completed -> scope.launch {
                                        snackbarHostState.showSnackbar(getString(Res.string.player_download_already_downloaded))
                                    }

                                    is DownloadStatus.Failed, DownloadStatus.Cancelled -> {
                                        downloadsViewModel.retry(download.id)
                                        scope.launch {
                                            snackbarHostState.showSnackbar(getString(Res.string.player_download_retrying))
                                        }
                                    }

                                    is DownloadStatus.Downloading, DownloadStatus.Queued -> scope.launch {
                                        snackbarHostState.showSnackbar(getString(Res.string.player_download_in_progress))
                                    }

                                    null -> {
                                        val track = currentTrack
                                        if (track != null) {
                                            downloadsViewModel.downloadTrack(track)
                                            scope.launch {
                                                snackbarHostState.showSnackbar(
                                                    message = getString(Res.string.player_download_started, track.title)
                                                )
                                            }
                                        }
                                    }
                                }
                                onDownloadTrack()
                            }
                        )
                    }
                    item {
                        OptionTile(
                            icon = Iconsax.InconsaxClock,
                            label = stringResource(Res.string.player_sleep_timer),
                            onClick = {
                                playerOptionsViewModel.dismissMoreOptionsSheet()
                                playerOptionsViewModel.showSleepTimerDialog()
                                onSleepTimer()
                            })
                    }
                    item {
                        OptionTile(
                            icon = Iconsax.IconsaxVerticalSetting,
                            label = stringResource(Res.string.player_equalizer),
                            onClick = {
                                playerOptionsViewModel.dismissMoreOptionsSheet()
                                playerOptionsViewModel.showEqualizer()
                            })
                    }
                    item {
                        OptionTile(
                            icon = Iconsax.IconsaxCd,
                            label = stringResource(Res.string.player_go_to_album),
                            onClick = {
                                playerOptionsViewModel.dismissMoreOptionsSheet()
                                val albumId = currentTrack?.album?.id
                                if (albumId != null) {
                                    navigationCommands.navigateTo(Routes.Album(albumId))
                                    onCollapse()
                                }
                                onGoToAlbum()
                            })
                    }
                    item {
                        OptionTile(
                            icon = Iconsax.Iconsax3DotsMore,
                            label = stringResource(Res.string.player_track_details),
                            onClick = {
                                playerOptionsViewModel.dismissMoreOptionsSheet()
                                playerOptionsViewModel.showTrackDetails()
                            })
                    }
                }
            }

        BoxWithConstraints(Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing)) {
            val side = minOf(maxWidth - 32.dp, (maxHeight - 322.dp).coerceAtLeast(190.dp), 480.dp)
            Column(Modifier.align(Alignment.TopCenter).widthIn(max = 540.dp).fillMaxSize()
                .verticalScroll(rememberScrollState()).heightIn(min = maxHeight).padding(horizontal = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.SpaceEvenly) {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    PlayerAction(Iconsax.IconsaxArrowDown4, stringResource(Res.string.player_collapse_content_description), onClick = onCollapse)
                    Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(stringResource(Res.string.player_now_playing), color = Color.White.copy(alpha = 0.8f),
                            style = AppTheme.typography.bodySmall, maxLines = 1)
                        Text(when (collection) {
                            is QueueCollectionEntry.Playlist -> "Плейлист"
                            QueueCollectionEntry.SavedTracks -> "Мне нравится"
                            else -> playerUiState.album
                        }, color = Color.White, style = AppTheme.typography.labelLarge, fontWeight = FontWeight.Bold,
                            maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                    PlayerAction(queueIcon, stringResource(Res.string.queue_title), onClick = onQueue)
                }
                Box(Modifier.size(side).clip(RoundedCornerShape(13.dp)), contentAlignment = Alignment.Center) {
                    var drag by remember(currentEntry) { mutableFloatStateOf(0f) }
                    val index = remember(playerUiState.queue, currentEntry) {
                        playerUiState.queue.indexOf(currentEntry)
                    }
                    if (!showLyrics && index >= 0) {
                        for (direction in listOf(-1, 1)) {
                            val neighbor = playerUiState.queue.getOrNull(index + direction) ?: continue
                            AsyncImage(model = neighbor.artworkModel, contentDescription = null,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize().offset {
                                    IntOffset(drag.toInt() + direction * side.roundToPx(), 0)
                                })
                        }
                    }
                    AsyncImage(
                        model = coverModel,
                        onSuccess = { image = it.result.image },
                        contentDescription = if (showLyrics) null else playerUiState.title,
                        modifier = Modifier.fillMaxSize().offset { IntOffset(drag.toInt(), 0) }
                            .then(albumArtModifier).graphicsLayer { alpha = if (showLyrics) 0f else 1f }
                            .then(if (showLyrics || isJamGuest) Modifier else Modifier.pointerInput(currentEntry) {
                                detectHorizontalDragGestures(
                                    onDragCancel = { drag = 0f },
                                    onDragEnd = {
                                        if (drag < -size.width * 0.22f) onSkipNext()
                                        if (drag > size.width * 0.22f) onSkipPrevious()
                                        drag = 0f
                                    }
                                ) { change, dx -> change.consume(); drag += dx }
                            }),
                        contentScale = ContentScale.Crop
                    )
                    if (showLyrics) InlineLyrics(onExpandLyrics)
                }
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(playerUiState.title, style = AppTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                            color = Color.White, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        PlayerArtistsText(artists = playerUiState.artistList, onArtistClick = {
                            navigationCommands.navigateTo(Routes.Artist(it))
                            onCollapse()
                        }, style = AppTheme.typography.bodyLarge.copy(fontSize = 15.sp),
                            color = Color.White.copy(alpha = 0.82f), textAlign = TextAlign.Start)
                    }
                    PlayerAction(Iconsax.Iconsax3DotsMore, stringResource(Res.string.player_options_content_description),
                        onClick = playerOptionsViewModel::showMoreOptionsSheet)
                }
                Column {
                    MillenniumSlider(value = seekProgress,
                        onValueChange = { seekProgress = it; isSeeking = true },
                        onValueChangeFinished = { isSeeking = false; onSeekFinished() },
                        enabled = !isJamGuest && playerUiState.seekDuration.inWholeMilliseconds > 0L,
                        label = stringResource(Res.string.player_seek_label), modifier = Modifier.fillMaxWidth(),
                        trackHeight = 3.dp, thumbSize = 11.dp, activeThumbSize = 15.dp, thumbElevation = 0.dp,
                        trackBorderWidth = 0.dp, thumbBorderWidth = 0.dp,
                        trackBackground = SolidColor(Color.White.copy(alpha = 0.35f)),
                        activeTrackBackground = SolidColor(Color.White), thumbBackground = SolidColor(Color.White))
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        val timeStyle = AppTheme.typography.bodySmall.copy(color = Color.White.copy(alpha = 0.8f))
                        Text(formatPlayerTime(playerUiState.position), style = timeStyle)
                        Text(formatPlayerTime(playerUiState.displayDuration), style = timeStyle)
                    }
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    PlayerAction(dislikeIcon, "Исключить из рекомендаций", enabled = !isJamGuest && currentTrack != null,
                        selected = currentTrack?.id in blocked) {
                        currentTrack?.let {
                            savedTracksViewModel.toggleTrackBlacklist(it)
                            if (it.id !in blocked) onSkipNext()
                        }
                    }
                    PlayerAction(Iconsax.IconsaxPrevious, stringResource(Res.string.player_previous_content_description),
                        enabled = !isJamGuest, iconSize = 29.dp, onClick = ::onSkipPrevious)
                    Box(Modifier.size(70.dp).clip(CircleShape).background(Color.White).clickable { onPlayPause() },
                        contentAlignment = Alignment.Center) {
                        if (playerUiState.playerState == PlayerState.BUFFERING) {
                            Text("…", style = AppTheme.typography.headlineLarge, color = Color.Black)
                        } else AppIcon(if (playerUiState.isPlaying) Iconsax.IconsaxPause else Iconsax.IconsaxPlay,
                            stringResource(if (playerUiState.isPlaying) Res.string.player_pause_content_description else Res.string.player_play_content_description),
                            tint = Color.Black, size = 30.dp)
                    }
                    PlayerAction(Iconsax.IconsaxNext, stringResource(Res.string.player_next_content_description),
                        enabled = !isJamGuest, iconSize = 29.dp, onClick = ::onSkipNext)
                    PlayerHeartButton(audioPlayerQueue, savedTracksViewModel)
                }
                Box(Modifier.fillMaxWidth()) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        PlayerAction(if (playerUiState.loopState == LoopState.ONE) Iconsax.IconsaxRepeateOne else Iconsax.IconsaxRepeatMusic,
                            stringResource(Res.string.player_loop_mode_all), enabled = !isJamGuest,
                            selected = playerUiState.loopState != LoopState.NONE, onClick = ::onLoopToggle)
                        Spacer(Modifier.size(44.dp))
                        Spacer(Modifier.weight(1f))
                        PlayerAction(Iconsax.IconsaxTextalignLeft, stringResource(Res.string.player_lyrics),
                            selected = showLyrics) { showLyrics = !showLyrics }
                        Spacer(Modifier.weight(0.5f))
                        PlayerAction(timerIcon, stringResource(Res.string.player_sleep_timer),
                            selected = playerOptionsUiState.stopAfterTrack || playerOptionsUiState.sleepTimerRemainingMs != null) {
                            playerOptionsViewModel.showSleepTimerDialog()
                            onSleepTimer()
                        }
                        Spacer(Modifier.weight(0.5f))
                        PlayerAction(Iconsax.IconsaxShuffle, stringResource(Res.string.player_enable_shuffle_content_description),
                            enabled = !isJamGuest, selected = playerUiState.isShuffling, onClick = ::onShuffleToggle)
                    }
                }
            }
        }

        MillenniumSnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier.align(Alignment.BottomCenter)
        )
    }
}

@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
private fun rememberSharedAlbumArtModifier(
    sharedTransitionScope: SharedTransitionScope?,
    animatedVisibilityScope: AnimatedVisibilityScope?
): Modifier {
    if (sharedTransitionScope == null || animatedVisibilityScope == null) return Modifier

    with(sharedTransitionScope) {
        return Modifier.sharedElement(
            sharedContentState = rememberSharedContentState(key = "player_album_art"),
            animatedVisibilityScope = animatedVisibilityScope
        )
    }
}

@Composable
private fun PlayerAction(icon: ImageVector, label: String, enabled: Boolean = true,
    selected: Boolean = false, iconSize: Dp = 25.dp, onClick: () -> Unit) {
    Box(Modifier.size(44.dp).clip(RoundedCornerShape(12.dp))
        .background(if (selected) Color.White else Color.Transparent)
        .clickable(enabled = enabled, onClick = onClick), contentAlignment = Alignment.Center) {
        AppIcon(icon, label, tint = if (!enabled) Color.White.copy(alpha = 0.35f)
            else if (selected) Color.Black else Color.White, size = iconSize)
    }
}

@Composable
private fun InlineLyrics(onExpand: () -> Unit, viewModel: LyricsViewModel = koinViewModel()) {
    val state by viewModel.uiState.collectAsState()
    val synced = state.syncedLyrics.orEmpty()
    when {
        state.isLoading -> Text("Загружаем текст…", color = Color.White)
        synced.isNotEmpty() -> SyncedLyricsList(lines = synced, currentIndex = state.currentIndex,
            modifier = Modifier.fillMaxSize(), onLineClick = viewModel::seekToLine)
        !state.plainLyrics.isNullOrBlank() -> Text(state.plainLyrics.orEmpty(), color = Color.White,
            style = AppTheme.typography.titleLarge, modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()))
        else -> Text("Текст недоступен", color = Color.White, modifier = Modifier.clickable(onClick = onExpand))
    }
}

@Composable
private fun OptionTile(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val tile = AppComponents.slot(PlayersSlots.ExpandedPlayerOptionTile)[AppState.Default]
    MillenniumCard(
        modifier = modifier
            .aspectRatio(1f)
            .clickable(onClick = onClick),
        contentPadding = tile.contentPadding
    ) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                AppIcon(
                    imageVector = icon,
                    contentDescription = label,
                    modifier = Modifier.size(tile.iconSize),
                    tint = tile.iconTint
                )
                Spacer(modifier = Modifier.height(tile.spacing))
                Text(
                    text = label,
                    style = tile.labelStyle,
                    textAlign = TextAlign.Center,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun DownloadOptionTile(
    track: MetadataTrack?,
    status: DownloadStatus?,
    statusLabel: String,
    onClick: () -> Unit
) {
    val tile = AppComponents.slot(PlayersSlots.ExpandedPlayerOptionTile)[AppState.Default]
    val icon = when (status) {
        DownloadStatus.Completed -> Iconsax.IconsaxCheckCircle
        is DownloadStatus.Failed -> Iconsax.IconsaxCloseSquare
        DownloadStatus.Cancelled -> Iconsax.IconsaxRefreshRight
        DownloadStatus.Queued -> Iconsax.InconsaxClock
        DownloadStatus.Downloading, null -> Iconsax.IconsaxDirectboxReceive
    }
    val statusTint = when (status) {
        DownloadStatus.Completed -> AppTheme.colors.primary
        is DownloadStatus.Failed -> AppTheme.colors.error
        else -> tile.iconTint
    }

    MillenniumCard(
        modifier = Modifier.aspectRatio(1f).clickable(onClick = onClick),
        contentPadding = tile.contentPadding
    ) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                if (status is DownloadStatus.Downloading) {
                    DownloadProgressIcon(
                        track = track,
                        icon = icon,
                        contentDescription = statusLabel,
                        modifier = Modifier.size(tile.iconSize),
                        size = tile.iconSize,
                        tint = statusTint,
                        progressTint = AppTheme.colors.primary
                    )
                } else {
                    AppIcon(
                        imageVector = icon,
                        contentDescription = statusLabel,
                        modifier = Modifier.size(tile.iconSize),
                        tint = statusTint
                    )
                }
                Spacer(modifier = Modifier.height(tile.spacing))
                Text(
                    text = statusLabel,
                    style = tile.labelStyle,
                    textAlign = TextAlign.Center,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    color = if (status is DownloadStatus.Failed) AppTheme.colors.error else AppTheme.colors.onSurface
                )
            }
        }
    }
}
