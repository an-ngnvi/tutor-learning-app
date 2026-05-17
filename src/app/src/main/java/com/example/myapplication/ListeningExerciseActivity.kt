package com.example.myapplication

import android.os.Bundle
import android.speech.tts.TextToSpeech
import android.util.Log
import android.view.View
import android.widget.Button
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.myapplication.databinding.ActivityListeningExerciseBinding
import com.google.android.flexbox.FlexboxLayout
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import java.io.InputStreamReader
import java.util.Locale

class ListeningExerciseActivity : AppCompatActivity(), TextToSpeech.OnInitListener {

    private lateinit var binding: ActivityListeningExerciseBinding
    private lateinit var topicName: String
    private var currentExercise: ListeningExercise? = null
    private lateinit var tts: TextToSpeech

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityListeningExerciseBinding.inflate(layoutInflater)
        setContentView(binding.root)

        topicName = intent.getStringExtra("TOPIC_NAME") ?: ""

        tts = TextToSpeech(this, this)

        setupToolbar()
        loadExercise()

        binding.speakerIcon.setOnClickListener { speakOut(currentExercise?.sentence) }
        binding.checkButton.setOnClickListener { checkAnswer() }
    }

    private fun setupToolbar() {
        setSupportActionBar(binding.toolbar)
        supportActionBar?.title = "Nghe và điền"
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        binding.toolbar.setNavigationOnClickListener { onBackPressedDispatcher.onBackPressed() }
    }

    private fun loadExercise() {
        try {
            val inputStream = assets.open("listening_exercises.json")
            val reader = InputStreamReader(inputStream)
            val topicsType = object : TypeToken<ListeningTopics>() {}.type
            val allTopics: ListeningTopics = Gson().fromJson(reader, topicsType)

            val foundTopic = allTopics.topics.find { it.name.equals(topicName, ignoreCase = true) }
            // For simplicity, we'll take the first exercise of the topic.
            currentExercise = foundTopic?.exercises?.firstOrNull()

            if (currentExercise != null) {
                setupWordBank(currentExercise!!.word_bank)
            } else {
                Toast.makeText(this, "Không tìm thấy bài tập cho chủ đề này", Toast.LENGTH_LONG).show()
            }
        } catch (e: Exception) {
            Log.e("ListeningExercise", "Error loading exercise", e)
        }
    }

    private fun setupWordBank(words: List<String>) {
        binding.wordBankContainer.removeAllViews()
        val margin = resources.getDimensionPixelSize(R.dimen.word_button_margin) // Define this in dimens.xml
        words.shuffled().forEach { word ->
            val wordButton = Button(this).apply {
                text = word
                setOnClickListener { onWordClicked(it) }
                val params = FlexboxLayout.LayoutParams(FlexboxLayout.LayoutParams.WRAP_CONTENT, FlexboxLayout.LayoutParams.WRAP_CONTENT)
                params.setMargins(margin, margin, margin, margin)
                layoutParams = params
            }
            binding.wordBankContainer.addView(wordButton)
        }
    }

    private fun onWordClicked(view: View) {
        val wordButton = view as Button
        if (wordButton.parent == binding.wordBankContainer) {
            binding.wordBankContainer.removeView(wordButton)
            binding.answerContainer.addView(wordButton)
        } else {
            binding.answerContainer.removeView(wordButton)
            binding.wordBankContainer.addView(wordButton)
        }
    }

    private fun checkAnswer() {
        val constructedAnswer = (0 until binding.answerContainer.childCount).joinToString(" ") {
            val view = binding.answerContainer.getChildAt(it)
            if (view is Button) view.text.toString() else ""
        }.trim()

        if (constructedAnswer.equals(currentExercise?.sentence, ignoreCase = true)) {
            Toast.makeText(this, "Chính xác!", Toast.LENGTH_SHORT).show()
        } else {
            Toast.makeText(this, "Chưa đúng, hãy thử lại!", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            val result = tts.setLanguage(Locale.US)
            if (result == TextToSpeech.LANG_MISSING_DATA || result == TextToSpeech.LANG_NOT_SUPPORTED) {
                Log.e("TTS", "The Language specified is not supported!")
            } else {
                // Speak the sentence once TTS is ready
                binding.speakerIcon.isEnabled = true
                speakOut(currentExercise?.sentence)
            }
        } else {
            Log.e("TTS", "Initialization Failed!")
        }
        binding.speakerIcon.isEnabled = (status == TextToSpeech.SUCCESS)
    }

    private fun speakOut(text: String?) {
        if (!text.isNullOrEmpty()) {
            tts.speak(text, TextToSpeech.QUEUE_FLUSH, null, "")
        }
    }

    override fun onDestroy() {
        if (::tts.isInitialized) {
            tts.stop()
            tts.shutdown()
        }
        super.onDestroy()
    }
}