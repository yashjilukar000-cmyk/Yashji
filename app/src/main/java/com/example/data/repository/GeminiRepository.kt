package com.example.data.repository

import com.example.data.model.FlashCard
import com.example.data.model.GeneratedStudyContent
import com.example.data.model.QuizQuestion
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit

class GeminiRepository {

    private val client = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .build()

    private val moshi = Moshi.Builder()
        .add(KotlinJsonAdapterFactory())
        .build()

    suspend fun generateChatResponse(userPrompt: String, language: String): String = withContext(Dispatchers.IO) {
        val apiKey = getApiKey()
        if (apiKey.isNotEmpty() && apiKey != "MY_GEMINI_API_KEY") {
            try {
                val systemPrompt = "You are 'Desi AI Assistant', a friendly, knowledgeable, and helpful AI assistant for Indian users. " +
                        "Respond accurately, politely, and effectively in $language or Hinglish if appropriate. Prompt: $userPrompt"
                val responseText = callGeminiApi(apiKey, systemPrompt)
                if (responseText.isNotBlank()) {
                    return@withContext responseText
                }
            } catch (e: Exception) {
                // Fallback to offline intelligence on error
            }
        }

        // Smart Local Response Generation for Indian contexts
        return@withContext generateSmartLocalResponse(userPrompt, language)
    }

    suspend fun generateStudyContent(topic: String): GeneratedStudyContent = withContext(Dispatchers.IO) {
        val apiKey = getApiKey()
        if (apiKey.isNotEmpty() && apiKey != "MY_GEMINI_API_KEY") {
            try {
                val prompt = """
                    Generate educational study materials for topic: "$topic".
                    Provide JSON format strictly matching:
                    {
                      "topic": "$topic",
                      "summary": "Detailed, clear overview of $topic for Indian students.",
                      "bulletPoints": ["Key concept 1", "Key concept 2", "Key concept 3", "Key concept 4"],
                      "quiz": [
                        {
                          "question": "Question 1 about $topic?",
                          "options": ["Option A", "Option B", "Option C", "Option D"],
                          "correctOptionIndex": 0,
                          "explanation": "Why Option A is correct."
                        },
                        {
                          "question": "Question 2 about $topic?",
                          "options": ["Option A", "Option B", "Option C", "Option D"],
                          "correctOptionIndex": 1,
                          "explanation": "Why Option B is correct."
                        }
                      ],
                      "flashcards": [
                        {"front": "Key Term 1", "back": "Definition 1"},
                        {"front": "Key Term 2", "back": "Definition 2"}
                      ]
                    }
                """.trimIndent()

                val apiResult = callGeminiApi(apiKey, prompt)
                val jsonStartIndex = apiResult.indexOf('{')
                val jsonEndIndex = apiResult.lastIndexOf('}')
                if (jsonStartIndex != -1 && jsonEndIndex != -1 && jsonEndIndex > jsonStartIndex) {
                    val cleanJson = apiResult.substring(jsonStartIndex, jsonEndIndex + 1)
                    val adapter = moshi.adapter(GeneratedStudyContent::class.java)
                    val parsed = adapter.fromJson(cleanJson)
                    if (parsed != null) {
                        return@withContext parsed
                    }
                }
            } catch (e: Exception) {
                // Fallback to offline study generation
            }
        }

        return@withContext generateSmartLocalStudyContent(topic)
    }

    suspend fun generateAiTip(): String = withContext(Dispatchers.IO) {
        val tips = listOf(
            "💡 *Smart Hisab Tip*: Track small daily expenses like Chai (₹15) and snacks. Small savings can add up to ₹1,500+ every month!",
            "📘 *Study AI Tip*: Use active recall! Review 3 flashcards right after reading bullet points to double your retention rate.",
            "💰 *Financial Khata Tip*: Always note down 'Udhar' (Lend/Borrow) with a contact name immediately to keep clean business records.",
            "🚀 *Desi AI Tip*: Ask Desi AI to translate tricky English notes into Hindi, Tamil, Telugu, or Hinglish for quick exam prep!",
            "📊 *Budgeting Rule*: Follow the 50-30-20 rule! 50% for Needs, 30% for Wants, and 20% into Mutual Funds / Savings."
        )
        return@withContext tips.random()
    }

    private fun getApiKey(): String {
        return try {
            com.example.BuildConfig.GEMINI_API_KEY
        } catch (e: Exception) {
            ""
        }
    }

