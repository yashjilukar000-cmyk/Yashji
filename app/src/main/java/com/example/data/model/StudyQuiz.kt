package com.example.data.model

import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class QuizQuestion(
    val question: String,
    val options: List<String>,
    val correctOptionIndex: Int,
    val explanation: String
)

@JsonClass(generateAdapter = true)
data class FlashCard(
    val front: String,
    val back: String
)

@JsonClass(generateAdapter = true)
data class GeneratedStudyContent(
    val topic: String,
    val summary: String,
    val bulletPoints: List<String>,
    val quiz: List<QuizQuestion>,
    val flashcards: List<FlashCard> = emptyList()
)
