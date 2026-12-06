package com.example.ui

import android.app.Application
import android.net.Uri
import androidx.annotation.StringRes
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.PixelBeatApp
import com.example.R
import com.example.data.local.PlaylistEntity
import com.example.data.local.TrackEntity
import com.example.data.model.AppLanguage
import com.example.data.model.LibraryFilter
import com.example.data.model.PlaylistWithTracks
import com.example.data.model.RepeatModeOption
import com.example.data.model.TrackSourceType
import com.example.playback.PlaybackUiState
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class UiMessageEvent(
    @StringRes val resId: Int,
    val formatArg: String? = null,
    val formatInt: Int? = null
)

data class MainUiState(
    val allTracks: List<TrackEntity> = emptyList(),
    val visibleTracks: List<TrackEntity> = emptyList(),
    val filteredLibraryTracks: List<TrackEntity> = emptyList(),
    val playlists: List<PlaylistWithTracks> = emptyList(),
    val playback: PlaybackUiState = PlaybackUiState(),
    val currentTrack: TrackEntity? = null,
    val queueTracks: List<TrackEntity> = emptyList(),
    val language: AppLanguage = AppLanguage.ARABIC,
    val offlineModeOnly: Boolean = false,
    val autoSaveOffline: Boolean = true,
    val offlineUsedBytes: Long = 0L,
    val searchQuery: String = "",
    val libraryFilter: LibraryFilter = LibraryFilter.ALL,
    val isImporting: Boolean = false
) {
    val offlineReadyCount: Int
        get() = allTracks.count { it.isOfflineAvailable }
}

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val app = application as PixelBeatApp
    private val repository = app.container.musicRepository
    private val prefs = app.container.preferencesManager
    private val playbackManager = app.container.playbackControllerManager

    private val searchQueryFlow = MutableStateFlow("")
    private val libraryFilterFlow = MutableStateFlow(LibraryFilter.ALL)
    private val isImportingFlow = MutableStateFlow(false)
    private val offlineBytesFlow = MutableStateFlow(0L)

    private val _events = MutableSharedFlow<UiMessageEvent>()
    val events: SharedFlow<UiMessageEvent> = _events.asSharedFlow()

    private data class PrefsBundle(
        val language: AppLanguage,
        val offlineOnly: Boolean,
        val autoSave: Boolean
    )

    private val prefsBundleFlow = combine(
        prefs.languageFlow,
        prefs.offlineModeOnlyFlow,
        prefs.autoSaveOfflineFlow
    ) { lang, offlineOnly, autoSave ->
        PrefsBundle(lang, offlineOnly, autoSave)
    }

    private data class FilterBundle(
        val query: String,
        val filter: LibraryFilter,
        val isImporting: Boolean,
        val offlineBytes: Long
    )

    private val filterBundleFlow = combine(
        searchQueryFlow,
        libraryFilterFlow,
        isImportingFlow,
        offlineBytesFlow
    ) { query, filter, importing, bytes ->
        FilterBundle(query, filter, importing, bytes)
    }

    val uiState: StateFlow<MainUiState> = combine(
        repository.allTracks,
        repository.playlistsWithTracks,
        playbackManager.state,
        prefsBundleFlow,
        filterBundleFlow
    ) { allTracks, playlists, playback, prefsBundle, filterBundle ->
        val visibleTracks = if (prefsBundle.offlineOnly) {
            allTracks.filter { it.isOfflineAvailable }
        } else {
            allTracks
        }

        val query = filterBundle.query.trim().lowercase()
        val libraryTracks = visibleTracks.filter { track ->
            val matchesFilter = when (filterBundle.filter) {
                LibraryFilter.ALL -> true
                LibraryFilter.OFFLINE -> track.isOfflineAvailable
                LibraryFilter.IMPORTED -> track.sourceType == TrackSourceType.IMPORTED
                LibraryFilter.FAVORITES -> track.isFavorite
            }
            val matchesQuery = query.isEmpty() ||
                track.title.lowercase().contains(query) ||
                track.artist.lowercase().contains(query) ||
                track.album.lowercase().contains(query)
            matchesFilter && matchesQuery
        }

        val trackById = allTracks.associateBy { it.id }
        val currentTrack = playback.currentTrackId?.let { trackById[it] }
        val queueTracks = playback.queueTrackIds.mapNotNull { trackById[it] }

        MainUiState(
            allTracks = allTracks,
            visibleTracks = visibleTracks,
            filteredLibraryTracks = libraryTracks,
            playlists = playlists,
            playback = playback,
            currentTrack = currentTrack,
            queueTracks = queueTracks,
            language = prefsBundle.language,
            offlineModeOnly = prefsBundle.offlineOnly,
            autoSaveOffline = prefsBundle.autoSave,
            offlineUsedBytes = filterBundle.offlineBytes,
            searchQuery = filterBundle.query,
            libraryFilter = filterBundle.filter,
            isImporting = filterBundle.isImporting
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = MainUiState()
    )

    init {
        playbackManager.connect()
        refreshOfflineBytes()
        viewModelScope.launch {
            prefs.shuffleEnabledFlow.collect { shuffle ->
                playbackManager.setShuffleEnabled(shuffle)
            }
        }
        viewModelScope.launch {
            prefs.repeatModeFlow.collect { mode ->
                playbackManager.setRepeatMode(mode)
            }
        }
    }

    private fun refreshOfflineBytes() {
        viewModelScope.launch {
            offlineBytesFlow.value = repository.getOfflineUsedBytes()
        }
    }

    fun playTrackFromList(track: TrackEntity, list: List<TrackEntity>) {
        val activeList = if (uiState.value.offlineModeOnly) {
            list.filter { it.isOfflineAvailable }
        } else {
            list
        }
        val idx = activeList.indexOfFirst { it.id == track.id }.coerceAtLeast(0)
        if (activeList.isNotEmpty()) {
            playbackManager.playTracks(activeList, startIndex = idx)
        }
    }

    fun playPlaylist(playlist: PlaylistWithTracks, shuffle: Boolean = false) {
        val playable = if (uiState.value.offlineModeOnly) {
            playlist.tracks.filter { it.isOfflineAvailable }
        } else {
            playlist.tracks
        }
        if (playable.isNotEmpty()) {
            viewModelScope.launch { prefs.setShuffleEnabled(shuffle) }
            playbackManager.playTracks(playable, startIndex = 0, shuffle = shuffle)
        }
    }

    fun playQueueItem(index: Int) = playbackManager.playQueueItem(index)

    fun togglePlayPause() = playbackManager.togglePlayPause()

    fun skipNext() = playbackManager.skipNext()

    fun skipPrevious() = playbackManager.skipPrevious()

    fun seekTo(positionMs: Long) = playbackManager.seekTo(positionMs)

    fun toggleShuffle() {
        val next = !uiState.value.playback.shuffleEnabled
        viewModelScope.launch { prefs.setShuffleEnabled(next) }
        playbackManager.setShuffleEnabled(next)
    }

    fun cycleRepeatMode() {
        val next = when (uiState.value.playback.repeatMode) {
            RepeatModeOption.OFF -> RepeatModeOption.ALL
            RepeatModeOption.ALL -> RepeatModeOption.ONE
            RepeatModeOption.ONE -> RepeatModeOption.OFF
        }
        viewModelScope.launch { prefs.setRepeatMode(next) }
        playbackManager.setRepeatMode(next)
    }

    fun startSleepTimer(minutes: Int) = playbackManager.startSleepTimer(minutes)

    fun cancelSleepTimer() = playbackManager.cancelSleepTimer()

    fun updateSearchQuery(query: String) {
        searchQueryFlow.value = query
    }

    fun updateLibraryFilter(filter: LibraryFilter) {
        libraryFilterFlow.value = filter
    }

    fun toggleOfflineMode() {
        val next = !uiState.value.offlineModeOnly
        viewModelScope.launch {
            prefs.setOfflineModeOnly(next)
        }
    }

    fun setAutoSaveOffline(enabled: Boolean) {
        viewModelScope.launch {
            prefs.setAutoSaveOffline(enabled)
        }
    }

    fun setLanguage(language: AppLanguage) {
        viewModelScope.launch {
            prefs.setLanguage(language)
        }
    }

    fun importAudioUris(uris: List<Uri>) {
        if (uris.isEmpty()) return
        viewModelScope.launch {
            isImportingFlow.value = true
            val count = repository.importAudioUris(
                uris = uris,
                autoCacheOffline = uiState.value.autoSaveOffline
            )
            isImportingFlow.value = false
            refreshOfflineBytes()
            if (count > 0) {
                _events.emit(UiMessageEvent(R.string.import_success_format, formatInt = count))
            } else {
                _events.emit(UiMessageEvent(R.string.import_none_msg))
            }
        }
    }

    fun toggleTrackOffline(track: TrackEntity) {
        if (track.sourceType == TrackSourceType.BUNDLED) return
        viewModelScope.launch {
            if (track.isOfflineAvailable) {
                repository.removeTrackFromOfflineCache(track.id)
                _events.emit(UiMessageEvent(R.string.removed_offline_msg))
            } else {
                val ok = repository.saveTrackOffline(track.id)
                if (ok) {
                    _events.emit(UiMessageEvent(R.string.saved_offline_msg))
                }
            }
            refreshOfflineBytes()
        }
    }

    fun savePlaylistOffline(playlistId: Long) {
        viewModelScope.launch {
            repository.savePlaylistOffline(playlistId)
            refreshOfflineBytes()
            _events.emit(UiMessageEvent(R.string.playlist_cached_msg))
        }
    }

    fun clearOfflineCache() {
        viewModelScope.launch {
            repository.clearImportedOfflineCache()
            refreshOfflineBytes()
            _events.emit(UiMessageEvent(R.string.cache_cleared_msg))
        }
    }

    fun toggleFavorite(trackId: String) {
        viewModelScope.launch {
            repository.toggleFavorite(trackId)
        }
    }

    fun deleteImportedTrack(trackId: String) {
        viewModelScope.launch {
            repository.deleteImportedTrack(trackId)
            refreshOfflineBytes()
            _events.emit(UiMessageEvent(R.string.track_deleted_msg))
        }
    }

    fun createPlaylist(
        name: String,
        description: String,
        iconIndex: Int,
        colorIndex: Int,
        initialTrackId: String? = null
    ) {
        if (name.isBlank()) return
        viewModelScope.launch {
            val id = repository.createPlaylist(name, description, iconIndex, colorIndex)
            if (initialTrackId != null) {
                repository.addTrackToPlaylist(id, initialTrackId)
            }
        }
    }

    fun updatePlaylist(playlist: PlaylistEntity) {
        if (playlist.name.isBlank()) return
        viewModelScope.launch {
            repository.updatePlaylist(playlist)
        }
    }

    fun deletePlaylist(playlistId: Long) {
        viewModelScope.launch {
            repository.deletePlaylist(playlistId)
        }
    }

    fun addTrackToPlaylist(playlist: PlaylistWithTracks, trackId: String) {
        viewModelScope.launch {
            repository.addTrackToPlaylist(playlist.playlist.id, trackId)
            _events.emit(UiMessageEvent(R.string.added_to_playlist_msg, formatArg = playlist.playlist.name))
        }
    }

    fun removeTrackFromPlaylist(playlistId: Long, trackId: String) {
        viewModelScope.launch {
            repository.removeTrackFromPlaylist(playlistId, trackId)
        }
    }

    fun moveTrackInPlaylist(playlistId: Long, fromIndex: Int, toIndex: Int) {
        viewModelScope.launch {
            repository.moveTrackInPlaylist(playlistId, fromIndex, toIndex)
        }
    }
}
