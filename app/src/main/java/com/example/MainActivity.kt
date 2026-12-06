package com.example

import android.content.Context
import android.content.ContextWrapper
import android.content.res.Configuration
import android.content.res.Resources
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.LocalActivityResultRegistryOwner
import androidx.activity.compose.LocalOnBackPressedDispatcherOwner
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.QueueMusic
import androidx.compose.material.icons.automirrored.rounded.QueueMusic
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.LibraryMusic
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.LibraryMusic
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.example.data.local.PlaylistEntity
import com.example.data.local.TrackEntity
import com.example.data.model.AppLanguage
import com.example.ui.MainViewModel
import com.example.ui.components.AddToPlaylistDialog
import com.example.ui.components.CreateOrEditPlaylistDialog
import com.example.ui.components.DockNavItem
import com.example.ui.components.MiniPlayerBar
import com.example.ui.components.OfflineModeTogglePill
import com.example.ui.components.PickSongsForPlaylistDialog
import com.example.ui.components.PixelBottomDock
import com.example.ui.components.PixelEqualizerBars
import com.example.ui.navigation.HomeRoute
import com.example.ui.navigation.LibraryRoute
import com.example.ui.navigation.PlaylistDetailRoute
import com.example.ui.navigation.PlaylistsRoute
import com.example.ui.navigation.SettingsRoute
import com.example.ui.screens.FullPlayerScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LibraryScreen
import com.example.ui.screens.PlaylistDetailScreen
import com.example.ui.screens.PlaylistsScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.theme.PixelBeatTheme
import com.example.ui.theme.PixelCreamSurface
import com.example.ui.theme.PixelCyan
import com.example.ui.theme.PixelCyanLight
import com.example.ui.theme.PixelInk
import com.example.ui.theme.PixelMutedText
import com.example.ui.theme.PixelSkyBg
import com.example.ui.theme.PixelSurfaceCard
import java.util.Locale

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            PixelBeatTheme {
                PixelBeatRootApp()
            }
        }
    }
}

private data class TopNavItem(
    val route: Any,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val tag: String
)

private class LocalizedContextWrapper(
    base: Context,
    private val localizedResources: Resources
) : ContextWrapper(base) {
    override fun getResources(): Resources = localizedResources
}

private fun rememberLocalizedConfiguration(baseContext: Context, language: AppLanguage): Configuration {
    val locale = Locale.forLanguageTag(language.code)
    return Configuration(baseContext.resources.configuration).apply {
        setLocale(locale)
        setLayoutDirection(locale)
    }
}

private fun routeOrder(destination: NavDestination?): Int = when {
    destination?.hasRoute<HomeRoute>() == true -> 0
    destination?.hasRoute<LibraryRoute>() == true -> 1
    destination?.hasRoute<PlaylistsRoute>() == true -> 2
    destination?.hasRoute<PlaylistDetailRoute>() == true -> 3
    destination?.hasRoute<SettingsRoute>() == true -> 4
    else -> 0
}

