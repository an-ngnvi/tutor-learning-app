package com.example.myapplication

import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.speech.RecognizerIntent
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.myapplication.databinding.ActivityConversationBinding
import java.util.Locale

class ConversationActivity : AppCompatActivity() {

    private lateinit var binding: ActivityConversationBinding
    private lateinit var chatAdapter: ChatAdapter
    private val chatMessages = mutableListOf<ChatMessage>()

    private lateinit var topicName: String
    private lateinit var conversationRepository: ConversationRepository

    private val SPEECH_REQUEST_CODE = 101

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityConversationBinding.inflate(layoutInflater)
        setContentView(binding.root)

        topicName = intent.getStringExtra("TOPIC_NAME") ?: "Chung"
        conversationRepository = ConversationRepository(this)

        setupToolbar()
        setupRecyclerView()
        setupClickListener()

        startConversation()
    }

    private fun setupToolbar() {
        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.setDisplayShowTitleEnabled(false)
        binding.toolbar.setNavigationOnClickListener { onBackPressedDispatcher.onBackPressed() }
        binding.toolbarTitle.text = "Nói về: $topicName"
    }

    private fun setupRecyclerView() {
        chatAdapter = ChatAdapter(chatMessages)
        binding.chatRecyclerView.apply {
            adapter = chatAdapter
            layoutManager = LinearLayoutManager(this@ConversationActivity).apply {
                stackFromEnd = true
            }
        }
    }

    private fun setupClickListener() {
        binding.micButton.setOnClickListener {
            promptSpeechInput()
        }
    }

    private fun startConversation() {
        val firstMessage = conversationRepository.getInitialMessage(topicName)
        addMessage(ChatMessage(firstMessage, ChatMessage.Sender.AI))
    }

    private fun promptSpeechInput() {
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale.US)
            putExtra(RecognizerIntent.EXTRA_PROMPT, "Nói đi, tôi đang nghe...")
        }

        try {
            startActivityForResult(intent, SPEECH_REQUEST_CODE)
            binding.statusText.text = "Đang nghe..."
        } catch (a: ActivityNotFoundException) {
            Toast.makeText(applicationContext, "Thiết bị của bạn không hỗ trợ nhận dạng giọng nói", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)

        if (requestCode == SPEECH_REQUEST_CODE && resultCode == Activity.RESULT_OK) {
            val result = data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
            val spokenText = result?.get(0)
            if (!spokenText.isNullOrEmpty()) {
                addMessage(ChatMessage(spokenText, ChatMessage.Sender.USER))

                binding.statusText.text = "AI đang suy nghĩ..."
                Handler(Looper.getMainLooper()).postDelayed({
                     val aiResponse = conversationRepository.getResponse(topicName, spokenText)
                     addMessage(ChatMessage(aiResponse, ChatMessage.Sender.AI))
                     binding.statusText.text = "Nhấn nút micro để trả lời"
                }, 1500)
            }
        }
    }

    private fun addMessage(message: ChatMessage) {
        chatMessages.add(message)
        chatAdapter.notifyItemInserted(chatMessages.size - 1)
        binding.chatRecyclerView.scrollToPosition(chatMessages.size - 1)
    }
}
