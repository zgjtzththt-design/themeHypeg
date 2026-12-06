package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.QueueMusic
import androidx.compose.material.icons.outlined.CloudDownload
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.RepeatOne
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.TrackEntity
import com.example.data.model.RepeatModeOption
import com.example.data.model.TrackSourceType
import com.example.playback.PlaybackUiState
import com.example.ui.components.PixelArtwork
import com.example.ui.components.PixelBadge
import com.example.ui.components.PixelCard
import com.example.ui.components.PixelEqualizerBars
import com.example.ui.components.PixelIconButton
import com.example.ui.components.formatDurationMs
import com.example.ui.theme.PixelCoral
import com.example.ui.theme.PixelCreamSurface
import com.example.ui.theme.PixelCyan
import com.example.ui.theme.PixelCyanLight
import com.example.ui.theme.PixelInk
import com.example.ui.theme.PixelMint
import com.example.ui.theme.PixelMintLight
import com.example.ui.theme.PixelMutedText
import com.example.ui.theme.PixelSkyBg
import com.example.ui.theme.PixelSurfaceCard
import com.example.ui.theme.PixelSurfaceTint
import com.example.ui.theme.PixelTimerTextStyle
import com.example.ui.theme.PixelYellow
import com.example.ui.theme.PixelYellowLight

