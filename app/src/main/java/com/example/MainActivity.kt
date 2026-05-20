package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import kotlinx.coroutines.launch
import com.example.api.GeminiService
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.StudyViewModel
import com.example.ui.screens.*
import com.example.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val viewModel: StudyViewModel = viewModel()
            // Map our dynamic activeTheme to ColorScheme for custom material theme application
            val themeColors = when (viewModel.activeTheme) {
                "Minimal Blue" -> lightColorScheme(
                    primary = Color(0xFF005AC1),
                    secondary = Color(0xFF4285F4),
                    background = Color(0xFFF4F7FF),
                    surface = Color.White,
                    onSurface = Color(0xFF001D35),
                    surfaceVariant = Color(0xFFE8F0FF),
                    onSurfaceVariant = Color(0xFF44474E),
                    outline = Color(0xFFC4C6D0)
                )
                "Cosmic High-Contrast" -> darkColorScheme(
                    primary = Color(0xFF00E5FF),
                    secondary = Color(0xFFFF4081),
                    background = Color(0xFF090D16),
                    surface = Color(0xFF1E293B),
                    onSurface = Color.White,
                    surfaceVariant = Color(0xFF0F172A),
                    onSurfaceVariant = Color(0xFFE2E8F0),
                    outline = Color(0xFF44474E)
                )
                "Deep Dark" -> darkColorScheme(
                    primary = Color(0xFFFFFFFF),
                    secondary = Color(0xFF8C8C8C),
                    background = Color(0xFF000000),
                    surface = Color(0xFF121212),
                    onSurface = Color.White,
                    surfaceVariant = Color(0xFF1E1E1E),
                    onSurfaceVariant = Color(0xFFB0B0B0),
                    outline = Color(0xFF333333)
                )
                else -> lightColorScheme( // "Elegant Light"
                    primary = Color(0xFF005AC1),
                    secondary = Color(0xFF001D35),
                    background = Color(0xFFF9FAFC),
                    surface = Color.White,
                    onSurface = Color(0xFF001D35),
                    surfaceVariant = Color(0xFFF1F3F9),
                    onSurfaceVariant = Color(0xFF44474E),
                    outline = Color(0xFFC4C6D0)
                )
            }

            MaterialTheme(
                colorScheme = themeColors,
                typography = com.example.ui.theme.Typography
            ) {
                MainAppShell(viewModel)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainAppShell(viewModel: StudyViewModel) {
    var activeTab by remember { mutableStateOf("Dashboard") }
    val tabs = listOf("Dashboard", "Syllabus", "Keep Notes", "Sim Lab", "Planner", "Focus")

    // Dynamic dialogue help button and settings toggle state
    var showContextHelpDialog by remember { mutableStateOf(false) }
    var showSettingsDialog by remember { mutableStateOf(false) }
    var contextPromptInput by remember { mutableStateOf("") }
    val chatMessages by viewModel.coachMessages

    val notesList by viewModel.notesListState.collectAsState()
    val syllabusList by viewModel.syllabusState.collectAsState()
    val eventsList by viewModel.eventsState.collectAsState()

    // Dynamically retrieve context on the basis of active page for Universal AI helper
    val activePageContext = remember(activeTab, notesList, syllabusList, eventsList) {
        when (activeTab) {
            "Dashboard" -> {
                "Student is on Class 12th Board & JEE home study dashboard. Total syllabus completed: ${syllabusList.count { it.isCompletedJEE }} of ${syllabusList.size} chapters."
            }
            "Syllabus" -> {
                "User is browsing JEE/Board chapters. Complete Boards count: ${syllabusList.count { it.isCompletedBoards }}, JEE count: ${syllabusList.count { it.isCompletedJEE }}."
            }
            "Keep Notes" -> {
                "User is exploring customized offline NotebookLM notes and quizzes grouped by chapters."
            }
            "Sim Lab" -> {
                "User is simulating Physics Optics Convex Lens, circuit networks, or rotating 3D Bohr Atomic chemistry orbitals."
            }
            "Planner" -> {
                "User is reviewing chronological schedule. Calendar Registered milestones size: ${eventsList.size} items."
            }
            "Focus" -> {
                "User is running a deep work focus session to boost retention."
            }
            else -> "Student study dashboard."
        }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Prodigy Study Engine",
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                },
                actions = {
                    // Sync active state pill loader
                    if (viewModel.isSyncing) {
                        CircularProgressIndicator(
                            modifier = Modifier
                                .size(16.dp)
                                .padding(end = 4.dp),
                            strokeWidth = 2.dp
                        )
                    } else {
                        IconButton(onClick = { viewModel.triggerSync() }) {
                            Text("🔄", fontSize = 15.sp)
                        }
                    }

                    // Settings Dialog Trigger Cog Emojis
                    IconButton(onClick = { showSettingsDialog = true }) {
                        Text("⚙️", fontSize = 18.sp)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                    titleContentColor = MaterialTheme.colorScheme.onSurface
                )
            )
        },
        bottomBar = {
            NavigationBar(
                modifier = Modifier.testTag("app_navigation_bar"),
                containerColor = MaterialTheme.colorScheme.surface,
                tonalElevation = 4.dp
            ) {
                tabs.forEach { tab ->
                    val isSelected = activeTab == tab
                    val labelEmoji = when (tab) {
                        "Dashboard" -> "🎓"
                        "Syllabus" -> "📚"
                        "Keep Notes" -> "📝"
                        "Sim Lab" -> "🔬"
                        "Planner" -> "📅"
                        else -> "⏱️" // Focus
                    }

                    NavigationBarItem(
                        selected = isSelected,
                        onClick = { activeTab = tab },
                        icon = {
                            Text(labelEmoji, fontSize = 20.sp)
                        },
                        label = {
                            Text(
                                text = tab,
                                fontSize = 11.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                            )
                        },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = MaterialTheme.colorScheme.primary,
                            unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            selectedTextColor = MaterialTheme.colorScheme.primary,
                            unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            indicatorColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)
                        ),
                        modifier = Modifier.testTag("nav_item_$tab")
                    )
                }
            }
        },
        floatingActionButton = {
            // Ubiquitous AI Floating Assistant button
            FloatingActionButton(
                onClick = { showContextHelpDialog = true },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier
                    .padding(bottom = 16.dp)
                    .testTag("context_ai_fab"),
                shape = RoundedCornerShape(20.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("✨ Ask AI Buddy", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Layout dynamic active view
            when (activeTab) {
                "Dashboard" -> DashboardAndCoachView(viewModel = viewModel)
                "Syllabus" -> SubjectTrackerScreen(viewModel = viewModel)
                "Keep Notes" -> NotesManagerScreen(viewModel = viewModel)
                "Sim Lab" -> SimulationLabScreen(viewModel = viewModel)
                "Planner" -> CalendarScreen(viewModel = viewModel)
                "Focus" -> FocusTimerScreen(viewModel = viewModel)
            }
        }

        // Global PDF Viewer Notes Opener Overlay
        if (viewModel.activeNoteForViewer != null) {
            NotesOpenerViewer(viewModel = viewModel)
        }

        // Settings Dialog for Theme Toggles & Context
        if (showSettingsDialog) {
            AlertDialog(
                onDismissRequest = { showSettingsDialog = false },
                title = { Text("🎛 Study Center Settings", fontSize = 18.sp, fontWeight = FontWeight.Bold) },
                text = {
                    Column(
                        modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Text(
                            "Select Design Theme:",
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.primary
                        )

                        // 4 Beautiful Theme choices rows with radio button toggling
                        val themes = listOf("Elegant Light", "Minimal Blue", "Cosmic High-Contrast", "Deep Dark")
                        themes.forEach { theme ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (viewModel.activeTheme == theme) MaterialTheme.colorScheme.primary.copy(alpha = 0.15f) else Color.Transparent)
                                    .clickable { viewModel.activeTheme = theme }
                                    .padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                val emoji = when (theme) {
                                    "Elegant Light" -> "☀️"
                                    "Minimal Blue" -> "🌊"
                                    "Cosmic High-Contrast" -> "🌌"
                                    else -> "🖤"
                                }
                                Text(emoji, fontSize = 18.sp)
                                Text(theme, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                                if (viewModel.activeTheme == theme) {
                                    Text("✓", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                                }
                            }
                        }

                        Divider()

                        // Study Level Configurations
                        Text(
                            "Class Level & Target Stream:",
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Badge(containerColor = MaterialTheme.colorScheme.secondaryContainer) {
                                Text("Class 12th Board PCM", modifier = Modifier.padding(6.dp))
                            }
                            Badge(containerColor = MaterialTheme.colorScheme.secondaryContainer) {
                                Text("JEE Prep Focus - 2026", modifier = Modifier.padding(6.dp))
                            }
                        }

                        Divider()

                        // Synchronisation offline stats
                        Text("Sinc Status:", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        Text("Current Cache: offline ready\nStatus: ${viewModel.lastSyncedTime}", fontSize = 11.sp)
                    }
                },
                confirmButton = {
                    Button(onClick = { showSettingsDialog = false }) {
                        Text("Apply Changes")
                    }
                }
            )
        }

        // Contextual Overlay AI help Dialog
        if (showContextHelpDialog) {
            AlertDialog(
                onDismissRequest = { showContextHelpDialog = false },
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("🤖 Contextual AI Desk", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    }
                },
                text = {
                    Column(
                        modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        // Context banner indicating what the AI currently observes
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.5f))
                                .padding(8.dp)
                        ) {
                            Column {
                                Text(
                                    "✨ AI is observing: $activeTab page details",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.secondary
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    activePageContext,
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer
                                )
                            }
                        }

                        // Last coach response preview
                        val latestCoachReply = chatMessages.lastOrNull { it.sender == "coach" }
                        if (latestCoachReply != null) {
                            Text(
                                "Latest guidance snippet:",
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 12.sp
                            )
                            Card(
                                modifier = Modifier.fillMaxWidth().heightIn(max = 140.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                            ) {
                                Box(modifier = Modifier.fillMaxSize().padding(8.dp)) {
                                    Text(
                                        latestCoachReply.text,
                                        fontSize = 12.sp,
                                        modifier = Modifier.verticalScroll(rememberScrollState())
                                    )
                                }
                            }
                        }

                        // Prompt entry box
                        OutlinedTextField(
                            value = contextPromptInput,
                            onValueChange = { contextPromptInput = it },
                            placeholder = { Text("What does this graph mean? / Give me summary cards...", fontSize = 12.sp) },
                            modifier = Modifier.fillMaxWidth().testTag("context_prompt_field"),
                            shape = RoundedCornerShape(8.dp)
                        )
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            if (contextPromptInput.isNotBlank()) {
                                viewModel.sendMessageToCoach(contextPromptInput, activePageContext)
                                contextPromptInput = ""
                                showContextHelpDialog = false
                                // Toggle back to dashboard if they want to view full scrollable chats
                                activeTab = "Dashboard"
                            }
                        },
                        modifier = Modifier.testTag("context_submit_btn")
                    ) {
                        Text("Solve with Coach")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showContextHelpDialog = false }) {
                        Text("Cancel Desk")
                    }
                }
            )
        }
    }
}

