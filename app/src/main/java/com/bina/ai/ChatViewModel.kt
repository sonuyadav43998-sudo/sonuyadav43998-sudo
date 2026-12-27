package com.bina.ai

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.bina.ai.ai.AiClient
import com.bina.ai.data.AppDb
import com.bina.ai.data.BoolPref
import com.bina.ai.data.ChatMessage
import com.bina.ai.data.SecureStore
import com.bina.ai.data.StrPref
import com.bina.ai.phone.PhoneControl
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class ChatViewModel(app: Application) : AndroidViewModel(app) {
    private val store = SecureStore(app)
    private val dao = AppDb.get(app).dao()
    private val phone = PhoneControl(app)

    // Settings
    val apiKey = StrPref(store, "api_key")
    val model = StrPref(store, "model", "claude-haiku-5-5")
    val userName = StrPref(store, "user_name")
    val about = StrPref(store, "about")
    val lang = StrPref(store, "lang", "hi-IN")
    val customLang = StrPref(store, "custom_lang")
    val memoryOn = BoolPref(store, "memory_on", true)
    val voiceReply = BoolPref(store, "voice_reply", false)
    val dark = BoolPref(store, "dark", true)

    val messages: StateFlow<List<ChatMessage>> =
        dao.all().stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    var loading by mutableStateOf(false)
        private set

    /** UI isse voice se jawab bulwata hai. */
    var onReply: ((String) -> Unit)? = null

    /** Voice (STT/TTS) ke liye locale tag. */
    fun voiceTag(): String =
        if (lang.value == "auto") java.util.Locale.getDefault().toLanguageTag() else lang.value

    /** AI kis bhasha me jawab de; null = jis bhasha me user likhe. */
    private fun replyLanguage(): String? {
        val custom = customLang.value.trim()
        if (custom.isNotEmpty()) return custom
        if (lang.value == "auto") return null
        return Languages.byTag(lang.value)?.name
    }

    private fun systemPrompt(): String {
        val target = replyLanguage()
        val langRule = if (target == null)
            "Reply in the same language the user writes in (Hindi by default; Hinglish is fine). "
        else
            "Always reply in $target, even if the user writes in another language, " +
                "unless the user explicitly asks for a different language. "
        val sb = StringBuilder(
            "You are BINA AI, a smart, friendly AI companion inside an Android app. " +
                langRule +
                "Be concise and clear. You help with questions, learning, creative writing, " +
                "coding, planning, YouTube/Instagram scripts, translation and summaries."
        )
        if (memoryOn.value) {
            if (userName.value.isNotBlank()) sb.append("\nThe user's name is ${userName.value}.")
            if (about.value.isNotBlank()) sb.append("\nAbout the user: ${about.value}")
        }
        return sb.toString()
    }

    fun send(text: String, fromVoice: Boolean = false) {
        val msg = text.trim()
        if (msg.isEmpty() || loading) return
        viewModelScope.launch {
            dao.insert(ChatMessage(role = "user", text = msg))
            val local = phone.handle(msg)
            val reply = if (local != null) {
                local
            } else if (apiKey.value.isBlank()) {
                "पहले Settings में अपनी API key डालिए, फिर मैं AI से जवाब दे पाऊँगा।"
            } else {
                loading = true
                try {
                    val hist = dao.recent().reversed()
                    AiClient.chat(apiKey.value.trim(), model.value.trim(), systemPrompt(), hist)
                } catch (e: Exception) {
                    "⚠️ नेटवर्क या सर्वर की दिक्कत: ${e.message}"
                } finally {
                    loading = false
                }
            }
            dao.insert(ChatMessage(role = "assistant", text = reply))
            if (fromVoice || voiceReply.value) onReply?.invoke(reply)
        }
    }

    fun clearHistory() {
        viewModelScope.launch { dao.clear() }
    }
}
