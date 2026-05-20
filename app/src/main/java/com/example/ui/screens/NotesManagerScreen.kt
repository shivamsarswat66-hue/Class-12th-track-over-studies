package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Search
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
import com.example.data.NoteUnit
import com.example.ui.StudyViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotesManagerScreen(
    viewModel: StudyViewModel,
    modifier: Modifier = Modifier
) {
    val notesList by viewModel.notesListState.collectAsState()
    var selectedFilter by remember { mutableStateOf("All") }
    var showAddDialog by remember { mutableStateOf(false) }

    // Form inputs state
    var newNoteTitle by remember { mutableStateOf("") }
    var newNoteContent by remember { mutableStateOf("") }
    var newNoteSubject by remember { mutableStateOf("Physics") }
    var newNoteTags by remember { mutableStateOf("") }
    var isQuizType by remember { mutableStateOf(false) }
    var isSlideType by remember { mutableStateOf(false) }

    // Tag and Source filters
    var viewingChapter by remember { mutableStateOf<String?>(null) }

    val filteredNotes = remember(notesList, selectedFilter) {
        when (selectedFilter) {
            "All" -> notesList
            "NotebookLM" -> notesList.filter { it.sourceStream == "NotebookLM" }
            "Quizzes" -> notesList.filter { it.isQuiz }
            "Slides" -> notesList.filter { it.isSlide }
            "Physics" -> notesList.filter { it.subject == "Physics" }
            "Chemistry" -> notesList.filter { it.subject == "Chemistry" }
            "Mathematics" -> notesList.filter { it.subject == "Mathematics" }
            else -> notesList
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        floatingActionButton = {
            if (viewingChapter == null) {
                ExtendedFloatingActionButton(
                    onClick = { showAddDialog = true },
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier.testTag("add_note_fab")
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Create Note")
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Add PDF / Note")
                }
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp)
        ) {
            if (viewingChapter == null) {
                // Main row title
                Text(
                    text = "📝 Evernote & NotebookLM Space",
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                )
                Text(
                    text = "Access lectures, NotebookLM synced slides/quizzes offline.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(modifier = Modifier.height(14.dp))

                // NotebookLM Sync Operations Header
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.4f)
                    ),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(
                            text = "📓 Real-time NotebookLM Integration",
                            fontWeight = FontWeight.SemiBold,
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Sync your slides, quizzes and lectures from NotebookLM instantly to the local offline DB.",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = { viewModel.importFromNotebookLM("Quizzes") },
                                modifier = Modifier.weight(1f).testTag("import_quiz_button"),
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary)
                            ) {
                                Text("📥 Sync Quiz", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }

                            Button(
                                onClick = { viewModel.importFromNotebookLM("Slides") },
                                modifier = Modifier.weight(1f).testTag("import_slide_button"),
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary)
                            ) {
                                Text("📥 Sync Slides", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }

                // --- Real-Time PDF & Document AI Smart OCR Scanner ---
                var showOcrScanner by remember { mutableStateOf(false) }
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.25f)),
                    shape = RoundedCornerShape(12.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.3f))
                ) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth().clickable { showOcrScanner = !showOcrScanner },
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text("⚡", fontSize = 14.sp)
                                Text("PDF OCR Scanner & Uploader", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = MaterialTheme.colorScheme.primary)
                            }
                            Text(if (showOcrScanner) "Hide" else "Expand Scanner", fontSize = 11.sp, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                        }
                        if (showOcrScanner) {
                            Spacer(modifier = Modifier.height(8.dp))
                            var sampleTextToLoad by remember { mutableStateOf("Physics Electrostatics chapter: Energetic charge systems inside capacitors. Parallel conductive plates formulation. Stored energy equals half voltage multiplied by charge capacity.") }
                            var mockPdfName by remember { mutableStateOf("Electrostatics_Formulas_QuizSheet.pdf") }
                            
                            OutlinedTextField(
                                value = mockPdfName,
                                onValueChange = { mockPdfName = it },
                                label = { Text("Mock PDF File Name", fontSize = 10.sp) },
                                modifier = Modifier.fillMaxWidth().padding(bottom = 6.dp),
                                shape = RoundedCornerShape(8.dp)
                            )
                            OutlinedTextField(
                                value = sampleTextToLoad,
                                onValueChange = { sampleTextToLoad = it },
                                label = { Text("Paste raw note context to scan & classify", fontSize = 10.sp) },
                                modifier = Modifier.fillMaxWidth().height(80.dp),
                                shape = RoundedCornerShape(8.dp)
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                TextButton(onClick = { 
                                    mockPdfName = "ChemicalKinetics_Reactant_Core_Slides.pdf"
                                    sampleTextToLoad = "Chemical Kinetics: Reaction catalysts study sheet. Activation enthalpy formulas and first-order reaction graphs."
                                }, modifier = Modifier.weight(1f)) {
                                    Text("Load Chem Note", fontSize = 10.sp)
                                }
                                TextButton(onClick = { 
                                    mockPdfName = "RayOptics_SnellsRefraction_Quiz.pdf"
                                    sampleTextToLoad = "Ray Optics Snell's Law math evaluation. Refractive index ratios. Interactive optical lens measurements."
                                }, modifier = Modifier.weight(1f)) {
                                    Text("Load Optics Review", fontSize = 10.sp)
                                }
                            }
                            
                            Spacer(modifier = Modifier.height(4.dp))
                            
                            Button(
                                onClick = { 
                                    viewModel.uploadAndAnalyzePdf(mockPdfName, sampleTextToLoad)
                                    showOcrScanner = false
                                },
                                modifier = Modifier.fillMaxWidth(),
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                            ) {
                                Text("🚀 Upload & AI Auto-Classify PDF NotebookLM Doc", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }

                // Search bar
                OutlinedTextField(
                    value = viewModel.notesSearchQuery,
                    onValueChange = { viewModel.notesSearchQuery = it },
                    label = { Text("Search title, contents or tags...") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp)
                        .testTag("notes_search_field"),
                    shape = RoundedCornerShape(12.dp)
                )

                // Scrollable filter chips
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    val filters = listOf("All", "NotebookLM", "Quizzes", "Slides", "Physics", "Chemistry", "Mathematics")
                    Box(modifier = Modifier.fillMaxWidth()) {
                        androidx.compose.foundation.lazy.LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(filters) { filter ->
                                FilterChip(
                                    selected = selectedFilter == filter,
                                    onClick = { selectedFilter = filter },
                                    label = { Text(filter, fontSize = 11.sp) }
                                )
                            }
                        }
                    }
                }

                // Group notes by Chapter dynamically
                val groupedNotes = remember(filteredNotes) {
                    val groups = mutableMapOf<String, MutableList<NoteUnit>>()
                    filteredNotes.forEach { note ->
                        // Deduce chapter name from tags or title
                        val tagsList = note.tags.split(",").map { it.trim().lowercase() }
                        val possibleChapters = listOf("electrostatics", "ray optics", "chemical kinetics", "coordination compounds", "solutions", "integrals", "semiconductor")
                        val matchedChapter = possibleChapters.firstOrNull { ch -> 
                            tagsList.contains(ch) || note.title.lowercase().contains(ch) || note.content.lowercase().contains(ch)
                        }
                        val key = matchedChapter?.lowercase()?.replaceFirstChar { it.uppercase() } ?: "General NotebookLM Synced Documents"
                        if (!groups.containsKey(key)) {
                            groups[key] = mutableListOf()
                        }
                        groups[key]!!.add(note)
                    }
                    groups.toMap()
                }

                // Grouped Chapter Tiles List Display
                if (filteredNotes.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("📓", fontSize = 42.sp)
                            Text(
                                text = "No study notes found matching \"$selectedFilter\".",
                                fontSize = 14.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .weight(1f)
                            .testTag("notes_list"),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        groupedNotes.forEach { (chapterName, notesInChapter) ->
                            item {
                                Card(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { viewingChapter = chapterName },
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                    border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                                    shape = RoundedCornerShape(16.dp)
                                ) {
                                    Column(modifier = Modifier.padding(16.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                                Text("📁", fontSize = 24.sp)
                                                Column {
                                                    Text(
                                                        text = chapterName,
                                                        fontWeight = FontWeight.Bold,
                                                        fontSize = 16.sp,
                                                        color = MaterialTheme.colorScheme.primary
                                                    )
                                                    Text(
                                                        text = "${notesInChapter.size} Synced PDF / Notes",
                                                        fontSize = 12.sp,
                                                        color = Color.Gray
                                                    )
                                                }
                                            }
                                            Text("▶", fontSize = 12.sp, color = MaterialTheme.colorScheme.primary)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            } else {
                // Detailed Dedicated Page for a Chapter's Notes
                val notesInChapter = remember(filteredNotes, viewingChapter) {
                    val groups = mutableMapOf<String, MutableList<NoteUnit>>()
                    filteredNotes.forEach { note ->
                        val tagsList = note.tags.split(",").map { it.trim().lowercase() }
                        val possibleChapters = listOf("electrostatics", "ray optics", "chemical kinetics", "coordination compounds", "solutions", "integrals", "semiconductor")
                        val matchedChapter = possibleChapters.firstOrNull { ch -> 
                            tagsList.contains(ch) || note.title.lowercase().contains(ch) || note.content.lowercase().contains(ch)
                        }
                        val key = matchedChapter?.lowercase()?.replaceFirstChar { it.uppercase() } ?: "General NotebookLM Synced Documents"
                        if (!groups.containsKey(key)) {
                            groups[key] = mutableListOf()
                        }
                        groups[key]!!.add(note)
                    }
                    groups[viewingChapter] ?: emptyList()
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    IconButton(onClick = { viewingChapter = null }) {
                        Text("◀", fontSize = 18.sp, color = MaterialTheme.colorScheme.primary)
                    }
                    Text(
                        text = viewingChapter ?: "",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                if (notesInChapter.isEmpty()) {
                    Text("No notes found.")
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(notesInChapter, key = { it.id }) { note ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f))
                                    .clickable { viewModel.activeNoteForViewer = note }
                                    .padding(14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.weight(1f),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Text(if (note.isQuiz) "✍️" else "📸", fontSize = 20.sp)
                                    Column {
                                        Text(
                                            text = note.title,
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = "Author: ${note.sourceStream} • Type: ${if (note.isQuiz) "Practice Assessment" else "Revision Slides"}",
                                            fontSize = 11.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    TextButton(
                                        onClick = { viewModel.activeNoteForViewer = note },
                                        contentPadding = PaddingValues(0.dp)
                                    ) {
                                        Text("📄 Open", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                    }
                                    IconButton(
                                        onClick = { viewModel.deleteNote(note) },
                                        modifier = Modifier.size(28.dp)
                                    ) {
                                        Icon(
                                            Icons.Default.Delete,
                                            contentDescription = "Delete",
                                            tint = MaterialTheme.colorScheme.error.copy(alpha = 0.8f),
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        } // End of Column inside Scaffold

        // Add Note Dialog
        if (showAddDialog) {
            AlertDialog(
                onDismissRequest = { showAddDialog = false },
                title = { Text("Create Study Resource") },
                text = {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedTextField(
                            value = newNoteTitle,
                            onValueChange = { newNoteTitle = it },
                            label = { Text("Resource Title") },
                            modifier = Modifier.fillMaxWidth().testTag("add_note_title"),
                            shape = RoundedCornerShape(8.dp)
                        )

                        OutlinedTextField(
                            value = newNoteContent,
                            onValueChange = { newNoteContent = it },
                            label = { Text("Contents / Explanations / Formulas") },
                            modifier = Modifier.fillMaxWidth().height(120.dp).testTag("add_note_content"),
                            shape = RoundedCornerShape(8.dp)
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Subject Target", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                            val listSubj = listOf("Physics", "Chemistry", "Mathematics", "General")
                            var expandedSubj by remember { mutableStateOf(false) }
                            Box {
                                Button(onClick = { expandedSubj = true }, colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary)) {
                                    Text(newNoteSubject, fontSize = 12.sp)
                                }
                                DropdownMenu(expanded = expandedSubj, onDismissRequest = { expandedSubj = false }) {
                                    listSubj.forEach { subj ->
                                        DropdownMenuItem(
                                            text = { Text(subj) },
                                            onClick = {
                                                newNoteSubject = subj
                                                expandedSubj = false
                                            }
                                        )
                                    }
                                }
                            }
                        }

                        OutlinedTextField(
                            value = newNoteTags,
                            onValueChange = { newNoteTags = it },
                            label = { Text("Tags (comma separated eg. optics, formulas)") },
                            modifier = Modifier.fillMaxWidth().testTag("add_note_tags"),
                            shape = RoundedCornerShape(8.dp)
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Checkbox(checked = isQuizType, onCheckedChange = { isQuizType = it })
                                Text("Is Quiz?", fontSize = 12.sp)
                            }

                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Checkbox(checked = isSlideType, onCheckedChange = { isSlideType = it })
                                Text("Is Slide?", fontSize = 12.sp)
                            }
                        }
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            viewModel.createNote(
                                title = newNoteTitle,
                                content = newNoteContent,
                                subject = newNoteSubject,
                                flags = Pair(isQuizType, isSlideType),
                                tags = newNoteTags
                            )
                            newNoteTitle = ""
                            newNoteContent = ""
                            newNoteTags = ""
                            isQuizType = false
                            isSlideType = false
                            showAddDialog = false
                        },
                        modifier = Modifier.testTag("confirm_add_note_btn")
                    ) {
                        Text("Create")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showAddDialog = false }) {
                        Text("Cancel")
                    }
                }
            )
        }
    } // End of Scaffold
}

@Composable
fun NoteCardItem(
    note: NoteUnit,
    onDelete: () -> Unit
) {
    val accentColor = when (note.subject) {
        "Physics" -> Color(0xFF2196F3)
        "Chemistry" -> Color(0xFFE91E63)
        "Mathematics" -> Color(0xFF9C27B0)
        else -> MaterialTheme.colorScheme.primary
    }

    val typeLabel = when {
        note.isQuiz -> "✏️ QUIZ"
        note.isSlide -> "📸 SLIDE"
        else -> "📓 NOTES"
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("note_card_${note.id}"),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
        ),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            // Note Meta details
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Badge(containerColor = accentColor.copy(alpha = 0.15f), contentColor = accentColor) {
                        Text(note.subject.uppercase(), fontSize = 10.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp))
                    }

                    Badge(containerColor = MaterialTheme.colorScheme.secondaryContainer, contentColor = MaterialTheme.colorScheme.onSecondaryContainer) {
                        Text(typeLabel, fontSize = 10.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp))
                    }

                    if (note.sourceStream == "NotebookLM") {
                        Badge(containerColor = Color(0xFF3F51B5).copy(alpha = 0.15f), contentColor = Color(0xFF3F51B5)) {
                            Text("NotebookLM", fontSize = 10.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp))
                        }
                    }
                }

                IconButton(
                    onClick = onDelete,
                    modifier = Modifier.size(24.dp).testTag("delete_note_icon_${note.id}")
                ) {
                    Icon(
                        Icons.Default.Delete,
                        contentDescription = "Delete Note",
                        tint = MaterialTheme.colorScheme.error.copy(alpha = 0.8f),
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = note.title,
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = note.content,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            if (note.tags.isNotBlank()) {
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    note.tags.split(",").forEach { tag ->
                        if (tag.trim().isNotBlank()) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.8f))
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Text("#${tag.trim()}", fontSize = 10.sp, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Source: ${note.sourceStream}",
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                )

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("🟢 ", fontSize = 8.sp)
                    Text("Available offline", fontSize = 11.sp, color = Color(0xFF4CAF50), fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}
