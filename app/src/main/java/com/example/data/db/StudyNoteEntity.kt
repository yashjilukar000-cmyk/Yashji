package com.example.data.db

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "study_notes")
data class StudyNoteEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val topic: String,
    val category: String,
    val summary: String,
    val bulletPointsJson: String,
    val quizJson: String,
    val timestamp: Long = System.currentTimeMillis()
)
