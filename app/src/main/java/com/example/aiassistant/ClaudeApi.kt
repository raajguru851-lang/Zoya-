package com.example.aiassistant

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit

object ClaudeApi {
    private const val MODEL = "claude-sonnet-5-5"
    private val client = OkHttpClient.Builder().readTimeout(60, TimeUnit.SECONDS).build()

    suspend fun chat(apiKey: String, system: String, history: List<Pair<String, String>>): String =
        withContext(Dispatchers.IO) {
            val msgs = JSONArray()
            history.forEach { (r, t) -> msgs.put(JSONObject().put("role", r).put("content", t)) }
            val body = JSONObject()
                .put("model", MODEL).put("max_tokens", 1024)
                .put("system", system).put("messages", msgs)
            val req = Request.Builder()
                .url("https://api.anthropic.com/v1/messages")
                .header("x-api-key", apiKey)
                .header("anthropic-version", "2023-06-01")
                .post(body.toString().toRequestBody("application/json".toMediaType()))
                .build()
            client.newCall(req).execute().use { res ->
                val txt = res.body?.string().orEmpty()
                if (!res.isSuccessful) error("API error ${res.code}: $txt")
                JSONObject(txt).getJSONArray("content").getJSONObject(0).getString("text")
            }
        }
}
