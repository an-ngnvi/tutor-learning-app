package com.example.myapplication

// Models for Conversation Exercise
data class DialogLine(
    val speaker: String, 
    val line: String,
    val options: List<String>? = null, // User's choices
    val correct_answer: String? = null // The correct response from the options
)
data class Script(val id: Int, val dialog: List<DialogLine>)
data class ConversationLevel(val level: String, val scripts: List<Script>)
data class ConversationTopic(val name: String, val levels: List<ConversationLevel>)
data class ConversationTopics(val topics: List<ConversationTopic>)

// Models for Lesson Selection
data class LessonLevels(val beginner: List<String>, val intermediate: List<String>, val advanced: List<String>)
data class LessonTopic(val topic_id: String, val topic_name: String, val levels: LessonLevels, var isLocked: Boolean = true)

// Common UI model for TopicAdapter
data class TopicForAdapter(val name: String, var isLocked: Boolean)

// Models for Listening Exercise
data class ListeningExercise(val id: Int, val sentence: String, val word_bank: List<String>)
data class ListeningTopic(val name: String, val exercises: List<ListeningExercise>)
data class ListeningTopics(val topics: List<ListeningTopic>)
