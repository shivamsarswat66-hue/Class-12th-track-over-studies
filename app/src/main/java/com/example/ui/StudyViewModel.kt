package com.example.ui

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.api.GeminiService
import com.example.data.*
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class CoachMessage(
    val sender: String, // "user" or "coach"
    val text: String,
    val timestamp: Long = System.currentTimeMillis()
)

@OptIn(ExperimentalCoroutinesApi::class)
class StudyViewModel(application: Application) : AndroidViewModel(application) {

    private val studyDao = AppDatabase.getDatabase(application, viewModelScope).studyDao()
    private val repository = StudyRepository(studyDao)

    // --- Online/Offline Sync State ---
    var isOfflineMode by mutableStateOf(false)
        private set

    var isSyncing by mutableStateOf(false)
        private set

    var lastSyncedTime by mutableStateOf("Synced 1 min ago")
        private set

    fun toggleOfflineMode() {
        isOfflineMode = !isOfflineMode
        if (!isOfflineMode) {
            triggerSync()
        }
    }

    fun triggerSync() {
        if (isOfflineMode) return
        viewModelScope.launch {
            isSyncing = true
            kotlinx.coroutines.delay(1200) // Visual simulator for sync
            isSyncing = false
            lastSyncedTime = "Synced just now"
        }
    }

    // --- Notes Management State ---
    var notesSearchQuery by mutableStateOf("")

