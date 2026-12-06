package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.R
import com.example.data.model.AppLanguage
import com.example.ui.MainUiState
import com.example.ui.components.PixelBadge
import com.example.ui.components.PixelButton
import com.example.ui.components.PixelCard
import com.example.ui.components.formatFileSize
import com.example.ui.theme.PixelCoral
import com.example.ui.theme.PixelCyan
import com.example.ui.theme.PixelCyanLight
import com.example.ui.theme.PixelInk
import com.example.ui.theme.PixelMint
import com.example.ui.theme.PixelMintLight
import com.example.ui.theme.PixelMutedText
import com.example.ui.theme.PixelSurfaceCard
import com.example.ui.theme.PixelYellowLight

@Composable
fun SettingsScreen(
    state: MainUiState,
    onSelectLanguage: (AppLanguage) -> Unit,
    onToggleOfflineMode: () -> Unit,
    onToggleAutoSaveOffline: (Boolean) -> Unit,
    onClearOfflineCache: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var notifGranted by remember {
        mutableStateOf(
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.POST_NOTIFICATIONS
                ) == PackageManager.PERMISSION_GRANTED
            } else {
                true
            }
        )
    }

    val notifLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        notifGranted = granted
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(
                text = stringResource(R.string.settings_title),
                style = MaterialTheme.typography.headlineSmall,
                color = PixelInk
            )
        }

        // Language Switcher Section
        item {
            PixelCard(containerColor = PixelSurfaceCard) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Language,
                            contentDescription = null,
                            tint = PixelCyan
                        )
                        Column {
                            Text(
                                text = stringResource(R.string.language_section),
                                style = MaterialTheme.typography.titleMedium,
                                color = PixelInk
                            )
                            Text(
                                text = stringResource(R.string.language_desc),
                                style = MaterialTheme.typography.bodySmall,
                                color = PixelMutedText
                            )
                        }
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        AppLanguage.entries.chunked(2).forEach { pair ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                pair.forEach { lang ->
                                    val selected = state.language == lang
                                    val shape = RoundedCornerShape(8.dp)
                                    Row(
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("lang_option_${lang.code}")
                                            .minimumInteractiveComponentSize()
                                            .clip(shape)
                                            .background(if (selected) PixelCyanLight else PixelSurfaceCard)
                                            .border(if (selected) 2.dp else 1.5.dp, PixelInk, shape)
                                            .clickable { onSelectLanguage(lang) }
                                            .padding(horizontal = 12.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            text = lang.nativeName,
                                            style = MaterialTheme.typography.titleSmall,
                                            color = PixelInk
                                        )
                                        if (selected) {
                                            Icon(
                                                imageVector = Icons.Rounded.CheckCircle,
                                                contentDescription = null,
                                                tint = PixelCyan,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Offline Vault & Storage Section
        item {
            PixelCard(containerColor = PixelSurfaceCard) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Storage,
                            contentDescription = null,
                            tint = PixelMint
                        )
                        Text(
                            text = stringResource(R.string.offline_storage_section),
                            style = MaterialTheme.typography.titleMedium,
                            color = PixelInk
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = stringResource(R.string.offline_mode_label),
                                style = MaterialTheme.typography.titleSmall,
                                color = PixelInk
                            )
                            Text(
                                text = stringResource(
                                    if (state.offlineModeOnly) R.string.offline_mode_on_desc
                                    else R.string.offline_mode_off_desc
                                ),
                                style = MaterialTheme.typography.bodySmall,
                                color = PixelMutedText
                            )
                        }
                        Switch(
                            checked = state.offlineModeOnly,
                            onCheckedChange = { onToggleOfflineMode() },
                            colors = SwitchDefaults.colors(checkedTrackColor = PixelMint),
                            modifier = Modifier.testTag("settings_offline_mode_switch")
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = stringResource(R.string.auto_cache_title),
                                style = MaterialTheme.typography.titleSmall,
                                color = PixelInk
                            )
                            Text(
                                text = stringResource(R.string.auto_cache_desc),
                                style = MaterialTheme.typography.bodySmall,
                                color = PixelMutedText
                            )
                        }
                        Switch(
                            checked = state.autoSaveOffline,
                            onCheckedChange = onToggleAutoSaveOffline,
                            colors = SwitchDefaults.colors(checkedTrackColor = PixelCyan),
                            modifier = Modifier.testTag("settings_auto_cache_switch")
                        )
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(PixelYellowLight)
                            .border(1.5.dp, PixelInk, RoundedCornerShape(8.dp))
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = stringResource(R.string.offline_tracks_count_format, state.offlineReadyCount),
                                style = MaterialTheme.typography.titleSmall,
                                color = PixelInk
                            )
                            Text(
                                text = stringResource(
                                    R.string.offline_used_format,
                                    formatFileSize(state.offlineUsedBytes)
                                ),
                                style = MaterialTheme.typography.bodySmall,
                                color = PixelMutedText
                            )
                        }
                    }

                    PixelButton(
                        text = stringResource(R.string.clear_offline_cache),
                        icon = Icons.Rounded.DeleteSweep,
                        onClick = onClearOfflineCache,
                        enabled = state.offlineUsedBytes > 0L,
                        containerColor = PixelCoral,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("clear_cache_btn")
                    )
                }
            }
        }

        // Background Media Notification Permission Card (Android 13+)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            item {
                PixelCard(containerColor = PixelSurfaceCard) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.NotificationsActive,
                            contentDescription = null,
                            tint = PixelCoral
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = stringResource(R.string.notif_permission_title),
                                style = MaterialTheme.typography.titleSmall,
                                color = PixelInk
                            )
                            Text(
                                text = stringResource(R.string.notif_permission_desc),
                                style = MaterialTheme.typography.bodySmall,
                                color = PixelMutedText
                            )
                        }
                        if (notifGranted) {
                            PixelBadge(
                                text = stringResource(R.string.notif_enabled_badge),
                                containerColor = PixelMintLight
                            )
                        } else {
                            PixelButton(
                                text = stringResource(R.string.notif_enable_btn),
                                onClick = {
                                    notifLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                },
                                containerColor = PixelCyan,
                                modifier = Modifier.testTag("enable_notif_btn")
                            )
                        }
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(16.dp)) }
    }
}
