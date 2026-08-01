package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.data.Event
import kotlinx.coroutines.flow.Flow

@Dao
interface EventDao {
    @Query("SELECT * FROM events ORDER BY startDatetimeMs ASC")
    fun getAllEvents(): Flow<List<Event>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEvents(events: List<Event>)

    @Query("DELETE FROM events")
    suspend fun clearAll()
    
    @Query("DELETE FROM events WHERE category = :category")
    suspend fun clearByCategory(category: com.example.data.EventCategory)
    
    @Query("SELECT * FROM events WHERE id = :id")
    suspend fun getEventById(id: String): Event?
}
