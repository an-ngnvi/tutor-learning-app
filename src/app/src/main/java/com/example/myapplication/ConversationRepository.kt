package com.example.myapplication

import android.content.Context
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import java.io.IOException

// Use a unique name to avoid conflict with Domain.kt
data class SimpleConversationRule(
    val initial: String,
    val responses: Map<String, String>,
    val default: String
)

data class AllConversations(
    val topics: Map<String, SimpleConversationRule>,
    val generic: SimpleConversationRule
)

class ConversationRepository(private val context: Context) {

    private var allConversations: AllConversations? = null

    init {
        loadConversations()
    }

    private fun loadConversations() {
        allConversations = try {
            val jsonString = context.assets.open("conversations.json").bufferedReader().use { it.readText() }
            val type = object : TypeToken<AllConversations>() {}.type
            Gson().fromJson(jsonString, type)
        } catch (ioException: IOException) {
            ioException.printStackTrace()
            null
        }
    }

    fun getInitialMessage(topic: String): String {
        return allConversations?.topics?.get(topic)?.initial ?: allConversations?.generic?.initial ?: "Let's talk."
    }

    fun getResponse(topic: String, userMessage: String): String {
        val lowerCaseMessage = userMessage.lowercase()

        val topicRule = allConversations?.topics?.get(topic)
        topicRule?.responses?.forEach { (keywords, response) ->
            keywords.split(",").forEach { keyword ->
                if (keyword.trim() in lowerCaseMessage) {
                    return response
                }
            }
        }

        val genericRule = allConversations?.generic
        genericRule?.responses?.forEach { (keywords, response) ->
            keywords.split(",").forEach { keyword ->
                if (keyword.trim() in lowerCaseMessage) {
                    return response
                }
            }
        }

        return topicRule?.default ?: genericRule?.default ?: "Interesting!"
    }
}
