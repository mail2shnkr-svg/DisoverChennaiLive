package com.example.ui

import kotlinx.serialization.Serializable

@Serializable
object EventListRoute

@Serializable
data class EventDetailRoute(val eventId: String)

@Serializable
object CalendarRoute

@Serializable
object AboutRoute
