package com.example.myapplication

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.myapplication.databinding.ActivityGrammarBinding

class GrammarActivity : AppCompatActivity() {

    private lateinit var binding: ActivityGrammarBinding
    private lateinit var topicName: String
    private lateinit var level: String

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityGrammarBinding.inflate(layoutInflater)
        setContentView(binding.root)

        topicName = intent.getStringExtra("TOPIC_NAME") ?: ""
        level = intent.getStringExtra("LEVEL") ?: ""

        setupToolbar()
        loadGrammarContent()
        setupListeners()
    }

    private fun setupToolbar() {
        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.setDisplayShowTitleEnabled(false)
        binding.toolbar.setNavigationOnClickListener { onBackPressedDispatcher.onBackPressed() }
        binding.toolbarTitle.text = "Ngữ pháp: $topicName"
    }

    private fun loadGrammarContent() {
        // Now passing both topicName and level to get the correct lesson content
        val lesson = GrammarData.getGrammarLesson(topicName, level)
        binding.grammarHeaderTitle.text = lesson.title
        binding.grammarContent.text = lesson.content
    }

    private fun setupListeners() {
        binding.startExerciseButton.setOnClickListener {
            val intent = Intent(this, GrammarExerciseActivity::class.java)
            intent.putExtra("TOPIC_NAME", topicName)
            intent.putExtra("LEVEL", level)
            startActivity(intent)
        }
    }
}
