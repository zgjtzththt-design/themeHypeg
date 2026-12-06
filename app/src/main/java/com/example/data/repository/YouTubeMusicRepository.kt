package com.example.data.repository

import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.schabi.newpipe.extractor.NewPipe
import org.schabi.newpipe.extractor.ServiceList
import org.schabi.newpipe.extractor.downloader.Downloader
import org.schabi.newpipe.extractor.downloader.Response
import org.schabi.newpipe.extractor.stream.StreamInfoItem
import java.io.IOException
import java.util.concurrent.TimeUnit

data class YouTubeSong(
    val title: String,
    val uploader: String,
    val thumbnailUrl: String,
    val url: String,
    val duration: Long = 0L
)

class OkHttpNewPipeDownloader(private val client: OkHttpClient) : Downloader() {
    @Throws(IOException::class)
    override fun execute(request: org.schabi.newpipe.extractor.downloader.Request): Response {
        val httpMethod = request.httpMethod()
        val url = request.url()
        val headers = request.headers()
        val dataToSend = request.dataToSend()

        val okRequestBuilder = Request.Builder().url(url)
        for ((key, valueList) in headers) {
            for (value in valueList) {
                okRequestBuilder.addHeader(key, value)
            }
        }

        val requestBody = when (httpMethod) {
            "POST" -> dataToSend?.let { it.toRequestBody(null, 0, it.size) } ?: byteArrayOf().toRequestBody(null, 0, 0)
            else -> null
        }
        okRequestBuilder.method(httpMethod, requestBody)

        val okResponse = client.newCall(okRequestBuilder.build()).execute()
        val body = okResponse.body?.string() ?: ""
        val responseHeaders = okResponse.headers.toMultimap()
        val responseUrl = okResponse.request.url.toString()
        val responseCode = okResponse.code

        return Response(responseCode, okResponse.message, responseHeaders, body, responseUrl)
    }
}

class YouTubeMusicRepository {
    private val okHttpClient = OkHttpClient.Builder()
        .connectTimeout(20, TimeUnit.SECONDS)
        .readTimeout(20, TimeUnit.SECONDS)
        .build()

    init {
        try {
            if (NewPipe.getDownloader() == null) {
                NewPipe.init(OkHttpNewPipeDownloader(okHttpClient))
            }
        } catch (e: Exception) {
            Log.e("YouTubeMusicRepository", "Failed to init NewPipe", e)
        }
    }

    suspend fun searchSongs(query: String): List<YouTubeSong> = withContext(Dispatchers.IO) {
        val trimmed = query.trim()
        if (trimmed.isEmpty()) return@withContext emptyList()

        val youtubeService = ServiceList.YouTube

        // 1. Primary: Use YouTube Music Songs filter via NewPipeExtractor
        val musicSongResults = runCatching {
            val extractor = youtubeService.getSearchExtractor(trimmed, listOf("music_songs"), "")
            extractor.fetchPage()
            extractAndFilterStreams(extractor.initialPage.items)
        }.getOrNull()

        if (!musicSongResults.isNullOrEmpty()) {
            return@withContext musicSongResults
        }

        // 2. Fallback: Append "song audio" and filter duration & Shorts
        runCatching {
            val fallbackQuery = if (!trimmed.contains("song", ignoreCase = true) && !trimmed.contains("audio", ignoreCase = true)) {
                "$trimmed song audio"
            } else {
                trimmed
            }
            val fallbackExtractor = youtubeService.getSearchExtractor(fallbackQuery)
            fallbackExtractor.fetchPage()
            extractAndFilterStreams(fallbackExtractor.initialPage.items)
        }.getOrElse { e ->
            Log.e("YouTubeMusicRepository", "Search error for query: $query", e)
            emptyList()
        }
    }

    private fun extractAndFilterStreams(items: List<Any>): List<YouTubeSong> {
        return items.mapNotNull { item ->
            try {
                // Ignore channels, playlists, and non-stream items
                if (item !is StreamInfoItem) return@mapNotNull null

                // Exclude YouTube Shorts
                if (item.isShortFormContent) return@mapNotNull null

                val durationSec = item.duration
                // Exclude clips shorter than 60 seconds (Shorts) and clips longer than 10 minutes (600s)
                if (durationSec in 1 until 60 || durationSec > 600) {
                    return@mapNotNull null
                }

                val thumb = item.thumbnails.firstOrNull()?.url ?: ""
                YouTubeSong(
                    title = item.name ?: "Unknown Title",
                    uploader = item.uploaderName ?: "Unknown Artist",
                    thumbnailUrl = thumb,
                    url = item.url ?: "",
                    duration = durationSec
                )
            } catch (e: Exception) {
                null
            }
        }
    }

    suspend fun getAudioStreamUrl(videoUrl: String): String? = withContext(Dispatchers.IO) {
        try {
            val youtubeService = ServiceList.YouTube
            val streamExtractor = youtubeService.getStreamExtractor(videoUrl)
            streamExtractor.fetchPage()

            val audioStreams = streamExtractor.audioStreams
            if (!audioStreams.isNullOrEmpty()) {
                val bestAudio = audioStreams.maxByOrNull { it.averageBitrate } ?: audioStreams.first()
                bestAudio.content ?: bestAudio.url
            } else {
                val videoStreams = streamExtractor.videoStreams
                videoStreams.firstOrNull { !it.isVideoOnly }?.let { it.content ?: it.url }
            }
        } catch (e: Exception) {
            Log.e("YouTubeMusicRepository", "Error getting audio stream for: $videoUrl", e)
            null
        }
    }
}
