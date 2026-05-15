package com.example.nammakathey1.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.nammakathey1.data.GeminiService
import com.example.nammakathey1.data.model.ChatMessage
import com.google.ai.client.generativeai.Chat
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class ChatViewModel : ViewModel() {

    private var chat: Chat = GeminiService.startNewChat()

    private val _messages = MutableStateFlow<List<ChatMessage>>(
        listOf(
            ChatMessage(
                text = "Namaskara! 🙏 I'm your Namma Kathey guide! Ask me about any Karnataka hero — or say something like \"Tell me about a hero from Mysuru\" and I'll generate one for you!",
                isUser = false
            )
        )
    )
    val messages: StateFlow<List<ChatMessage>> = _messages

    private val _isTyping = MutableStateFlow(false)
    val isTyping: StateFlow<Boolean> = _isTyping

    fun sendMessage(text: String) {
        if (text.isBlank() || _isTyping.value) return

        _messages.value = _messages.value + ChatMessage(text = text, isUser = true)
        _isTyping.value = true

        viewModelScope.launch {
            try {
                val response = chat.sendMessage(text)
                val reply = response.text ?: "I couldn't generate a response. Try again!"
                _messages.value = _messages.value + ChatMessage(text = reply, isUser = false)
            } catch (e: Exception) {
                _messages.value = _messages.value + ChatMessage(
                    text = "Oops! Something went wrong: ${e.message?.take(60)}",
                    isUser = false
                )
            } finally {
                _isTyping.value = false
            }
        }
    }

    fun clearChat() {
        chat = GeminiService.startNewChat()
        _messages.value = listOf(
            ChatMessage(
                text = "Namaskara! 🙏 I'm your Namma Kathey guide! Ask me about any Karnataka hero — or say something like \"Tell me about a hero from Mysuru\" and I'll generate one for you!",
                isUser = false
            )
        )
    }
}
