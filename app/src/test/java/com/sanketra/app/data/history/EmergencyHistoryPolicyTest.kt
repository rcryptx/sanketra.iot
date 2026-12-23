package com.sanketra.app.data.history

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class EmergencyHistoryPolicyTest {
    @Test fun newEventsAreSortedNewestFirst() {
        val older = EmergencyEvent(100L, null, null)
        val newer = EmergencyEvent(300L, 28.0, 77.0)
        val middle = EmergencyEvent(200L, null, null)
        assertEquals(listOf(newer, middle, older), EmergencyHistoryPolicy.append(listOf(older, middle), newer))
    }

    @Test fun historyIsCappedAtFiftyEntries() {
        val existing = (1L..50L).map { EmergencyEvent(it, null, null) }
        val result = EmergencyHistoryPolicy.append(existing, EmergencyEvent(51L, null, null))
        assertEquals(50, result.size)
        assertEquals(51L, result.first().timestamp)
        assertEquals(2L, result.last().timestamp)
    }

    @Test fun eventsCanBeRecordedWithoutLocation() {
        val event = EmergencyEvent(123L, null, null)
        val result = EmergencyHistoryPolicy.append(emptyList(), event)
        assertEquals(1, result.size)
        assertNull(result.single().latitude)
        assertNull(result.single().longitude)
    }
}
