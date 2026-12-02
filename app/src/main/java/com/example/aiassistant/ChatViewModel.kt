package com.example.aiassistant

import android.app.Application
import androidx.compose.runtime.*
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.room.Room
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class ChatViewModel(app: Application) : AndroidViewModel(app) {
    private val dao = Room.databaseBuilder(app, AppDb::class.java, "memory.db").build().dao()
    private val prefs = EncryptedSharedPreferences.create(
        app, "secure",
        MasterKey.Builder(app).setKeyScheme(MasterKey.KeyScheme.AES256_GCM).build(),
        EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
        EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
    )

    var mode by mutableStateOf(Mode.NORMAL); private set
    var dark by mutableStateOf(false); private set
    var loading by mutableStateOf(false); private set
    var error by mutableStateOf<String?>(null); private set
    var apiKey by mutableStateOf(prefs.getString("key", "") ?: ""); private set

    val messages = dao.all().stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    fun toggleTheme() { dark = !dark }
    fun setMode(m: Mode) { mode = m }
    fun saveKey(k: String) { prefs.edit().putString("key", k.trim()).apply(); apiKey = k.trim() }
    fun clearMemory() = viewModelScope.launch { dao.clear() }

    fun send(text: String) {
        val t = text.trim()
        if (t.isEmpty() || loading) return
        error = null
        viewModelScope.launch {
            dao.insert(Msg(role = "user", text = t, mode = mode.name))

            // Ek command par mode change
            val target = Mode.values().firstOrNull { t.lowercase().contains(it.trigger) }
            if (target != null && t.length <= 30) {
                mode = target
                dao.insert(Msg(role = "assistant", text = "${target.emoji} ${target.label} mode on ho gaya.", mode = target.name))
                return@launch
            }

            loading = true
            try {
                // Memory read: pichhli 20 baatein context me
                val history = messages.value.takeLast(20)
                    .map { it.role to it.text }
                    .dropWhile { it.first != "user" }
                val reply = ClaudeApi.chat(apiKey, mode.prompt, history)
                dao.insert(Msg(role = "assistant", text = reply, mode = mode.name))
            } catch (e: Exception) {
                error = e.message ?: "Kuch gadbad hui"
            } finally { loading = false }
        }
    }
}
