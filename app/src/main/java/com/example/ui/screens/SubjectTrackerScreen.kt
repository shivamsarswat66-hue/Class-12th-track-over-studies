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
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.SyllabusChapter
import com.example.ui.StudyViewModel

@OptIn(ExperimentalAnimationApi::class)
@Composable
fun SubjectTrackerScreen(
    viewModel: StudyViewModel,
    modifier: Modifier = Modifier
) {
    val syllabusList by viewModel.syllabusState.collectAsState()
    var selectedSubject by remember { mutableStateOf("All") }
    var viewingChapter by remember { mutableStateOf<SyllabusChapter?>(null) }

    val subjects = listOf("All", "Physics", "Chemistry", "Mathematics")

    // Filtered lists
    val filteredSyllabus = remember(syllabusList, selectedSubject) {
        if (selectedSubject == "All") syllabusList else syllabusList.filter { it.subject == selectedSubject }
    }

    // Calculate completion metrics
    val physicsChapters = syllabusList.filter { it.subject == "Physics" }
    val chemistryChapters = syllabusList.filter { it.subject == "Chemistry" }
    val mathChapters = syllabusList.filter { it.subject == "Mathematics" }

    val jeeProgress = if (syllabusList.isNotEmpty()) {
        (syllabusList.count { it.isCompletedJEE }.toFloat() / syllabusList.size)
    } else 0f

    val boardProgress = if (syllabusList.isNotEmpty()) {
        (syllabusList.count { it.isCompletedBoards }.toFloat() / syllabusList.size)
    } else 0f

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        if (viewingChapter == null) {
            // Welcome Header & Sync Status
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "📚 My PCM Syllabus Tracker",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    )
                    Text(
                        text = "Goal: Class 12th Boards (95%+) & JEE Main/Adv",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                
                // Sync status action pill
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.5f))
                        .clickable { viewModel.triggerSync() }
                        .padding(horizontal = 8.dp, vertical = 6.dp)
                ) {
                    if (viewModel.isSyncing) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            strokeWidth = 2.dp,
                            color = MaterialTheme.colorScheme.secondary
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                    }
                    Text(
                        text = if (viewModel.isSyncing) "Syncing..." else viewModel.lastSyncedTime,
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Metrics Card
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f)
                ),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "⚡ Real-time JEE & Board Readiness",
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("JEE Standard Target", fontSize = 12.sp, color = MaterialTheme.colorScheme.onPrimaryContainer)
                            LinearProgressIndicator(
                                progress = { jeeProgress },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(8.dp)
                                    .padding(vertical = 4.dp)
                                    .clip(RoundedCornerShape(4.dp)),
                                color = Color(0xFFFF9800),
                                trackColor = MaterialTheme.colorScheme.surface
                            )
                            Text("${(jeeProgress * 100).toInt()}% completed", fontSize = 12.sp, style = MaterialTheme.typography.bodySmall)
                        }

                        Spacer(modifier = Modifier.width(24.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Text("Class 12th Board Target", fontSize = 12.sp, color = MaterialTheme.colorScheme.onPrimaryContainer)
                            LinearProgressIndicator(
                                progress = { boardProgress },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(8.dp)
                                    .padding(vertical = 4.dp)
                                    .clip(RoundedCornerShape(4.dp)),
                                color = Color(0xFF4CAF50),
                                trackColor = MaterialTheme.colorScheme.surface
                            )
                            Text("${(boardProgress * 100).toInt()}% completed", fontSize = 12.sp, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }

            // Subject Filter Scrollable Chips
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                subjects.forEach { subj ->
                    val isSelected = selectedSubject == subj
                    FilterChip(
                        selected = isSelected,
                        onClick = { selectedSubject = subj },
                        label = { Text(subj) },
                        modifier = Modifier.testTag("chip_$subj"),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primary,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                        )
                    )
                }
            }

            // Syllabus Chapters Checklist
            if (filteredSyllabus.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("⏳", fontSize = 48.sp)
                        Text(
                            text = "Initialising Class 12 PCM syllabus...",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .testTag("syllabus_list"),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(filteredSyllabus, key = { it.id }) { chapter ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { viewingChapter = chapter }
                                .testTag("chapter_card_${chapter.id}"),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
                            ),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    val subjectEmoji = when (chapter.subject) { "Physics" -> "⚡"; "Chemistry" -> "🧪"; "Mathematics" -> "🧮"; else -> "📚" }
                                    val subjectAccentColor = when (chapter.subject) { "Physics" -> Color(0xFF2196F3); "Chemistry" -> Color(0xFFE91E63); "Mathematics" -> Color(0xFF9C27B0); else -> MaterialTheme.colorScheme.primary }

                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Box(
                                            modifier = Modifier
                                                .size(24.dp)
                                                .clip(CircleShape)
                                                .background(subjectAccentColor.copy(alpha = 0.15f)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(subjectEmoji, fontSize = 12.sp)
                                        }
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = chapter.subject.uppercase(),
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 11.sp,
                                            color = subjectAccentColor
                                        )
                                    }
                                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                        if (chapter.boardImportance == "High") Badge(containerColor = Color(0x224CAF50), contentColor = Color(0xFF4CAF50)) { Text("Boards", fontSize = 10.sp, modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)) }
                                        if (chapter.jeeWeightage == "High") Badge(containerColor = Color(0x22FF9800), contentColor = Color(0xFFFF9800)) { Text("JEE", fontSize = 10.sp, modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)) }
                                        Text("▶", fontSize = 11.sp)
                                    }
                                }

                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = chapter.chapterName,
                                    fontWeight = FontWeight.Bold,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }
            }
        } else {
            // Detailed Dedicated View for a single SyllabusChapter
            val chapter = viewingChapter!!
            ChapterSyllabusItem(chapter = chapter, viewModel = viewModel, onBack = { viewingChapter = null })
        }
    }
}

