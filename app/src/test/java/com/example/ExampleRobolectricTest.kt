package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.PixelBeatDatabase
import com.example.data.model.AppLanguage
import com.example.data.model.TrackSourceType
import com.example.data.offline.OfflineFileManager
import com.example.data.repository.MusicRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    private lateinit var context: Context
    private lateinit var db: PixelBeatDatabase
    private lateinit var repository: MusicRepository

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
        db = Room.inMemoryDatabaseBuilder(context, PixelBeatDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        repository = MusicRepository(
            context = context,
            dao = db.musicDao(),
            offlineFileManager = OfflineFileManager(context)
        )
    }

    @After
    fun tearDown() {
        db.close()
    }

    @Test
    fun `read app name from context`() {
        val appName = context.getString(R.string.app_name)
        assertEquals("PixelBeat", appName)
    }

    @Test
    fun `seeding creates bundled offline tracks and starter playlists`() = runTest {
        repository.seedInitialLibraryIfNeeded()

        val tracks = repository.allTracks.first()
        assertEquals(5, tracks.size)
        assertTrue(tracks.all { it.sourceType == TrackSourceType.BUNDLED && it.isOfflineAvailable })

        val playlists = repository.playlistsWithTracks.first()
        assertEquals(2, playlists.size)
        assertTrue(playlists.all { it.tracks.isNotEmpty() })
    }

    @Test
    fun `custom playlist creation adding and reordering tracks works`() = runTest {
        repository.seedInitialLibraryIfNeeded()
        val tracks = repository.allTracks.first()
        val playlistId = repository.createPlaylist(
            name = "My Pixel Mix",
            description = "Test mix",
            pixelIconIndex = 2,
            colorIndex = 1
        )

        repository.addTrackToPlaylist(playlistId, tracks[0].id)
        repository.addTrackToPlaylist(playlistId, tracks[1].id)
        repository.moveTrackInPlaylist(playlistId, 0, 1)

        val updated = repository.playlistsWithTracks.first().first { it.playlist.id == playlistId }
        assertEquals(2, updated.tracks.size)
        assertEquals(tracks[1].id, updated.tracks[0].id)
        assertEquals(tracks[0].id, updated.tracks[1].id)
    }

    @Test
    fun `multi language configuration maps RTL correctly`() {
        assertTrue(AppLanguage.fromCode("ar").isRtl)
        assertEquals(false, AppLanguage.fromCode("en").isRtl)
        assertEquals(false, AppLanguage.fromCode("fr").isRtl)
        assertEquals(false, AppLanguage.fromCode("es").isRtl)
    }

    @Test
    fun `main activity launches and renders without missing composition locals`() {
        val app = ApplicationProvider.getApplicationContext<android.app.Application>()
        val componentName = android.content.ComponentName(app, com.example.playback.PixelPlaybackService::class.java)
        org.robolectric.Shadows.shadowOf(app)
            .setComponentNameAndServiceForBindService(componentName, android.os.Binder())

        val controller = org.robolectric.Robolectric.buildActivity(MainActivity::class.java).setup()
        val activity = controller.get()
        assertTrue(activity != null)
        controller.pause().stop().destroy()
    }
}
