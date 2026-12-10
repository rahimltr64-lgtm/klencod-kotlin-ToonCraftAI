package com.tooncraft.ai.ai

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit

/**
 * عميل بسيط متوافق مع OpenAI Chat Completions API.
 * يعمل مع:
 * - OpenAI
 * - Grok (xAI)
 * - أي مزود يدعم /v1/chat/completions
 */
class OpenAiCompatibleClient(
    private val baseUrl: () -> String,
    private val apiKey: () -> String,
    private val model: () -> String
) {
    private val client = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(90, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .build()

    private val jsonMedia = "application/json; charset=utf-8".toMediaType()

    suspend fun chat(
        systemPrompt: String,
        userPrompt: String,
        temperature: Double = 0.4
    ): String = withContext(Dispatchers.IO) {
        val url = baseUrl().trimEnd('/') + "/chat/completions"

        val body = JSONObject().apply {
            put("model", model())
            put("temperature", temperature)
            put("messages", JSONArray().apply {
                put(JSONObject().apply {
                    put("role", "system")
                    put("content", systemPrompt)
                })
                put(JSONObject().apply {
                    put("role", "user")
                    put("content", userPrompt)
                })
            })
        }.toString()

        val request = Request.Builder()
            .url(url)
            .addHeader("Authorization", "Bearer ${apiKey()}")
            .addHeader("Content-Type", "application/json")
            .post(body.toRequestBody(jsonMedia))
            .build()

        client.newCall(request).execute().use { response ->
            val responseBody = response.body?.string() ?: throw Exception("Empty response")
            if (!response.isSuccessful) {
                throw Exception("API Error ${response.code}: $responseBody")
            }

            val json = JSONObject(responseBody)
            val choices = json.getJSONArray("choices")
            if (choices.length() == 0) throw Exception("No choices returned")
            choices.getJSONObject(0)
                .getJSONObject("message")
                .getString("content")
        }
    }
}
