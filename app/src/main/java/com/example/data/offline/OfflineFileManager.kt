package com.example.data.offline

import android.content.Context
import android.media.MediaMetadataRetriever
import android.net.Uri
import android.provider.OpenableColumns
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

data class ExtractedAudioMetadata(
    val title: String,
    val artist: String,
    val album: String,
    val durationMs: Long,
    val fileSizeBytes: Long,
    val coverArtPath: String?
)

class OfflineFileManager(private val context: Context) {

    private val offlineDir: File
        get() = File(context.filesDir, "offline_tracks").apply { mkdirs() }

    private val artDir: File
        get() = File(context.filesDir, "cover_art").apply { mkdirs() }

    suspend fun extractMetadata(uri: Uri, trackId: String): ExtractedAudioMetadata =
        withContext(Dispatchers.IO) {
            var displayName: String? = null
            var fileSize = 0L

            runCatching {
                context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
                    if (cursor.moveToFirst()) {
                        val nameIdx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                        val sizeIdx = cursor.getColumnIndex(OpenableColumns.SIZE)
                        if (nameIdx >= 0) displayName = cursor.getString(nameIdx)
                        if (sizeIdx >= 0) fileSize = cursor.getLong(sizeIdx)
                    }
                }
            }

            var title: String? = null
            var artist: String? = null
            var album: String? = null
            var durationMs = 0L
            var coverPath: String? = null

            val retriever = MediaMetadataRetriever()
            try {
                retriever.setDataSource(context, uri)
                title = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_TITLE)
                artist = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_ARTIST)
                    ?: retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_ALBUMARTIST)
                album = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_ALBUM)
                durationMs = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)
                    ?.toLongOrNull() ?: 0L

                val embedded = retriever.embeddedPicture
                if (embedded != null && embedded.isNotEmpty()) {
                    val artFile = File(artDir, "$trackId.jpg")
                    FileOutputStream(artFile).use { it.write(embedded) }
                    coverPath = artFile.absolutePath
                }
            } catch (_: Exception) {
                // Fallback to filename metadata when MediaMetadataRetriever fails on partial formats
            } finally {
                runCatching { retriever.release() }
            }

            val fallbackTitle = displayName
                ?.substringBeforeLast('.')
                ?.replace('_', ' ')
                ?.takeIf { it.isNotBlank() }
                ?: "Audio Track"

            ExtractedAudioMetadata(
                title = title?.takeIf { it.isNotBlank() } ?: fallbackTitle,
                artist = artist?.takeIf { it.isNotBlank() } ?: "Local Artist",
                album = album?.takeIf { it.isNotBlank() } ?: "Device Library",
                durationMs = durationMs.coerceAtLeast(0L),
                fileSizeBytes = fileSize,
                coverArtPath = coverPath
            )
        }

    suspend fun cacheUriToOfflineFile(uri: Uri, trackId: String): Pair<String, Long>? =
        withContext(Dispatchers.IO) {
            runCatching {
                val mime = context.contentResolver.getType(uri).orEmpty()
                val ext = when {
                    mime.contains("mpeg") || mime.contains("mp3") -> "mp3"
                    mime.contains("wav") -> "wav"
                    mime.contains("ogg") -> "ogg"
                    mime.contains("flac") -> "flac"
                    mime.contains("mp4") || mime.contains("m4a") || mime.contains("aac") -> "m4a"
                    else -> "audio"
                }
                val targetFile = File(offlineDir, "$trackId.$ext")
                context.contentResolver.openInputStream(uri)?.use { input ->
                    FileOutputStream(targetFile).use { output ->
                        input.copyTo(output, bufferSize = 16 * 1024)
                    }
                } ?: return@runCatching null

                if (targetFile.exists() && targetFile.length() > 0L) {
                    targetFile.absolutePath to targetFile.length()
                } else {
                    targetFile.delete()
                    null
                }
            }.getOrNull()
        }

    suspend fun deleteOfflineFile(path: String?) = withContext(Dispatchers.IO) {
        if (!path.isNullOrBlank()) {
            runCatching { File(path).delete() }
        }
    }

    suspend fun deleteCoverArt(path: String?) = withContext(Dispatchers.IO) {
        if (!path.isNullOrBlank()) {
            runCatching { File(path).delete() }
        }
    }

    suspend fun clearAllOfflineTracks() = withContext(Dispatchers.IO) {
        offlineDir.listFiles()?.forEach { file ->
            runCatching { file.delete() }
        }
    }

    fun calculateTotalOfflineBytes(): Long {
        return offlineDir.listFiles()?.sumOf { it.length() } ?: 0L
    }
}
