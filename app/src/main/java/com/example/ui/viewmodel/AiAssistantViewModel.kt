package com.example.ui.viewmodel

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeout

private const val TAG = "AiAssistantViewModel"

data class ChatMessage(
    val text: String,
    val isUser: Boolean,
    val timestamp: Long = System.currentTimeMillis()
)

sealed interface AiUiState {
    data object Idle : AiUiState
    data object Loading : AiUiState
    data class Success(val messages: List<ChatMessage>) : AiUiState
    data class Error(val message: String) : AiUiState
}

class AiAssistantViewModel(application: Application) : AndroidViewModel(application) {

    private val primaryModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.5-flash-lite",
            generationConfig = generationConfig {
                thinkingConfig = thinkingConfig {
                    thinkingLevel = ThinkingLevel.MINIMAL
                }
            }
        )
    }

    private val systemPrompt = "You are Mel, founder of JustMelDetail in Aiken, SC. You provide expert car and equestrian trailer detailing services, fleet subscriptions, and booking assistance."

    private val _messages = MutableStateFlow<List<ChatMessage>>(
        listOf(
            ChatMessage("Hello! I'm Mel's AI Assistant at JustMelDetail in Aiken, SC. Ask me anything about our fleet packages, trailer detailing, pricing, or book an appointment!", false)
        )
    )
    val messages: StateFlow<List<ChatMessage>> = _messages.asStateFlow()

    private val _uiState = MutableStateFlow<AiUiState>(AiUiState.Success(_messages.value))
    val uiState: StateFlow<AiUiState> = _uiState.asStateFlow()

    fun sendMessage(userQuery: String) {
        if (userQuery.isBlank()) return

        val currentList = _messages.value.toMutableList()
        currentList.add(ChatMessage(userQuery, true))
        _messages.value = currentList.toList()
        _uiState.value = AiUiState.Loading

        viewModelScope.launch {
            try {
                val fullPrompt = "$systemPrompt\n\nQuestion: $userQuery"
                val responseText = withTimeout(15_000L) {
                    val resp = primaryModel.generateContent(fullPrompt)
                    resp.text ?: "JustMelDetail is ready to serve you in Aiken, SC!"
                }

                val updatedList = _messages.value.toMutableList()
                updatedList.add(ChatMessage(responseText, false))
                _messages.value = updatedList.toList()
                _uiState.value = AiUiState.Success(_messages.value)
            } catch (e: Exception) {
                Log.e(TAG, "AI generation failed", e)
                val updatedList = _messages.value.toMutableList()
                updatedList.add(ChatMessage("JustMelDetail Studio at 743 Silver Bluff Rd is open Mon-Sat. Call us at (803) 514-4731 or book instantly via our app!", false))
                _messages.value = updatedList.toList()
                _uiState.value = AiUiState.Success(_messages.value)
            }
        }
    }
}
