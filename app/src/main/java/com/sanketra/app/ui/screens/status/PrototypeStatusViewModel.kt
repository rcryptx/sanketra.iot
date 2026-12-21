package com.sanketra.app.ui.screens.status

import androidx.lifecycle.ViewModel
import com.sanketra.app.model.CapabilityItem
import com.sanketra.app.model.ImplementationStatus
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Supplies factual hardware prototype details and planned future capabilities.
 */
class PrototypeStatusViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(
        PrototypeStatusUiState(
            hardwareItems = listOf(
                CapabilityItem(
                    title = "ESP32-C3 + MPU6050",
                    description = "First hardware prototype pairs the ESP32-C3 microcontroller " +
                        "with an MPU6050 motion sensor for calibrated, deterministic " +
                        "rule-based gesture detection.",
                    status = ImplementationStatus.PROTOTYPE_SCOPE
                ),
                CapabilityItem(
                    title = "Manual SOS Button",
                    description = "Physical trigger on the wearable designed to initiate " +
                        "local emergency feedback directly.",
                    status = ImplementationStatus.PROTOTYPE_SCOPE
                ),
                CapabilityItem(
                    title = "Offline Buzzer & LED Feedback",
                    description = "Local audible and visual feedback on the wearable does " +
                        "not depend on internet connectivity.",
                    status = ImplementationStatus.PROTOTYPE_SCOPE
                )
            ),
            plannedItems = listOf(
                CapabilityItem(
                    title = "BLE Wearable Connectivity",
                    description = "Bluetooth Low Energy link between the ESP32-C3 wearable " +
                        "and this Android app is planned, not yet implemented.",
                    status = ImplementationStatus.PLANNED
                ),
                CapabilityItem(
                    title = "Phone GPS Location",
                    description = "Acquiring location coordinates from the phone is planned " +
                        "for a later phase. No GPS reads are performed currently.",
                    status = ImplementationStatus.PLANNED
                ),
                CapabilityItem(
                    title = "Backend, Trusted Groups & Remote Alerts",
                    description = "Authentication, trusted contact groups, backend APIs, " +
                        "and remote SOS delivery are not built yet.",
                    status = ImplementationStatus.PLANNED
                )
            )
        )
    )

    val uiState: StateFlow<PrototypeStatusUiState> = _uiState.asStateFlow()
}
