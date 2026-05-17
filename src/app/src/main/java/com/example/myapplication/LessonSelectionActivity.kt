package com.example.myapplication

import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.os.Bundle
import androidx.appcompat.app.AlertDialog
import androidx.recyclerview.widget.RecyclerView
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import java.io.InputStreamReader

class LessonSelectionActivity : BaseActivity() {

    private lateinit var sharedPreferences: SharedPreferences
    private lateinit var topics: List<LessonTopic>
    private lateinit var adapter: TopicAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_lesson_selection)

        sharedPreferences = getSharedPreferences("user_progress", Context.MODE_PRIVATE)

        val toolbar = findViewById<androidx.appcompat.widget.Toolbar>(R.id.toolbar)
        setSupportActionBar(toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        toolbar.setNavigationOnClickListener { onBackPressedDispatcher.onBackPressed() }

        val recyclerView = findViewById<RecyclerView>(R.id.lessons_recycler_view)
        topics = loadTopics()
        updateTopicLocks()

        adapter = TopicAdapter(topics.map { TopicForAdapter(name = it.topic_name, isLocked = it.isLocked) }) { clickedTopic ->
            val originalTopic = topics.find { it.topic_name == clickedTopic.name }
            if (originalTopic != null && !originalTopic.isLocked) {
                showLevelSelectionDialog(originalTopic)
            }
        }
        recyclerView.adapter = adapter
    }

    private fun updateTopicLocks() {
        val completedTopics = sharedPreferences.getStringSet("completed_topics", emptySet()) ?: emptySet()
        var firstLockedFound = false
        topics.forEach {
            if (completedTopics.contains(it.topic_id)) {
                it.isLocked = false
            } else {
                if (!firstLockedFound) {
                    it.isLocked = false
                    firstLockedFound = true
                } else {
                    it.isLocked = true
                }
            }
        }
        if (completedTopics.isEmpty() && topics.isNotEmpty()) {
            topics[0].isLocked = false
        }
    }

    private fun showLevelSelectionDialog(topic: LessonTopic) {
        val levels = arrayOf(
            "Mới bắt đầu (Beginner)",
            "Trung bình (Intermediate)",
            "Nâng cao (Advanced)"
        )
        AlertDialog.Builder(this)
            .setTitle("Chọn cấp độ cho chủ đề: ${topic.topic_name}")
            .setItems(levels) { dialog, which ->
                dialog.dismiss()
                val selectedLevel = levels[which].substringBefore(" (")

                val intent = Intent(this, ExerciseMenuActivity::class.java).apply {
                    putExtra("TOPIC_NAME", "Weekend Plans")
                    putExtra("LEVEL", selectedLevel)
                }
                startActivity(intent)
            }
            .create()
            .show()
    }

    private fun loadTopics(): List<LessonTopic> {
        return try {
            val inputStream = assets.open("vocab_path_data.json")
            val reader = InputStreamReader(inputStream)
            val topicListType = object : TypeToken<List<LessonTopic>>() {}.type
            Gson().fromJson(reader, topicListType)
        } catch (e: Exception) {
            e.printStackTrace()
            emptyList()
        }
    }
}