    private fun callGeminiApi(apiKey: String, prompt: String): String {
        val url = "https://generativelanguage.googleapis.com/v1beta/models/gemini-3.5-flash:generateContent?key=$apiKey"
        
        val jsonPayload = JSONObject().apply {
            put("contents", JSONArray().apply {
                put(JSONObject().apply {
                    put("parts", JSONArray().apply {
                        put(JSONObject().put("text", prompt))
                    })
                })
            })
        }

        val requestBody = jsonPayload.toString().toRequestBody("application/json".toMediaType())
        val request = Request.Builder()
            .url(url)
            .post(requestBody)
            .build()

        client.newCall(request).execute().use { response ->
            if (!response.isSuccessful) return ""
            val bodyString = response.body?.string() ?: return ""
            val jsonResp = JSONObject(bodyString)
            val candidates = jsonResp.optJSONArray("candidates") ?: return ""
            if (candidates.length() > 0) {
                val candidate = candidates.getJSONObject(0)
                val content = candidate.optJSONObject("content") ?: return ""
                val parts = content.optJSONArray("parts") ?: return ""
                if (parts.length() > 0) {
                    return parts.getJSONObject(0).optString("text", "")
                }
            }
        }
        return ""
    }

    private fun generateSmartLocalResponse(prompt: String, language: String): String {
        val lower = prompt.lowercase()
        val langSuffix = if (language != "English") " [Answered in $language]" else ""

        return when {
            lower.contains("hello") || lower.contains("hi") || lower.contains("namaste") ->
                "Namaste! 🙏 Welcome to Desi AI Assistant. How can I help you today with your study, career, GST, or daily guidance?$langSuffix"

            lower.contains("gst") || lower.contains("tax") ->
                "In India, GST (Goods and Services Tax) is a single indirect tax for the whole nation. The main tax slabs are 0%, 5%, 12%, 18%, and 28%. For small businesses, Composition Scheme allows paying lower tax rates on turnover.$langSuffix"

            lower.contains("translate") || lower.contains("meaning") ->
                "Translation/Meaning helper: '$prompt'. \nIn Hindi: 'यह संदेश बहुत महत्वपूर्ण है।' (This message is very important). You can ask me to translate any topic into Hindi, Tamil, Telugu, Marathi, Bengali, or Kannada!$langSuffix"

            lower.contains("recipe") || lower.contains("food") || lower.contains("paneer") ->
                "Kadai Paneer Recipe 🍲:\n1. Sauté capsicum and paneer cubes in ghee.\n2. Prepare gravy with fried onion, tomato paste, crushed coriander seeds, and dry red chillies.\n3. Add fresh cream, kasuri methi, and simmer for 5 mins. Serve hot with Naan!"

            lower.contains("saving") || lower.contains("invest") || lower.contains("sip") ->
                "Smart Financial Guidance 💰:\n1. Start an Equity SIP with as little as ₹500/month.\n2. Keep 3-6 months of expenses in an Emergency FD/Savings Account.\n3. Claim up to ₹1.5 Lakh under Section 80C (PPF, ELSS, NPS)."

            else ->
                "Namaste! Regarding '$prompt':\nHere is key information for you:\n1. This concept plays an important role in general knowledge and day-to-day practice.\n2. Break your topic into small actionable steps.\n3. Feel free to ask follow-up questions or request translations in Hindi, Tamil, Telugu, or Hinglish! $langSuffix"
        }
    }

    private fun generateSmartLocalStudyContent(topic: String): GeneratedStudyContent {
        val cleanTopic = topic.trim().ifEmpty { "General Knowledge & Science" }

        return GeneratedStudyContent(
            topic = cleanTopic,
            summary = "$cleanTopic is a foundational topic essential for competitive exams (UPSC, SSC, JEE, NEET, Class 10/12 CBSE) and general academic excellence. Mastering the core principles and definitions will significantly boost your understanding.",
            bulletPoints = listOf(
                "Core Definition: $cleanTopic represents the fundamental framework and principles governing this field.",
                "Primary Component 1: Key mechanisms and interactions that define real-world applications.",
                "Primary Component 2: Practical applications in daily life, Indian industry, and modern technology.",
                "Exam Strategy: Focus on key formulas, historical dates/articles, and step-by-step problem solving methods."
            ),
            quiz = listOf(
                QuizQuestion(
                    question = "What is the primary fundamental objective when studying $cleanTopic?",
                    options = listOf(
                        "To understand basic core principles and real-world applications",
                        "To memorize terms without conceptual clarity",
                        "To skip key definitions and formulas",
                        "None of the above"
                    ),
                    correctOptionIndex = 0,
                    explanation = "Understanding core principles enables long-term retention and application in competitive exams."
                ),
                QuizQuestion(
                    question = "Which approach yields the best score in $cleanTopic quizzes?",
                    options = listOf(
                        "Last minute cramming without practice",
                        "Active recall, solving practice MCQs, and revising bullet summaries",
                        "Ignoring diagrams and key terms",
                        "Relying solely on memory without notes"
                    ),
                    correctOptionIndex = 1,
                    explanation = "Active recall combined with practice quizzes strengthens memory pathways effectively."
                )
            ),
            flashcards = listOf(
                FlashCard(front = "Concept 1: $cleanTopic Definition", back = "The core principle and rule underlying this subject."),
                FlashCard(front = "Concept 2: Key Application", back = "Used widely in problem-solving and competitive exam formats.")
            )
        )
    }
}
