package com.example.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface StudyDao {

    // --- Notes operations ---
    @Query("SELECT * FROM notes_table ORDER BY dateAdded DESC")
    fun getAllNotesFlow(): Flow<List<NoteUnit>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNote(note: NoteUnit)

    @Delete
    suspend fun deleteNote(note: NoteUnit)

    @Query("SELECT * FROM notes_table WHERE title LIKE '%' || :query || '%' OR content LIKE '%' || :query || '%' OR tags LIKE '%' || :query || '%'")
    fun searchNotes(query: String): Flow<List<NoteUnit>>


    // --- Syllabus operations ---
    @Query("SELECT * FROM syllabus_table ORDER BY id ASC")
    fun getFullSyllabusFlow(): Flow<List<SyllabusChapter>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSyllabusChapters(chapters: List<SyllabusChapter>)

    @Update
    suspend fun updateSyllabusChapter(chapter: SyllabusChapter)

    @Query("SELECT COUNT(*) FROM syllabus_table")
    suspend fun getTotalSyllabusCount(): Int


    // --- Study Events (Calendar) operations ---
    @Query("SELECT * FROM study_events_table ORDER BY dateEpochDay ASC")
    fun getAllEventsFlow(): Flow<List<StudySessionEvent>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEvent(event: StudySessionEvent)

    @Delete
    suspend fun deleteEvent(event: StudySessionEvent)


    // --- Simulation saves ---
    @Query("SELECT * FROM simulation_save_table ORDER BY savedAt DESC")
    fun getAllSimSavesFlow(): Flow<List<SimulationSave>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSimSave(save: SimulationSave)

    @Delete
    suspend fun deleteSimSave(save: SimulationSave)
}
