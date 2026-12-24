package com.sanketra.app

import android.content.Context
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.sanketra.app.data.history.EmergencyHistoryRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.json.JSONArray
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class SosFlowInstrumentedTest {
    private val context get() = InstrumentationRegistry.getInstrumentation().targetContext
    private fun repository() = EmergencyHistoryRepository(context)

    private fun clearLegacyAndRoom(repository: EmergencyHistoryRepository) = runBlocking {
        context.getSharedPreferences("sanketra_emergency_history", Context.MODE_PRIVATE)
            .edit().clear().commit()
        repository.clearHistory()
    }

    @Test
    fun emergencyHistoryPersistsAcrossRepositoryRecreationWithLocationQualityMetadata() = runBlocking {
        val firstRepository = repository()
        clearLegacyAndRoom(firstRepository)
        firstRepository.migrateLegacyIfNeeded()
        val measuredAt = System.currentTimeMillis()
        val saved = firstRepository.addEvent(28.6139, 77.2090, measuredAt, 18f)
        assertEquals(1, saved.size)
        assertEquals(28.6139, saved.first().latitude!!, 0.000001)
        assertEquals(77.2090, saved.first().longitude!!, 0.000001)

        val restored = repository().observeEvents().first()
        assertEquals(1, restored.size)
        assertEquals(saved.first().timestamp, restored.first().timestamp)
        assertEquals(measuredAt, restored.first().locationCapturedAtMillis)
        assertEquals(18f, restored.first().accuracyMeters!!, 0.001f)
    }

    @Test
    fun emergencyHistoryHandlesMissingCoordinatesAndRetainsLatestFiftyEvents() = runBlocking {
        val repository = repository()
        clearLegacyAndRoom(repository)
        repository.migrateLegacyIfNeeded()
        repeat(55) { repository.addEvent(null, null) }
        val events = repository.observeEvents().first()
        assertEquals(50, events.size)
        assertTrue(events.all { it.latitude == null && it.longitude == null })
        assertTrue(events.zipWithNext().all { (newer, older) -> newer.timestamp > older.timestamp })
    }

    @Test
    fun legacySharedPreferencesHistoryMigratesOnceAndSkipsOnlyMalformedEntries() = runBlocking {
        val repository = repository()
        clearLegacyAndRoom(repository)
        val valid = JSONObject().put("timestamp", 123456789L)
            .put("latitude", 28.6).put("longitude", JSONObject.NULL)
        val malformed = JSONObject().put("timestamp", "not-a-timestamp")
        context.getSharedPreferences("sanketra_emergency_history", Context.MODE_PRIVATE)
            .edit().putString("events", JSONArray().put(valid).put(malformed).toString()).commit()

        repository.migrateLegacyIfNeeded()
        val migrated = repository.observeEvents().first()
        assertEquals(1, migrated.size)
        assertEquals(123456789L, migrated.single().timestamp)
        assertEquals(28.6, migrated.single().latitude!!, 0.000001)
        assertEquals(null, migrated.single().longitude)

        repository.addEvent(null, null)
        repository.migrateLegacyIfNeeded()
        assertEquals(2, repository.observeEvents().first().size)
    }

    @Test
    fun malformedLegacyDocumentIsBackedUpAndMigrationFailsClosed() = runBlocking {
        val repository = repository()
        clearLegacyAndRoom(repository)
        val raw = "{not-valid-json"
        val prefs = context.getSharedPreferences("sanketra_emergency_history", Context.MODE_PRIVATE)
        prefs.edit().putString("events", raw).commit()

        var failed = false
        try {
            repository.migrateLegacyIfNeeded()
        } catch (_: IllegalStateException) {
            failed = true
        }
        assertTrue(failed)
        assertEquals(raw, prefs.getString("events_corrupt_backup", null))
        assertTrue(repository.observeEvents().first().isEmpty())
    }
}