@Composable
fun FullPlayerScreen(
    track: TrackEntity,
    queueTracks: List<TrackEntity>,
    playback: PlaybackUiState,
    onClose: () -> Unit,
    onTogglePlayPause: () -> Unit,
    onSkipNext: () -> Unit,
    onSkipPrevious: () -> Unit,
    onSeekTo: (Long) -> Unit,
    onToggleShuffle: () -> Unit,
    onCycleRepeat: () -> Unit,
    onToggleFavorite: () -> Unit,
    onToggleOffline: () -> Unit,
    onStartSleepTimer: (Int) -> Unit,
    onCancelSleepTimer: () -> Unit,
    onPlayQueueItem: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(enabled = true, onBack = onClose)

    var showSleepMenu by remember { mutableStateOf(false) }
    var showQueue by remember { mutableStateOf(false) }

    var isSeeking by remember { mutableStateOf(false) }
    var sliderDragMs by remember { mutableFloatStateOf(0f) }

    val totalMs = playback.durationMs.coerceAtLeast(track.durationMs).coerceAtLeast(1L)
    val displayPosMs = if (isSeeking) sliderDragMs.toLong() else playback.positionMs.coerceAtMost(totalMs)

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(PixelSkyBg)
            .windowInsetsPadding(WindowInsets.safeDrawing),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 600.dp)
                .fillMaxSize()
                .padding(horizontal = 18.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Top bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                PixelIconButton(
                    icon = Icons.Rounded.KeyboardArrowDown,
                    contentDescription = stringResource(R.string.cd_close_player),
                    onClick = onClose,
                    containerColor = PixelSurfaceCard,
                    size = 44.dp,
                    modifier = Modifier.testTag("player_minimize_btn")
                )

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = stringResource(R.string.now_playing),
                        style = MaterialTheme.typography.labelLarge,
                        color = PixelInk
                    )
                    PixelBadge(
                        text = stringResource(R.string.background_ready),
                        containerColor = PixelMintLight
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Box {
                        PixelIconButton(
                            icon = Icons.Rounded.Bedtime,
                            contentDescription = stringResource(R.string.sleep_timer),
                            onClick = { showSleepMenu = true },
                            containerColor = if (playback.sleepTimerRemainingSec != null) PixelYellow else PixelSurfaceCard,
                            size = 44.dp,
                            modifier = Modifier.testTag("player_sleep_btn")
                        )
                        DropdownMenu(
                            expanded = showSleepMenu,
                            onDismissRequest = { showSleepMenu = false },
                            containerColor = PixelSurfaceCard
                        ) {
                            DropdownMenuItem(
                                text = { Text(stringResource(R.string.sleep_off), color = PixelInk) },
                                onClick = {
                                    showSleepMenu = false
                                    onCancelSleepTimer()
                                }
                            )
                            listOf(5, 15, 30, 45, 60).forEach { mins ->
                                DropdownMenuItem(
                                    text = {
                                        Text(
                                            stringResource(R.string.sleep_minutes_format, mins),
                                            color = PixelInk
                                        )
                                    },
                                    onClick = {
                                        showSleepMenu = false
                                        onStartSleepTimer(mins)
                                    }
                                )
                            }
                        }
                    }

                    PixelIconButton(
                        icon = Icons.AutoMirrored.Rounded.QueueMusic,
                        contentDescription = stringResource(R.string.queue_title),
                        onClick = { showQueue = !showQueue },
                        containerColor = if (showQueue) PixelCyanLight else PixelSurfaceCard,
                        size = 44.dp,
                        modifier = Modifier.testTag("player_queue_btn")
                    )
                }
            }

            playback.sleepTimerRemainingSec?.let { secs ->
                Spacer(modifier = Modifier.height(8.dp))
                PixelBadge(
                    text = stringResource(R.string.sleep_remaining_format, secs / 60, secs % 60),
                    containerColor = PixelYellowLight
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            if (showQueue) {
                Text(
                    text = stringResource(R.string.queue_title),
                    style = MaterialTheme.typography.titleMedium,
                    color = PixelInk,
                    modifier = Modifier.align(Alignment.Start)
                )
                Spacer(modifier = Modifier.height(8.dp))
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    itemsIndexed(queueTracks, key = { idx, item -> "${item.id}_$idx" }) { index, qTrack ->
                        val active = index == playback.currentIndex
                        PixelCard(
                            containerColor = if (active) PixelCyanLight else PixelSurfaceCard,
                            shadowOffset = 2.dp,
                            onClick = { onPlayQueueItem(index) },
                            contentPadding = PaddingValues(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                PixelArtwork(track = qTrack, size = 40.dp, isPlaying = active && playback.isPlaying)
                                Spacer(modifier = Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = qTrack.title,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = PixelInk,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = qTrack.artist,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = PixelMutedText,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Text(
                                    text = formatDurationMs(qTrack.durationMs),
                                    style = PixelTimerTextStyle,
                                    color = PixelMutedText
                                )
                            }
                        }
                    }
                }
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .verticalScroll(rememberScrollState()),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.SpaceEvenly
                ) {
                    // Arcade Deck Frame with Pixel Artwork & Equalizer
                    PixelCard(
                        containerColor = PixelCreamSurface,
                        shadowOffset = 6.dp,
                        contentPadding = PaddingValues(18.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            PixelArtwork(
                                track = track,
                                size = 210.dp,
                                isPlaying = false
                            )

                            PixelEqualizerBars(
                                isPlaying = playback.isPlaying,
                                barCount = 9,
                                modifier = Modifier
                                    .fillMaxWidth(0.65f)
                                    .height(34.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Title, artist, favorite, offline toggle
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = track.title,
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Bold,
                                color = PixelInk,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${track.artist} • ${track.album}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = PixelMutedText,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        if (track.sourceType == TrackSourceType.IMPORTED) {
                            IconButton(
                                onClick = onToggleOffline,
                                modifier = Modifier.testTag("player_offline_btn")
                            ) {
                                Icon(
                                    imageVector = if (track.isOfflineAvailable) Icons.Rounded.CloudDone else Icons.Outlined.CloudDownload,
                                    contentDescription = stringResource(R.string.save_offline),
                                    tint = if (track.isOfflineAvailable) PixelMint else PixelInk
                                )
                            }
                        }

                        IconButton(
                            onClick = onToggleFavorite,
                            modifier = Modifier.testTag("player_favorite_btn")
                        ) {
                            Icon(
                                imageVector = if (track.isFavorite) Icons.Rounded.Favorite else Icons.Outlined.FavoriteBorder,
                                contentDescription = stringResource(R.string.cd_favorite),
                                tint = if (track.isFavorite) PixelCoral else PixelMutedText
                            )
                        }
                    }

                    // Seekbar
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Slider(
                            value = displayPosMs.toFloat(),
                            onValueChange = {
                                isSeeking = true
                                sliderDragMs = it
                            },
                            onValueChangeFinished = {
                                isSeeking = false
                                onSeekTo(sliderDragMs.toLong())
                            },
                            valueRange = 0f..totalMs.toFloat(),
                            colors = SliderDefaults.colors(
                                thumbColor = PixelCoral,
                                activeTrackColor = PixelCyan,
                                inactiveTrackColor = PixelSurfaceTint
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("player_seek_slider")
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = formatDurationMs(displayPosMs),
                                style = PixelTimerTextStyle,
                                color = PixelInk
                            )
                            Text(
                                text = formatDurationMs(totalMs),
                                style = PixelTimerTextStyle,
                                color = PixelMutedText
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    // Arcade Transport Controls
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = onToggleShuffle,
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("player_shuffle_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Shuffle,
                                contentDescription = stringResource(R.string.shuffle_label),
                                tint = if (playback.shuffleEnabled) PixelCyan else PixelMutedText
                            )
                        }

                        PixelIconButton(
                            icon = Icons.Rounded.SkipPrevious,
                            contentDescription = stringResource(R.string.cd_previous),
                            onClick = onSkipPrevious,
                            containerColor = PixelSurfaceCard,
                            size = 54.dp,
                            modifier = Modifier.testTag("player_prev_btn")
                        )

                        PixelIconButton(
                            icon = if (playback.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                            contentDescription = stringResource(
                                if (playback.isPlaying) R.string.cd_pause else R.string.cd_play
                            ),
                            onClick = onTogglePlayPause,
                            containerColor = PixelCoral,
                            iconTint = PixelSurfaceCard,
                            size = 68.dp,
                            modifier = Modifier.testTag("player_play_pause_btn")
                        )

                        PixelIconButton(
                            icon = Icons.Rounded.SkipNext,
                            contentDescription = stringResource(R.string.cd_next),
                            onClick = onSkipNext,
                            containerColor = PixelSurfaceCard,
                            size = 54.dp,
                            modifier = Modifier.testTag("player_next_btn")
                        )

                        IconButton(
                            onClick = onCycleRepeat,
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("player_repeat_btn")
                        ) {
                            Icon(
                                imageVector = if (playback.repeatMode == RepeatModeOption.ONE) {
                                    Icons.Rounded.RepeatOne
                                } else {
                                    Icons.Rounded.Repeat
                                },
                                contentDescription = stringResource(R.string.repeat_label),
                                tint = if (playback.repeatMode != RepeatModeOption.OFF) PixelCyan else PixelMutedText
                            )
                        }
                    }
                }
            }
        }
    }
}