// ==========================================
// ADVANCED GLOBAL IN-APP PDF VIEWER & EXPLORER
// ==========================================
@Composable
fun NotesOpenerViewer(viewModel: StudyViewModel) {
    val note = viewModel.activeNoteForViewer ?: return
    var isLandscape by remember { mutableStateOf(false) }
    var isFullScreen by remember { mutableStateOf(true) }
    var textScaleMultiplier by remember { mutableFloatStateOf(1f) }
    var showAiSummarizerInside by remember { mutableStateOf(false) }
    var aiSummaryText by remember { mutableStateOf("") }
    var isAiSummarizingNote by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    AlertDialog(
        onDismissRequest = { viewModel.activeNoteForViewer = null },
        modifier = Modifier
            .fillMaxWidth(if (isLandscape) 0.95f else 0.9f)
            .fillMaxHeight(0.95f),
        properties = androidx.compose.ui.window.DialogProperties(usePlatformDefaultWidth = false),
        title = null,
        text = {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.background)
                    .padding(12.dp)
            ) {
                // Top controls bar
                Row(
                    modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("📄 App PDF Viewer", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                        Badge(containerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)) {
                            Text(if (isLandscape) "Landscape Mode" else "Portrait Mode", fontSize = 9.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(2.dp))
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        IconButton(onClick = { isLandscape = !isLandscape }) {
                            Text(if (isLandscape) "📱" else "📟", fontSize = 16.sp)
                        }
                        IconButton(onClick = { isFullScreen = !isFullScreen }) {
                            Text(if (isFullScreen) "🔳" else "🔲", fontSize = 16.sp)
                        }
                        IconButton(onClick = { textScaleMultiplier = if (textScaleMultiplier >= 1.4f) 1f else textScaleMultiplier + 0.15f }) {
                            Text("🔍", fontSize = 16.sp)
                        }
                        IconButton(onClick = { viewModel.activeNoteForViewer = null }) {
                            Text("✖", fontSize = 16.sp)
                        }
                    }
                }

                // Main Reading Pane
                Row(
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Left Column: The Note PDF simulated text frame (adjustable portrait vs landscape spacing)
                    Card(
                        modifier = Modifier
                            .weight(if (isFullScreen) 1f else 0.55f)
                            .fillMaxHeight(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = CardDefaults.outlinedCardBorder()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(14.dp)
                                .verticalScroll(rememberScrollState())
                        ) {
                            Text(
                                text = note.title,
                                fontSize = (18 * textScaleMultiplier).sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                "Uploaded Stream: ${note.sourceStream} • Subject: ${note.subject}",
                                fontSize = 10.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Divider(modifier = Modifier.padding(vertical = 8.dp))
                            Text(
                                text = note.content,
                                fontSize = (13 * textScaleMultiplier).sp,
                                lineHeight = (18 * textScaleMultiplier).sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }

                    // Right Column: Mock AI Assistant summarizing column (for Split Screen mode)
                    if (!isFullScreen || showAiSummarizerInside) {
                        Card(
                            modifier = Modifier
                                .weight(if (isFullScreen) 1f else 0.45f)
                                .fillMaxHeight(),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.25f)),
                            border = CardDefaults.outlinedCardBorder()
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(10.dp)
                                    .verticalScroll(rememberScrollState()),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("🤖 NotebookLM Deep Summary", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                    if (isFullScreen) {
                                        IconButton(onClick = { showAiSummarizerInside = false }) {
                                            Text("✖", fontSize = 11.sp)
                                        }
                                    }
                                }

                                if (isAiSummarizingNote) {
                                    CircularProgressIndicator(modifier = Modifier.size(16.dp).align(Alignment.CenterHorizontally))
                                    Text("Analyzing PDF layout rules...", fontSize = 11.sp, modifier = Modifier.align(Alignment.CenterHorizontally))
                                } else if (aiSummaryText.isNotBlank()) {
                                    Text(aiSummaryText, fontSize = 12.sp, lineHeight = 16.sp, color = MaterialTheme.colorScheme.onSecondaryContainer)
                                } else {
                                    Text("Let Gemini analyze the whole document to formulate formulas and high-weighted exam cards instantly.", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Button(
                                        onClick = {
                                            isAiSummarizingNote = true
                                            scope.launch {
                                                val summary = GeminiService.generateStudyAdvice(
                                                    "Generate a comprehensive study index checklist and three key practice questions based on standard Board syllabus for this research document:\n${note.content}",
                                                    "In-app PDF analyzer"
                                                )
                                                aiSummaryText = summary
                                                isAiSummarizingNote = false
                                            }
                                        },
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text("✨ Summarize PDF", fontSize = 11.sp)
                                    }
                                }
                            }
                        }
                    }
                }

                // Footer Controls
                Row(
                    modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(onClick = { showAiSummarizerInside = !showAiSummarizerInside }) {
                        Text(if (showAiSummarizerInside) "Hide AI Split View" else "✨ Show AI Summarizer Pane", fontSize = 11.sp)
                    }
                    Button(onClick = { viewModel.activeNoteForViewer = null }) {
                        Text("Close Reader", fontSize = 11.sp)
                    }
                }
            }
        },
        confirmButton = {},
        dismissButton = {}
    )
}
