package com.sanketra.app.data.history

import android.content.Context
import androidx.core.content.edit
import org.json.JSONArray
import org.json.JSONObject
import java.text.DateFormat
import java.util.Date

data class EmergencyEvent(
    val timestamp: Long,
    val latitude: Double?,
    val longitude: Double?
) {
    val formattedTime: String get() = DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT).format(Date(timestamp))
}

class EmergencyHistoryRepository(context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences("sanketra_emergency_history", Context.MODE_PRIVATE)

    fun getEvents(): List<EmergencyEvent> {
        val stored = prefs.getString("events", "[]") ?: "[]"
        return runCatching {
            val json = JSONArray(stored)
            (0 until json.length()).map { index ->
                val item = json.getJSONObject(index)
                EmergencyEvent(
                    timestamp = item.getLong("timestamp"),
                    latitude = if (item.isNull("latitude")) null else item.getDouble("latitude"),
                    longitude = if (item.isNull("longitude")) null else item.getDouble("longitude")
                )
            }.sortedByDescending { it.timestamp }
        }.getOrDefault(emptyList())
    }

    fun addEvent(latitude: Double?, longitude: Double?): List<EmergencyEvent> {
        val events = EmergencyHistoryPolicy.append(getEvents(), EmergencyEvent(System.currentTimeMillis(), latitude, longitude))
        val json = JSONArray()
        events.forEach { event ->
            json.put(JSONObject().put("timestamp", event.timestamp)
                .put("latitude", event.latitude ?: JSONObject.NULL)
                .put("longitude", event.longitude ?: JSONObject.NULL))
        }
        prefs.edit { putString("events", json.toString()) }
        return events
    }
}
