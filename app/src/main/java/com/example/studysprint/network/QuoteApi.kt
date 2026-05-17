package com.example.studysprint.network

import com.google.gson.JsonParser
import okhttp3.OkHttpClient
import okhttp3.Request

object QuoteApi {

    private val client = OkHttpClient()

    fun fetchQuote(): String {
        return try {
            val request = Request.Builder()
                .url("https://api.quotable.io/random")
                .build()

            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) return "Tip: Focus on one task for 25 minutes."

                val body = response.body?.string() ?: return "Tip: Take a short break after each sprint."
                val json = JsonParser.parseString(body).asJsonObject
                val content = json.get("content")?.asString
                "Tip: ${content ?: "Stay consistent."}"
            }
        } catch (_: Exception) {
            "Tip: Plan your next sprint in advance."
        }
    }
}