    val notesListState: StateFlow<List<NoteUnit>> = snapshotFlow { notesSearchQuery }
        .flatMapLatest { query ->
            if (query.isBlank()) {
                repository.allNotes
            } else {
                repository.searchNotes(query)
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun upvoteDownvoteNote(note: NoteUnit, newTags: String) {
        viewModelScope.launch {
            repository.insertNote(note.copy(tags = newTags))
            triggerSync()
        }
    }

    fun createNote(title: String, content: String, subject: String, flags: Pair<Boolean, Boolean>, tags: String, source: String = "Manual Upload") {
        viewModelScope.launch {
            val newNote = NoteUnit(
                title = title.ifBlank { "Untitled Note" },
                content = content,
                subject = subject,
                isQuiz = flags.first,
                isSlide = flags.second,
                tags = tags,
                sourceStream = source,
                isDownloadedOffline = true
            )
            repository.insertNote(newNote)
            triggerSync()
        }
    }

    fun deleteNote(note: NoteUnit) {
        viewModelScope.launch {
            repository.deleteNote(note)
            triggerSync()
        }
    }

    fun importFromNotebookLM(type: String) { // "Slides" or "Quizzes"
        viewModelScope.launch {
            isSyncing = true
            kotlinx.coroutines.delay(800)
            isSyncing = false
            
            if (type == "Quizzes") {
                val mockQuiz = NoteUnit(
                    title = "✍️ NotebookLM Quiz: Semiconductor Diodes (JEE)",
                    content = "Questions:\n1. Explain the mechanism of Zener Breakdown under reverse bias.\n2. In a p-n junction, forward bias decreases the width of the depletion layer. Show with an energy band schematic.\n3. A photodiode is fabricated from a semiconductor with a band gap of 2.8 eV. Can it detect a wavelength of 6000 nm?",
                    subject = "Physics",
                    isQuiz = true,
                    tags = "notebooklm, quiz, semiconductor, jee",
                    sourceStream = "NotebookLM"
                )
                repository.insertNote(mockQuiz)
            } else {
                val mockSlides = NoteUnit(
                    title = "📸 NotebookLM Slide: Electromagnetic Induction Summary",
                    content = "Key takeaways from NotebookLM slide lecture:\n- Faraday's Law: ε = -dΦ/dt\n- Lenz's Law: Induced current opposes the change in flux.\n- Self Induction: L = N * Φ / I. Induced EMF: ε = -L * dI/dt\n- Mutual Induction: M of concentric coplanar loops is μ_0 * π * r^2 / (2 * R).",
                    subject = "Physics",
                    isSlide = true,
                    tags = "notebooklm, slide, emi, board",
                    sourceStream = "NotebookLM"
                )
                repository.insertNote(mockSlides)
            }
            triggerSync()
        }
    }

    // --- Syllabus State ---
    val syllabusState: StateFlow<List<SyllabusChapter>> = repository.syllabus
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun toggleSyllabusProgress(chapter: SyllabusChapter, forJEE: Boolean) {
        viewModelScope.launch {
            val updated = if (forJEE) {
                chapter.copy(isCompletedJEE = !chapter.isCompletedJEE)
            } else {
                chapter.copy(isCompletedBoards = !chapter.isCompletedBoards)
            }
            repository.updateSyllabusChapter(updated)
            triggerSync()
        }
    }

    // --- Calendar Events State ---
    val eventsState: StateFlow<List<StudySessionEvent>> = repository.allEvents
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun scheduleEvent(title: String, description: String, type: String, subject: String, epochDay: Long) {
        viewModelScope.launch {
            val event = StudySessionEvent(
                title = title.ifBlank { "Study Target" },
                description = description,
                eventType = type,
                subject = subject,
                dateEpochDay = epochDay
            )
            repository.insertEvent(event)
            triggerSync()
        }
    }

    fun deleteEvent(event: StudySessionEvent) {
        viewModelScope.launch {
            repository.deleteEvent(event)
            triggerSync()
        }
    }

    // --- Dynamic Theme & Global Visualizer States ---
    var activeTheme by mutableStateOf("Elegant Light")
    var activeNoteForViewer by mutableStateOf<NoteUnit?>(null)

    // --- Simulation States ---
    val simSavesState: StateFlow<List<SimulationSave>> = repository.simSaves
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun saveSimulationState(type: String, name: String, parametersJson: String) {
        viewModelScope.launch {
            val save = SimulationSave(
                simType = type,
                saveName = name,
                parametersJson = parametersJson
            )
            repository.insertSimSave(save)
            triggerSync()
        }
    }

    fun deleteSimSave(save: SimulationSave) {
        viewModelScope.launch {
            repository.deleteSimSave(save)
            triggerSync()
        }
    }

    // --- Automated PDF NotebookLM Classifier ---
    fun uploadAndAnalyzePdf(mockFileName: String, mockRawTextContent: String) {
        viewModelScope.launch {
            isSyncing = true
            kotlinx.coroutines.delay(1000)
            isSyncing = false

            val prompt = """
                Analyze the following text content of a student PDF document:
                "$mockRawTextContent"
                
                Please extract or predict:
                1. Which single Class 12 Chapter of Physics, Chemistry, or Mathematics it primarily belongs to (e.g., Electrostatics, Ray Optics, Chemical Kinetics, Coordination Compounds, Solutions, Integrals).
                2. Create an academically precise, elegant name/title for this PDF based on its content purpose (e.g., for a quiz on formulas, name it "Capacitor Energy Storage Formula Quiz"; for summary slide notes, name it "Chemical Kinetics Rate Reaction Summary Slides"). Name it beautifully!
                
                Respond in exactly this line format:
                Chapter: <Chapter Name>
                Title: <AI Named Title>
                Subject: <Physics, Chemistry, or Mathematics>
                Type: <Notes or Quiz or Slide>
            """.trimIndent()

            val aiResponse = GeminiService.generateStudyAdvice(prompt, "PDF automated classifier content analyzer")

            var detectedChapter = "Electrostatics"
            var detectedTitle = "NotebookLM: $mockFileName"
            var detectedSubject = "Physics"
            var isQuiz = false
            var isSlide = false

            val lines = aiResponse.split("\n")
            for (line in lines) {
                val lower = line.lowercase()
                when {
                    lower.contains("chapter:") -> detectedChapter = line.substringAfter(":").trim()
                    lower.contains("title:") -> detectedTitle = line.substringAfter(":").trim().removeSurrounding("\"")
                    lower.contains("subject:") -> detectedSubject = line.substringAfter(":").trim()
                    lower.contains("type:") -> {
                        val tStr = line.substringAfter(":").trim().lowercase()
                        isQuiz = tStr.contains("quiz")
                        isSlide = tStr.contains("slide") || tStr.contains("presentation") || tStr.contains("notes")
                    }
                }
            }

            val newNote = NoteUnit(
                title = detectedTitle.ifBlank { "NotebookLM: $mockFileName" },
                content = "Analyzed content of uploaded PDF document [$mockFileName]:\n\n" +
                        "$mockRawTextContent\n\n" +
                        "📚 AI Auto-Categorizer Analysis Complete:\n" +
                        "- Chapter Placement: $detectedChapter\n" +
                        "- Subject Division: $detectedSubject\n" +
                        "- Content Type: ${if (isQuiz) "Interactive Quiz Assessment" else "Summary Core Study Slides"}\n" +
                        "- Source: Unified NotebookLM Stream Hub",
                subject = detectedSubject,
                isQuiz = isQuiz,
                isSlide = isSlide,
                tags = "$detectedChapter, notebooklm, $detectedSubject, ai-analyzed, pdf",
                sourceStream = "NotebookLM",
                isDownloadedOffline = true
            )

            repository.insertNote(newNote)
            triggerSync()
        }
    }

    // --- Syllabus Advanced Chapter Study Material Generator (using Gemini 3.1 Pro) ---
    var isGeneratingSyllabusNote by mutableStateOf(false)
        private set

    fun generateChapterStudyMaterial(chapter: SyllabusChapter) {
        viewModelScope.launch {
            isGeneratingSyllabusNote = true
            
            val prompt = """
                Generate extremely detailed board examination derivations and JEE core formulas for Class 12 Chapter "${chapter.chapterName}" of subject "${chapter.subject}".
                Provide:
                1. Key Concepts & Definitions
                2. Core Derivations (step-by-step math layout)
                3. Fast Shortcut Tricks for JEE Main
                4. Typical mock questions (one boards style, one JEE style) with solution outlines.
                
                Name your response with highly structured markdown format.
            """.trimIndent()
            
            // Generate using gemini-3.1-pro-preview endpoint
            val studyGuideContent = GeminiService.generateStudyAdvice(prompt, "Syllabus Generation for ${chapter.chapterName}", "gemini-3.1-pro-preview")
            
            val newNote = NoteUnit(
                title = "✨ AI Pro Study Guide: ${chapter.chapterName}",
                content = studyGuideContent,
                subject = chapter.subject,
                isQuiz = false,
                isSlide = true,
                tags = "${chapter.chapterName}, study-guide, boards, jee, chemistry",
                sourceStream = "Gemini Pro",
                isDownloadedOffline = true
            )
            
            repository.insertNote(newNote)
            isGeneratingSyllabusNote = false
            triggerSync()
        }
    }

    // --- Planner AI Optimizer ---
    private val _isOptimizingPlanner = MutableStateFlow(false)
    val isOptimizingPlanner: StateFlow<Boolean> = _isOptimizingPlanner

    fun optimizePlannerWithAI(userExamPrompt: String = "Please generate an optimal standard revision plan for the next 7 days for my Class 12 Boards and JEE Main.") {
        viewModelScope.launch {
            _isOptimizingPlanner.value = true
            isSyncing = true
            isCoachThinking = true
            
            val prompt = """
                The student is preparing Class 12 Boards and JEE in standard PCM. They gave this calendar scheduling requirement / exam target dates:
                "$userExamPrompt"
                
                Based on this, suggest exactly 3 critical chronological study session tasks starting from today.
                Identify appropriate Subjects (Physics, Chemistry, or Mathematics) and relative Offset Days (0 for today, 1 for tomorrow, 2 for day after).
                
                Respond EXACTLY with this task layout block for each task:
                [TASK_START]
                Title: <Title Here>
                Subject: <Physics/Chemistry/Mathematics>
                OffsetDays: <0/1/2/3>
                Details: <Details Here>
                [TASK_END]
            """.trimIndent()
            
            val rawResponse = GeminiService.generateStudyAdvice(prompt, "Planner Target Optimizer")
            
            val todayEpochDay = java.time.LocalDate.now().toEpochDay()
            val blocks = rawResponse.split("[TASK_START]")
            for (block in blocks) {
                if (block.contains("[TASK_END]")) {
                    val contentBlock = block.substringBefore("[TASK_END]")
                    val title = contentBlock.substringAfter("Title:").substringBefore("\n").trim()
                    val subject = contentBlock.substringAfter("Subject:").substringBefore("\n").trim()
                    val offsetDaysStr = contentBlock.substringAfter("OffsetDays:").substringBefore("\n").trim()
                    val details = contentBlock.substringAfter("Details:").substringBefore("\n").trim()
                    
                    val offsetDays = offsetDaysStr.toLongOrNull() ?: 0L
                    
                    val event = StudySessionEvent(
                        title = title.ifBlank { "Optimized Target" },
                        description = details,
                        eventType = "Study Session",
                        subject = if (subject in listOf("Physics", "Chemistry", "Mathematics")) subject else "General",
                        dateEpochDay = todayEpochDay + offsetDays
                    )
                    repository.insertEvent(event)
                }
            }
            
            isCoachThinking = false
            isSyncing = false
            _isOptimizingPlanner.value = false
            triggerSync()
        }
    }

    // --- AI Study Coach Chat State ---
    var coachMessages = mutableStateOf<List<CoachMessage>>(
        listOf(
            CoachMessage("coach", "Hello Shivam (shivamsarswat66@gmail.com)! 👋 I am your custom Gemini study advisor.\n\nAsk me any concept from Class 12th physics, chemistry or math, or request a custom study timeline to boost your Board Exam and JEE rankings! Let's conquer PCM together!")
        )
    )
        private set

    var isCoachThinking by mutableStateOf(false)
        private set

    fun sendMessageToCoach(text: String, currentContext: String = "") {
        if (text.isBlank()) return
        val currentList = coachMessages.value.toMutableList()
        currentList.add(CoachMessage("user", text))
        coachMessages.value = currentList

        viewModelScope.launch {
            isCoachThinking = true
            val response = GeminiService.generateStudyAdvice(text, currentContext, "gemini-3.5-flash")
            isCoachThinking = false
            val updatedList = coachMessages.value.toMutableList()
            updatedList.add(CoachMessage("coach", response))
            coachMessages.value = updatedList
        }
    }

    fun clearCoachMessages() {
        coachMessages.value = listOf(
            CoachMessage("coach", "Tutor Chat restarted! Talk to me about organic mechanisms or physical formulas.")
        )
    }
}
