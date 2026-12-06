package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.RemoveCircleOutline
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.TrackEntity
import com.example.data.model.PlaylistWithTracks
import com.example.ui.components.PixelArtwork
import com.example.ui.components.PixelBadge
import com.example.ui.components.PixelButton
import com.example.ui.components.PixelCard
import com.example.ui.components.formatDurationMs
import com.example.ui.components.playlistIconForIndex
import com.example.ui.theme.PixelCardColors
import com.example.ui.theme.PixelCoral
import com.example.ui.theme.PixelCyan
import com.example.ui.theme.PixelCyanLight
import com.example.ui.theme.PixelInk
import com.example.ui.theme.PixelMint
import com.example.ui.theme.PixelMintLight
import com.example.ui.theme.PixelMutedText
import com.example.ui.theme.PixelSurfaceCard
import com.example.ui.theme.PixelTimerTextStyle
import com.example.ui.theme.PixelYellow

@Composable
fun PlaylistDetailScreen(
    playlistWithTracks: PlaylistWithTracks?,
    currentTrackId: String?,
    isPlaying: Boolean,
    offlineModeOnly: Boolean,
    onBack: () -> Unit,
    onEditPlaylist: () -> Unit,
    onDeletePlaylist: () -> Unit,
    onPlayAll: (Boolean) -> Unit,
    onAddSongsClick: () -> Unit,
    onSavePlaylistOffline: () -> Unit,
    onPlayTrack: (TrackEntity, List<TrackEntity>) -> Unit,
    onMoveTrack: (fromIndex: Int, toIndex: Int) -> Unit,
    onRemoveTrack: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    if (playlistWithTracks == null) {
        Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            PixelButton(
                text = stringResource(R.string.nav_playlists),
                onClick = onBack
            )
        }
        return
    }

    val playlist = playlistWithTracks.playlist
    val tracks = if (offlineModeOnly) {
        playlistWithTracks.tracks.filter { it.isOfflineAvailable }
    } else {
        playlistWithTracks.tracks
    }
    val headerBg = PixelCardColors[playlist.colorIndex.mod(PixelCardColors.size)]

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.testTag("playlist_detail_back")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = stringResource(R.string.nav_playlists),
                        tint = PixelInk
                    )
                }
                Text(
                    text = playlist.name,
                    style = MaterialTheme.typography.headlineSmall,
                    color = PixelInk,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                IconButton(onClick = onEditPlaylist) {
                    Icon(
                        imageVector = Icons.Rounded.Edit,
                        contentDescription = stringResource(R.string.edit_playlist),
                        tint = PixelInk
                    )
                }
                IconButton(onClick = onDeletePlaylist) {
                    Icon(
                        imageVector = Icons.Rounded.DeleteOutline,
                        contentDescription = stringResource(R.string.delete_playlist),
                        tint = PixelCoral
                    )
                }
            }
        }

        item {
            PixelCard(containerColor = headerBg) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(56.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(com.example.ui.theme.NeutralFolderSurface)
                                .border(1.5.dp, PixelInk, RoundedCornerShape(10.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = playlistIconForIndex(playlist.pixelIconIndex),
                                contentDescription = null,
                                tint = PixelInk,
                                modifier = Modifier.size(30.dp)
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = playlist.name,
                                style = MaterialTheme.typography.titleLarge,
                                color = PixelInk
                            )
                            if (playlist.description.isNotBlank()) {
                                Text(
                                    text = playlist.description,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = PixelMutedText
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = stringResource(R.string.tracks_count_format, tracks.size),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = PixelInk
                                )
                                Text(
                                    text = formatDurationMs(tracks.sumOf { it.durationMs }),
                                    style = PixelTimerTextStyle,
                                    color = PixelMutedText
                                )
                                if (playlistWithTracks.allOfflineReady) {
                                    PixelBadge(
                                        text = stringResource(R.string.badge_offline_ready),
                                        containerColor = PixelMintLight
                                    )
                                }
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        PixelButton(
                            text = stringResource(R.string.btn_play_all),
                            icon = Icons.Rounded.PlayArrow,
                            onClick = { onPlayAll(false) },
                            enabled = tracks.isNotEmpty(),
                            containerColor = PixelCoral,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("playlist_play_all_btn")
                        )
                        PixelButton(
                            text = stringResource(R.string.btn_shuffle_play),
                            icon = Icons.Rounded.Shuffle,
                            onClick = { onPlayAll(true) },
                            enabled = tracks.isNotEmpty(),
                            containerColor = PixelCyan,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("playlist_shuffle_btn")
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        PixelButton(
                            text = stringResource(R.string.add_songs),
                            icon = Icons.Rounded.Add,
                            onClick = onAddSongsClick,
                            containerColor = PixelYellow,
                            contentColor = PixelInk,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("playlist_add_songs_btn")
                        )
                        PixelButton(
                            text = stringResource(R.string.download_playlist_offline),
                            icon = Icons.Rounded.CloudDone,
                            onClick = onSavePlaylistOffline,
                            enabled = tracks.isNotEmpty() && !playlistWithTracks.allOfflineReady,
                            containerColor = PixelMint,
                            contentColor = PixelInk,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("playlist_offline_btn")
                        )
                    }
                }
            }
        }

        if (tracks.isEmpty()) {
            item {
                PixelCard(containerColor = PixelSurfaceCard) {
                    Text(
                        text = stringResource(R.string.empty_playlist_tracks),
                        style = MaterialTheme.typography.bodyMedium,
                        color = PixelMutedText
                    )
                }
            }
        } else {
            itemsIndexed(tracks, key = { _, item -> item.id }) { index, track ->
                val isCurrent = currentTrackId == track.id
                PixelCard(
                    containerColor = if (isCurrent) PixelCyanLight else PixelSurfaceCard,
                    onClick = { onPlayTrack(track, tracks) },
                    contentPadding = PaddingValues(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "%02d".format(index + 1),
                            style = PixelTimerTextStyle,
                            color = PixelMutedText,
                            modifier = Modifier.width(26.dp)
                        )
                        PixelArtwork(
                            track = track,
                            size = 46.dp,
                            isPlaying = isCurrent && isPlaying
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = track.title,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = PixelInk,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${track.artist} • ${formatDurationMs(track.durationMs)}",
                                style = MaterialTheme.typography.bodySmall,
                                color = PixelMutedText,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        if (!offlineModeOnly) {
                            IconButton(
                                onClick = { if (index > 0) onMoveTrack(index, index - 1) },
                                enabled = index > 0
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.ArrowUpward,
                                    contentDescription = stringResource(R.string.move_up),
                                    tint = if (index > 0) PixelInk else PixelMutedText.copy(alpha = 0.35f),
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            IconButton(
                                onClick = { if (index < tracks.lastIndex) onMoveTrack(index, index + 1) },
                                enabled = index < tracks.lastIndex
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.ArrowDownward,
                                    contentDescription = stringResource(R.string.move_down),
                                    tint = if (index < tracks.lastIndex) PixelInk else PixelMutedText.copy(alpha = 0.35f),
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            IconButton(onClick = { onRemoveTrack(track.id) }) {
                                Icon(
                                    imageVector = Icons.Rounded.RemoveCircleOutline,
                                    contentDescription = stringResource(R.string.remove_from_playlist),
                                    tint = PixelCoral,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(16.dp)) }
    }
}
