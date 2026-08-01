package com.example.data.repository

import com.example.data.Event
import kotlinx.coroutines.flow.Flow

interface EventRepository {
    val events: Flow<List<Event>>
    
    suspend fun refreshEvents(days: Int)
    
    suspend fun getEvent(id: String): Event?
}
