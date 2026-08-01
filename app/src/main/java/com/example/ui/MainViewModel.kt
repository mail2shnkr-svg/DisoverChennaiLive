package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.Event
import com.example.data.EventCategory
import com.example.data.repository.EventRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class UiState(
    val events: List<Event> = emptyList(),
    val isLoading: Boolean = false,
    val selectedCategories: Set<EventCategory> = emptySet(),
    val dateWindowDays: Int = 90,
    val error: String? = null
)

class MainViewModel(
    private val repository: EventRepository
) : ViewModel() {

    private val _isLoading = MutableStateFlow(false)
    private val _selectedCategories = MutableStateFlow<Set<EventCategory>>(emptySet())
    private val _dateWindowDays = MutableStateFlow(90)
    private val _error = MutableStateFlow<String?>(null)

    val uiState: StateFlow<UiState> = combine(
        repository.events,
        _isLoading,
        _selectedCategories,
        _dateWindowDays,
        _error
    ) { events, isLoading, categories, days, error ->
        val filteredEvents = if (categories.isEmpty()) {
            events
        } else {
            events.filter { it.category in categories }
        }
        
        UiState(
            events = filteredEvents,
            isLoading = isLoading,
            selectedCategories = categories,
            dateWindowDays = days,
            error = error
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = UiState()
    )

    init {
        refresh()
    }

    fun refresh() {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            try {
                repository.refreshEvents(_dateWindowDays.value)
            } catch (e: Exception) {
                _error.value = "Failed to load events. Showing cached data."
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun toggleCategory(category: EventCategory) {
        _selectedCategories.update { current ->
            if (current.contains(category)) {
                current - category
            } else {
                current + category
            }
        }
    }
    
    fun setDateWindow(days: Int) {
        if (_dateWindowDays.value != days) {
            _dateWindowDays.value = days
            refresh()
        }
    }
    
    suspend fun getEvent(id: String): Event? {
        return repository.getEvent(id)
    }

    class Factory(private val repository: EventRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return MainViewModel(repository) as T
        }
    }
}