@Composable
fun ChapterSyllabusItem(
    chapter: SyllabusChapter,
    viewModel: StudyViewModel,
    onBack: () -> Unit
) {
    val notesList by viewModel.notesListState.collectAsState()
    
    // Find matching notes and study materials for this exact chapter
    val chapterNotes = remember(notesList, chapter.chapterName) {
        notesList.filter { note ->
            note.tags.lowercase().contains(chapter.chapterName.lowercase()) ||
            note.title.lowercase().contains(chapter.chapterName.lowercase()) ||
            note.content.lowercase().contains(chapter.chapterName.lowercase())
        }
    }

    val subjectEmoji = when (chapter.subject) {
        "Physics" -> "⚡"
        "Chemistry" -> "🧪"
        "Mathematics" -> "🧮"
        else -> "📚"
    }

    val subjectAccentColor = when (chapter.subject) {
        "Physics" -> Color(0xFF2196F3)
        "Chemistry" -> Color(0xFFE91E63)
        "Mathematics" -> Color(0xFF9C27B0)
        else -> MaterialTheme.colorScheme.primary
    }

    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            IconButton(onClick = onBack) {
                Text("◀", fontSize = 18.sp, color = MaterialTheme.colorScheme.primary)
            }
            Text(
                text = "${subjectEmoji} ${chapter.chapterName}",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
        }

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("chapter_card_${chapter.id}"),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.25f)
            ),
            shape = RoundedCornerShape(16.dp),
            border = androidx.compose.foundation.BorderStroke(1.5.dp, subjectAccentColor.copy(alpha = 0.5f))
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                // Subject & Title tags
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(24.dp)
                                .clip(CircleShape)
                                .background(subjectAccentColor.copy(alpha = 0.15f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(subjectEmoji, fontSize = 12.sp)
                        }
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = chapter.subject.uppercase(),
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp,
                            color = subjectAccentColor
                        )
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        if (chapter.boardImportance == "High") {
                            Badge(containerColor = Color(0x224CAF50), contentColor = Color(0xFF4CAF50)) {
                                Text("Boards Core", fontSize = 10.sp, modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp))
                            }
                        }
                        if (chapter.jeeWeightage == "High") {
                            Badge(containerColor = Color(0x22FF9800), contentColor = Color(0xFFFF9800)) {
                                Text("JEE Imp", fontSize = 10.sp, modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp))
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "Target chapters for boards revision and high-weightage JEE preparation.",
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Divider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))

                    Text(
                        text = "📖 IN-APP NOTES & PDF PACKETS",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = subjectAccentColor,
                        letterSpacing = 1.sp
                    )

                    if (chapterNotes.isEmpty()) {
                        Text(
                            text = "No study notes are saved for ${chapter.chapterName} yet. Upload PDFs or generate revision notes below.",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        // Iterating individual matched offline notes
                        chapterNotes.forEach { note ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(MaterialTheme.colorScheme.surface)
                                    .clickable { viewModel.activeNoteForViewer = note }
                                    .padding(8.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text(if (note.isQuiz) "✍️" else "📸", fontSize = 16.sp)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Column {
                                        Text(
                                            text = note.title,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            maxLines = 1
                                        )
                                        Text(
                                            text = "Source: ${note.sourceStream} • Tag: ${note.tags}",
                                            fontSize = 9.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                                Text("📄 Open", fontSize = 11.sp, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    // Gemini 3.1 Pro Interactive Study Material Creator
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.08f)),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Text(
                                text = "✨ AI Pro Generation Desk",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = "Craft the ultimate 12th Board & JEE study notes including detailed concept derivations and fast solver cheatsheets.",
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(vertical = 4.dp)
                            )

                            if (viewModel.isGeneratingSyllabusNote) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
                                    horizontalArrangement = Arrangement.Center
                                ) {
                                    CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Synthesizing derivations via Gemini Pro...", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                            } else {
                                Button(
                                    onClick = { viewModel.generateChapterStudyMaterial(chapter) },
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                                ) {
                                    Text("🚀 Generate Study Material (Gemini 3.1 Pro)", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
