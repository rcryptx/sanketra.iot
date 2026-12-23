package com.sanketra.app.data.history

/** Pure history retention policy, independent of Android storage APIs. */
internal object EmergencyHistoryPolicy {
    const val MAX_EVENTS = 50

    fun append(existing: List<EmergencyEvent>, event: EmergencyEvent): List<EmergencyEvent> =
        (existing + event).sortedByDescending { it.timestamp }.take(MAX_EVENTS)
}
