package com.example.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import android.view.HapticFeedbackConstants
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.Event
import com.example.ui.UiState
import com.example.ui.components.skeuomorphicShadow
import java.util.*

import com.example.ui.components.linenTexture
import com.example.ui.components.skeuomorphicInnerShadow

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CalendarScreen(
    uiState: UiState,
    onEventClick: (Event) -> Unit
) {
    var selectedDate by remember { mutableStateOf<Calendar?>(null) }
    var showBottomSheet by remember { mutableStateOf(false) }
    
    val view = LocalView.current

    val calendar = Calendar.getInstance()
    val today = Calendar.getInstance()
    val month = calendar.get(Calendar.MONTH)
    val year = calendar.get(Calendar.YEAR)
    
    // Group events by day of year (simplified for single month/next few months)
    val eventsByDay = remember(uiState.events) {
        val map = mutableMapOf<Int, MutableList<Event>>()
        for (event in uiState.events) {
            val eventCal = Calendar.getInstance().apply { timeInMillis = event.startDatetimeMs }
            val dayOfYear = eventCal.get(Calendar.DAY_OF_YEAR)
            map.getOrPut(dayOfYear) { mutableListOf() }.add(event)
        }
        map
    }

    // Generate days for current month
    val daysInMonth = calendar.getActualMaximum(Calendar.DAY_OF_MONTH)
    calendar.set(Calendar.DAY_OF_MONTH, 1)
    val firstDayOfWeek = calendar.get(Calendar.DAY_OF_WEEK) - 1
    
    val gridItems = mutableListOf<Calendar?>()
    for (i in 0 until firstDayOfWeek) {
        gridItems.add(null)
    }
    for (i in 1..daysInMonth) {
        val date = Calendar.getInstance().apply {
            set(year, month, i)
        }
        gridItems.add(date)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .linenTexture()
    ) {
        Text(
            text = "Calendar",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(start = 24.dp, top = 24.dp, end = 24.dp, bottom = 24.dp)
        )

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .skeuomorphicInnerShadow(shapeRadius = 24.dp)
                .background(MaterialTheme.colorScheme.background, RoundedCornerShape(24.dp))
                .padding(16.dp)
        ) {
            Column {
                // Days of week header
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    val days = listOf("Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat")
                    days.forEach { day ->
                        Text(
                            text = day,
                            modifier = Modifier.weight(1f),
                            textAlign = TextAlign.Center,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                        )
                    }
                }
                
                Spacer(modifier = Modifier.height(16.dp))
                
                LazyVerticalGrid(
                    columns = GridCells.Fixed(7),
                    modifier = Modifier.heightIn(max = 300.dp)
                ) {
                    items(gridItems) { dateCal ->
                        if (dateCal != null) {
                            val dayOfYear = dateCal.get(Calendar.DAY_OF_YEAR)
                            val dayEvents = eventsByDay[dayOfYear] ?: emptyList()
                            val isToday = dateCal.get(Calendar.DAY_OF_YEAR) == today.get(Calendar.DAY_OF_YEAR)
                                && dateCal.get(Calendar.YEAR) == today.get(Calendar.YEAR)
                            
                            DayCell(
                                date = dateCal.get(Calendar.DAY_OF_MONTH).toString(),
                                isToday = isToday,
                                events = dayEvents,
                                onClick = {
                                    if (dayEvents.isNotEmpty()) {
                                        view.performHapticFeedback(HapticFeedbackConstants.CONTEXT_CLICK)
                                        selectedDate = dateCal
                                        showBottomSheet = true
                                    }
                                }
                            )
                        } else {
                            Box(modifier = Modifier.aspectRatio(1f))
                        }
                    }
                }
            }
        }
    }

    if (showBottomSheet && selectedDate != null) {
        val dayOfYear = selectedDate!!.get(Calendar.DAY_OF_YEAR)
        val dayEvents = eventsByDay[dayOfYear] ?: emptyList()
        
        ModalBottomSheet(
            onDismissRequest = { showBottomSheet = false },
            containerColor = MaterialTheme.colorScheme.background
        ) {
            Column(modifier = Modifier.padding(24.dp)) {
                Text(
                    text = "Events on ${selectedDate!!.get(Calendar.DAY_OF_MONTH)}",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(bottom = 16.dp)
                )
                
                dayEvents.forEach { event ->
                    EventCard(event = event, onClick = {
                        showBottomSheet = false
                        onEventClick(event)
                    })
                    Spacer(modifier = Modifier.height(16.dp))
                }
                Spacer(modifier = Modifier.height(32.dp))
            }
        }
    }
}

@Composable
fun DayCell(
    date: String,
    isToday: Boolean,
    events: List<Event>,
    onClick: () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.85f else 1f,
        animationSpec = spring(),
        label = "scale"
    )

    Column(
        modifier = Modifier
            .aspectRatio(1f)
            .scale(scale)
            .padding(2.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(if (isToday) MaterialTheme.colorScheme.primary.copy(alpha = 0.1f) else Color.Transparent)
            .clickable(
                enabled = events.isNotEmpty(),
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            ),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = date,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = if (isToday) FontWeight.Bold else FontWeight.Normal,
            color = if (isToday) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
        )
        
        if (events.isNotEmpty()) {
            Spacer(modifier = Modifier.height(4.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                // Show up to 3 dots
                events.take(3).forEach { event ->
                    Box(
                        modifier = Modifier
                            .size(4.dp)
                            .background(event.category.color, CircleShape)
                    )
                }
                if (events.size > 3) {
                    Text(
                        text = "+",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.sp),
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                    )
                }
            }
        }
    }
}