@Composable
fun PixelBeatRootApp(
    viewModel: MainViewModel = viewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val baseContext = LocalContext.current
    val activityResultRegistryOwner = LocalActivityResultRegistryOwner.current
    val onBackPressedDispatcherOwner = LocalOnBackPressedDispatcherOwner.current

    val localizedConfig = remember(baseContext, state.language) {
        rememberLocalizedConfiguration(baseContext, state.language)
    }
    val localizedContext = remember(baseContext, localizedConfig) {
        val configContext = baseContext.createConfigurationContext(localizedConfig)
        LocalizedContextWrapper(baseContext, configContext.resources)
    }
    val layoutDir = if (state.language.isRtl) LayoutDirection.Rtl else LayoutDirection.Ltr

    val providedValues = remember(
        localizedContext,
        localizedConfig,
        layoutDir,
        activityResultRegistryOwner,
        onBackPressedDispatcherOwner
    ) {
        buildList {
            add(LocalContext provides localizedContext)
            add(LocalConfiguration provides localizedConfig)
            add(LocalLayoutDirection provides layoutDir)
            if (activityResultRegistryOwner != null) {
                add(LocalActivityResultRegistryOwner provides activityResultRegistryOwner)
            }
            if (onBackPressedDispatcherOwner != null) {
                add(LocalOnBackPressedDispatcherOwner provides onBackPressedDispatcherOwner)
            }
        }.toTypedArray()
    }

    CompositionLocalProvider(*providedValues) {
        val navController = rememberNavController()
        val navBackStackEntry by navController.currentBackStackEntryAsState()
        val currentDestination = navBackStackEntry?.destination
        val snackbarHostState = remember { SnackbarHostState() }

        var isFullPlayerOpen by rememberSaveable { mutableStateOf(false) }
        var showCreatePlaylistDialog by remember { mutableStateOf(false) }
        var editingPlaylist by remember { mutableStateOf<PlaylistEntity?>(null) }
        var pendingInitialTrackForNewPlaylist by remember { mutableStateOf<String?>(null) }
        var trackToAddToPlaylist by remember { mutableStateOf<TrackEntity?>(null) }
        var pickingSongsForPlaylistId by remember { mutableStateOf<Long?>(null) }

        val audioPickerLauncher = rememberLauncherForActivityResult(
            contract = ActivityResultContracts.OpenMultipleDocuments()
        ) { uris ->
            if (uris.isNotEmpty()) {
                viewModel.importAudioUris(uris)
            }
        }

        val currentContext by rememberUpdatedState(LocalContext.current)
        LaunchedEffect(Unit) {
            viewModel.events.collect { event ->
                val message = when {
                    event.formatInt != null -> currentContext.getString(event.resId, event.formatInt)
                    event.formatArg != null -> currentContext.getString(event.resId, event.formatArg)
                    else -> currentContext.getString(event.resId)
                }
                snackbarHostState.showSnackbar(message)
            }
        }

        val topNavItems = remember {
            listOf(
                TopNavItem(HomeRoute, R.string.nav_home, Icons.Rounded.Home, Icons.Outlined.Home, "nav_home"),
                TopNavItem(LibraryRoute, R.string.nav_library, Icons.Rounded.LibraryMusic, Icons.Outlined.LibraryMusic, "nav_library"),
                TopNavItem(PlaylistsRoute, R.string.nav_playlists, Icons.AutoMirrored.Rounded.QueueMusic, Icons.AutoMirrored.Outlined.QueueMusic, "nav_playlists"),
                TopNavItem(SettingsRoute, R.string.nav_settings, Icons.Rounded.Settings, Icons.Outlined.Settings, "nav_settings")
            )
        }

        fun navigateTop(route: Any) {
            navController.navigate(route) {
                popUpTo(navController.graph.findStartDestination().id) {
                    saveState = true
                }
                launchSingleTop = true
                restoreState = true
            }
        }

        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .background(PixelSkyBg)
        ) {
            val useNavigationRail = maxWidth >= 600.dp

            Row(modifier = Modifier.fillMaxSize()) {
                if (useNavigationRail) {
                    NavigationRail(
                        containerColor = PixelCreamSurface,
                        modifier = Modifier
                            .fillMaxHeight()
                            .border(width = 2.dp, color = PixelInk)
                            .windowInsetsPadding(WindowInsets.statusBars)
                    ) {
                        Spacer(modifier = Modifier.size(12.dp))
                        topNavItems.forEach { item ->
                            val selected = when (item.route) {
                                is HomeRoute -> currentDestination?.hasRoute<HomeRoute>() == true
                                is LibraryRoute -> currentDestination?.hasRoute<LibraryRoute>() == true
                                is PlaylistsRoute -> currentDestination?.hasRoute<PlaylistsRoute>() == true ||
                                    currentDestination?.hasRoute<PlaylistDetailRoute>() == true
                                is SettingsRoute -> currentDestination?.hasRoute<SettingsRoute>() == true
                                else -> false
                            }
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navigateTop(item.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                        contentDescription = stringResource(item.labelRes)
                                    )
                                },
                                label = {
                                    Text(
                                        text = stringResource(item.labelRes),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = PixelInk,
                                    selectedTextColor = PixelInk,
                                    indicatorColor = PixelCyanLight,
                                    unselectedIconColor = PixelMutedText,
                                    unselectedTextColor = PixelMutedText
                                ),
                                modifier = Modifier.testTag(item.tag)
                            )
                        }
                    }
                }

                Scaffold(
                    modifier = Modifier.weight(1f),
                    containerColor = PixelSkyBg,
                    contentWindowInsets = WindowInsets(0, 0, 0, 0),
                    snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
                    topBar = {
                        PixelTopHeader(
                            offlineModeOnly = state.offlineModeOnly,
                            hasActiveTrack = state.currentTrack != null,
                            isPlaying = state.playback.isPlaying,
                            onToggleOfflineMode = { viewModel.toggleOfflineMode() }
                        )
                    },
                    bottomBar = {
                        if (useNavigationRail) {
                            state.currentTrack?.let { activeTrack ->
                                MiniPlayerBar(
                                    track = activeTrack,
                                    playback = state.playback,
                                    onExpand = { isFullPlayerOpen = true },
                                    onTogglePlayPause = { viewModel.togglePlayPause() },
                                    onSkipNext = { viewModel.skipNext() },
                                    modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars)
                                )
                            }
                        } else {
                            val dockItems = topNavItems.map { item ->
                                val selected = when (item.route) {
                                    is HomeRoute -> currentDestination?.hasRoute<HomeRoute>() == true
                                    is LibraryRoute -> currentDestination?.hasRoute<LibraryRoute>() == true
                                    is PlaylistsRoute -> currentDestination?.hasRoute<PlaylistsRoute>() == true ||
                                        currentDestination?.hasRoute<PlaylistDetailRoute>() == true
                                    is SettingsRoute -> currentDestination?.hasRoute<SettingsRoute>() == true
                                    else -> false
                                }
                                DockNavItem(
                                    id = item.tag,
                                    label = stringResource(item.labelRes),
                                    selected = selected,
                                    selectedIcon = item.selectedIcon,
                                    unselectedIcon = item.unselectedIcon,
                                    testTag = item.tag,
                                    onClick = { navigateTop(item.route) }
                                )
                            }
                            PixelBottomDock(
                                navItems = dockItems,
                                currentTrack = state.currentTrack,
                                playback = state.playback,
                                onExpandPlayer = { isFullPlayerOpen = true },
                                onTogglePlayPause = { viewModel.togglePlayPause() },
                                onSkipNext = { viewModel.skipNext() }
                            )
                        }
                    }
                ) { innerPadding ->
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding),
                        contentAlignment = Alignment.TopCenter
                    ) {
                        val dirFactor = if (layoutDir == LayoutDirection.Rtl) -1 else 1
                        NavHost(
                            navController = navController,
                            startDestination = HomeRoute,
                            enterTransition = {
                                val fromIdx = routeOrder(initialState.destination)
                                val toIdx = routeOrder(targetState.destination)
                                val forward = toIdx >= fromIdx
                                val sign = if (forward) dirFactor else -dirFactor
                                slideInHorizontally(
                                    animationSpec = tween(250, easing = FastOutSlowInEasing),
                                    initialOffsetX = { (it * 0.22f * sign).toInt() }
                                ) + fadeIn(tween(220)) + scaleIn(
                                    initialScale = 0.97f,
                                    animationSpec = tween(250, easing = FastOutSlowInEasing)
                                )
                            },
                            exitTransition = {
                                val fromIdx = routeOrder(initialState.destination)
                                val toIdx = routeOrder(targetState.destination)
                                val forward = toIdx >= fromIdx
                                val sign = if (forward) -dirFactor else dirFactor
                                slideOutHorizontally(
                                    animationSpec = tween(220, easing = FastOutSlowInEasing),
                                    targetOffsetX = { (it * 0.16f * sign).toInt() }
                                ) + fadeOut(tween(180)) + scaleOut(
                                    targetScale = 0.98f,
                                    animationSpec = tween(220)
                                )
                            },
                            popEnterTransition = {
                                val sign = -dirFactor
                                slideInHorizontally(
                                    animationSpec = tween(250, easing = FastOutSlowInEasing),
                                    initialOffsetX = { (it * 0.22f * sign).toInt() }
                                ) + fadeIn(tween(220))
                            },
                            popExitTransition = {
                                val sign = dirFactor
                                slideOutHorizontally(
                                    animationSpec = tween(220, easing = FastOutSlowInEasing),
                                    targetOffsetX = { (it * 0.22f * sign).toInt() }
                                ) + fadeOut(tween(180))
                            },
                            modifier = Modifier
                                .widthIn(max = 900.dp)
                                .fillMaxSize()
                        ) {
                            composable<HomeRoute> {
                                HomeScreen(
                                    state = state,
                                    onPlayTrack = { track, list ->
                                        viewModel.playTrackFromList(track, list)
                                    },
                                    onPlayAll = {
                                        state.visibleTracks.firstOrNull()?.let { first ->
                                            viewModel.playTrackFromList(first, state.visibleTracks)
                                        }
                                    },
                                    onImportAudio = {
                                        audioPickerLauncher.launch(arrayOf("audio/*"))
                                    },
                                    onOpenPlaylist = { playlistId ->
                                        navController.navigate(PlaylistDetailRoute(playlistId))
                                    },
                                    onToggleFavorite = { viewModel.toggleFavorite(it) },
                                    onToggleOffline = { viewModel.toggleTrackOffline(it) },
                                    onAddToPlaylist = { trackToAddToPlaylist = it }
                                )
                            }

                            composable<LibraryRoute> {
                                LibraryScreen(
                                    state = state,
                                    onSearchChange = { viewModel.updateSearchQuery(it) },
                                    onFilterChange = { viewModel.updateLibraryFilter(it) },
                                    onImportAudio = {
                                        audioPickerLauncher.launch(arrayOf("audio/*"))
                                    },
                                    onPlayTrack = { track, list ->
                                        viewModel.playTrackFromList(track, list)
                                    },
                                    onToggleFavorite = { viewModel.toggleFavorite(it) },
                                    onToggleOffline = { viewModel.toggleTrackOffline(it) },
                                    onAddToPlaylist = { trackToAddToPlaylist = it },
                                    onDeleteTrack = { viewModel.deleteImportedTrack(it.id) }
                                )
                            }

                            composable<PlaylistsRoute> {
                                PlaylistsScreen(
                                    state = state,
                                    onCreatePlaylistClick = {
                                        pendingInitialTrackForNewPlaylist = null
                                        showCreatePlaylistDialog = true
                                    },
                                    onOpenPlaylist = { playlistId ->
                                        navController.navigate(PlaylistDetailRoute(playlistId))
                                    },
                                    onPlayPlaylist = { playlist ->
                                        viewModel.playPlaylist(playlist, shuffle = false)
                                    }
                                )
                            }

                            composable<PlaylistDetailRoute> { entry ->
                                val route = entry.toRoute<PlaylistDetailRoute>()
                                val selectedPlaylist = state.playlists.firstOrNull {
                                    it.playlist.id == route.playlistId
                                }
                                PlaylistDetailScreen(
                                    playlistWithTracks = selectedPlaylist,
                                    currentTrackId = state.currentTrack?.id,
                                    isPlaying = state.playback.isPlaying,
                                    offlineModeOnly = state.offlineModeOnly,
                                    onBack = { navController.popBackStack() },
                                    onEditPlaylist = {
                                        editingPlaylist = selectedPlaylist?.playlist
                                    },
                                    onDeletePlaylist = {
                                        viewModel.deletePlaylist(route.playlistId)
                                        navController.popBackStack()
                                    },
                                    onPlayAll = { shuffle ->
                                        selectedPlaylist?.let { viewModel.playPlaylist(it, shuffle) }
                                    },
                                    onAddSongsClick = {
                                        pickingSongsForPlaylistId = route.playlistId
                                    },
                                    onSavePlaylistOffline = {
                                        viewModel.savePlaylistOffline(route.playlistId)
                                    },
                                    onPlayTrack = { track, list ->
                                        viewModel.playTrackFromList(track, list)
                                    },
                                    onMoveTrack = { fromIdx, toIdx ->
                                        viewModel.moveTrackInPlaylist(route.playlistId, fromIdx, toIdx)
                                    },
                                    onRemoveTrack = { trackId ->
                                        viewModel.removeTrackFromPlaylist(route.playlistId, trackId)
                                    }
                                )
                            }

                            composable<SettingsRoute> {
                                SettingsScreen(
                                    state = state,
                                    onSelectLanguage = { viewModel.setLanguage(it) },
                                    onToggleOfflineMode = { viewModel.toggleOfflineMode() },
                                    onToggleAutoSaveOffline = { viewModel.setAutoSaveOffline(it) },
                                    onClearOfflineCache = { viewModel.clearOfflineCache() }
                                )
                            }
                        }
                    }
                }
            }

            // Full Player Animated Overlay
            AnimatedVisibility(
                visible = isFullPlayerOpen && state.currentTrack != null,
                enter = slideInVertically(initialOffsetY = { it }),
                exit = slideOutVertically(targetOffsetY = { it })
            ) {
                state.currentTrack?.let { activeTrack ->
                    FullPlayerScreen(
                        track = activeTrack,
                        queueTracks = state.queueTracks,
                        playback = state.playback,
                        onClose = { isFullPlayerOpen = false },
                        onTogglePlayPause = { viewModel.togglePlayPause() },
                        onSkipNext = { viewModel.skipNext() },
                        onSkipPrevious = { viewModel.skipPrevious() },
                        onSeekTo = { viewModel.seekTo(it) },
                        onToggleShuffle = { viewModel.toggleShuffle() },
                        onCycleRepeat = { viewModel.cycleRepeatMode() },
                        onToggleFavorite = { viewModel.toggleFavorite(activeTrack.id) },
                        onToggleOffline = { viewModel.toggleTrackOffline(activeTrack) },
                        onStartSleepTimer = { viewModel.startSleepTimer(it) },
                        onCancelSleepTimer = { viewModel.cancelSleepTimer() },
                        onPlayQueueItem = { viewModel.playQueueItem(it) }
                    )
                }
            }
        }

        // Dialogs
        if (showCreatePlaylistDialog || editingPlaylist != null) {
            CreateOrEditPlaylistDialog(
                existing = editingPlaylist,
                onDismiss = {
                    showCreatePlaylistDialog = false
                    editingPlaylist = null
                    pendingInitialTrackForNewPlaylist = null
                },
                onConfirm = { name, desc, iconIdx, colorIdx ->
                    val existing = editingPlaylist
                    if (existing != null) {
                        viewModel.updatePlaylist(
                            existing.copy(
                                name = name,
                                description = desc,
                                pixelIconIndex = iconIdx,
                                colorIndex = colorIdx
                            )
                        )
                    } else {
                        viewModel.createPlaylist(
                            name = name,
                            description = desc,
                            iconIndex = iconIdx,
                            colorIndex = colorIdx,
                            initialTrackId = pendingInitialTrackForNewPlaylist
                        )
                    }
                    showCreatePlaylistDialog = false
                    editingPlaylist = null
                    pendingInitialTrackForNewPlaylist = null
                }
            )
        }

        trackToAddToPlaylist?.let { targetTrack ->
            AddToPlaylistDialog(
                track = targetTrack,
                playlists = state.playlists,
                onDismiss = { trackToAddToPlaylist = null },
                onSelectPlaylist = { playlist ->
                    viewModel.addTrackToPlaylist(playlist, targetTrack.id)
                    trackToAddToPlaylist = null
                },
                onCreateNewWithTrack = {
                    pendingInitialTrackForNewPlaylist = targetTrack.id
                    trackToAddToPlaylist = null
                    showCreatePlaylistDialog = true
                }
            )
        }

        pickingSongsForPlaylistId?.let { targetPlaylistId ->
            val targetPlaylist = state.playlists.firstOrNull { it.playlist.id == targetPlaylistId }
            if (targetPlaylist != null) {
                PickSongsForPlaylistDialog(
                    allTracks = state.allTracks,
                    existingTrackIds = targetPlaylist.tracks.map { it.id }.toSet(),
                    onDismiss = { pickingSongsForPlaylistId = null },
                    onToggleTrackInPlaylist = { track, currentlyIn ->
                        if (currentlyIn) {
                            viewModel.removeTrackFromPlaylist(targetPlaylistId, track.id)
                        } else {
                            viewModel.addTrackToPlaylist(targetPlaylist, track.id)
                        }
                    }
                )
            }
        }
    }
}

