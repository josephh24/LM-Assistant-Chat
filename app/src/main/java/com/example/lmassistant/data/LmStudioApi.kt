package com.example.lmassistant.data

import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.Body
import retrofit2.http.POST
import java.util.concurrent.TimeUnit

// ─────────────────────────────────────────────────────────────────
// CONFIGURACIÓN
// ─────────────────────────────────────────────────────────────────

/**
 * URL base del servidor LM Studio.
 */
const val LM_STUDIO_BASE_URL = "http://10.0.2.2:1234/"

// ─────────────────────────────────────────────────────────────────
// DATA CLASSES
// ─────────────────────────────────────────────────────────────────

data class ChatMessage(
    val role: String,
    val content: String? = ""
)

data class ChatRequest(
    val model: String = "local-model",
    val messages: List<ChatMessage>,
    val temperature: Float = 0.7f,
    val max_tokens: Int = -1, // -1 suele significar sin límite en muchos servidores, o puedes poner 2048
    val stream: Boolean = false
)

data class ChatResponse(
    val choices: List<Choice>? = null
)

data class Choice(
    val message: ChatMessage? = null
)

// ─────────────────────────────────────────────────────────────────
// RETROFIT INTERFACE
// ─────────────────────────────────────────────────────────────────

interface LmStudioApi {
    @POST("v1/chat/completions")
    suspend fun chat(@Body request: ChatRequest): ChatResponse
}

// ─────────────────────────────────────────────────────────────────
// SINGLETON DEL CLIENTE RETROFIT
// ─────────────────────────────────────────────────────────────────

object RetrofitClient {
    private val okHttpClient = OkHttpClient.Builder()
        .connectTimeout(5, TimeUnit.MINUTES) // Aumentamos a 5 minutos
        .readTimeout(5, TimeUnit.MINUTES)    // Aumentamos a 5 minutos
        .writeTimeout(5, TimeUnit.MINUTES)
        .build()

    val api: LmStudioApi by lazy {
        Retrofit.Builder()
            .baseUrl(LM_STUDIO_BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(LmStudioApi::class.java)
    }
}
