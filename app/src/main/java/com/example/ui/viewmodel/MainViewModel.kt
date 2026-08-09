package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.db.AiBharatDatabase
import com.example.data.db.ChatMessageEntity
import com.example.data.db.ExpenseEntity
import com.example.data.db.StudyNoteEntity
import com.example.data.model.GeneratedStudyContent
import com.example.data.model.QuizQuestion
import com.example.data.repository.ChatRepository
import com.example.data.repository.ExpenseRepository
import com.example.data.repository.GeminiRepository
import com.example.data.repository.StudyRepository
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val db = AiBharatDatabase.getDatabase(application)
    private val expenseRepo = ExpenseRepository(db.expenseDao())
    private val studyRepo = StudyRepository(db.studyDao())
    private val chatRepo = ChatRepository(db.chatDao())
    private val geminiRepo = GeminiRepository()

    private val moshi = Moshi.Builder().add(KotlinJsonAdapterFactory()).build()

    // App Navigation & Settings State
    val activeTab = MutableStateFlow(0) // 0: Home, 1: Desi AI, 2: Study AI, 3: Hisab
    val isDarkTheme = MutableStateFlow(false)

    // Daily Smart AI Tip Card State
    val smartAiTip = MutableStateFlow("💡 *Smart Hisab Tip*: Track small daily expenses like Chai (₹15) and snacks to save ₹1,500+ monthly!")
    val isTipLoading = MutableStateFlow(false)

    // Chat AI State
    val selectedLanguage = MutableStateFlow("English")
    val isChatLoading = MutableStateFlow(false)
    val chatMessages: StateFlow<List<ChatMessageEntity>> = chatRepo.allMessages
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Study AI State
    val isStudyLoading = MutableStateFlow(false)
    val currentStudyContent = MutableStateFlow<GeneratedStudyContent?>(null)
    val studyNotes: StateFlow<List<StudyNoteEntity>> = studyRepo.allNotes
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Interactive Quiz Dialog State
    val activeQuizQuestions = MutableStateFlow<List<QuizQuestion>?>(null)
    val activeQuizTopic = MutableStateFlow("")

    // Expenses State
    val expenses: StateFlow<List<ExpenseEntity>> = expenseRepo.allExpenses
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    init {
        // Pre-populate sample default data if database is empty on first launch
        viewModelScope.launch {
            refreshAiTip()
            prepopulateInitialDataIfNeeded()
        }
    }

    fun setTab(index: Int) {
        activeTab.value = index
    }

    fun toggleDarkTheme() {
        isDarkTheme.value = !isDarkTheme.value
    }

    fun refreshAiTip() {
        viewModelScope.launch {
            isTipLoading.value = true
            smartAiTip.value = geminiRepo.generateAiTip()
            isTipLoading.value = false
        }
    }

    // --- Desi AI Assistant Actions ---
    fun sendChatMessage(userText: String) {
        if (userText.isBlank()) return
        val lang = selectedLanguage.value

        viewModelScope.launch {
            // Save user message
            chatRepo.saveMessage(sender = "USER", text = userText, language = lang)
            isChatLoading.value = true

            // Generate AI Response
            val aiResponse = geminiRepo.generateChatResponse(userText, lang)
            chatRepo.saveMessage(sender = "AI", text = aiResponse, language = lang)

            isChatLoading.value = false
        }
    }

    fun clearChatHistory() {
        viewModelScope.launch {
            chatRepo.clearHistory()
        }
    }

    // --- Study AI Actions ---
    fun generateStudyContent(topic: String) {
        if (topic.isBlank()) return
        viewModelScope.launch {
            isStudyLoading.value = true
            val content = geminiRepo.generateStudyContent(topic)
            currentStudyContent.value = content

            // Save to Room DB
            val bulletJson = try {
                val listType = Types.newParameterizedType(List::class.java, String::class.java)
                moshi.adapter<List<String>>(listType).toJson(content.bulletPoints)
            } catch (e: Exception) { "[]" }

            val quizJson = try {
                val listType = Types.newParameterizedType(List::class.java, QuizQuestion::class.java)
                moshi.adapter<List<QuizQuestion>>(listType).toJson(content.quiz)
            } catch (e: Exception) { "[]" }

            studyRepo.saveStudyNote(
                topic = content.topic,
                category = "General Study",
                summary = content.summary,
                bulletPointsJson = bulletJson,
                quizJson = quizJson
            )

            isStudyLoading.value = false
        }
    }

    fun startQuiz(questions: List<QuizQuestion>, topicName: String) {
        activeQuizQuestions.value = questions
        activeQuizTopic.value = topicName
    }

    fun closeQuiz() {
        activeQuizQuestions.value = null
        activeQuizTopic.value = ""
    }

    fun deleteStudyNote(note: StudyNoteEntity) {
        viewModelScope.launch {
            studyRepo.deleteNote(note)
        }
    }

    // --- Hisab / Expense Tracker Actions ---
    fun addExpense(
        title: String,
        amount: Double,
        category: String,
        isIncome: Boolean = false,
        isKhata: Boolean = false,
        khataType: String = "",
        contactName: String = ""
    ) {
        viewModelScope.launch {
            expenseRepo.addExpense(
                title = title,
                amount = amount,
                category = category,
                isIncome = isIncome,
                isKhata = isKhata,
                khataType = khataType,
                contactName = contactName
            )
        }
    }

    fun deleteExpense(expense: ExpenseEntity) {
        viewModelScope.launch {
            expenseRepo.deleteExpense(expense)
        }
    }

    private suspend fun prepopulateInitialDataIfNeeded() {
        // Prepopulate default expense records if empty
        val currentExpenses = expenses.value
        if (currentExpenses.isEmpty()) {
            expenseRepo.addExpense("Morning Chai & Toast", 35.0, "Chai & Snacks")
            expenseRepo.addExpense("Delhi Metro SmartCard Recharge", 300.0, "Transport")
            expenseRepo.addExpense("Kirana Groceries", 650.0, "Food & Grocery")
            expenseRepo.addExpense("Tutoring Stipend / Salary", 5000.0, "Salary", isIncome = true)
            expenseRepo.addExpense("Ramesh Udhar (Borrowed)", 200.0, "Business", isKhata = true, khataType = "TAKE", contactName = "Ramesh Kumar")
        }

        // Prepopulate default study note if empty
        val currentNotes = studyNotes.value
        if (currentNotes.isEmpty()) {
            val sampleContent = geminiRepo.generateStudyContent("Indian Constitution Article 21")
            val listTypeStr = Types.newParameterizedType(List::class.java, String::class.java)
            val listTypeQuiz = Types.newParameterizedType(List::class.java, QuizQuestion::class.java)
            studyRepo.saveStudyNote(
                topic = "Indian Constitution Article 21",
                category = "Polity",
                summary = "Article 21 guarantees Protection of Life and Personal Liberty. No person shall be deprived of his life or personal liberty except according to procedure established by law.",
                bulletPointsJson = moshi.adapter<List<String>>(listTypeStr).toJson(sampleContent.bulletPoints),
                quizJson = moshi.adapter<List<QuizQuestion>>(listTypeQuiz).toJson(sampleContent.quiz)
            )
        }

        // Prepopulate welcome chat message
        val currentChat = chatMessages.value
        if (currentChat.isEmpty()) {
            chatRepo.saveMessage(
                sender = "AI",
                text = "Namaste! 🙏 I am your Desi AI Assistant. Ask me anything about studies, translations in Hindi/Tamil/Telugu, GST rules, or general questions!",
                language = "English"
            )
        }
    }
}
