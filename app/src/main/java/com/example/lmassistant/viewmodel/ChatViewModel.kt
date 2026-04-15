package com.example.lmassistant.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.lmassistant.data.ChatMessage
import com.example.lmassistant.data.ChatRequest
import com.example.lmassistant.data.RetrofitClient
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException

/** Estado de un mensaje en la UI */
data class UiMessage(
    val text: String,
    val isUser: Boolean
)

class ChatViewModel : ViewModel() {

    /** Lista de mensajes visible en la pantalla */
    val messages = mutableStateListOf<UiMessage>()

    /** true mientras espera respuesta del modelo */
    var isLoading by mutableStateOf(false)
        private set

    /** Historial de mensajes para enviar al modelo (mantiene contexto) */
    private val history = mutableListOf<ChatMessage>()

    /**
     * Envía un mensaje del usuario al modelo y agrega la respuesta.
     */
    fun sendMessage(userText: String) {
        if (userText.isBlank() || isLoading) return

        // Agregar a la UI
        messages.add(UiMessage(userText, isUser = true))

        // Agregar al historial del modelo
        history.add(ChatMessage(role = "user", content = userText))

        isLoading = true

        viewModelScope.launch {
            val response = try {
                val result = RetrofitClient.api.chat(
                    ChatRequest(messages = history.toList())
                )
                
                val assistantText = result.choices?.firstOrNull()?.message?.content
                    ?: "Sin respuesta del modelo (choices vacíos)."

                // Guardar respuesta en el historial
                history.add(ChatMessage(role = "assistant", content = assistantText))

                assistantText
            } catch (e: HttpException) {
                val errorBody = e.response()?.errorBody()?.string()
                "❌ Error del Servidor (${e.code()}):\n${errorBody ?: e.message()}"
            } catch (e: IOException) {
                "📡 Error de Red/Timeout:\n${e.message}\n\nRevisa si LM Studio terminó de procesar o si la conexión se cortó."
            } catch (e: Exception) {
                // Limpiar el último mensaje del historial (no se procesó)
                if (history.lastOrNull()?.role == "user") {
                    history.removeLastOrNull()
                }
                "⚠️ Error inesperado:\n${e.javaClass.simpleName}: ${e.message}"
            }

            messages.add(UiMessage(response, isUser = false))
            isLoading = false
        }
    }

    /** Limpia el chat y el historial del modelo */
    fun clearChat() {
        messages.clear()
        history.clear()
    }
}
