package com.bina.ai.ai

import com.bina.ai.data.ChatMessage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

/** Anthropic Messages API client (koi extra library nahi chahiye). */
object AiClient {

    suspend fun chat(
        apiKey: String,
        model: String,
        system: String,
        history: List<ChatMessage> // purane se naye order me
    ): String = withContext(Dispatchers.IO) {
        // API ko user se shuru hone wali, alternate roles ki list chahiye
        val cleaned = mutableListOf<Pair<String, String>>()
        for (m in history) {
            val role = if (m.role == "user") "user" else "assistant"
            if (cleaned.isEmpty()) {
                if (role != "user") continue
                cleaned.add(role to m.text)
            } else if (cleaned.last().first == role) {
                cleaned[cleaned.lastIndex] = role to (cleaned.last().second + "\n" + m.text)
            } else {
                cleaned.add(role to m.text)
            }
        }
        val msgs = JSONArray()
        cleaned.forEach { msgs.put(JSONObject().put("role", it.first).put("content", it.second)) }

        val body = JSONObject()
            .put("model", model)
            .put("max_tokens", 1024)
            .put("system", system)
            .put("messages", msgs)

        val conn = URL("https://api.anthropic.com/v1/messages").openConnection() as HttpURLConnection
        try {
            conn.requestMethod = "POST"
            conn.connectTimeout = 20000
            conn.readTimeout = 60000
            conn.doOutput = true
            conn.setRequestProperty("x-api-key", apiKey)
            conn.setRequestProperty("anthropic-version", "2023-06-01")
            conn.setRequestProperty("content-type", "application/json")
            conn.outputStream.use { it.write(body.toString().toByteArray(Charsets.UTF_8)) }

            val code = conn.responseCode
            val stream = if (code in 200..299) conn.inputStream else conn.errorStream
            val txt = stream?.bufferedReader()?.use { it.readText() } ?: ""
            if (code !in 200..299) {
                val msg = runCatching { JSONObject(txt).getJSONObject("error").getString("message") }
                    .getOrDefault(txt)
                return@withContext "⚠️ Error $code: $msg"
            }
            val arr = JSONObject(txt).getJSONArray("content")
            buildString {
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    if (o.optString("type") == "text") append(o.getString("text"))
                }
            }.ifBlank { "(खाली जवाब मिला)" }
        } finally {
            conn.disconnect()
        }
    }
}
