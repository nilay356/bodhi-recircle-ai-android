package com.example.myapplication.data.remote.model

data class ChatResponse(
    val choices: List<Choice>
)

data class Choice(
    val message: AssistantMessage
)

data class AssistantMessage(
    val content: String
)