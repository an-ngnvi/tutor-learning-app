package com.example.myapplication

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.SharedPreferences
import android.content.pm.PackageManager
import android.os.Bundle
import android.os.CountDownTimer
import android.os.Handler
import android.os.Looper
import android.speech.RecognizerIntent
import android.speech.tts.TextToSpeech
import android.util.Log
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import com.example.myapplication.databinding.ActivityReflexPracticeBinding
import com.example.myapplication.network.GeminiEvaluation
import com.example.myapplication.network.GeminiRequest
import com.example.myapplication.network.Content
import com.example.myapplication.network.Part
import com.example.myapplication.network.RetrofitClient
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import com.google.gson.Gson
import com.google.gson.JsonSyntaxException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Locale

class ReflexPracticeActivity : AppCompatActivity(), TextToSpeech.OnInitListener {

    private lateinit var binding: ActivityReflexPracticeBinding
    private lateinit var sharedPreferences: SharedPreferences
    private val PREFS_NAME = "ReflexPracticePrefs"
    private lateinit var tts: TextToSpeech

    private val db = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()

    private val GEMINI_API_KEY = BuildConfig.GEMINI_API_KEY

    private var questions: List<String> = listOf()
    private var currentItemIndex = 0
    private var topicName: String? = null
    private var level: String = "Mới bắt đầu"
    
    private var countDownTimer: CountDownTimer? = null
    private var isListening = false

    private val PERMISSION_REQUEST_CODE = 200

    private val speechRecognizerLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        isListening = false
        countDownTimer?.cancel()
        binding.recordButton.isEnabled = true

        if (result.resultCode == Activity.RESULT_OK && result.data != null) {
            val matches = result.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
            if (!matches.isNullOrEmpty()) {
                val transcript = matches[0]
                binding.yourAnswerText.text = "You said: $transcript"
                binding.resultText.text = "AI is evaluating..."
                evaluateAnswerWithAI(transcript)
            } else {
                 binding.resultText.text = "Could not recognize speech."
                 binding.yourAnswerText.text = ""
            }
        } else {
             binding.resultText.text = ""
             binding.yourAnswerText.text = ""
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityReflexPracticeBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        tts = TextToSpeech(this, this)
        sharedPreferences = getSharedPreferences(PREFS_NAME, MODE_PRIVATE)

        setupToolbar()
        
        topicName = intent.getStringExtra("TOPIC_NAME")
        level = intent.getStringExtra("LEVEL") ?: "Mới bắt đầu"
        
        loadQuestionsFromTopic()

        binding.playQuestionButton.setOnClickListener {
            speakOut(binding.questionText.text.toString())
        }
        
        binding.recordButton.setOnClickListener {
            checkAndRequestPermission()
        }

        binding.nextButton.setOnClickListener {
            moveToNextQuestion()
        }
    }
    
    private fun moveToNextQuestion() {
        currentItemIndex++
        if (currentItemIndex < questions.size) {
            saveProgress(false)
            displayCurrentItem()
        } else {
            Toast.makeText(this, "Reflex practice complete!", Toast.LENGTH_SHORT).show()
            currentItemIndex = 0
            saveProgress(true)
            setResult(Activity.RESULT_OK)
            finish()
        }
    }
    
    private fun saveProgress(completed: Boolean) {
        val userId = auth.currentUser?.uid
        if (userId != null && topicName != null) {
            val reflexDocId = "${topicName}_reflex"
            val progressRef = db.collection("users").document(userId).collection("progress").document(reflexDocId)
            
            val progressData = hashMapOf(
                "completed" to completed,
                "timestamp" to com.google.firebase.firestore.FieldValue.serverTimestamp()
            )
            
            progressRef.set(progressData, SetOptions.merge())
                .addOnFailureListener { e ->
                    Log.e("ReflexPractice", "Error saving progress", e)
                }
        }
    }
    
    private fun loadQuestionsFromTopic() {
        if (topicName != null) {
            questions = ReflexData.getReflexQuestions(topicName!!, level)
        }
        
        if (questions.isNotEmpty()) {
            loadProgress()
        } else {
             Toast.makeText(this, "No reflex questions found for this topic and level.", Toast.LENGTH_SHORT).show()
             finish()
        }
    }

