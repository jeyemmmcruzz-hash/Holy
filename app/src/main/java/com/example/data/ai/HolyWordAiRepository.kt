package com.example.data.ai

import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withTimeout
import org.json.JSONObject

private const val TAG = "HolyWordAiRepo"
private const val PRIMARY_MODEL = "gemini-4-hydrogen"
private const val FALLBACK_MODEL = "gemini-3.5-flash-lite"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded",
)

data class DailyVerseInsight(
    val shortExplanation: String
)

data class DailyGospelReflection(
    val gospelSummary: String,
    val messageExplanation: String,
    val mainLesson: String,
    val spiritualReflection: String,
    val practicalApplication: String,
    val closingPrayer: String
)

data class ChatTurn(
    val isUser: Boolean,
    val text: String
)

class HolyWordAiRepository {

    private val christianBibleSystemInstruction = content {
        text(
            """
            You are the HOLY WORD AI Bible Companion, dedicated exclusively to the Christian Holy Bible (Old and New Testaments, 66 canonical books).
            Strict Guidelines:
            1. Never invent Scripture quotations or fabricate Bible references. Only cite real, canonical Christian Bible verses with accurate book, chapter, and verse numbers.
            2. Clearly distinguish verbatim Holy Scripture from your AI-generated explanation, reflection, or study notes.
            3. Keep answers biblically grounded, warm, reverent, gentle, and easy to understand.
            4. If the user asks about something unrelated to Christian Scripture, faith, or daily spiritual life, gently guide them back to biblical wisdom.
            """.trimIndent()
        )
    }

    private val dailyVerseSchema = Schema.obj(
        properties = mapOf(
            "shortExplanation" to Schema.string(
                description = "A warm, clear 2-3 sentence biblical explanation of the provided verse and how it encourages the believer today."
            )
        )
    )

    private val dailyGospelSchema = Schema.obj(
        properties = mapOf(
            "gospelSummary" to Schema.string(description = "Concise summary of the Gospel passage events and teaching"),
            "messageExplanation" to Schema.string(description = "Clear explanation of the core message of Jesus in this passage"),
            "mainLesson" to Schema.string(description = "The central biblical takeaway or principle"),
            "spiritualReflection" to Schema.string(description = "A peaceful, contemplative spiritual reflection"),
            "practicalApplication" to Schema.string(description = "Actionable ways to live out this Gospel teaching today"),
            "closingPrayer" to Schema.string(description = "A reverent short Christian closing prayer inspired by the passage")
        )
    )

    private fun buildDailyVerseModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            systemInstruction = christianBibleSystemInstruction,
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = dailyVerseSchema
                maxOutputTokens = 4096
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            }
        )

    private fun buildDailyGospelModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            systemInstruction = christianBibleSystemInstruction,
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = dailyGospelSchema
                maxOutputTokens = 4096
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            }
        )

    private fun buildChatModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            systemInstruction = christianBibleSystemInstruction,
            generationConfig = generationConfig {
                maxOutputTokens = 4096
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            }
        )

    private val primaryVerseModel by lazy { buildDailyVerseModel(PRIMARY_MODEL, ThinkingLevel.LOW) }
    private val fallbackVerseModel by lazy { buildDailyVerseModel(FALLBACK_MODEL, ThinkingLevel.MINIMAL) }

    private val primaryGospelModel by lazy { buildDailyGospelModel(PRIMARY_MODEL, ThinkingLevel.LOW) }
    private val fallbackGospelModel by lazy { buildDailyGospelModel(FALLBACK_MODEL, ThinkingLevel.MINIMAL) }

    private val primaryChatModel by lazy { buildChatModel(PRIMARY_MODEL, ThinkingLevel.LOW) }
    private val fallbackChatModel by lazy { buildChatModel(FALLBACK_MODEL, ThinkingLevel.MINIMAL) }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) {
            return true
        }
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { phrase -> phrase in message }
        }
        return false
    }

    private suspend fun <T> runWithFallback(
        primary: GenerativeModel,
        fallback: GenerativeModel,
        block: suspend (GenerativeModel) -> T
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primary) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out after ${PRIMARY_TIMEOUT_MS}ms; falling back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) {
                throw e
            }
            Log.w(TAG, "Primary model hit transient failure; falling back", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallback) }
    }

    suspend fun explainDailyVerse(
        reference: String,
        verifiedScriptureText: String,
        language: String
    ): DailyVerseInsight {
        val prompt = """
            Language for explanation: $language
            Verified Bible Reference: $reference
            Verified Scripture Text: "$verifiedScriptureText"

            Provide a faithful, encouraging 2-3 sentence explanation of this exact Scripture passage. Do not repeat the full verse verbatim inside the explanation; focus on its biblical meaning and encouragement.
        """.trimIndent()

        val jsonString = runWithFallback(primaryVerseModel, fallbackVerseModel) { model ->
            val buffer = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    buffer.append(delta)
                }
            }
            buffer.toString()
        }

        if (jsonString.isBlank()) {
            error("AI returned an empty explanation.")
        }

        val json = JSONObject(jsonString)
        return DailyVerseInsight(
            shortExplanation = json.getString("shortExplanation")
        )
    }

    suspend fun generateGospelReflection(
        gospelAuthor: String,
        reference: String,
        verifiedScriptureText: String,
        language: String
    ): DailyGospelReflection {
        val prompt = """
            Language for reflection: $language
            Canonical Gospel: Gospel according to $gospelAuthor
            Verified Reference: $reference
            Verified Scripture Text:
            "$verifiedScriptureText"

            Based strictly on this verified Gospel passage, provide a rich, pastoral, biblically faithful study covering:
            - gospelSummary
            - messageExplanation
            - mainLesson
            - spiritualReflection
            - practicalApplication
            - closingPrayer

            Keep each field clear, reverent, and grounded in the passage provided without fabricating outside verses.
        """.trimIndent()

        val jsonString = runWithFallback(primaryGospelModel, fallbackGospelModel) { model ->
            val buffer = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    buffer.append(delta)
                }
            }
            buffer.toString()
        }

        if (jsonString.isBlank()) {
            error("AI returned an empty Gospel reflection.")
        }

        val json = JSONObject(jsonString)
        return DailyGospelReflection(
            gospelSummary = json.getString("gospelSummary"),
            messageExplanation = json.getString("messageExplanation"),
            mainLesson = json.getString("mainLesson"),
            spiritualReflection = json.getString("spiritualReflection"),
            practicalApplication = json.getString("practicalApplication"),
            closingPrayer = json.getString("closingPrayer")
        )
    }

    suspend fun streamBibleAssistantReply(
        history: List<ChatTurn>,
        userQuestion: String,
        language: String,
        onPartialUpdate: (String) -> Unit
    ): String {
        val sdkHistory: List<Content> = history.map { turn ->
            content(if (turn.isUser) "user" else "model") {
                text(turn.text)
            }
        }
        val contextualQuestion = if (language.equals("English", ignoreCase = true)) {
            userQuestion
        } else {
            "[Respond in $language while keeping Scripture references accurate]\n$userQuestion"
        }

        return runWithFallback(primaryChatModel, fallbackChatModel) { model ->
            val chat = model.startChat(history = sdkHistory)
            val buffer = StringBuilder()
            chat.sendMessageStream(contextualQuestion).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    buffer.append(delta)
                    onPartialUpdate(buffer.toString())
                }
            }
            buffer.toString()
        }
    }
}
