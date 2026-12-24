package com.sanketra.app.ui.screens.sos

import com.sanketra.app.data.history.EmergencyEvent

enum class SosStage { IDLE, COUNTDOWN, TRIGGERED }

data class SosUiState(
    val stage: SosStage = SosStage.IDLE,
    val secondsRemaining: Int = 5,
    val isLocating: Boolean = false,
    val latitude: Double? = null,
    val longitude: Double? = null,
    val accuracyMeters: Float? = null,
    val locationCapturedAtMillis: Long? = null,
    val locationMessage: String = "Location has not been requested",
    val history: List<EmergencyEvent> = emptyList(),
    val historyError: String? = null,
    val isHistoryReady: Boolean = false
)
