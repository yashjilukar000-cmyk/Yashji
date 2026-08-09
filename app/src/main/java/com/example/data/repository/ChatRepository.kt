package com.example.data.repository

import com.example.data.db.ChatDao
import com.example.data.db.ChatMessageEntity
import kotlinx.coroutines.flow.Flow

class ChatRepository(private val chatDao: ChatDao) {

    val allMessages: Flow<List<ChatMessageEntity>> = chatDao.getAllMessages()

    suspend fun saveMessage(sender: String, text: String, language: String = "English") {
        val message = ChatMessageEntity(
            sender = sender,
            text = text,
            language = language,
            timestamp = System.currentTimeMillis()
        )
        chatDao.insertMessage(message)
    }

    suspend fun clearHistory() {
        chatDao.clearHistory()
    }
}
