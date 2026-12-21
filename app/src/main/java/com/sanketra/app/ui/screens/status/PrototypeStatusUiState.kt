package com.sanketra.app.ui.screens.status

import com.sanketra.app.model.CapabilityItem

/**
 * UI state for the read-only Hardware & Roadmap screen.
 */
data class PrototypeStatusUiState(
    val hardwareItems: List<CapabilityItem>,
    val plannedItems: List<CapabilityItem>
)
