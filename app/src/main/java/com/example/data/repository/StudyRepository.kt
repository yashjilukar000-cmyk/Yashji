package com.example.data.repository

import com.example.data.db.StudyDao
import com.example.data.db.StudyNoteEntity
import kotlinx.coroutines.flow.Flow

class StudyRepository(private val studyDao: StudyDao) {

    val allNotes: Flow<List<StudyNoteEntity>> = studyDao.getAllNotes()

    suspend fun saveStudyNote(
        topic: String,
        category: String,
        summary: String,
        bulletPointsJson: String,
        quizJson: String
    ): Long {
        val note = StudyNoteEntity(
            topic = topic,
            category = category,
            summary = summary,
            bulletPointsJson = bulletPointsJson,
            quizJson = quizJson,
            timestamp = System.currentTimeMillis()
        )
        return studyDao.insertNote(note)
    }

    suspend fun deleteNote(note: StudyNoteEntity) {
        studyDao.deleteNote(note)
    }
}
