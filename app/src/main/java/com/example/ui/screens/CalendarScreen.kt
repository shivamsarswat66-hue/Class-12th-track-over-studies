package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.StudySessionEvent
import com.example.ui.StudyViewModel
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.util.*
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CalendarScreen(
    viewModel: StudyViewModel,
    modifier: Modifier = Modifier
) {
    val eventsList by viewModel.eventsState.collectAsState()
    val isOptimizing by viewModel.isOptimizingPlanner.collectAsState()

    // Dynamic Calendar Setup using java.time
    val today = remember { LocalDate.now() }
    var currentMonth by remember { mutableStateOf(YearMonth.now()) }
    var selectedDate by remember { mutableStateOf(today) }

    // Derive selectedEpochDay for ViewModel compatibility
    val selectedEpochDay = selectedDate.toEpochDay()
    val todayEpochDay = today.toEpochDay()

    var showAddDialog by remember { mutableStateOf(false) }

    // Form states
    var newEventTitle by remember { mutableStateOf("") }
    var newEventDesc by remember { mutableStateOf("") }
    var newEventType by remember { mutableStateOf("Study Session") }
    var newEventSubj by remember { mutableStateOf("Physics") }

    val selectedDayEvents = remember(eventsList, selectedEpochDay) {
        eventsList.filter { it.dateEpochDay == selectedEpochDay }
    }

    val coroutineScope = rememberCoroutineScope()

    Scaffold(
        modifier = modifier.fillMaxSize(),
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showAddDialog = true },
                containerColor = Color(0xFF005AC1),
                contentColor = Color.White,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.testTag("schedule_event_fab")
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add deadline/session")
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp)
        ) {
            // Screen title
            Text(
                "📅 JEE & Class 12th Calendar",
                style = MaterialTheme.typography.titleLarge.copy(
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF001D35)
                )
            )
            Text(
                "Track upcoming exams, and organize your plan with AI.",
                style = MaterialTheme.typography.bodyMedium,
                color = Color(0xFF44474E)
            )

            Spacer(modifier = Modifier.height(14.dp))
            
            // AI Optimizer Button
            Button(
                onClick = { coroutineScope.launch { viewModel.optimizePlannerWithAI() } },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                shape = RoundedCornerShape(12.dp)
            ) {
                if (isOptimizing) {
                    CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp, color = MaterialTheme.colorScheme.primary)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("AI Brainstorming Plan...", color = MaterialTheme.colorScheme.primary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                } else {
                    Icon(Icons.Default.Refresh, contentDescription = "Optimize", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("✨ Ask AI to Analyze & Auto-Plan Next 7 Days", color = MaterialTheme.colorScheme.primary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Month display card switcher
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = CardDefaults.outlinedCardBorder()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        TextButton(onClick = { currentMonth = currentMonth.minusMonths(1) }) { Text("◀", fontSize = 12.sp) }
                        Text(
                            text = currentMonth.format(DateTimeFormatter.ofPattern("MMMM yyyy")).uppercase(),
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            color = Color(0xFF005AC1),
                            letterSpacing = 1.2.sp
                        )
                        TextButton(onClick = { currentMonth = currentMonth.plusMonths(1) }) { Text("▶", fontSize = 12.sp) }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Column headers representing Days of week
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        val weekdays = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")
                        weekdays.forEach { dayName ->
                            Text(
                                text = dayName,
                                modifier = Modifier.weight(1f),
                                textAlign = TextAlign.Center,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp,
                                color = Color(0xFF44474E)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // Dynamic Date Grid
                    val firstDayOfMonth = currentMonth.atDay(1)
                    val daysInMonth = currentMonth.lengthOfMonth()
                    // dayOfWeek.value is 1-7 (Mon-Sun). We want 0-6
                    val firstDayOfWeekIndex = firstDayOfMonth.dayOfWeek.value - 1

                    val totalSlots = daysInMonth + firstDayOfWeekIndex
                    val rowsCount = (totalSlots / 7) + (if (totalSlots % 7 != 0) 1 else 0)

                    for (rIdx in 0 until rowsCount) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            for (cIdx in 0..6) {
                                val slotIndex = rIdx * 7 + cIdx
                                val dateNum = slotIndex - firstDayOfWeekIndex + 1

                                if (dateNum in 1..daysInMonth) {
                                    val cellDate = currentMonth.atDay(dateNum)
                                    val cellEpochDay = cellDate.toEpochDay()
                                    val isSelected = cellDate == selectedDate
                                    val isToday = cellDate == today
                                    val hasEvents = eventsList.any { it.dateEpochDay == cellEpochDay }

                                    val cellBgColor = when {
                                        isSelected -> Color(0xFF005AC1)
                                        isToday -> Color(0xFFE8F0FF) // Highlighting current local date
                                        else -> Color.Transparent
                                    }

                                    val cellTextColor = when {
                                        isSelected -> Color.White
                                        isToday -> Color(0xFF005AC1)
                                        else -> Color(0xFF001D35)
                                    }

                                    Column(
                                        modifier = Modifier
                                            .weight(1f)
                                            .aspectRatio(1f)
                                            .clip(CircleShape)
                                            .background(cellBgColor)
                                            .clickable { selectedDate = cellDate }
                                            .padding(vertical = 4.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.Center
                                    ) {
                                        Text(
                                            text = "$dateNum",
                                            fontSize = 13.sp,
                                            fontWeight = if (isToday || isSelected) FontWeight.Bold else FontWeight.Medium,
                                            color = cellTextColor,
                                            textAlign = TextAlign.Center
                                        )

                                        // Indicator dots representing registered schedules
                                        if (hasEvents) {
                                            Box(
                                                modifier = Modifier
                                                    .size(4.dp)
                                                    .clip(CircleShape)
                                                    .background(if (isSelected) Color.White else Color(0xFFF27D26))
                                            )
                                        } else {
                                            Spacer(modifier = Modifier.height(4.dp))
                                        }
                                    }
                                } else {
                                    Spacer(modifier = Modifier.weight(1f))
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Display target date header
            val targetStr = selectedDate.format(DateTimeFormatter.ofPattern("MMM dd, yyyy"))

            Text(
                "🎯 Study schedule for: $targetStr",
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )

            Spacer(modifier = Modifier.height(10.dp))

            // List of schedules registered for selected day
            if (selectedDayEvents.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        "No study milestones scheduled for today. Tweak the '+' button to assign a JEE prep or revision task!",
                        fontSize = 13.sp,
                        textAlign = TextAlign.Center,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(selectedDayEvents, key = { it.id }) { event ->
                        CalendarEventItem(
                            event = event,
                            onDelete = { viewModel.deleteEvent(event) }
                        )
                    }
                }
            }
        }

        // Add event Dialog
        if (showAddDialog) {
            AlertDialog(
                onDismissRequest = { showAddDialog = false },
                title = { Text("Schedule Study Target") },
                text = {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedTextField(
                            value = newEventTitle,
                            onValueChange = { newEventTitle = it },
                            label = { Text("Task / Exam Title") },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(8.dp)
                        )

                        OutlinedTextField(
                            value = newEventDesc,
                            onValueChange = { newEventDesc = it },
                            label = { Text("Details / Target Syllabus") },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(8.dp)
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Type", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                            val listTypes = listOf("Study Session", "Assignment", "Exam", "Deadline")
                            var expType by remember { mutableStateOf(false) }
                            Box {
                                Button(onClick = { expType = true }) {
                                    Text(newEventType, fontSize = 12.sp)
                                }
                                DropdownMenu(expanded = expType, onDismissRequest = { expType = false }) {
                                    listTypes.forEach { type ->
                                        DropdownMenuItem(
                                            text = { Text(type) },
                                            onClick = {
                                                newEventType = type
                                                expType = false
                                            }
                                        )
                                    }
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Subject Focus", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                            val listSubj = listOf("Physics", "Chemistry", "Mathematics", "General")
                            var expSubj by remember { mutableStateOf(false) }
                            Box {
                                Button(onClick = { expSubj = true }) {
                                    Text(newEventSubj, fontSize = 12.sp)
                                }
                                DropdownMenu(expanded = expSubj, onDismissRequest = { expSubj = false }) {
                                    listSubj.forEach { subj ->
                                        DropdownMenuItem(
                                            text = { Text(subj) },
                                            onClick = {
                                                newEventSubj = subj
                                                expSubj = false
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            viewModel.scheduleEvent(
                                title = newEventTitle,
                                description = newEventDesc,
                                type = newEventType,
                                subject = newEventSubj,
                                epochDay = selectedEpochDay
                            )
                            newEventTitle = ""
                            newEventDesc = ""
                            showAddDialog = false
                        }
                    ) {
                        Text("Add Target")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showAddDialog = false }) {
                        Text("Cancel")
                    }
                }
            )
        }
    }
}

@Composable
fun CalendarEventItem(
    event: StudySessionEvent,
    onDelete: () -> Unit
) {
    val typeEmoji = when (event.eventType) {
        "Exam" -> "🔥"
        "Assignment" -> "✍️"
        "Deadline" -> "⚡"
        else -> "📚" // Study Session
    }

    val typeColor = when (event.eventType) {
        "Exam" -> Color(0xFFFF5252)
        "Assignment" -> Color(0xFF2196F3)
        "Deadline" -> Color(0xFFFF9800)
        else -> Color(0xFF9C27B0)
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = CardDefaults.outlinedCardBorder()
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(typeEmoji, fontSize = 14.sp)
                    Badge(containerColor = typeColor.copy(alpha = 0.15f), contentColor = typeColor) {
                        Text(event.eventType, fontSize = 10.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp))
                    }
                    if (event.subject != "General") {
                        Badge(containerColor = MaterialTheme.colorScheme.secondaryContainer, contentColor = MaterialTheme.colorScheme.onSecondaryContainer) {
                            Text(event.subject, fontSize = 10.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp))
                        }
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = event.title,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )

                if (event.description.isNotBlank()) {
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = event.description,
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            IconButton(onClick = onDelete) {
                Icon(
                    Icons.Default.Delete,
                    contentDescription = "Delete event",
                    tint = MaterialTheme.colorScheme.error.copy(alpha = 0.8f)
                )
            }
        }
    }
}
