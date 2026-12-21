package com.sanketra.app.ui.screens.home

import androidx.lifecycle.ViewModel
import com.sanketra.app.model.CapabilityItem
import com.sanketra.app.model.ImplementationStatus
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Provides honest, read-only project status data for the Phase 1 Home screen.
 */
class HomeViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(
        HomeUiState(
            projectName = "SANKETRA",
            tagline = "Wearable-Based Personal Safety and Emergency Alert System",
            currentPhaseLabel = "Phase 1 · Project Foundation",
            prototypeNotice = "Early prototype build. Remote SOS alert delivery, BLE pairing, " +
                "phone GPS, trusted groups, and backend services are not implemented yet. " +
                "Do not rely on this build for emergency alerts.",
            highlights = listOf(
                CapabilityItem(
                    title = "Android App Foundation",
                    description = "Kotlin, Jetpack Compose, Material 3 (dark mode default), " +
                        "MVVM structure, and navigation baseline are set up.",
                    status = ImplementationStatus.FOUNDATION_READY
                ),
                CapabilityItem(
                    title = "Hardware Prototype Target",
                    description = "ESP32-C3, MPU6050, manual SOS button, buzzer, and LED. " +
                        "Local buzzer and LED feedback operate without internet access.",
                    status = ImplementationStatus.PROTOTYPE_SCOPE
                ),
                CapabilityItem(
                    title = "BLE, GPS & Remote Alerts",
                    description = "Wearable connectivity, phone GPS location, trusted groups, " +
                        "and alert delivery are planned for future phases.",
                    status = ImplementationStatus.PLANNED
                )
            )
        )
    )

    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()
}
