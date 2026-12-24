package com.sanketra.app.data.history

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface EmergencyEventDao {
    @Query("SELECT * FROM emergency_events ORDER BY timestamp DESC LIMIT 50")
    fun observeEvents(): Flow<List<EmergencyEventEntity>>

    @Query("SELECT * FROM emergency_events ORDER BY timestamp DESC LIMIT 50")
    suspend fun getEvents(): List<EmergencyEventEntity>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAll(events: List<EmergencyEventEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(event: EmergencyEventEntity)

    @Query("DELETE FROM emergency_events")
    suspend fun deleteAll()

    @Query("DELETE FROM emergency_events WHERE timestamp NOT IN (SELECT timestamp FROM emergency_events ORDER BY timestamp DESC LIMIT 50)")
    suspend fun trimToLatest50()
}
