package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddCircleOutline
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.LibraryMusic
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.TrackEntity
import com.example.data.model.LibraryFilter
import com.example.ui.MainUiState
import com.example.ui.components.PixelButton
import com.example.ui.components.PixelCard
import com.example.ui.components.TrackRowCard
import com.example.ui.theme.NeutralFolderSurface
import com.example.ui.theme.PixelCoral
import com.example.ui.theme.PixelCyan
import com.example.ui.theme.PixelCyanLight
import com.example.ui.theme.PixelInk
import com.example.ui.theme.PixelMutedText
import com.example.ui.theme.PixelSurfaceCard
import com.example.ui.theme.PixelYellow

@Composable
fun LibraryScreen(
    state: MainUiState,
    onSearchChange: (String) -> Unit,
    onFilterChange: (LibraryFilter) -> Unit,
    onImportAudio: () -> Unit,
    onPlayTrack: (TrackEntity, List<TrackEntity>) -> Unit,
    onToggleFavorite: (String) -> Unit,
    onToggleOffline: (TrackEntity) -> Unit,
    onAddToPlaylist: (TrackEntity) -> Unit,
    onDeleteTrack: (TrackEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = state.searchQuery,
                    onValueChange = onSearchChange,
                    placeholder = { Text(stringResource(R.string.search_tracks_hint)) },
                    leadingIcon = {
                        Icon(Icons.Rounded.Search, contentDescription = null, tint = PixelInk)
                    },
                    trailingIcon = {
                        if (state.searchQuery.isNotEmpty()) {
                            IconButton(onClick = { onSearchChange("") }) {
                                Icon(Icons.Rounded.Clear, contentDescription = null, tint = PixelMutedText)
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(10.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = PixelInk,
                        unfocusedBorderColor = PixelInk,
                        focusedContainerColor = PixelSurfaceCard,
                        unfocusedContainerColor = PixelSurfaceCard
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("library_search_input")
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                FilterChipPixel(
                    label = stringResource(R.string.filter_all),
                    selected = state.libraryFilter == LibraryFilter.ALL,
                    onClick = { onFilterChange(LibraryFilter.ALL) },
                    tag = "filter_all"
                )
                FilterChipPixel(
                    label = stringResource(R.string.filter_offline),
                    selected = state.libraryFilter == LibraryFilter.OFFLINE,
                    onClick = { onFilterChange(LibraryFilter.OFFLINE) },
                    tag = "filter_offline"
                )
                FilterChipPixel(
                    label = stringResource(R.string.filter_imported),
                    selected = state.libraryFilter == LibraryFilter.IMPORTED,
                    onClick = { onFilterChange(LibraryFilter.IMPORTED) },
                    tag = "filter_imported"
                )
                FilterChipPixel(
                    label = stringResource(R.string.filter_favorites),
                    selected = state.libraryFilter == LibraryFilter.FAVORITES,
                    onClick = { onFilterChange(LibraryFilter.FAVORITES) },
                    tag = "filter_favorites"
                )
            }

            PixelButton(
                text = stringResource(R.string.btn_import_audio),
                icon = Icons.Rounded.AddCircleOutline,
                onClick = onImportAudio,
                containerColor = PixelCoral,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("library_import_btn")
            )

            if (state.isImporting) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(18.dp),
                        color = PixelCyan,
                        strokeWidth = 2.5.dp
                    )
                    Text(
                        text = stringResource(R.string.btn_import_audio),
                        style = MaterialTheme.typography.bodySmall,
                        color = PixelMutedText
                    )
                }
            }
        }

        if (state.filteredLibraryTracks.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                PixelCard(containerColor = PixelSurfaceCard) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Box(
                            modifier = Modifier
                                .size(76.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(NeutralFolderSurface)
                                .border(2.dp, PixelInk, RoundedCornerShape(12.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.LibraryMusic,
                                contentDescription = stringResource(R.string.empty_library_title),
                                tint = PixelInk,
                                modifier = Modifier.size(38.dp)
                            )
                        }
                        Text(
                            text = stringResource(R.string.empty_library_title),
                            style = MaterialTheme.typography.titleMedium,
                            color = PixelInk,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = stringResource(R.string.empty_library_desc),
                            style = MaterialTheme.typography.bodySmall,
                            color = PixelMutedText,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(state.filteredLibraryTracks, key = { it.id }) { track ->
                    TrackRowCard(
                        track = track,
                        isCurrentTrack = state.currentTrack?.id == track.id,
                        isPlaying = state.playback.isPlaying,
                        onPlayClick = { onPlayTrack(track, state.filteredLibraryTracks) },
                        onToggleFavorite = { onToggleFavorite(track.id) },
                        onToggleOffline = { onToggleOffline(track) },
                        onAddToPlaylist = { onAddToPlaylist(track) },
                        onDeleteTrack = { onDeleteTrack(track) }
                    )
                }
                item { Spacer(modifier = Modifier.height(12.dp)) }
            }
        }
    }
}

@Composable
private fun FilterChipPixel(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    tag: String
) {
    val shape = RoundedCornerShape(8.dp)
    Box(
        modifier = Modifier
            .testTag(tag)
            .minimumInteractiveComponentSize()
            .clip(shape)
            .background(if (selected) PixelYellow else PixelCyanLight.copy(alpha = 0.5f))
            .border(if (selected) 2.dp else 1.5.dp, PixelInk, shape)
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = PixelInk
        )
    }
}
