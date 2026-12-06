package com.example.data.model

import com.example.data.local.PlaylistEntity
import com.example.data.local.TrackEntity

enum class TrackSourceType {
    BUNDLED,
    IMPORTED
}

enum class AppLanguage(
    val code: String,
    val nativeName: String,
    val isRtl: Boolean
) {
    ARABIC("ar", "العربية", true),
    ENGLISH("en", "English", false),
    FRENCH("fr", "Français", false),
    SPANISH("es", "Español", false);

    companion object {
        fun fromCode(code: String): AppLanguage =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: ARABIC
    }
}

enum class RepeatModeOption {
    OFF,
    ALL,
    ONE
}

enum class LibraryFilter {
    ALL,
    OFFLINE,
    IMPORTED,
    FAVORITES
}

data class PlaylistWithTracks(
    val playlist: PlaylistEntity,
    val tracks: List<TrackEntity>
) {
    val totalDurationMs: Long
        get() = tracks.sumOf { it.durationMs }

    val allOfflineReady: Boolean
        get() = tracks.isNotEmpty() && tracks.all { it.isOfflineAvailable }
}
