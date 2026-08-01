package com.example.di

import android.content.Context
import androidx.room.Room
import com.example.data.local.EventDatabase
import com.example.data.repository.EventRepository
import com.example.data.repository.MockEventRepository

import com.example.data.repository.GeminiGroundedEventSource

object ServiceLocator {
    private var database: EventDatabase? = null
    
    @Volatile
    var eventRepository: EventRepository? = null

    fun provideEventRepository(context: Context): EventRepository {
        synchronized(this) {
            return eventRepository ?: createEventRepository(context)
        }
    }

    private fun createEventRepository(context: Context): EventRepository {
        val newRepo = GeminiGroundedEventSource(getDatabase(context).eventDao(), context)
        eventRepository = newRepo
        return newRepo
    }

    private fun getDatabase(context: Context): EventDatabase {
        synchronized(this) {
            if (database == null) {
                database = Room.databaseBuilder(
                    context.applicationContext,
                    EventDatabase::class.java,
                    "events.db"
                )
                .fallbackToDestructiveMigration()
                .build()
            }
            return database!!
        }
    }
}
