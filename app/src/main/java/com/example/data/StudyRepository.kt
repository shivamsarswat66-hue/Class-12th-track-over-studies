package com.example.data

import kotlinx.coroutines.flow.Flow

class StudyRepository(private val studyDao: StudyDao) {

    val allNotes: Flow<List<NoteUnit>> = studyDao.getAllNotesFlow()

    fun searchNotes(query: String): Flow<List<NoteUnit>> = studyDao.searchNotes(query)

    suspend fun insertNote(note: NoteUnit) {
        studyDao.insertNote(note)
    }

    suspend fun deleteNote(note: NoteUnit) {
        studyDao.deleteNote(note)
    }

    val syllabus: Flow<List<SyllabusChapter>> = studyDao.getFullSyllabusFlow()

    suspend fun updateSyllabusChapter(chapter: SyllabusChapter) {
        studyDao.updateSyllabusChapter(chapter)
    }

    val allEvents: Flow<List<StudySessionEvent>> = studyDao.getAllEventsFlow()

    suspend fun insertEvent(event: StudySessionEvent) {
        studyDao.insertEvent(event)
    }

    suspend fun deleteEvent(event: StudySessionEvent) {
        studyDao.deleteEvent(event)
    }

    val simSaves: Flow<List<SimulationSave>> = studyDao.getAllSimSavesFlow()

    suspend fun insertSimSave(save: SimulationSave) {
        studyDao.insertSimSave(save)
    }

    suspend fun deleteSimSave(save: SimulationSave) {
        studyDao.deleteSimSave(save)
    }
}
