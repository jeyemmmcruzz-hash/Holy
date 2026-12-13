package com.example.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.ai.ChatTurn
import com.example.data.ai.HolyWordAiRepository
import com.example.data.bible.BibleRepository
import com.example.data.local.SavedAiAnswerEntity
import com.example.data.network.ConnectivityMonitor
import com.example.data.offline.OfflineAssistantEngine
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.UUID

private const val TAG = "BibleAssistantVM"

data class AssistantMessage(
    val id: String = UUID.randomUUID().toString(),
    val isUser: Boolean,
    val text: String,
    val isStreaming: Boolean = false,
    val isError: Boolean = false,
    val sourceLabel: String = "Cloud AI",
    val referenceTag: String = "",
    val isOfflineFallback: Boolean = false,
    val isSaved: Boolean = false
)

class BibleAssistantViewModel(
    private val aiRepository: HolyWordAiRepository,
    private val offlineAssistantEngine: OfflineAssistantEngine,
    private val bibleRepository: BibleRepository,
    private val connectivityMonitor: ConnectivityMonitor
) : ViewModel() {

    private val _messages = MutableStateFlow<List<AssistantMessage>>(emptyList())
    val messages: StateFlow<List<AssistantMessage>> = _messages.asStateFlow()

    private val _isGenerating = MutableStateFlow(false)
    val isGenerating: StateFlow<Boolean> = _isGenerating.asStateFlow()

    val savedAnswers: StateFlow<List<SavedAiAnswerEntity>> = bibleRepository.savedAiAnswersFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val suggestedPrompts: List<String> = listOf(
        "What does John 3:16 mean?",
        "What does the Bible teach about forgiveness?",
        "Give me Bible verses about faith",
        "Explain the message of Jesus in the Beatitudes",
        "How can I find peace during anxiety according to Scripture?"
    )

    fun sendMessage(question: String, language: String) {
        val trimmed = question.trim()
        if (trimmed.isEmpty() || _isGenerating.value) return

        val priorHistory = _messages.value
            .filter { !it.isError && it.text.isNotBlank() && !it.isOfflineFallback }
            .map { ChatTurn(isUser = it.isUser, text = it.text) }

        val userMsg = AssistantMessage(isUser = true, text = trimmed)
        val pendingBotId = UUID.randomUUID().toString()
        val canUseCloud = connectivityMonitor.snapshot.value.canUseCloudAi

        val pendingBotMsg = AssistantMessage(
            id = pendingBotId,
            isUser = false,
            text = "",
            isStreaming = true,
            sourceLabel = if (canUseCloud) "Cloud AI" else "Offline Bible Assistant",
            isOfflineFallback = !canUseCloud
        )

        _messages.value = _messages.value + userMsg + pendingBotMsg
        _isGenerating.value = true

        viewModelScope.launch {
            try {
                if (!canUseCloud) {
                    val offlineReply = offlineAssistantEngine.answerOffline(trimmed)
                    updateBotMessage(
                        id = pendingBotId,
                        text = offlineReply.text,
                        isStreaming = false,
                        isError = false,
                        sourceLabel = offlineReply.sourceLabel,
                        referenceTag = offlineReply.referenceTag,
                        isOfflineFallback = true
                    )
                    return@launch
                }

                val finalReply = aiRepository.streamBibleAssistantReply(
                    history = priorHistory,
                    userQuestion = trimmed,
                    language = language,
                    onPartialUpdate = { accumulated ->
                        updateBotMessage(
                            id = pendingBotId,
                            text = accumulated,
                            isStreaming = true,
                            isError = false,
                            sourceLabel = "Cloud AI",
                            referenceTag = "Live AI Study",
                            isOfflineFallback = false
                        )
                    }
                )
                if (finalReply.isBlank()) {
                    val offlineReply = offlineAssistantEngine.answerOffline(trimmed)
                    updateBotMessage(
                        id = pendingBotId,
                        text = offlineReply.text,
                        isStreaming = false,
                        isError = false,
                        sourceLabel = offlineReply.sourceLabel,
                        referenceTag = offlineReply.referenceTag,
                        isOfflineFallback = true
                    )
                } else {
                    updateBotMessage(
                        id = pendingBotId,
                        text = finalReply,
                        isStreaming = false,
                        isError = false,
                        sourceLabel = "Cloud AI",
                        referenceTag = "Live AI Study",
                        isOfflineFallback = false
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.w(TAG, "Cloud AI interrupted; switching to Offline Bible Assistant", e)
                connectivityMonitor.refreshNetworkState()
                val offlineReply = offlineAssistantEngine.answerOffline(trimmed)
                val noticePrefix = "Internet connection unavailable — switched to Offline Bible Assistant.\n\n"
                updateBotMessage(
                    id = pendingBotId,
                    text = noticePrefix + offlineReply.text,
                    isStreaming = false,
                    isError = false,
                    sourceLabel = offlineReply.sourceLabel,
                    referenceTag = offlineReply.referenceTag,
                    isOfflineFallback = true
                )
            } finally {
                _isGenerating.value = false
            }
        }
    }

    fun saveAssistantMessage(messageId: String) {
        val currentList = _messages.value
        val botIndex = currentList.indexOfFirst { it.id == messageId && !it.isUser }
        if (botIndex < 0) return
        val botMsg = currentList[botIndex]
        if (botMsg.text.isBlank() || botMsg.isSaved) return
        val precedingQuestion = currentList
            .take(botIndex)
            .lastOrNull { it.isUser }
            ?.text ?: "Bible Study Question"

        viewModelScope.launch {
            bibleRepository.saveAiAnswer(
                question = precedingQuestion,
                answer = botMsg.text,
                sourceLabel = botMsg.sourceLabel,
                referenceTag = botMsg.referenceTag
            )
            _messages.value = _messages.value.map {
                if (it.id == messageId) it.copy(isSaved = true) else it
            }
        }
    }

    fun deleteSavedAnswer(id: String) {
        viewModelScope.launch {
            bibleRepository.deleteSavedAiAnswer(id)
        }
    }

    fun clearConversation() {
        if (_isGenerating.value) return
        _messages.value = emptyList()
    }

    private fun updateBotMessage(
        id: String,
        text: String,
        isStreaming: Boolean,
        isError: Boolean,
        sourceLabel: String,
        referenceTag: String,
        isOfflineFallback: Boolean
    ) {
        _messages.value = _messages.value.map { msg ->
            if (msg.id == id) {
                msg.copy(
                    text = text,
                    isStreaming = isStreaming,
                    isError = isError,
                    sourceLabel = sourceLabel,
                    referenceTag = referenceTag,
                    isOfflineFallback = isOfflineFallback
                )
            } else {
                msg
            }
        }
    }

    class Factory(
        private val aiRepository: HolyWordAiRepository,
        private val offlineAssistantEngine: OfflineAssistantEngine,
        private val bibleRepository: BibleRepository,
        private val connectivityMonitor: ConnectivityMonitor
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return BibleAssistantViewModel(
                aiRepository,
                offlineAssistantEngine,
                bibleRepository,
                connectivityMonitor
            ) as T
        }
    }
}
