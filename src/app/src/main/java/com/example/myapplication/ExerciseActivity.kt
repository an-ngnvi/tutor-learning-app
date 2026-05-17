package com.example.myapplication

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.util.Log
import android.view.View
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import com.bumptech.glide.Glide
import com.example.myapplication.network.RetrofitClient
import com.example.myapplication.network.WordInfo
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.launch
import java.util.Locale

class ExerciseActivity : BaseActivity() {

    private lateinit var currentWordInfo: WordInfo
    private lateinit var speechRecognizer: SpeechRecognizer
    private lateinit var db: FirebaseFirestore
    private lateinit var userId: String

    // UI Elements
    private lateinit var targetSentenceDisplay: TextView
    private lateinit var speakButton: Button
    private lateinit var checkPronunciationButton: Button
    private lateinit var toolbarTitle: TextView
    private lateinit var speechStatusText: TextView

    // Lesson Plan
    private var wordList: List<String> = listOf()
    private var currentWordIndex = 0
    private var topicId: String? = null
    private var topicName: String? = null
    private var recognizedText: String = ""

    private val recordAudioRequestCode = 101

    private val handler = Handler(Looper.getMainLooper())
    private val stopListeningRunnable = Runnable { 
        speechRecognizer.stopListening()
        speechStatusText.text = "Đã dừng ghi âm."
        speechStatusText.visibility = View.VISIBLE
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_exercise)

        db = FirebaseFirestore.getInstance()
        userId = FirebaseAuth.getInstance().currentUser?.uid ?: ""
        speechRecognizer = SpeechRecognizer.createSpeechRecognizer(this)

        val toolbar = findViewById<androidx.appcompat.widget.Toolbar>(R.id.toolbar)
        setSupportActionBar(toolbar)
        supportActionBar?.setDisplayShowTitleEnabled(false)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        toolbar.setNavigationOnClickListener { onBackPressedDispatcher.onBackPressed() }

        toolbarTitle = findViewById(R.id.toolbar_title)

        targetSentenceDisplay = findViewById(R.id.target_sentence_display)
        speakButton = findViewById(R.id.speak_button)
        checkPronunciationButton = findViewById(R.id.check_button)
        speechStatusText = findViewById(R.id.speech_status_text)

        if (!SpeechRecognizer.isRecognitionAvailable(this)) {
            showToast("Dịch vụ nhận dạng giọng nói không khả dụng trên thiết bị này.")
            speakButton.isEnabled = false
            speechStatusText.text = "Dịch vụ nhận dạng giọng nói không khả dụng."
            speechStatusText.visibility = View.VISIBLE
        }

        loadLessonAndStart()
        loadSavedProgress()

