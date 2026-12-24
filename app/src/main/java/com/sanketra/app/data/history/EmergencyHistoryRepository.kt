package com.sanketra.app.data.history

import android.content.Context
import androidx.core.content.edit
import androidx.room.withTransaction
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import java.text.DateFormat
import java.util.Date

data class EmergencyEvent(
    val timestamp: Long,
    val latitude: Double?,
    val longitude: Double?,
    val locationCapturedAtMillis: Long? = null,
    val accuracyMeters: Float? = null
) {
    val formattedTime: String get() = DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT).format(Date(timestamp))
}

/** Room-backed local history. Legacy SharedPreferences events are migrated once, without deleting the source. */
class EmergencyHistoryRepository(context: Context) {
    private val appContext = context.applicationContext
    private val database = SanketraDatabase.getInstance(appContext)
    private val dao = database.emergencyEventDao()
    private val legacyPrefs = appContext.getSharedPreferences("sanketra_emergency_history", Context.MODE_PRIVATE)

    fun observeEvents(): Flow<List<EmergencyEvent>> = dao.observeEvents().map { rows -> rows.map(::toModel) }

    suspend fun migrateLegacyIfNeeded() {
        if (legacyPrefs.getBoolean(KEY_MIGRATED, false)) return
        val stored = legacyPrefs.getString("events", "[]") ?: "[]"
        val parsed = try {
            val array = JSONArray(stored)
            (0 until array.length()).mapNotNull { index ->
                runCatching {
                    val item = array.getJSONObject(index)
                    EmergencyEventEntity(
                        timestamp = item.getLong("timestamp"),
                        latitude = if (item.isNull("latitude")) null else item.getDouble("latitude"),
                        longitude = if (item.isNull("longitude")) null else item.getDouble("longitude"),
                        locationCapturedAtMillis = null,
                        accuracyMeters = null
                    )
                }.getOrNull()
            }.sortedByDescending { it.timestamp }.take(EmergencyHistoryPolicy.MAX_EVENTS)
        } catch (error: Exception) {
            legacyPrefs.edit { putString("events_corrupt_backup", stored) }
            throw IllegalStateException("Legacy SOS history could not be read. A backup was preserved; no new event was written.", error)
        }
        database.withTransaction {
            dao.insertAll(parsed)
            dao.trimToLatest50()
        }
        legacyPrefs.edit { putBoolean(KEY_MIGRATED, true) }
    }

    suspend fun clearHistory() = dao.deleteAll()

    suspend fun addEvent(
        latitude: Double?,
        longitude: Double?,
        locationCapturedAtMillis: Long? = null,
        accuracyMeters: Float? = null
    ): List<EmergencyEvent> {
        val event = EmergencyEventEntity(
            timestamp = maxOf(System.currentTimeMillis(), (dao.getEvents().firstOrNull()?.timestamp ?: 0L) + 1L),
            latitude = latitude,
            longitude = longitude,
            locationCapturedAtMillis = locationCapturedAtMillis,
            accuracyMeters = accuracyMeters
        )
        database.withTransaction {
            dao.insert(event)
            dao.trimToLatest50()
        }
        return dao.getEvents().map(::toModel)
    }

    private fun toModel(entity: EmergencyEventEntity) = EmergencyEvent(
        entity.timestamp, entity.latitude, entity.longitude,
        entity.locationCapturedAtMillis, entity.accuracyMeters
    )

    private companion object {
        const val KEY_MIGRATED = "room_history_migrated_v1"
    }
}
