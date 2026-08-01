package com.example.data

import androidx.compose.ui.graphics.Color
import com.example.ui.theme.*

enum class EventCategory(val title: String, val color: Color) {
    MUSIC("Music", TerracottaPrimary),
    COMEDY("Stand-up Comedy", SoftCaramel),
    TECH("Tech & Startups", DustyTeal),
    THEATRE("Theatre & Arts", MutedOlive),
    SPORTS("Sports", Color(0xFFC76D7E)),
    FOOD("Food & Community", Color(0xFFE2B054)),
    OTHER("Other", CharcoalText)
}
