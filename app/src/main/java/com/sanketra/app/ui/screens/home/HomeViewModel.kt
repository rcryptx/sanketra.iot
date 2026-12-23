package com.sanketra.app.ui.screens.home

import androidx.lifecycle.ViewModel
import com.sanketra.app.model.CapabilityItem
import com.sanketra.app.model.ImplementationStatus
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/** Provides factual project status for the Home screen. */
class HomeViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(
        HomeUiState(
            projectName = "SANKETRA",
            tagline = "Wearable-Based Personal Safety and Emergency Alert System",
            currentPhaseLabel = "Phase 2 - Manual SOS + Phone GPS",
            prototypeNotice = "Manual SOS countdown, on-demand phone GPS, and local event history are implemented. " +
                "Remote alert delivery, BLE pairing, trusted groups, and backend services are not implemented. " +
                "Do not rely on this prototype for emergency response.",
            highlights = listOf(
                CapabilityItem(
                    title = "Android App Foundation",
                    description = "Kotlin, Jetpack Compose, Material 3, MVVM structure, and navigation.",
                    status = ImplementationStatus.FOUNDATION_READY
                ),
                CapabilityItem(
                    title = "Manual SOS + Local History",
                    description = "Five-second cancelable SOS countdown and on-device event history.",
                    status = ImplementationStatus.FOUNDATION_READY
                ),
                CapabilityItem(
                    title = "Phone GPS Location",
                    description = "On-demand phone location capture with runtime permission and provider error handling.",
                    status = ImplementationStatus.FOUNDATION_READY
                ),
                CapabilityItem(
                    title = "BLE & Remote Alerts",
                    description = "Wearable connectivity, trusted groups, backend services, and remote alert delivery remain planned.",
                    status = ImplementationStatus.PLANNED
                )
            )
        )
    )
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()
}
