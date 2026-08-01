package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "events")
data class Event(
    @PrimaryKey val id: String,
    val title: String,
    val category: EventCategory,
    val venueName: String,
    val address: String,
    val latitude: Double,
    val longitude: Double,
    val startDatetimeMs: Long,
    val endDatetimeMs: Long?,
    val description: String,
    val coverImageUrl: String?,
    val price: String, // e.g. "Free" or "₹500 onwards"
    val sourceName: String,
    val bookingUrl: String,
    val lastUpdatedAtMs: Long? = null
)
