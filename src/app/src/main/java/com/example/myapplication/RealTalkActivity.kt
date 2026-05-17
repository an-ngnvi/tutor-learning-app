package com.example.myapplication

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.os.Bundle
import android.os.CountDownTimer
import android.speech.RecognizerIntent
import android.speech.tts.TextToSpeech
import android.util.Log
import android.view.Gravity
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import com.example.myapplication.databinding.ActivityRealTalkBinding
import com.example.myapplication.network.Content
import com.example.myapplication.network.GeminiRequest
import com.example.myapplication.network.Part
import com.example.myapplication.network.RetrofitClient
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Calendar
import java.util.Locale
import java.util.concurrent.TimeUnit
import java.util.regex.Pattern
import kotlin.math.max

class RealTalkActivity : BaseActivity(), TextToSpeech.OnInitListener {

    private lateinit var binding: ActivityRealTalkBinding
    private lateinit var topicName: String
    private var level: String = "Mới bắt đầu"
    private lateinit var tts: TextToSpeech
    private val GEMINI_API_KEY = BuildConfig.GEMINI_API_KEY
    private val chatHistory = mutableListOf<Content>()
    private var isConversationFinished = false
    private lateinit var db: FirebaseFirestore
    private lateinit var userId: String
    private var conversationTimer: CountDownTimer? = null
    
    private var isFriendMatch = false
    private var friendMatchId: String? = null
    private var friendMatchListener: ListenerRegistration? = null
    private var isResultHandled = false
    
    private var isArenaMode = false
    private val MAX_DAILY_PLAYS = 3
    
