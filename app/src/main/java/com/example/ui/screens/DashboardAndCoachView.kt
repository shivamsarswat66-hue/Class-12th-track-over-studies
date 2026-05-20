package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.CoachMessage
import com.example.ui.StudyViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalAnimationApi::class, ExperimentalMaterial3Api::class)
@Composable
fun DashboardAndCoachView(
    viewModel: StudyViewModel,
    modifier: Modifier = Modifier
) {
    val syllabusList by viewModel.syllabusState.collectAsState()
    val chatMessages by viewModel.coachMessages

    var promptInput by remember { mutableStateOf("") }
    val scope = rememberCoroutineScope()

    // Subject subsegment modal entry state
    var selectedSubjectDetails by remember { mutableStateOf<String?>(null) }

    // Dummy recommended daily modules customized for class 12 and JEE
    val subjectModules = remember {
        mapOf(
            "Physics" to listOf(
                "⚡ Task 1: NCERT Parallel plate capacitor derivation (Boards Focus)",
                "⚡ Task 2: JEE Main 2024 Electrostatics PYQs - (15 Questions)",
                "⚡ Task 3: Simulating lens ray intersections at focal point (Optics)"
            ),
            "Chemistry" to listOf(
                "🧪 Task 1: Complete SN1/SN2 distinction sheet (Boards & JEE Core)",
                "🧪 Task 2: Practice Raoult's law numerical questions",
                "🧪 Task 3: Study Cobalt complex structures and balance orbital coordinate bonds"
            ),
            "Mathematics" to listOf(
                "🧮 Task 1: Attempt past 10-year Boards integration questions",
                "🧮 Task 2: JEE Advanced 2023 Calculus derivatives worksheet",
                "🧮 Task 3: Verify 3D line intersection skew geometry formulae"
            ),
            "General" to listOf(
                "📚 Task 1: Take 30-min timer focus session with offline slides",
                "📚 Task 2: Sync draft NotebookLM revision notes"
            )
        )
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState())
    ) {
        // Status Bar & Header Row (matching HTML mockup structure)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "CLASS 12TH • JEE 2026",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF44474E),
                    letterSpacing = 1.sp
                )
                Text(
                    text = "Hi, Prodigy 👋",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF001D35)
                )
            }
            
            // Avatar and Offline/Online interactive Toggle badge
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (viewModel.isOfflineMode) Color(0x18FF5252) else Color(0x184CAF50))
                        .clickable { viewModel.toggleOfflineMode() }
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .clip(CircleShape)
                            .background(if (viewModel.isOfflineMode) Color(0xFFFF5252) else Color(0xFF4CAF50))
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (viewModel.isOfflineMode) "OFFLINE" else "ONLINE",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (viewModel.isOfflineMode) Color(0xFFFF5252) else Color(0xFF4CAF50)
                    )
                }

                // Avatar bubble
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFD3E3FD))
                        .clickable { viewModel.toggleOfflineMode() },
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(24.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF005AC1))
                    )
                }
            }
        }

        // Circular dynamic overall progress ring
        val totalChapters = syllabusList.size
        val completedChapters = syllabusList.count { it.isCompletedJEE }
        val pct = if (totalChapters > 0) (completedChapters * 100) / totalChapters else 72
        val pctFloat = if (totalChapters > 0) completedChapters.toFloat() / totalChapters else 0.72f
        val leftModules = if (totalChapters > 0) totalChapters - completedChapters else 12

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            border = CardDefaults.outlinedCardBorder()
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.size(52.dp)
                ) {
                    CircularProgressIndicator(
                        progress = { pctFloat },
                        modifier = Modifier.fillMaxSize(),
                        color = Color(0xFF005AC1),
                        strokeWidth = 5.dp,
                        trackColor = Color(0xFFF0F0F0)
                    )
                    Text(
                        text = "$pct%",
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp,
                        color = Color(0xFF001D35)
                    )
                }

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Overall Progress",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = Color(0xFF001D35)
                    )
                    Text(
                        text = "$leftModules modules left for JEE Revision",
                        fontSize = 12.sp,
                        color = Color(0xFF44474E)
                    )
                }

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFFE8F0FF))
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "ON TRACK",
                        fontWeight = FontWeight.Bold,
                        fontSize = 10.sp,
                        color = Color(0xFF005AC1)
                    )
                }
            }
        }

        // Beautiful Gradient Gemini AI Coach Banner (Now Fully Reactive & Interactive!)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 20.dp)
                .clip(RoundedCornerShape(24.dp))
                .background(
                    Brush.linearGradient(
                        colors = listOf(
                            MaterialTheme.colorScheme.primary,
                            MaterialTheme.colorScheme.secondary
                        )
                    )
                )
        ) {
            Column(
                modifier = Modifier.padding(18.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color.White.copy(alpha = 0.2f))
                                .padding(6.dp)
                        ) {
                            Text("✨", fontSize = 14.sp)
                        }
                        Text(
                            text = "GEMINI 3.5 FLASH COACH",
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp,
                            color = Color.White,
                            letterSpacing = 1.sp
                        )
                    }

                    // Simple thinking status badge
                    if (viewModel.isCoachThinking) {
                        Badge(containerColor = Color.White.copy(alpha = 0.35f), contentColor = Color.White) {
                            Text("Coach is thinking...", fontSize = 10.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(4.dp))
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Dynamically fetch and present the most recent message written by the coach
                val lastResponseText = chatMessages.lastOrNull { it.sender == "coach" }?.text
                    ?: "Ask me study milestones! Tap the interactive buttons below to test physics equations."

                Text(
                    text = lastResponseText,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color.White,
                    lineHeight = 18.sp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 160.dp)
                        .verticalScroll(rememberScrollState())
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Miniature quick input desk directly in the coach card
                var quickCoachPrompt by remember { mutableStateOf("") }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = quickCoachPrompt,
                        onValueChange = { quickCoachPrompt = it },
                        placeholder = { Text("Ask Coach instantly...", fontSize = 11.sp, color = Color.White.copy(alpha = 0.6f)) },
                        modifier = Modifier.weight(1f),
                        singleLine = true,
                        textStyle = MaterialTheme.typography.bodySmall.copy(color = Color.White),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedContainerColor = Color.White.copy(alpha = 0.12f),
                            unfocusedContainerColor = Color.White.copy(alpha = 0.12f),
                            focusedBorderColor = Color.White.copy(alpha = 0.5f),
                            unfocusedBorderColor = Color.White.copy(alpha = 0.3f)
                        ),
                        shape = RoundedCornerShape(12.dp)
                    )

                    Button(
                        onClick = {
                            if (quickCoachPrompt.isNotBlank()) {
                                viewModel.sendMessageToCoach(quickCoachPrompt)
                                quickCoachPrompt = ""
                            }
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color.White,
                            contentColor = MaterialTheme.colorScheme.primary
                        ),
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = "Ask",
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp
                        )
                    }

                    // Demo plan button
                    OutlinedButton(
                        onClick = {
                            viewModel.sendMessageToCoach("Plan capacitor study sessions")
                        },
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = Color.White
                        ),
                        border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.5f)),
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Text("Plan Desk", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Learning Modules section
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Bottom
        ) {
            Text(
                text = "LEARNING MODULES",
                fontWeight = FontWeight.Bold,
                fontSize = 11.sp,
                color = Color(0xFF44474E),
                letterSpacing = 1.5.sp
            )
            Text(
                text = "Track Syllabus",
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp,
                color = Color(0xFF005AC1)
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            SubjectTile(
                subjectName = "Physics",
                emoji = "⚡",
                totalChapters = syllabusList.count { it.subject == "Physics" },
                completedCount = syllabusList.count { it.subject == "Physics" && it.isCompletedJEE },
                themeColor = Color(0xFF005AC1),
                onClick = { selectedSubjectDetails = "Physics" },
                modifier = Modifier.weight(1f).testTag("tile_physics")
            )

            SubjectTile(
                subjectName = "Chemistry",
                emoji = "🧪",
                totalChapters = syllabusList.count { it.subject == "Chemistry" },
                completedCount = syllabusList.count { it.subject == "Chemistry" && it.isCompletedJEE },
                themeColor = Color(0xFFF27D26),
                onClick = { selectedSubjectDetails = "Chemistry" },
                modifier = Modifier.weight(1f).testTag("tile_chemistry")
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth().padding(bottom = 24.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            SubjectTile(
                subjectName = "Mathematics",
                emoji = "🧮",
                totalChapters = syllabusList.count { it.subject == "Mathematics" },
                completedCount = syllabusList.count { it.subject == "Mathematics" && it.isCompletedJEE },
                themeColor = Color(0xFF6750A4),
                onClick = { selectedSubjectDetails = "Mathematics" },
                modifier = Modifier.weight(1f).testTag("tile_math")
            )

            SubjectTile(
                subjectName = "General Desk",
                emoji = "🎒",
                totalChapters = 2,
                completedCount = 1,
                themeColor = Color(0xFF725C00),
                onClick = { selectedSubjectDetails = "General" },
                modifier = Modifier.weight(1f).testTag("tile_general")
            )
        }

        // PERSONALIZED AI COACH INTEGRATION CHAT WIDGET
        Text(
            "🤖 Gemini Real-time Study Coach",
            fontWeight = FontWeight.Bold,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface
        )
        Text(
            "Direct interface with Gemini 3.5 Flash for notes understanding & concept explanation.",
            fontSize = 12.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(bottom = 8.dp)
        )

        // Mock Chat Container
        Card(
            modifier = Modifier.fillMaxWidth().height(320.dp).padding(bottom = 12.dp),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)),
            border = CardDefaults.outlinedCardBorder()
        ) {
            Box(modifier = Modifier.fillMaxSize().padding(12.dp)) {
                // Chats listing helper
                LazyColumn(
                    modifier = Modifier.fillMaxSize().padding(bottom = 60.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    reverseLayout = true
                ) {
                    val reversedMsg = chatMessages.reversed()
                    items(reversedMsg) { msg ->
                        val isUser = msg.sender == "user"
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start
                        ) {
                            Box(
                                modifier = Modifier
                                    .clip(
                                        RoundedCornerShape(
                                            topStart = 12.dp,
                                            topEnd = 12.dp,
                                            bottomStart = if (isUser) 12.dp else 0.dp,
                                            bottomEnd = if (isUser) 0.dp else 12.dp
                                        )
                                    )
                                    .background(
                                        if (isUser) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant
                                    )
                                    .padding(10.dp)
                                    .widthIn(max = 240.dp)
                            ) {
                                Text(
                                    text = msg.text,
                                    fontSize = 13.sp,
                                    color = if (isUser) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }

                    if (viewModel.isCoachThinking) {
                        item {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp, 12.dp, 12.dp, 0.dp))
                                    .background(MaterialTheme.colorScheme.surfaceVariant)
                                    .padding(10.dp)
                                    .widthIn(max = 240.dp)
                            ) {
                                Text("Coach is thinking...", fontSize = 12.sp, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                }

                // Chat Input box positioned at bottom
                Row(
                    modifier = Modifier.fillMaxWidth().align(Alignment.BottomCenter),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = promptInput,
                        onValueChange = { promptInput = it },
                        placeholder = { Text("Ask study guides / equations...", fontSize = 12.sp) },
                        modifier = Modifier.weight(1f).testTag("coach_input"),
                        shape = RoundedCornerShape(24.dp),
                        maxLines = 2,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = MaterialTheme.colorScheme.surface,
                            unfocusedContainerColor = MaterialTheme.colorScheme.surface
                        )
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Button(
                        onClick = {
                            viewModel.sendMessageToCoach(promptInput)
                            promptInput = ""
                        },
                        modifier = Modifier.testTag("send_coach_btn").size(44.dp),
                        shape = CircleShape,
                        contentPadding = PaddingValues(0.dp)
                    ) {
                        Text("↩", fontSize = 18.sp, textAlign = TextAlign.Center)
                    }
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            TextButton(
                onClick = { viewModel.clearCoachMessages() },
                modifier = Modifier.testTag("reset_chat_btn")
            ) {
                Text("🧹 Restart Tutor Chat", fontSize = 12.sp)
            }

            TextButton(onClick = {
                viewModel.sendMessageToCoach("Explain Snell's law derivation step by step for my Class 12 Boards.")
            }) {
                Text("💡 Demo Boards Hint", fontSize = 12.sp)
            }
        }

        // SUBJECT POPUP DETAILS MODAL
        if (selectedSubjectDetails != null) {
            val subj = selectedSubjectDetails!!
            val tasks = subjectModules[subj] ?: emptyList()

            AlertDialog(
                onDismissRequest = { selectedSubjectDetails = null },
                title = { Text("$subj Daily Modules & Studies") },
                text = {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "Daily checklist adapted to your exam speed dates:",
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.primary
                        )

                        tasks.forEach { task ->
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                            ) {
                                Text(
                                    text = task,
                                    fontSize = 12.sp,
                                    modifier = Modifier.padding(10.dp),
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "💡 Study Note tip: NotebookLM slides are accessible offline under notes folder.",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                confirmButton = {
                    Button(onClick = { selectedSubjectDetails = null }) {
                        Text("Dismiss Desk")
                    }
                }
            )
        }
    }
}

@Composable
fun SubjectTile(
    subjectName: String,
    emoji: String,
    totalChapters: Int,
    completedCount: Int,
    themeColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable { onClick() },
        colors = CardDefaults.cardColors(
            containerColor = themeColor.copy(alpha = 0.08f)
        ),
        border = CardDefaults.outlinedCardBorder()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.Start
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(themeColor.copy(alpha = 0.15f)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(emoji, fontSize = 18.sp)
                }

                Text(
                    text = "Lvl 12",
                    fontSize = 10.sp,
                    color = themeColor,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = subjectName,
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = "$completedCount/$totalChapters Completed",
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontWeight = FontWeight.Medium
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Micro progress indicator bar
            val progress = if (totalChapters > 0) completedCount.toFloat() / totalChapters else 0f
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier.fillMaxWidth().height(4.dp).clip(RoundedCornerShape(2.dp)),
                color = themeColor,
                trackColor = themeColor.copy(alpha = 0.15f)
            )
        }
    }
}
