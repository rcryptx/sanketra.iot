package com.sanketra.app

import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.sanketra.app.data.history.EmergencyHistoryRepository
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class SosFlowInstrumentedTest {
    private val context get() = InstrumentationRegistry.getInstrumentation().targetContext

    @Test
    fun emergencyHistoryPersistsAcrossRepositoryRecreation() {
        context.getSharedPreferences("sanketra_emergency_history", android.content.Context.MODE_PRIVATE)
            .edit().clear().commit()

        val firstRepository = EmergencyHistoryRepository(context)
        val saved = firstRepository.addEvent(28.6139, 77.2090)
        assertEquals(1, saved.size)
        assertEquals(28.6139, saved.first().latitude!!, 0.000001)
        assertEquals(77.2090, saved.first().longitude!!, 0.000001)

        val recreatedRepository = EmergencyHistoryRepository(context)
        val restored = recreatedRepository.getEvents()
        assertEquals(1, restored.size)
        assertEquals(saved.first().timestamp, restored.first().timestamp)
        assertEquals(saved.first().latitude!!, restored.first().latitude!!, 0.000001)
        assertEquals(saved.first().longitude!!, restored.first().longitude!!, 0.000001)
    }

    @Test
    fun emergencyHistoryHandlesMissingCoordinatesAndRetainsLatestFiftyEvents() {
        context.getSharedPreferences("sanketra_emergency_history", android.content.Context.MODE_PRIVATE)
            .edit().clear().commit()
        val repository = EmergencyHistoryRepository(context)

        repeat(55) { repository.addEvent(null, null) }

        val events = repository.getEvents()
        assertEquals(50, events.size)
        assertTrue(events.all { it.latitude == null && it.longitude == null })
        assertTrue(events.zipWithNext().all { (newer, older) -> newer.timestamp >= older.timestamp })
    }
}
