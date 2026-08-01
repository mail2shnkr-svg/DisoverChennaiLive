package com.example.data.repository

import com.example.data.Event
import com.example.data.EventCategory
import com.example.data.local.EventDao
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import java.util.UUID
import kotlin.random.Random

class MockEventRepository(
    private val dao: EventDao
) : EventRepository {

    override val events: Flow<List<Event>> = dao.getAllEvents()

    override suspend fun refreshEvents(days: Int) {
        // Simulate network delay
        delay(1500)
        
        // In a real app, you would use BuildConfig.EVENT_API_KEY here to fetch from an API
        // val apiKey = BuildConfig.EVENT_API_KEY
        
        val now = System.currentTimeMillis()
        val oneDay = 24 * 60 * 60 * 1000L
        
        val mockData = listOf(
            Event(
                id = UUID.randomUUID().toString(),
                title = "Margazhi Music Festival Opening",
                category = EventCategory.MUSIC,
                venueName = "Music Academy",
                address = "TTK Road, Royapettah, Chennai",
                latitude = 13.0456,
                longitude = 80.2588,
                startDatetimeMs = now + (2 * oneDay) + Random.nextLong(0, oneDay),
                endDatetimeMs = null,
                description = "Experience the magic of Carnatic music at the legendary Music Academy. Featuring leading vocalists and instrumentalists.",
                coverImageUrl = "https://images.unsplash.com/photo-1514525253161-7a46d19cd819?q=80&w=1000&auto=format&fit=crop",
                price = "₹500 onwards",
                sourceName = "BookMyShow",
                bookingUrl = "https://in.bookmyshow.com"
            ),
            Event(
                id = UUID.randomUUID().toString(),
                title = "Aravind SA Live - Madrasi Da",
                category = EventCategory.COMEDY,
                venueName = "Sir Mutha Venkatasubba Rao Concert Hall",
                address = "Harrington Road, Chetpet, Chennai",
                latitude = 13.0722,
                longitude = 80.2370,
                startDatetimeMs = now + (5 * oneDay) + Random.nextLong(0, oneDay),
                endDatetimeMs = null,
                description = "Aravind SA brings his iconic special back to Chennai for one night only. Get ready for non-stop laughs.",
                coverImageUrl = "https://images.unsplash.com/photo-1585699324551-f6c309eedeca?q=80&w=1000&auto=format&fit=crop",
                price = "₹799",
                sourceName = "Ticketmaster",
                bookingUrl = "https://ticketmaster.com"
            ),
            Event(
                id = UUID.randomUUID().toString(),
                title = "Chennai Tech & AI Meetup",
                category = EventCategory.TECH,
                venueName = "IIT Madras Research Park",
                address = "Taramani, Chennai",
                latitude = 12.9915,
                longitude = 80.2435,
                startDatetimeMs = now + (10 * oneDay) + Random.nextLong(0, oneDay),
                endDatetimeMs = null,
                description = "Join developers, founders, and AI enthusiasts for talks on LLMs, networking, and pizza. Supported by local tech groups.",
                coverImageUrl = "https://images.unsplash.com/photo-1540575467063-178a50c2df87?q=80&w=1000&auto=format&fit=crop",
                price = "Free",
                sourceName = "Meetup",
                bookingUrl = "https://meetup.com"
            ),
            Event(
                id = UUID.randomUUID().toString(),
                title = "Ponniyin Selvan - Theatrical Play",
                category = EventCategory.THEATRE,
                venueName = "Narada Gana Sabha",
                address = "Alwarpet, Chennai",
                latitude = 13.0336,
                longitude = 80.2529,
                startDatetimeMs = now + (14 * oneDay) + Random.nextLong(0, oneDay),
                endDatetimeMs = null,
                description = "The classic Tamil epic brought to life on stage with grand sets and powerful performances.",
                coverImageUrl = "https://images.unsplash.com/photo-1507676184212-d0330a15673c?q=80&w=1000&auto=format&fit=crop",
                price = "₹1000",
                sourceName = "Eventbrite",
                bookingUrl = "https://eventbrite.com"
            ),
            Event(
                id = UUID.randomUUID().toString(),
                title = "Chennaiyin FC vs Kerala Blasters",
                category = EventCategory.SPORTS,
                venueName = "Jawaharlal Nehru Stadium",
                address = "Sydenhams Road, Periamet, Chennai",
                latitude = 13.0838,
                longitude = 80.2702,
                startDatetimeMs = now + (1 * oneDay) + Random.nextLong(0, oneDay),
                endDatetimeMs = null,
                description = "The much-awaited southern derby of the Indian Super League. Bring your blue colors and cheer for the Marina Machans!",
                coverImageUrl = "https://images.unsplash.com/photo-1518605368461-1ee7e161328e?q=80&w=1000&auto=format&fit=crop",
                price = "₹350 onwards",
                sourceName = "BookMyShow",
                bookingUrl = "https://in.bookmyshow.com"
            ),
            Event(
                id = UUID.randomUUID().toString(),
                title = "Street Food Festival 2024",
                category = EventCategory.FOOD,
                venueName = "Island Grounds",
                address = "Anna Salai, Mount Road, Chennai",
                latitude = 13.0722,
                longitude = 80.2798,
                startDatetimeMs = now + (8 * oneDay) + Random.nextLong(0, oneDay),
                endDatetimeMs = null,
                description = "Over 100 stalls featuring the best street food from across India. From chaats to authentic Chettinad delicacies.",
                coverImageUrl = "https://images.unsplash.com/photo-1555939594-58d7cb561ad1?q=80&w=1000&auto=format&fit=crop",
                price = "₹50 Entry",
                sourceName = "Insider",
                bookingUrl = "https://insider.in"
            )
        )
        
        // Filter events that fall outside the "days" window.
        // We add some random events up to 90 days.
        val generatedEvents = mutableListOf<Event>()
        generatedEvents.addAll(mockData)
        
        for (i in 0..15) {
            val randomDayOffset = Random.nextInt(0, 85)
            val randomCat = EventCategory.values()[Random.nextInt(EventCategory.values().size)]
            generatedEvents.add(
                Event(
                    id = UUID.randomUUID().toString(),
                    title = "Sample Event $i",
                    category = randomCat,
                    venueName = "Phoenix MarketCity",
                    address = "Velachery, Chennai",
                    latitude = 12.9918,
                    longitude = 80.2173,
                    startDatetimeMs = now + (randomDayOffset * oneDay) + Random.nextLong(0, oneDay),
                    endDatetimeMs = null,
                    description = "This is a sample generated event to populate the calendar.",
                    coverImageUrl = null,
                    price = if (Random.nextBoolean()) "Free" else "₹200",
                    sourceName = "Local Source",
                    bookingUrl = "https://example.com"
                )
            )
        }
        
        val cutoffTime = now + (days * oneDay)
        val filtered = generatedEvents.filter { it.startDatetimeMs <= cutoffTime }
        
        dao.clearAll()
        dao.insertEvents(filtered)
    }

    override suspend fun getEvent(id: String): Event? {
        return dao.getEventById(id)
    }
}
