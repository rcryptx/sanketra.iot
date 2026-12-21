package com.sanketra.app.model

/**
 * Represents the truthful implementation status of a SANKETRA capability.
 */
enum class ImplementationStatus(val label: String) {
    FOUNDATION_READY("Phase 1 ready"),
    PROTOTYPE_SCOPE("Prototype hardware"),
    PLANNED("Planned · Not implemented")
}

/**
 * Read-only model describing a system module or planned capability.
 */
data class CapabilityItem(
    val title: String,
    val description: String,
    val status: ImplementationStatus
)
