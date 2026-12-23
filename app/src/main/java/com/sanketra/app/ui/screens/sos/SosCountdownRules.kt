package com.sanketra.app.ui.screens.sos

/** Pure countdown and location-freshness rules, independent of Android APIs. */
internal object SosCountdownRules {
    const val LOCATION_MAX_AGE_MS = 120_000L

    fun canStart(stage: SosStage): Boolean = stage == SosStage.IDLE

    fun tick(secondsRemaining: Int): Int = (secondsRemaining - 1).coerceAtLeast(0)

    fun hasFreshLocation(capturedAtMillis: Long?, nowMillis: Long): Boolean =
        capturedAtMillis != null && nowMillis >= capturedAtMillis &&
            nowMillis - capturedAtMillis <= LOCATION_MAX_AGE_MS

    fun cancel(state: SosUiState): SosUiState =
        state.copy(stage = SosStage.IDLE, secondsRemaining = 5)
}
