package com.example.myapplication

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.SharedPreferences
import android.content.pm.PackageManager
import android.os.Bundle
import android.speech.RecognizerIntent
import android.speech.tts.TextToSpeech
import android.view.View
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import com.example.myapplication.databinding.ActivityListeningPracticeBinding
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import java.util.Locale
import kotlin.math.max

class ListeningPracticeActivity : AppCompatActivity(), TextToSpeech.OnInitListener {

    private lateinit var binding: ActivityListeningPracticeBinding
    private lateinit var tts: TextToSpeech
    private var sentences: List<VocabularyItem>? = null
    private var currentSentenceIndex = 0
    private var topicName: String? = null
    private var level: String = "Mới bắt đầu"
    private val ITEMS_PER_SESSION = 5

    private val PERMISSION_REQUEST_CODE = 300
    private lateinit var sharedPreferences: SharedPreferences
    private val PREFS_NAME = "ListeningPracticePrefs"
    
    // Firebase
    private val db = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()

    private val speechRecognizerLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == Activity.RESULT_OK && result.data != null) {
            val data = result.data
            val matches = data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
            if (!matches.isNullOrEmpty()) {
                val transcript = matches[0]
                val targetSentence = sentences?.get(currentSentenceIndex)?.exampleSentence ?: ""
                val accuracy = calculateAccuracy(transcript, targetSentence)

                binding.resultText.text = "You said: \"$transcript\""
                binding.accuracyText.text = "Accuracy: $accuracy%"

                if (accuracy >= 80) {
                    Toast.makeText(this@ListeningPracticeActivity, "Great job!", Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(this@ListeningPracticeActivity, "Try again! ($accuracy%)", Toast.LENGTH_SHORT).show()
                }
            } else {
                binding.resultText.text = "Could not recognize speech (No words detected)."
                binding.accuracyText.text = "Accuracy: 0%"
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityListeningPracticeBinding.inflate(layoutInflater)
        setContentView(binding.root)

        sharedPreferences = getSharedPreferences(PREFS_NAME, MODE_PRIVATE)

        topicName = intent.getStringExtra("TOPIC_NAME")
        level = intent.getStringExtra("LEVEL") ?: "Mới bắt đầu"

        setupToolbar()
        checkPermissions()

        tts = TextToSpeech(this, this)

        if (topicName != null) {
            val allItems = VocabularyData.getTopicVocabulary(topicName!!, level)
            val itemsWithSentences = allItems.filter { !it.exampleSentence.isNullOrEmpty() }
            
            sentences = if (itemsWithSentences.isNotEmpty()) {
                itemsWithSentences.shuffled().take(ITEMS_PER_SESSION)
            } else {
                null
            }
        }

        if (!sentences.isNullOrEmpty()) {
            loadProgress()
            displaySentence()
        } else {
            Toast.makeText(this, "No example sentences found for this topic and level.", Toast.LENGTH_LONG).show()
            finish()
        }

        binding.playSampleButton.setOnClickListener {
            speakOut()
        }

        binding.recordButton.setOnClickListener {
            startSpeechRecognition()
        }
        
        binding.replayRecordingButton.visibility = View.GONE

        binding.nextButton.setOnClickListener {
            currentSentenceIndex++
            if (currentSentenceIndex < (sentences?.size ?: 0)) {
                saveProgress(false)
                displaySentence()
                resetUIForNewSentence()
            } else {
                currentSentenceIndex = 0 
                saveProgress(true) 
                setResult(Activity.RESULT_OK)
                Toast.makeText(this, "Practice complete!", Toast.LENGTH_SHORT).show()
                finish()
            }
        }
    }

    private fun setupToolbar() {
        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = "Luyện nghe: $topicName ($level)"
        binding.toolbar.setNavigationOnClickListener { onBackPressedDispatcher.onBackPressed() }
    }
    
    private fun saveProgress(completed: Boolean) {
        val user = auth.currentUser
        if (user != null && topicName != null) {
            val listeningDocId = "${topicName}_listening"
            val progressRef = db.collection("users").document(user.uid).collection("progress").document(listeningDocId)
            
            val progressData = hashMapOf(
                "completed" to completed,
                "timestamp" to com.google.firebase.Timestamp.now()
            )
            
            progressRef.set(progressData, com.google.firebase.firestore.SetOptions.merge())
                .addOnFailureListener { e ->
                    e.printStackTrace()
                }
        }
    }
    
    private fun loadProgress() {
        // Not strictly needed to load progress for this simple completion flag, 
        // but can be expanded if we track more detailed progress.
    }

    private fun resetUIForNewSentence() {
        binding.resultText.text = ""
        binding.accuracyText.text = ""
    }

    private fun displaySentence() {
        sentences?.let {
            if (currentSentenceIndex < it.size) {
                val item = it[currentSentenceIndex]
                binding.sentenceText.text = item.exampleSentence
                binding.translationText.text = item.exampleSentence_vi
            }
        }
    }

    private fun speakOut() {
        val text = binding.sentenceText.text.toString()
        if (text.isNotEmpty()) {
            tts.speak(text, TextToSpeech.QUEUE_FLUSH, null, "")
        }
    }

    private fun checkPermissions() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, arrayOf(Manifest.permission.RECORD_AUDIO), PERMISSION_REQUEST_CODE)
        }
    }

    private fun startSpeechRecognition() {
         if (ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
             checkPermissions()
             return
         }

        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, "en-US")
            putExtra(RecognizerIntent.EXTRA_PROMPT, "Speak now...")
        }
        
        try {
            speechRecognizerLauncher.launch(intent)
        } catch (e: Exception) {
            Toast.makeText(this, "Speech recognition not supported on this device.", Toast.LENGTH_SHORT).show()
        }
    }
    
    private fun calculateAccuracy(transcript: String, expected: String): Int {
        val t = transcript.lowercase().replace(Regex("[^a-z0-9 ]"), "").trim()
        val e = expected.lowercase().replace(Regex("[^a-z0-9 ]"), "").trim()
        
        if (e.isEmpty()) return 0
        if (t.isEmpty()) return 0

        val distance = levenshteinDistance(t, e)
        val maxLength = max(t.length, e.length)
        
        val similarity = (1.0 - distance.toDouble() / maxLength) * 100
        return similarity.toInt().coerceIn(0, 100)
    }

    private fun levenshteinDistance(s1: String, s2: String): Int {
        val m = s1.length
        val n = s2.length
        val dp = Array(m + 1) { IntArray(n + 1) }

        for (i in 0..m) dp[i][0] = i
        for (j in 0..n) dp[0][j] = j

        for (i in 1..m) {
            for (j in 1..n) {
                if (s1[i - 1] == s2[j - 1]) {
                    dp[i][j] = dp[i - 1][j - 1]
                } else {
                    dp[i][j] = minOf(
                        dp[i - 1][j] + 1,
                        dp[i][j - 1] + 1,
                        dp[i - 1][j - 1] + 1
                    )
                }
            }
        }
        return dp[m][n]
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == PERMISSION_REQUEST_CODE) {
            if (grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                // Permission granted
            } else {
                Toast.makeText(this, "Permission for recording is required.", Toast.LENGTH_LONG).show()
            }
        }
    }

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            val result = tts.setLanguage(Locale.US)
            if (result == TextToSpeech.LANG_MISSING_DATA || result == TextToSpeech.LANG_NOT_SUPPORTED) {
                Toast.makeText(this, "Language not supported", Toast.LENGTH_SHORT).show()
            }
        } else {
            Toast.makeText(this, "TTS Initialization failed!", Toast.LENGTH_SHORT).show()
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