@Composable
private fun PixelTopHeader(
    offlineModeOnly: Boolean,
    hasActiveTrack: Boolean,
    isPlaying: Boolean,
    onToggleOfflineMode: () -> Unit
) {
    val headerShape = RoundedCornerShape(14.dp)
    val shadowOffset = 3.dp

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        PixelSkyBg,
                        PixelSkyBg.copy(alpha = 0.9f),
                        Color.Transparent
                    )
                )
            )
            .windowInsetsPadding(WindowInsets.statusBars)
            .padding(start = 12.dp, end = 12.dp, top = 8.dp, bottom = 6.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(end = shadowOffset, bottom = shadowOffset)
        ) {
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .offset(x = shadowOffset, y = shadowOffset)
                    .clip(headerShape)
                    .background(PixelInk)
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(headerShape)
                    .background(PixelCreamSurface)
                    .border(2.dp, PixelInk, headerShape)
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.ic_pixelbeat_fg_1796560329093),
                        contentDescription = stringResource(R.string.app_name),
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(36.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .border(2.dp, PixelInk, RoundedCornerShape(8.dp))
                    )
                    Text(
                        text = stringResource(R.string.app_name),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = PixelInk
                    )
                    AnimatedVisibility(visible = hasActiveTrack) {
                        PixelEqualizerBars(
                            isPlaying = isPlaying,
                            barCount = 4,
                            modifier = Modifier
                                .width(22.dp)
                                .height(16.dp)
                        )
                    }
                }

                OfflineModeTogglePill(
                    offlineModeOnly = offlineModeOnly,
                    onToggle = onToggleOfflineMode
                )
            }
        }
    }
}
