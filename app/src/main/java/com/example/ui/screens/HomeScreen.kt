package com.example.ui.screens

import androidx.compose.foundation.Image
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddCircleOutline
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.TrackEntity
import com.example.data.model.PlaylistWithTracks
import com.example.data.model.TrackSourceType
import com.example.ui.MainUiState
import com.example.ui.components.PixelBadge
import com.example.ui.components.PixelButton
import com.example.ui.components.PixelCard
import com.example.ui.components.TrackRowCard
import com.example.ui.components.playlistIconForIndex
import com.example.ui.theme.PixelCardColors
import com.example.ui.theme.PixelCoral
import com.example.ui.theme.PixelCyan
import com.example.ui.theme.PixelInk
import com.example.ui.theme.PixelMintLight
import com.example.ui.theme.PixelMutedText
import com.example.ui.theme.PixelSurfaceCard
import com.example.ui.theme.PixelYellow

@Composable
fun HomeScreen(
    state: MainUiState,
    onPlayTrack: (TrackEntity, List<TrackEntity>) -> Unit,
    onPlayAll: () -> Unit,
    onImportAudio: () -> Unit,
    onOpenPlaylist: (Long) -> Unit,
    onToggleFavorite: (String) -> Unit,
    onToggleOffline: (TrackEntity) -> Unit,
    onAddToPlaylist: (TrackEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    val bundled = state.visibleTracks.filter { it.sourceType == TrackSourceType.BUNDLED }
    val imported = state.visibleTracks.filter { it.sourceType == TrackSourceType.IMPORTED }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Hero Pixel Arcade Banner
        item {
            PixelCard(
                containerColor = PixelSurfaceCard,
                contentPadding = PaddingValues(0.dp)
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(168.dp)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_hero_pixel_arcade_1796560329046),
                            contentDescription = stringResource(R.string.hero_title),
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        colors = listOf(
                                            Color.Transparent,
                                            PixelInk.copy(alpha = 0.72f)
                                        )
                                    )
                                )
                        )
                        Column(
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .padding(14.dp)
                        ) {
                            PixelBadge(
                                text = stringResource(R.string.tagline_arcade),
                                containerColor = PixelYellow
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = stringResource(R.string.hero_title),
                                style = MaterialTheme.typography.headlineSmall,
                                color = PixelSurfaceCard,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = stringResource(R.string.hero_subtitle),
                                style = MaterialTheme.typography.bodySmall,
                                color = PixelSurfaceCard.copy(alpha = 0.9f)
                            )
                        }
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        PixelButton(
                            text = stringResource(R.string.btn_play_all),
                            icon = Icons.Rounded.PlayArrow,
                            onClick = onPlayAll,
                            enabled = state.visibleTracks.isNotEmpty(),
                            containerColor = PixelCoral,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("home_play_all_btn")
                        )
                        PixelButton(
                            text = stringResource(R.string.btn_import_audio),
                            icon = Icons.Rounded.AddCircleOutline,
                            onClick = onImportAudio,
                            containerColor = PixelCyan,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("home_import_audio_btn")
                        )
                    }
                }
            }
        }

        // Quick Playlists Carousel
        if (state.playlists.isNotEmpty()) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = stringResource(R.string.section_quick_playlists),
                        style = MaterialTheme.typography.titleLarge,
                        color = PixelInk
                    )
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(state.playlists, key = { it.playlist.id }) { item ->
                            QuickPlaylistCard(
                                item = item,
                                onClick = { onOpenPlaylist(item.playlist.id) }
                            )
                        }
                    }
                }
            }
        }

        // Imported Tracks if any
        if (imported.isNotEmpty()) {
            item {
                Text(
                    text = stringResource(R.string.section_recent_tracks),
                    style = MaterialTheme.typography.titleLarge,
                    color = PixelInk
                )
            }
            items(imported.take(5), key = { "imp_${it.id}" }) { track ->
                TrackRowCard(
                    track = track,
                    isCurrentTrack = state.currentTrack?.id == track.id,
                    isPlaying = state.playback.isPlaying,
                    onPlayClick = { onPlayTrack(track, state.visibleTracks) },
                    onToggleFavorite = { onToggleFavorite(track.id) },
                    onToggleOffline = { onToggleOffline(track) },
                    onAddToPlaylist = { onAddToPlaylist(track) }
                )
            }
        }

        // Bundled Pixel Originals
        if (bundled.isNotEmpty()) {
            item {
                Text(
                    text = stringResource(R.string.section_bundled_tracks),
                    style = MaterialTheme.typography.titleLarge,
                    color = PixelInk
                )
            }
            items(bundled, key = { "bnd_${it.id}" }) { track ->
                TrackRowCard(
                    track = track,
                    isCurrentTrack = state.currentTrack?.id == track.id,
                    isPlaying = state.playback.isPlaying,
                    onPlayClick = { onPlayTrack(track, state.visibleTracks) },
                    onToggleFavorite = { onToggleFavorite(track.id) },
                    onToggleOffline = { onToggleOffline(track) },
                    onAddToPlaylist = { onAddToPlaylist(track) }
                )
            }
        }

        item { Spacer(modifier = Modifier.height(12.dp)) }
    }
}

@Composable
private fun QuickPlaylistCard(
    item: PlaylistWithTracks,
    onClick: () -> Unit
) {
    val bgColor = PixelCardColors[item.playlist.colorIndex.mod(PixelCardColors.size)]
    PixelCard(
        containerColor = bgColor,
        onClick = onClick,
        modifier = Modifier
            .width(168.dp)
            .testTag("quick_playlist_${item.playlist.id}")
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(com.example.ui.theme.NeutralFolderSurface)
                        .border(1.5.dp, PixelInk, RoundedCornerShape(8.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = playlistIconForIndex(item.playlist.pixelIconIndex),
                        contentDescription = null,
                        tint = PixelInk,
                        modifier = Modifier.size(20.dp)
                    )
                }
                if (item.allOfflineReady) {
                    PixelBadge(
                        text = stringResource(R.string.badge_offline_ready),
                        containerColor = PixelMintLight
                    )
                }
            }
            Text(
                text = item.playlist.name,
                style = MaterialTheme.typography.titleMedium,
                color = PixelInk,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = stringResource(R.string.tracks_count_format, item.tracks.size),
                style = MaterialTheme.typography.bodySmall,
                color = PixelMutedText
            )
        }
    }
}
