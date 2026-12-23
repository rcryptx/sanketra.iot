package com.sanketra.app.ui.screens.sos

import com.sanketra.app.data.history.EmergencyEvent
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SosCountdownRulesTest {
    @Test fun countdownStartsOnlyFromIdle() {
        assertTrue(SosCountdownRules.canStart(SosStage.IDLE))
        assertFalse(SosCountdownRules.canStart(SosStage.COUNTDOWN))
        assertFalse(SosCountdownRules.canStart(SosStage.TRIGGERED))
    }

    @Test fun countdownTicksToZeroAndNeverBelowZero() {
        assertEquals(4, SosCountdownRules.tick(5))
        assertEquals(1, SosCountdownRules.tick(2))
        assertEquals(0, SosCountdownRules.tick(1))
        assertEquals(0, SosCountdownRules.tick(0))
    }

    @Test fun locationIsFreshForAtMostTwoMinutes() {
        val now = 200_000L
        assertTrue(SosCountdownRules.hasFreshLocation(now - 120_000L, now))
        assertFalse(SosCountdownRules.hasFreshLocation(now - 120_001L, now))
        assertFalse(SosCountdownRules.hasFreshLocation(now + 1L, now))
        assertFalse(SosCountdownRules.hasFreshLocation(null, now))
    }

    @Test fun cancellationResetsStageButPreservesExistingData() {
        val event = EmergencyEvent(123L, 28.0, 77.0)
        val current = SosUiState(
            stage = SosStage.COUNTDOWN,
            secondsRemaining = 3,
            latitude = 28.0,
            longitude = 77.0,
            locationMessage = "Location captured from this phone",
            history = listOf(event)
        )
        val cancelled = SosCountdownRules.cancel(current)
        assertEquals(SosStage.IDLE, cancelled.stage)
        assertEquals(5, cancelled.secondsRemaining)
        assertEquals(current.latitude, cancelled.latitude)
        assertEquals(current.longitude, cancelled.longitude)
        assertEquals(current.locationMessage, cancelled.locationMessage)
        assertEquals(listOf(event), cancelled.history)
    }
}