    private val speechRecognizerLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == Activity.RESULT_OK && result.data != null) {
            val matches = result.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
            if (!matches.isNullOrEmpty()) {
                val userMessage = matches[0]
                addMessageToChat("You", userMessage)
                sendMessageToAI(userMessage)
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRealTalkBinding.inflate(layoutInflater)
        setContentView(binding.root)

        db = FirebaseFirestore.getInstance()
        userId = FirebaseAuth.getInstance().currentUser?.uid ?: ""

        topicName = intent.getStringExtra("TOPIC_NAME") ?: "General"
        level = intent.getStringExtra("LEVEL") ?: "Mới bắt đầu"
        isArenaMode = intent.getBooleanExtra("IS_ARENA_MODE", false)
        isFriendMatch = intent.getBooleanExtra("IS_FRIEND_MATCH", false)
        friendMatchId = intent.getStringExtra("FRIEND_MATCH_ID")

        if (isFriendMatch && friendMatchId != null) {
            binding.toolbarTitle.text = "Thách đấu bạn bè"
            setupFriendMatchListener()
        } else if (isArenaMode) {
            binding.toolbarTitle.text = "Đấu trường: Giao tiếp AI"
            if (topicName == "General") topicName = "Daily Life" 
            checkPlayLimit()
        } else {
            binding.toolbarTitle.text = "Chat: $topicName"
            initNormalMode()
        }

        tts = TextToSpeech(this, this)
        setupToolbar()
    }
    
    private fun setupFriendMatchListener() {
        friendMatchListener = db.collection("friend_matches").document(friendMatchId!!)
            .addSnapshotListener { snapshot, error ->
                if (error != null || snapshot == null || !snapshot.exists()) {
                    return@addSnapshotListener
                }
                
                val match = snapshot.toObject(FriendMatch::class.java) ?: return@addSnapshotListener
                
                val allPlayersFinished = match.scores.values.all { it != -1L }
                
                if (allPlayersFinished && match.status != "finished") {
                    // Cả 2 máy đều sẽ cố gắng chạy transaction này, nhưng chỉ có 1 máy thành công
                    finalizeMatch(match)
                }

                // Cả 2 máy sẽ cùng đọc trạng thái finished để hiện kết quả
                if (match.status == "finished" && !isResultHandled) {
                    isResultHandled = true
                    friendMatchListener?.remove()
                    showResultDialog(match)
                }
            }
        
        initArenaMode()
    }

    private fun finalizeMatch(match: FriendMatch) {
        val matchRef = db.collection("friend_matches").document(friendMatchId!!)

        db.runTransaction { transaction ->
            val freshMatchDoc = transaction.get(matchRef)
            if (freshMatchDoc.getString("status") == "finished") {
                return@runTransaction // Ai đó đã xử lý rồi, hủy transaction
            }
            
            val myScore = match.scores[userId] ?: 0
            val opponentId = match.playerIds.firstOrNull { it != userId } ?: ""
            val opponentScore = match.scores[opponentId] ?: 0
            var winnerId: String? = null
            var loserId: String? = null

            if (myScore > opponentScore) {
                winnerId = userId
                loserId = opponentId
            } else if (myScore < opponentScore) {
                winnerId = opponentId
                loserId = userId
            }

            val betAmount = match.betAmount.toLong()
            if (winnerId != null && loserId != null) {
                val winnerRef = db.collection("users").document(winnerId)
                val loserRef = db.collection("users").document(loserId)
                transaction.update(winnerRef, "coins", FieldValue.increment(betAmount))
                transaction.update(loserRef, "coins", FieldValue.increment(-betAmount))
            }
            
            // Lưu lịch sử trong cùng transaction
            val historyRef = db.collection("history").document()
            val historyData = hashMapOf(
                "playerIds" to match.playerIds, "winnerId" to (winnerId ?: ""), "loserId" to (loserId ?: ""),
                "isDraw" to (winnerId == null), "betAmount" to betAmount, "subject" to topicName,
                "timestamp" to FieldValue.serverTimestamp(), "type" to "friend_match", "scores" to match.scores
            )
            transaction.set(historyRef, historyData)
            
            // Đánh dấu trận đấu đã kết thúc
            transaction.update(matchRef, "status", "finished")

        }.addOnFailureListener { e -> Log.e("RealTalk", "Transaction failed: $e") }
    }

    private fun showResultDialog(match: FriendMatch) {
        val myScore = match.scores[userId] ?: 0
        val opponentId = match.playerIds.firstOrNull { it != userId } ?: ""
        val opponentScore = match.scores[opponentId] ?: 0
        var resultTitle: String
        var resultMessage: String

        if (myScore > opponentScore) {
            resultTitle = "🎉 BẠN THẮNG! 🎉"
            resultMessage = "Bạn: ${myScore} điểm - Đối thủ: ${opponentScore} điểm."
        } else if (myScore < opponentScore) {
            resultTitle = "Thua rồi..."
            resultMessage = "Bạn: ${myScore} điểm - Đối thủ: ${opponentScore} điểm."
        } else {
            resultTitle = "HÒA!"
            resultMessage = "Cả hai cùng đạt ${myScore} điểm."
        }

        AlertDialog.Builder(this)
            .setTitle(resultTitle)
            .setMessage(resultMessage)
            .setPositiveButton("OK") { dialog, _ ->
                dialog.dismiss()
                finish()
            }
            .setCancelable(false)
            .show()
    }
    
    private fun initNormalMode() {
         binding.btnRecord.setOnClickListener {
            if (!isConversationFinished) { startSpeechRecognition()
            } else { Toast.makeText(this, "Cuộc hội thoại đã kết thúc.", Toast.LENGTH_SHORT).show() }
        }
        binding.btnFinishChat.setOnClickListener {
            if (!isConversationFinished) { endConversationAndEvaluate()
            } else { finish() }
        }
        startConversation()
    }

    private fun checkPlayLimit() {
        if (userId.isEmpty()) { finish(); return }
        val userRef = db.collection("users").document(userId)
        userRef.get().addOnSuccessListener { document ->
            if (document.exists()) {
                val lastDate = document.getLong("lastAiPlayDate") ?: 0L
                val plays = if (isSameDay(lastDate, System.currentTimeMillis())) {
                    document.getLong("dailyAiPlays")?.toInt() ?: 0
                } else { 0 }
                if (plays >= MAX_DAILY_PLAYS) {
                    Toast.makeText(this, "Bạn đã hết 3 lượt chơi miễn phí hôm nay!", Toast.LENGTH_LONG).show()
                    finish()
                } else {
                    updatePlayCount(plays)
                    initArenaMode()
                }
            } else {
                updatePlayCount(0)
                initArenaMode()
            }
        }.addOnFailureListener {
            Toast.makeText(this, "Lỗi kết nối. Vui lòng thử lại.", Toast.LENGTH_SHORT).show()
            finish()
        }
    }
    
    private fun updatePlayCount(currentPlays: Int) {
        val userRef = db.collection("users").document(userId)
        val now = System.currentTimeMillis()
        db.runTransaction { transaction ->
             transaction.update(userRef, "dailyAiPlays", currentPlays + 1)
             transaction.update(userRef, "lastAiPlayDate", now)
        }
    }
    
    private fun initArenaMode() {
        binding.btnRecord.setOnClickListener {
            if (!isConversationFinished) { startSpeechRecognition()
            } else { Toast.makeText(this, "Cuộc hội thoại đã kết thúc.", Toast.LENGTH_SHORT).show() }
        }
        binding.btnFinishChat.setOnClickListener {
            if (!isConversationFinished) { endConversationAndEvaluate()
            } else { finish() }
        }
        startConversation()
    }

    private fun setupToolbar() {
        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.setDisplayShowTitleEnabled(false)
        binding.toolbar.setNavigationOnClickListener { onBackPressedDispatcher.onBackPressed() }
    }

    private fun startConversation() {
        val initialPrompt = "You are a friendly English tutor. Start a roleplay conversation about '$topicName' at a '$level' level. Keep your responses short (1-2 sentences). You speak first."
        sendMessageToAI(initialPrompt, isSystemPrompt = true)
        if (isArenaMode || isFriendMatch) { startTimer(180000) }
    }
    
    private fun startTimer(durationMillis: Long) {
        conversationTimer?.cancel()
        conversationTimer = object : CountDownTimer(durationMillis, 1000) {
            override fun onTick(millisUntilFinished: Long) {
                val minutes = TimeUnit.MILLISECONDS.toMinutes(millisUntilFinished)
                val seconds = TimeUnit.MILLISECONDS.toSeconds(millisUntilFinished) % 60
                binding.timerText.text = String.format("%02d:%02d", minutes, seconds)
                if (millisUntilFinished < 10000) { binding.timerText.setTextColor(Color.RED) }
            }
            override fun onFinish() {
                binding.timerText.text = "00:00"
                if (!isConversationFinished) {
                    Toast.makeText(this@RealTalkActivity, "Hết giờ! Đang chấm điểm...", Toast.LENGTH_LONG).show()
                    endConversationAndEvaluate()
                }
            }
        }.start()
    }

    private fun endConversationAndEvaluate() {
        if (isConversationFinished) return 
        isConversationFinished = true
        conversationTimer?.cancel()
        binding.btnRecord.isEnabled = false
        binding.btnFinishChat.isEnabled = false
        binding.btnFinishChat.text = "Đang chấm điểm..."
        val evaluationPrompt = "The conversation is over. Please evaluate my English proficiency based on our conversation on a scale of 0 to 100. RETURN THE SCORE FIRST, followed by a '||' separator, then your feedback. Example: 85 || Good job, but pay attention to grammar."
        chatHistory.add(Content(parts = listOf(Part(evaluationPrompt)), role = "user"))
        val request = GeminiRequest(chatHistory)
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val response = RetrofitClient.geminiApiService.generateContent(GEMINI_API_KEY, request)
                val aiResponseText = response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text
                withContext(Dispatchers.Main) {
                    if (aiResponseText != null) {
                        val parts = aiResponseText.split("||")
                        var score = 0L
                        var feedback = aiResponseText
                        if (parts.isNotEmpty()) {
                            val scorePart = parts[0].trim()
                            val matcher = Pattern.compile("\\d+").matcher(scorePart)
                            if (matcher.find()) { try { score = matcher.group().toLong() } catch (e: Exception) { score = 0 } }
                            if (parts.size > 1) { feedback = parts[1].trim() }
                        }
                        chatHistory.add(Content(parts = listOf(Part(feedback)), role = "model"))
                        addMessageToChat("AI (Giám khảo)", "Điểm số: $score/100\n\n$feedback")
                        speakOut(feedback)
                        saveProgress(true)
                        if (isFriendMatch) {
                            db.collection("friend_matches").document(friendMatchId!!).update("scores.$userId", score)
                            binding.btnFinishChat.text = "Chờ đối thủ..."
                        } else if (isArenaMode) {
                            saveArenaScore(score)
                            saveToHistory(score)
                            binding.btnFinishChat.isEnabled = true
                            binding.btnFinishChat.text = "Thoát"
                        }
                        setResult(Activity.RESULT_OK)
                    } else { Toast.makeText(this@RealTalkActivity, "AI không phản hồi đánh giá.", Toast.LENGTH_SHORT).show() }
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    binding.btnFinishChat.isEnabled = true
                    binding.btnFinishChat.text = "Thoát"
                    Toast.makeText(this@RealTalkActivity, "Lỗi kết nối AI: ${e.message}", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }
    
    private fun saveToHistory(score: Long) {
        if (userId.isEmpty()) return
        val historyData = hashMapOf("playerIds" to listOf(userId), "winnerId" to userId, "isDraw" to false, "betAmount" to 0L, "score" to score, "subject" to topicName, "timestamp" to FieldValue.serverTimestamp(), "type" to "ai_competition")
        db.collection("history").add(historyData)
    }
    
    private fun saveArenaScore(score: Long) {
        if (userId.isEmpty()) return
        val userRef = db.collection("users").document(userId)
        val now = System.currentTimeMillis()

        db.runTransaction { transaction ->
            val snapshot = transaction.get(userRef)
            val lastDate = snapshot.getLong("lastAiScoreDate") ?: 0L
            
            val newScore = if (isSameDay(lastDate, now)) {
                // Same day: update score only if it's higher
                val currentDailyScore = snapshot.getLong("dailyAiScore") ?: 0L
                max(currentDailyScore, score)
            } else {
                // New day: reset score to the current game's score
                score
            }
            
            transaction.update(userRef, "dailyAiScore", newScore)
            transaction.update(userRef, "lastAiScoreDate", now) // ALWAYS update the timestamp
            transaction.update(userRef, "totalAiMatches", FieldValue.increment(1))
            
        }.addOnFailureListener { e ->
            Log.e("RealTalkActivity", "Failed to save arena score", e)
        }
    }
    
    private fun isSameDay(t1: Long, t2: Long): Boolean {
        if (t1 == 0L || t2 == 0L) return false
        val c1 = Calendar.getInstance().apply { timeInMillis = t1 }
        val c2 = Calendar.getInstance().apply { timeInMillis = t2 }
        return c1.get(Calendar.YEAR) == c2.get(Calendar.YEAR) && c1.get(Calendar.DAY_OF_YEAR) == c2.get(Calendar.DAY_OF_YEAR)
    }
    
    private fun saveProgress(completed: Boolean) {
        if (userId.isNotEmpty()) {
             val realTalkDocId = "${topicName}_realtalk"
             val progressRef = db.collection("users").document(userId).collection("progress").document(realTalkDocId)
             val data = hashMapOf("completed" to completed, "timestamp" to com.google.firebase.Timestamp.now())
             progressRef.set(data, SetOptions.merge())
        }
    }

    private fun sendMessageToAI(message: String, isSystemPrompt: Boolean = false) {
        if (!isSystemPrompt) { chatHistory.add(Content(parts = listOf(Part(message)), role = "user"))
        } else { chatHistory.add(Content(parts = listOf(Part(message)), role = "user")) }
        val request = GeminiRequest(chatHistory)
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val response = RetrofitClient.geminiApiService.generateContent(GEMINI_API_KEY, request)
                val aiResponseText = response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text
                withContext(Dispatchers.Main) {
                    if (aiResponseText != null) {
                        chatHistory.add(Content(parts = listOf(Part(aiResponseText)), role = "model"))
                        addMessageToChat("AI", aiResponseText)
                        speakOut(aiResponseText)
                    } else { Toast.makeText(this@RealTalkActivity, "AI không phản hồi.", Toast.LENGTH_SHORT).show() }
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) { Toast.makeText(this@RealTalkActivity, "Lỗi kết nối AI: ${e.message}", Toast.LENGTH_SHORT).show() }
            }
        }
    }

    private fun addMessageToChat(sender: String, message: String) {
        val textView = TextView(this)
        textView.text = message
        textView.textSize = 16f
        textView.setPadding(32, 24, 32, 24)
        val params = LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT)
        params.topMargin = 16
        if (sender == "You") {
            textView.setBackgroundResource(R.drawable.bg_message_user)
            textView.setTextColor(Color.WHITE)
            params.gravity = Gravity.END
        } else {
            textView.setBackgroundResource(R.drawable.bg_message_ai)
            textView.setTextColor(Color.BLACK)
            params.gravity = Gravity.START
        }
        textView.layoutParams = params
        binding.chatContainer.addView(textView)
        binding.chatScrollView.post { binding.chatScrollView.fullScroll(View.FOCUS_DOWN) }
    }

    private fun startSpeechRecognition() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, arrayOf(Manifest.permission.RECORD_AUDIO), 101)
            return
        }
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, "en-US")
            putExtra(RecognizerIntent.EXTRA_PROMPT, "Speak now...")
        }
        try { speechRecognizerLauncher.launch(intent) } catch (e: Exception) { Toast.makeText(this, "Speech recognition not supported", Toast.LENGTH_SHORT).show() }
    }

    private fun speakOut(text: String) {
        if (::tts.isInitialized) { tts.speak(text, TextToSpeech.QUEUE_FLUSH, null, "") }
    }

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) { tts.setLanguage(Locale.US) }
    }

    override fun onDestroy() {
        conversationTimer?.cancel()
        friendMatchListener?.remove()
        if (::tts.isInitialized) {
            tts.stop()
            tts.shutdown()
        }
        super.onDestroy()
    }
}