    private fun evaluateAnswerWithAI(userAnswer: String) {
        if (GEMINI_API_KEY.isNullOrEmpty() || GEMINI_API_KEY.contains("YOUR")) {
            binding.resultText.text = "Error: Please add your Gemini API Key to local.properties."
            return
        }
        
        val currentQuestion = questions[currentItemIndex]
        
        val prompt = """
            You are an English teacher evaluating a student's conversational response.
            Based on the English question, evaluate if the user's English answer is a logical and grammatically correct response.
            Provide a score from 0 to 100 on how well the user's answer fits the conversation.
            Also provide very short, encouraging feedback in Vietnamese.
            Return ONLY a JSON object with two keys: "score" (int) and "feedback" (string).

            English Question: "$currentQuestion"
            User's English Answer: "$userAnswer"

            JSON Response:
        """.trimIndent()

        val request = GeminiRequest(listOf(Content(parts = listOf(Part(prompt)))))

        CoroutineScope(Dispatchers.IO).launch {
            try {
                val response = RetrofitClient.geminiApiService.generateContent(GEMINI_API_KEY, request)
                val rawResponseText = response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text
                
                if (rawResponseText != null) {
                    val cleanedJson = extractJson(rawResponseText)
                    Log.d("GeminiClean", "Cleaned JSON: $cleanedJson")

                    val gson = Gson()
                    val evaluation = gson.fromJson(cleanedJson, GeminiEvaluation::class.java)

                    withContext(Dispatchers.Main) {
                        binding.resultText.text = "AI Score: ${evaluation.score}%"
                        binding.yourAnswerText.text = "You said: \"$userAnswer\"\nAI Feedback: ${evaluation.feedback}"
                    }
                } else {
                     withContext(Dispatchers.Main) {
                        binding.resultText.text = "Error: AI evaluation returned an empty response."
                    }
                }
            } catch (e: JsonSyntaxException) {
                Log.e("GeminiAPI", "JSON parsing failed", e)
                withContext(Dispatchers.Main) {
                    binding.resultText.text = "Error: AI response is not valid JSON."
                    binding.yourAnswerText.text = e.message ?: "JsonSyntaxException"
                }
            } catch (e: Exception) {
                Log.e("GeminiAPI", "API call failed", e)
                withContext(Dispatchers.Main) {
                    binding.resultText.text = "Error: AI evaluation failed. Check logs and API Key."
                    binding.yourAnswerText.text = e.message ?: "Unknown error"
                }
            }
        }
    }

    private fun extractJson(rawText: String): String {
        val regex = Regex("\\{.*\\}", RegexOption.DOT_MATCHES_ALL)
        return regex.find(rawText)?.value ?: rawText
    }

    private fun setupToolbar() {
        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = "Luyện phản xạ: $topicName ($level)"
        binding.toolbar.setNavigationOnClickListener { onBackPressedDispatcher.onBackPressed() }
    }

    private fun loadProgress() {
        val key = "reflex_progress_${topicName ?: "default"}_$level"
        val savedIndex = sharedPreferences.getInt(key, 0)
        
        if (savedIndex >= 0 && savedIndex < questions.size) {
            currentItemIndex = savedIndex
        }
        displayCurrentItem()
    }

    private fun displayCurrentItem() {
        if (currentItemIndex < questions.size) {
            binding.questionText.text = questions[currentItemIndex]
            binding.resultText.text = ""
            binding.yourAnswerText.text = ""
            binding.recordButton.isEnabled = true
            binding.timerText.text = "15" 
            
            Handler(Looper.getMainLooper()).postDelayed({
                speakOut(binding.questionText.text.toString())
            }, 500)
        }
    }
    
    private fun startTimerAndRecognition() {
        binding.recordButton.isEnabled = false
        countDownTimer?.cancel()
        
        countDownTimer = object : CountDownTimer(15000, 1000) {
            override fun onTick(millisUntilFinished: Long) {
                binding.timerText.text = (millisUntilFinished / 1000).toString()
            }

            override fun onFinish() {
                binding.timerText.text = "0"
                if (isListening) {
                    isListening = false
                }
                binding.recordButton.isEnabled = true
                
                Toast.makeText(this@ReflexPracticeActivity, "Time's up! Moving to next question.", Toast.LENGTH_SHORT).show()
                moveToNextQuestion()
            }
        }.start()

        startSpeechRecognition()
    }

    private fun speakOut(text: String) {
        if (::tts.isInitialized) {
            tts.speak(text, TextToSpeech.QUEUE_FLUSH, null, "")
        }
    }

    private fun checkAndRequestPermission() {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED) {
            startTimerAndRecognition()
        } else {
            ActivityCompat.requestPermissions(this, arrayOf(Manifest.permission.RECORD_AUDIO), PERMISSION_REQUEST_CODE)
        }
    }

    private fun startSpeechRecognition() {
        if (isListening) return
        
        isListening = true
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, "en-US")
            putExtra(RecognizerIntent.EXTRA_PROMPT, "Answer the question...")
        }

        try {
            speechRecognizerLauncher.launch(intent)
        } catch (e: Exception) {
            isListening = false
            binding.recordButton.isEnabled = true
            Toast.makeText(this, "Speech recognition not supported on this device.", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            val result = tts.setLanguage(Locale.US)
            if (result == TextToSpeech.LANG_MISSING_DATA || result == TextToSpeech.LANG_NOT_SUPPORTED) {
                Toast.makeText(this, "English language not supported for TTS.", Toast.LENGTH_SHORT).show()
            }
        } else {
            Toast.makeText(this, "TTS Initialization failed!", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == PERMISSION_REQUEST_CODE) {
            if (grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                 startTimerAndRecognition()
            } else {
                Toast.makeText(this, "Permission to record audio is required for this feature.", Toast.LENGTH_SHORT).show()
            }
        }
    }
    
    override fun onDestroy() {
        super.onDestroy()
        countDownTimer?.cancel()
        if (::tts.isInitialized) {
            tts.stop()
            tts.shutdown()
        }
    }
}
