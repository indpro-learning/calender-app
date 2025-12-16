package com.indpro.calendarapp.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate
import java.time.LocalDateTime

@Dao
interface EventDao {
    @Query(
        """
        SELECT * FROM calendar_events
        WHERE DATE(startTime) = DATE(:date)
        ORDER BY startTime ASC
        """
    )
    fun getEventsForDate(date: String): Flow<List<EventEntity>>

    @Query("SELECT * FROM calendar_events WHERE id = :id")
    fun getEventById(id: String): Flow<EventEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEvent(event: EventEntity)

    @Update
    suspend fun updateEvent(event: EventEntity)

    @Query("DELETE FROM calendar_events WHERE id = :id")
    suspend fun deleteEvent(id: String)

    @Query("SELECT * FROM calendar_events WHERE title LIKE '%' || :query || '%' ORDER BY startTime ASC")
    fun searchEvents(query: String): Flow<List<EventEntity>>

    @Query("SELECT * FROM calendar_events WHERE source = :source")
    fun getEventsBySource(source: String): Flow<List<EventEntity>>

    @Query("DELETE FROM calendar_events WHERE source = :source")
    suspend fun deleteEventsBySource(source: String)
}
