package com.example.data.local

import androidx.room.TypeConverter
import com.example.data.EventCategory

class Converters {
    @TypeConverter
    fun toCategory(value: String): EventCategory {
        return enumValueOf<EventCategory>(value)
    }

    @TypeConverter
    fun fromCategory(category: EventCategory): String {
        return category.name
    }
}