        speakButton.setOnClickListener { startPronunciationExercise() }
        checkPronunciationButton.setOnClickListener { checkPronunciation() }
        checkPronunciationButton.isEnabled = false
    }

    private fun loadLessonAndStart() {
        val passedWordList = intent.getStringArrayListExtra("wordList")
        topicId = intent.getStringExtra("topicId")
        topicName = intent.getStringExtra("TOPIC_NAME") ?: intent.getStringExtra("topicName")
        currentWordIndex = intent.getIntExtra("startFromIndex", 0)

        if (topicName != null) {
            toolbarTitle.text = topicName
        }

        if (passedWordList != null && passedWordList.isNotEmpty()) {
            wordList = passedWordList
            // Content loading will happen after progress load check
        } else {
            showToast("Không có từ vựng nào trong bài học này.")
            finish()
        }
    }
    
    private fun loadSavedProgress() {
        if (userId.isEmpty() || topicName == null) {
            if (wordList.isNotEmpty()) fetchAndSetupWord(wordList[currentWordIndex])
            return
        }

        // CẤU TRÚC MỚI
        val docId = "${topicName}_pronunciation"
        
        db.collection("users").document(userId).collection("progress").document(docId).get()
            .addOnSuccessListener { document ->
                if (document != null && document.exists()) {
                    val savedIndex = document.getLong("currentIndex")?.toInt() ?: 0
                    if (savedIndex < wordList.size) {
                        currentWordIndex = savedIndex
                    }
                }
                if (wordList.isNotEmpty()) {
                    if (currentWordIndex >= wordList.size) currentWordIndex = 0
                    fetchAndSetupWord(wordList[currentWordIndex])
                }
            }
            .addOnFailureListener {
                if (wordList.isNotEmpty()) fetchAndSetupWord(wordList[currentWordIndex])
            }
    }

    private fun fetchAndSetupWord(word: String) {
        lifecycleScope.launch {
            try {
                val wordInfoResponse = RetrofitClient.dictionaryApiService.getWordInfo(word)

                if (wordInfoResponse.isNotEmpty()) {
                    currentWordInfo = wordInfoResponse[0]
                    targetSentenceDisplay.text = currentWordInfo.word
                    speakButton.isEnabled = true
                    checkPronunciationButton.isEnabled = false
                    recognizedText = ""
                    speechStatusText.visibility = View.GONE
                } else {
                    showToast("API không tìm thấy từ: $word. Chuyển từ tiếp theo.")
                    moveToNextWord()
                }
            } catch (e: Exception) {
                Log.e("ExerciseActivity", "API call failed for word: $word", e)
                showToast("Lỗi mạng khi tìm từ: $word. Chuyển từ tiếp theo.")
                moveToNextWord()
            }
        }
    }

    private fun checkPronunciation() {
        if (!::currentWordInfo.isInitialized) return

        if (recognizedText.equals(currentWordInfo.word, ignoreCase = true)) {
            showToast("Phát âm chính xác!")
            moveToNextWord()
        } else {
            showToast("Chưa đúng. Bạn nói: $recognizedText")
            recognizedText = ""
            checkPronunciationButton.isEnabled = false
        }
    }

    private fun moveToNextWord() {
        currentWordIndex++
        if (currentWordIndex < wordList.size) {
            saveProgress()
            fetchAndSetupWord(wordList[currentWordIndex])
        } else {
            saveProgress()
            showToast("Chúc mừng! Bạn đã hoàn thành bài học.")
            val resultIntent = Intent().apply {
                putExtra("completedTopicId", topicId)
            }
            setResult(Activity.RESULT_OK, resultIntent)
            finish()
        }
    }

    override fun onBackPressed() {
        saveProgress()
        super.onBackPressed()
    }

    private fun saveProgress() {
        if (userId.isEmpty() || topicName == null) return

        val percentage = if (wordList.isNotEmpty()) (currentWordIndex.toFloat() / wordList.size * 100).toInt() else 0
        
        val progressData = hashMapOf(
            "topicId" to topicId,
            "topicName" to topicName,
            "exerciseType" to "pronunciation",
            "progressPercentage" to percentage,
            "currentIndex" to currentWordIndex,
            "lastUpdated" to System.currentTimeMillis()
        )

        // CẤU TRÚC MỚI
        val docId = "${topicName}_pronunciation"

        db.collection("users").document(userId).collection("progress").document(docId)
            .set(progressData)
            .addOnSuccessListener { Log.d("ExerciseActivity", "Tiến độ bài học đã được lưu.") }
            .addOnFailureListener { e -> Log.w("ExerciseActivity", "Lỗi khi lưu tiến độ bài học", e) }
    }

    private fun startPronunciationExercise() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, arrayOf(Manifest.permission.RECORD_AUDIO), recordAudioRequestCode)
            return
        }

        if (!::currentWordInfo.isInitialized) return

        speakButton.isEnabled = false
        checkPronunciationButton.isEnabled = false
        recognizedText = ""
        speechStatusText.text = "Đang nghe..."
        speechStatusText.visibility = View.VISIBLE

        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale.US)
            putExtra(RecognizerIntent.EXTRA_PROMPT, "Nói câu bạn thấy...")
        }

        speechRecognizer.setRecognitionListener(object : RecognitionListener {
            override fun onReadyForSpeech(params: Bundle?) {
                speechStatusText.text = "Hãy nói..."
                speechStatusText.visibility = View.VISIBLE
                handler.postDelayed(stopListeningRunnable, 5000)
            }
            override fun onBeginningOfSpeech() {}
            override fun onRmsChanged(rmsdB: Float) {}
            override fun onBufferReceived(buffer: ByteArray?) {}
            override fun onEndOfSpeech() {
                handler.removeCallbacks(stopListeningRunnable)
                speakButton.isEnabled = true
            }
            override fun onError(error: Int) {
                handler.removeCallbacks(stopListeningRunnable)
                showToast("Lỗi nhận dạng giọng nói: $error")
                speechStatusText.text = "Lỗi nhận dạng giọng nói: $error"
                speechStatusText.visibility = View.VISIBLE
                speakButton.isEnabled = true
                checkPronunciationButton.isEnabled = false
                recognizedText = ""
            }

            override fun onResults(results: Bundle?) {
                val matches = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                if (matches != null && matches.isNotEmpty()) {
                    recognizedText = matches[0]
                    checkPronunciationButton.isEnabled = true
                    speechStatusText.text = "Đã nhận dạng: \"$recognizedText\""
                    speechStatusText.visibility = View.VISIBLE
                } else {
                    showToast("Không nhận dạng được giọng nói. Hãy thử lại.")
                    speechStatusText.text = "Không nhận dạng được giọng nói."
                    speechStatusText.visibility = View.VISIBLE
                    checkPronunciationButton.isEnabled = false
                }
            }

            override fun onPartialResults(partialResults: Bundle?) {}
            override fun onEvent(eventType: Int, params: Bundle?) {}
        })

        speechRecognizer.startListening(intent)
    }

    private fun showToast(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }

    override fun onDestroy() {
        speechRecognizer.destroy()
        handler.removeCallbacks(stopListeningRunnable)
        super.onDestroy()
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == recordAudioRequestCode) {
            if (grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                startPronunciationExercise()
            } else {
                AlertDialog.Builder(this)
                    .setTitle("Quyền ghi âm")
                    .setMessage("Ứng dụng cần quyền ghi âm để thực hiện bài tập phát âm. Vui lòng cấp quyền trong Cài đặt.")
                    .setPositiveButton("Cài đặt") { _, _ ->
                        val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                            data = Uri.fromParts("package", packageName, null)
                        }
                        startActivity(intent)
                    }
                    .setNegativeButton("Hủy", null)
                    .show()
            }
        }
    }
}
