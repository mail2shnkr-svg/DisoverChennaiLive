package com.example.data.repository

import android.content.Context
import android.location.Geocoder
import android.util.Log
import com.example.BuildConfig
import com.example.data.Event
import com.example.data.EventCategory
import com.example.data.api.Content
import com.example.data.api.GenerateContentRequest
import com.example.data.api.GenerationConfig
import com.example.data.api.Part
import com.example.data.api.ResponseFormat
import com.example.data.api.ResponseFormatText
import com.example.data.api.RetrofitClient
import com.example.data.local.EventDao
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import kotlinx.serialization.json.putJsonObject
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.UUID

class GeminiGroundedEventSource(
    private val dao: EventDao,
    private val context: Context
) : EventRepository {

    override val events: Flow<List<Event>> = dao.getAllEvents()
    
    // Developer config for refresh policy
    private val REFRESH_INTERVAL_MS = 6 * 60 * 60 * 1000L // 6 hours
    private val MAX_CALLS_PER_DAY = 10
    
    // Cache management tracking
    private var lastRefreshTimes = mutableMapOf<EventCategory, Long>()
    private var callsToday = 0
    private var dayTracker = Calendar.getInstance().get(Calendar.DAY_OF_YEAR)

    override suspend fun refreshEvents(days: Int) {
        val currentDay = Calendar.getInstance().get(Calendar.DAY_OF_YEAR)
        if (currentDay != dayTracker) {
            dayTracker = currentDay
            callsToday = 0
        }

        // We only want to refresh a subset of categories or all, but let's refresh one by one
        // and respect the cache interval
        for (category in EventCategory.values()) {
            val lastRefresh = lastRefreshTimes[category] ?: 0L
            val now = System.currentTimeMillis()
            if (now - lastRefresh > REFRESH_INTERVAL_MS) {
                if (callsToday >= MAX_CALLS_PER_DAY) {
                    Log.w("GeminiEvents", "Hit max grounded calls per day ($MAX_CALLS_PER_DAY)")
                    break
                }
                
                try {
                    val eventsFromGemini = fetchEventsForCategory(category, days)
                    if (eventsFromGemini.isNotEmpty()) {
                        dao.clearByCategory(category)
                        dao.insertEvents(eventsFromGemini)
                        lastRefreshTimes[category] = now
                    }
                } catch (e: Exception) {
                    Log.e("GeminiEvents", "Failed to fetch events for $category", e)
                }
                
                callsToday++
            }
        }
    }

    override suspend fun getEvent(id: String): Event? {
        return dao.getEventById(id)
    }

    private suspend fun fetchEventsForCategory(category: EventCategory, days: Int): List<Event> = withContext(Dispatchers.IO) {
        val apiKey = BuildConfig.GEMINI_API_KEY
        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
            Log.e("GeminiEvents", "Invalid or missing GEMINI_API_KEY")
            return@withContext emptyList()
        }

        val dateFormat = SimpleDateFormat("MMM dd, yyyy", Locale.getDefault())
        val today = Calendar.getInstance()
        val endDate = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, days) }
        
        val prompt = "Find upcoming in-person ${category.title} events in Chennai, India between ${dateFormat.format(today.time)} and ${dateFormat.format(endDate.time)}. For each, return the exact event name, venue name and address, date and time in ISO 8601 format (start and end if available), a short one-line description, ticket price or 'Free', and the direct booking/registration URL. Only include events with a real physical venue in Chennai — exclude anything online-only."

        val request = GenerateContentRequest(
            contents = listOf(Content(parts = listOf(Part(text = prompt)))),
            tools = listOf(buildJsonObject { putJsonObject("googleSearch") {} }),
            generationConfig = GenerationConfig(
                responseFormat = ResponseFormat(
                    text = ResponseFormatText(
                        mimeType = "application/json",
                        schema = buildJsonObject {
                            put("type", "ARRAY")
                            putJsonObject("items") {
                                put("type", "OBJECT")
                                putJsonObject("properties") {
                                    putJsonObject("title") { put("type", "STRING") }
                                    putJsonObject("venueName") { put("type", "STRING") }
                                    putJsonObject("address") { put("type", "STRING") }
                                    putJsonObject("startDatetimeIso") { put("type", "STRING") }
                                    putJsonObject("endDatetimeIso") { put("type", "STRING") }
                                    putJsonObject("description") { put("type", "STRING") }
                                    putJsonObject("price") { put("type", "STRING") }
                                    putJsonObject("bookingUrl") { put("type", "STRING") }
                                    putJsonObject("sourceName") { put("type", "STRING") }
                                }
                                put("required", kotlinx.serialization.json.buildJsonArray {
                                    add(kotlinx.serialization.json.JsonPrimitive("title"))
                                    add(kotlinx.serialization.json.JsonPrimitive("venueName"))
                                    add(kotlinx.serialization.json.JsonPrimitive("address"))
                                    add(kotlinx.serialization.json.JsonPrimitive("startDatetimeIso"))
                                    add(kotlinx.serialization.json.JsonPrimitive("description"))
                                    add(kotlinx.serialization.json.JsonPrimitive("price"))
                                    add(kotlinx.serialization.json.JsonPrimitive("bookingUrl"))
                                })
                            }
                        }
                    )
                )
            )
        )

        try {
            val response = RetrofitClient.service.generateContent(apiKey, request)
            val candidate = response.candidates.firstOrNull() ?: return@withContext emptyList()
            val text = candidate.content.parts.firstOrNull()?.text ?: return@withContext emptyList()
            
            // Collect grounding sources
            val sources = candidate.groundingMetadata?.groundingChunks?.mapNotNull { it.web?.uri } ?: emptyList()
            val primarySource = sources.firstOrNull()
            
            val json = Json { ignoreUnknownKeys = true }
            val items = json.decodeFromString<List<EventJson>>(text)
            
            val events = items.mapNotNull { item ->
                try {
                    if (item.bookingUrl.isBlank()) return@mapNotNull null
                    
                    val venueAddress = "${item.venueName}, ${item.address}, Chennai"
                    var lat = 13.0827 // Default Chennai Lat
                    var lng = 80.2707 // Default Chennai Lng
                    
                    if (Geocoder.isPresent()) {
                        val geocoder = Geocoder(context, Locale.getDefault())
                        val results = geocoder.getFromLocationName(venueAddress, 1)
                        if (!results.isNullOrEmpty()) {
                            lat = results[0].latitude
                            lng = results[0].longitude
                            
                            // Check if inside Chennai bounding box approximately
                            if (lat < 12.7 || lat > 13.3 || lng < 80.0 || lng > 80.4) {
                                return@mapNotNull null // Outside Chennai
                            }
                        }
                    }
                    
                    val isoFormat = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.getDefault())
                    val startMs = isoFormat.parse(item.startDatetimeIso)?.time ?: System.currentTimeMillis()
                    val endMs = item.endDatetimeIso?.let { isoFormat.parse(it)?.time }

                    Event(
                        id = UUID.randomUUID().toString(),
                        title = item.title,
                        category = category,
                        venueName = item.venueName,
                        address = item.address,
                        latitude = lat,
                        longitude = lng,
                        startDatetimeMs = startMs,
                        endDatetimeMs = endMs,
                        description = item.description,
                        coverImageUrl = null, // Can't easily get image URL reliably from this prompt
                        price = item.price,
                        sourceName = item.sourceName ?: primarySource ?: "Web Search",
                        bookingUrl = item.bookingUrl,
                        lastUpdatedAtMs = System.currentTimeMillis()
                    )
                } catch (e: Exception) {
                    Log.e("GeminiEvents", "Error parsing event", e)
                    null
                }
            }
            events
        } catch (e: Exception) {
            Log.e("GeminiEvents", "API Call failed", e)
            emptyList()
        }
    }
    
    @kotlinx.serialization.Serializable
    private data class EventJson(
        val title: String,
        val venueName: String,
        val address: String,
        val startDatetimeIso: String,
        val endDatetimeIso: String? = null,
        val description: String,
        val price: String,
        val bookingUrl: String,
        val sourceName: String? = null
    )
}
