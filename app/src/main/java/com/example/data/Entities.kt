package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "notes_table")
data class NoteUnit(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val content: String,
    val subject: String,
    val isQuiz: Boolean = false,
    val isSlide: Boolean = false,
    val tags: String = "", // Comma-separated
    val sourceStream: String = "Manual Upload", // "NotebookLM", "Manual Upload", etc.
    val dateAdded: Long = System.currentTimeMillis(),
    val isDownloadedOffline: Boolean = true
)

@Entity(tableName = "syllabus_table")
data class SyllabusChapter(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val subject: String, // "Physics", "Chemistry", "Mathematics"
    val chapterName: String,
    val isCompletedJEE: Boolean = false,
    val isCompletedBoards: Boolean = false,
    val boardImportance: String = "Medium", // "High", "Medium", "Low"
    val jeeWeightage: String = "Medium" // "High", "Medium", "Low"
)

@Entity(tableName = "study_events_table")
data class StudySessionEvent(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val description: String,
    val eventType: String, // "Exam", "Assignment", "Study Session", "Deadline"
    val subject: String,
    val dateEpochDay: Long, // Epoch day for calendar grouping
    val isCompleted: Boolean = false
)

@Entity(tableName = "simulation_save_table")
data class SimulationSave(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val simType: String, // "Physics Circuit", "Physics Optics", "Chemistry Collision"
    val saveName: String,
    val parametersJson: String,
    val savedAt: Long = System.currentTimeMillis()
)
