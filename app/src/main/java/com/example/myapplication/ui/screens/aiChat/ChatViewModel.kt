package com.example.myapplication.ui.screens.aiChat

import android.util.Log
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication.BuildConfig
import com.example.myapplication.data.remote.ChatMessage
import com.example.myapplication.data.remote.ChatRequest
import com.example.myapplication.data.remote.Content
import com.example.myapplication.data.remote.network.RetrofitClient
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject

data class Message(
    val text: String,
    val isUser: Boolean,
    val timestamp: Long = System.currentTimeMillis()
)

@HiltViewModel
class ChatViewModel @Inject constructor() : ViewModel() {

    private val api = RetrofitClient.api

    val messages = mutableStateListOf<Message>()
    val isLoading = mutableStateOf(false)

    // Fast text-only model instead of heavy vision model
    private val CHAT_MODEL = "meta/llama-3.1-8b-instruct"

    init {
        messages.add(
            Message(
                text = "Hello! 🌱 I'm your Eco Assistant. Ask me anything about recycling, waste management, sustainability, or environmental impact. How can I help you today?",
                isUser = false
            )
        )
    }

    fun sendMessage(userMessage: String) {
        if (userMessage.isBlank() || isLoading.value) return

        messages.add(Message(text = userMessage, isUser = true))
        isLoading.value = true

        viewModelScope.launch(Dispatchers.IO) {
            try {
                val chatHistory = buildChatHistory(userMessage)

                val request = ChatRequest(
                    model = CHAT_MODEL,
                    max_tokens = 300,
                    messages = chatHistory
                )

                val response = api.analyzeImage(
                    auth = "Bearer ${BuildConfig.NVIDIA_API_KEY}",
                    request = request
                )

                withContext(Dispatchers.Main) {
                    if (response.isSuccessful) {
                        val body = response.body()
                        val reply = body?.choices?.firstOrNull()?.message?.content
                            ?: "Sorry, I couldn't process that. Please try again."

                        val cleanReply = reply
                            .replace("**", "")
                            .replace("##", "")
                            .replace("###", "")
                            .replace("*", "")
                            .trim()

                        messages.add(Message(text = cleanReply, isUser = false))
                    } else {
                        val error = response.errorBody()?.string() ?: "Unknown error"
                        Log.e("ChatViewModel", "API Error: $error")
                        messages.add(
                            Message(
                                text = "Sorry, something went wrong. Please try again later. 😕",
                                isUser = false
                            )
                        )
                    }
                    isLoading.value = false
                }
            } catch (e: Exception) {
                Log.e("ChatViewModel", "Chat error: ${e.message}", e)
                withContext(Dispatchers.Main) {
                    messages.add(
                        Message(
                            text = "Connection error. Please check your internet and try again. 🔄",
                            isUser = false
                        )
                    )
                    isLoading.value = false
                }
            }
        }
    }

    private fun buildChatHistory(latestMessage: String): List<ChatMessage> {
        val history = mutableListOf<ChatMessage>()

        // System prompt
        history.add(
            ChatMessage(
                role = "user",
                content = listOf(
                    Content(
                        type = "text",
                        text = """You are an eco-friendly AI assistant called "Eco Bot". 
You specialize in:
- Recycling guidance
- Waste management tips  
- Environmental impact information
- Sustainability advice
- Carbon footprint reduction
- Green living tips

Rules:
- Keep responses concise and under 150 words
- Be friendly and encouraging
- Use emojis occasionally
- Do NOT use markdown formatting like ** or ## or *
- Give practical actionable advice
- Always be positive about eco-friendly choices"""
                    )
                )
            )
        )

        // Add recent conversation (last 6 messages)
        val recentMessages = messages.takeLast(6)
        recentMessages.forEach { msg ->
            history.add(
                ChatMessage(
                    role = if (msg.isUser) "user" else "assistant",
                    content = listOf(
                        Content(
                            type = "text",
                            text = msg.text
                        )
                    )
                )
            )
        }

        // Add latest message
        history.add(
            ChatMessage(
                role = "user",
                content = listOf(
                    Content(
                        type = "text",
                        text = latestMessage
                    )
                )
            )
        )

        return history
    }

    fun clearChat() {
        messages.clear()
        messages.add(
            Message(
                text = "Chat cleared! 🌱 How can I help you with eco-friendly living today?",
                isUser = false
            )
        )
    }
}