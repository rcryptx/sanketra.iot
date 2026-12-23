package com.sanketra.app.ui.screens.status

import androidx.lifecycle.ViewModel
import com.sanketra.app.model.CapabilityItem
import com.sanketra.app.model.ImplementationStatus
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/** Supplies factual hardware details and remaining planned capabilities. */
class PrototypeStatusViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(
        PrototypeStatusUiState(
            hardwareItems = listOf(
                CapabilityItem(
                    title = "ESP32-C3 + MPU6050",
                    description = "Target wearable uses the ESP32-C3 with an MPU6050 motion sensor for deterministic gesture detection.",
                    status = ImplementationStatus.PROTOTYPE_SCOPE
                ),
                CapabilityItem(
                    title = "Manual SOS Button",
                    description = "Physical wearable trigger is part of the planned hardware prototype.",
                    status = ImplementationStatus.PROTOTYPE_SCOPE
                ),
                CapabilityItem(
                    title = "Offline Buzzer & LED Feedback",
                    description = "Local audible and visual feedback designed to work without internet connectivity.",
                    status = ImplementationStatus.PROTOTYPE_SCOPE
                )
            ),
            plannedItems = listOf(
                CapabilityItem(
                    title = "BLE Wearable Connectivity",
                    description = "Bluetooth Low Energy communication between the ESP32-C3 wearable and Android app is not implemented yet.",
                    status = ImplementationStatus.PLANNED
                ),
                CapabilityItem(
                    title = "Backend, Trusted Groups & Remote Alerts",
                    description = "Authentication, trusted groups, backend APIs, and remote SOS delivery are not implemented.",
                    status = ImplementationStatus.PLANNED
                ),
                CapabilityItem(
                    title = "Emergency-Service Integration",
                    description = "The prototype does not contact emergency services or place emergency calls automatically.",
                    status = ImplementationStatus.PLANNED
                )
            )
        )
    )
    val uiState: StateFlow<PrototypeStatusUiState> = _uiState.asStateFlow()
}
