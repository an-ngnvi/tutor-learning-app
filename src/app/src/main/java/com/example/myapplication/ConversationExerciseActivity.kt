package com.example.myapplication

import android.os.Bundle
import android.speech.tts.TextToSpeech
import android.util.Log
import android.view.View
import android.widget.RadioButton
import android.widget.RadioGroup
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.setMargins
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.myapplication.adapter.ConversationMessageAdapter
import com.example.myapplication.databinding.ActivityConversationExerciseBinding
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import java.io.InputStreamReader
import java.util.Locale

class ConversationExerciseActivity : AppCompatActivity(), TextToSpeech.OnInitListener {

    private lateinit var binding: ActivityConversationExerciseBinding
    private lateinit var topicName: String
    private lateinit var level: String

    private val messages = mutableListOf<Message>()
    private lateinit var messageAdapter: ConversationMessageAdapter

    private var conversationScript: List<DialogLine> = emptyList()
    private var currentTurnIndex = 0
    
    private lateinit var tts: TextToSpeech

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityConversationExerciseBinding.inflate(layoutInflater)
        setContentView(binding.root)

        topicName = intent.getStringExtra("TOPIC_NAME") ?: ""
        level = intent.getStringExtra("LEVEL") ?: ""

        setSupportActionBar(binding.toolbar)
        supportActionBar?.title = "Bài tập hội thoại"
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        binding.toolbar.setNavigationOnClickListener { onBackPressedDispatcher.onBackPressed() }

        tts = TextToSpeech(this, this)

        messageAdapter = ConversationMessageAdapter(messages) { text -> speakOut(text) }
        binding.recyclerViewMessages.layoutManager = LinearLayoutManager(this)
        binding.recyclerViewMessages.adapter = messageAdapter

        loadConversationScript()
        startConversation()

        binding.checkButton.setOnClickListener { handleCheckButtonClick() }
    }

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            val result = tts.setLanguage(Locale.US)
            if (result == TextToSpeech.LANG_MISSING_DATA || result == TextToSpeech.LANG_NOT_SUPPORTED) {
                Log.e("TTS", "The Language specified is not supported!")
            }
        } else {
            Log.e("TTS", "Initialization Failed!")
        }
    }

    private fun speakOut(text: String) {
        tts.speak(text, TextToSpeech.QUEUE_FLUSH, null, "")
    }

    private fun loadConversationScript() {
        try {
            val inputStream = assets.open("conversation_scripts.json")
            val reader = InputStreamReader(inputStream)
            val topicsType = object : TypeToken<ConversationTopics>() {}.type
            val allTopics: ConversationTopics = Gson().fromJson(reader, topicsType)

            val foundTopic = allTopics.topics.find { it.name.equals(topicName, ignoreCase = true) }
            val foundLevel = foundTopic?.levels?.find { it.level.equals(level, ignoreCase = true) }
            conversationScript = foundLevel?.scripts?.firstOrNull()?.dialog ?: emptyList()

        } catch (e: Exception) {
            Log.e("ConversationActivity", "Error loading script", e)
        }
    }

    private fun startConversation() {
        if (conversationScript.isNotEmpty()) {
            advanceConversation()
        }
    }

    private fun advanceConversation() {
        if (currentTurnIndex >= conversationScript.size) {
            completeConversation()
            return
        }

        val currentLine = conversationScript[currentTurnIndex]
        when (currentLine.speaker) {
            "bot" -> {
                addBotMessage(currentLine.line)
                speakOut(currentLine.line)
                currentTurnIndex++
                advanceConversation() // Automatically move to the next line
            }
            "user" -> {
                displayOptions(currentLine)
            }
        }
    }

    private fun displayOptions(line: DialogLine) {
        binding.optionsRadioGroup.removeAllViews()
        line.options?.forEach { option ->
            val radioButton = RadioButton(this)
            radioButton.text = option

            val params = RadioGroup.LayoutParams(RadioGroup.LayoutParams.MATCH_PARENT, RadioGroup.LayoutParams.WRAP_CONTENT)
            params.setMargins(16, 16, 16, 16) // Set margins in pixels
            radioButton.layoutParams = params
            
            binding.optionsRadioGroup.addView(radioButton)
        }
        binding.optionsContainer.visibility = View.VISIBLE
        binding.checkButton.visibility = View.VISIBLE
    }

    private fun handleCheckButtonClick() {
        val selectedRadioButtonId = binding.optionsRadioGroup.checkedRadioButtonId
        if (selectedRadioButtonId == -1) {
            Toast.makeText(this, "Vui lòng chọn một câu trả lời", Toast.LENGTH_SHORT).show()
            return
        }

        val selectedRadioButton = findViewById<RadioButton>(selectedRadioButtonId)
        val userAnswer = selectedRadioButton.text.toString()
        val currentLine = conversationScript[currentTurnIndex]

        addUserMessage(userAnswer)

        if (userAnswer == currentLine.correct_answer) {
            Toast.makeText(this, "Chính xác!", Toast.LENGTH_SHORT).show()
            currentTurnIndex++
            binding.optionsContainer.visibility = View.GONE
            binding.checkButton.visibility = View.GONE
            advanceConversation()
        } else {
            Toast.makeText(this, "Chưa đúng, hãy thử lại!", Toast.LENGTH_SHORT).show()
        }
    }

    private fun completeConversation() {
        val completionMessage = "Chúc mừng! Bạn đã hoàn thành cuộc hội thoại."
        addBotMessage(completionMessage)
        speakOut(completionMessage)
        binding.optionsContainer.visibility = View.GONE
        binding.checkButton.visibility = View.GONE
    }

    private fun addBotMessage(text: String) {
        messages.add(Message(text, isSentByUser = false))
        messageAdapter.notifyItemInserted(messages.size - 1)
        binding.recyclerViewMessages.scrollToPosition(messages.size - 1)
    }

    private fun addUserMessage(text: String) {
        messages.add(Message(text, isSentByUser = true))
        messageAdapter.notifyItemInserted(messages.size - 1)
        binding.recyclerViewMessages.scrollToPosition(messages.size - 1)
    }

    override fun onDestroy() {
        if (::tts.isInitialized && tts.isSpeaking) {
            tts.stop()
        }
        if (::tts.isInitialized) {
            tts.shutdown()
        }
        super.onDestroy()
    }
}
