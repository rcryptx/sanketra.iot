package com.sanketra.app.ui.screens.home

import com.sanketra.app.model.CapabilityItem

/**
 * UI state for the initial SANKETRA Home screen.
 */
data class HomeUiState(
    val projectName: String,
    val tagline: String,
    val currentPhaseLabel: String,
    val prototypeNotice: String,
    val highlights: List<CapabilityItem>
)
