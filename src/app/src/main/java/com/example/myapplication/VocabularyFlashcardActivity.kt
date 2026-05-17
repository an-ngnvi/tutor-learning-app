package com.example.myapplication

import android.animation.AnimatorInflater
import android.animation.AnimatorSet
import android.content.Intent
import android.graphics.BitmapFactory
import android.os.Bundle
import android.speech.tts.TextToSpeech
import android.util.Log
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.myapplication.databinding.ActivityVocabularyFlashcardBinding
import com.example.myapplication.utils.ImageGenerationManager
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.launch
import java.util.Locale

class VocabularyFlashcardActivity : AppCompatActivity(), TextToSpeech.OnInitListener {

    private lateinit var binding: ActivityVocabularyFlashcardBinding
    private lateinit var topicName: String
    private lateinit var level: String
    private var vocabularyList = listOf<VocabularyItem>()
    private var currentWordIndex = 0
    private var isFront = true
    private var maxWordIndexReached = 0

    private lateinit var frontAnim: AnimatorSet
    private lateinit var backAnim: AnimatorSet
    private lateinit var tts: TextToSpeech

    private lateinit var db: FirebaseFirestore
    private lateinit var userId: String

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityVocabularyFlashcardBinding.inflate(layoutInflater)
        setContentView(binding.root)

        topicName = intent.getStringExtra("TOPIC_NAME") ?: ""
        level = intent.getStringExtra("LEVEL") ?: ""

        db = FirebaseFirestore.getInstance()
        userId = FirebaseAuth.getInstance().currentUser?.uid ?: ""

        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayShowTitleEnabled(false)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        binding.toolbar.setNavigationOnClickListener { onBackPressedDispatcher.onBackPressed() }

        binding.toolbarTitle.text = topicName

        tts = TextToSpeech(this, this)

        loadAnimations()
        loadVocabulary()
        loadSavedProgress()
        setupClickListeners()
    }

    private fun loadAnimations() {
        frontAnim = AnimatorInflater.loadAnimator(this, R.animator.flashcard_front_animator) as AnimatorSet
        backAnim = AnimatorInflater.loadAnimator(this, R.animator.flashcard_back_animator) as AnimatorSet

        val scale = resources.displayMetrics.density
        binding.flashcardContainer.cameraDistance = 8000 * scale
    }

    private fun loadVocabulary() {
        vocabularyList = VocabularyData.getTopicVocabulary(topicName, level)
        if (vocabularyList.isEmpty()) {
            binding.flashcardFront.text = "Không có từ vựng"
            binding.quizButton.visibility = View.GONE
            Toast.makeText(this, "Không tìm thấy từ vựng cho chủ đề này", Toast.LENGTH_LONG).show()
        }
    }

    private fun loadSavedProgress() {
        if (userId.isEmpty()) {
            updateCardContent()
            return
        }

        val docId = "${topicName}_flashcard"

        db.collection("users").document(userId).collection("progress").document(docId).get()
            .addOnSuccessListener { document ->
                if (document != null && document.exists()) {
                    val savedIndex = document.getLong("currentIndex")?.toInt() ?: 0
                    if (savedIndex < vocabularyList.size) {
                        currentWordIndex = savedIndex
                        maxWordIndexReached = savedIndex
                    }
                }
                updateCardContent()
            }
            .addOnFailureListener {
                updateCardContent()
            }
    }

    private fun updateCardContent() {
        if (vocabularyList.isNotEmpty()) {
            val currentWord = vocabularyList[currentWordIndex]
            binding.flashcardFront.text = currentWord.english
            binding.flashcardBack.text = currentWord.vietnamese
            binding.flashcardPhonetic.text = "/" + currentWord.english.lowercase(Locale.ROOT) + "/"

            // Handle Image Loading
            updateImageForWord(currentWord)

            speakOut(currentWord.english)

            if (currentWordIndex > maxWordIndexReached) {
                maxWordIndexReached = currentWordIndex
                saveProgress()
            }
            if (currentWordIndex == vocabularyList.size - 1) {
                saveProgress(forceComplete = true)
                binding.quizButton.visibility = View.VISIBLE
                binding.nextCardButton.isEnabled = false
            } else {
                binding.quizButton.visibility = View.GONE
                binding.nextCardButton.isEnabled = true
            }
        }
    }

    private fun updateImageForWord(item: VocabularyItem) {
        if (item.localImagePath != null) {
            binding.imageProgressBar.visibility = View.GONE
            val bitmap = BitmapFactory.decodeFile(item.localImagePath)
            binding.ivVocabImage.setImageBitmap(bitmap)
        } else {
            binding.imageProgressBar.visibility = View.VISIBLE
            binding.ivVocabImage.setImageResource(R.drawable.ic_placeholder)

            lifecycleScope.launch {
                val imagePath = ImageGenerationManager.getOrGenerateImage(this@VocabularyFlashcardActivity, item.english)
                if (imagePath != null) {
                    item.localImagePath = imagePath
                    // Check if we are still on the same word before updating the image
                    if (currentWordIndex < vocabularyList.size && vocabularyList[currentWordIndex].english == item.english) {
                        val bitmap = BitmapFactory.decodeFile(imagePath)
                        binding.ivVocabImage.setImageBitmap(bitmap)
                        binding.imageProgressBar.visibility = View.GONE
                    }
                } else {
                    binding.imageProgressBar.visibility = View.GONE
                    binding.ivVocabImage.setImageResource(R.drawable.ic_error)
                }
            }
        }
    }

    private fun saveProgress(forceComplete: Boolean = false) {
        if (userId.isEmpty() || vocabularyList.isEmpty()) return

        var percentage = ((maxWordIndexReached + 1).toFloat() / vocabularyList.size * 100).toInt()
        if (forceComplete) percentage = 100
        if (percentage > 100) percentage = 100

        val data = hashMapOf(
            "topicName" to topicName,
            "level" to level,
            "exerciseType" to "flashcard",
            "progressPercentage" to percentage,
            "currentIndex" to currentWordIndex,
            "lastUpdated" to System.currentTimeMillis()
        )

        val docId = "${topicName}_flashcard"
        db.collection("users").document(userId).collection("progress").document(docId).set(data)
    }

    private fun setupClickListeners() {
        binding.flashcardContainer.setOnClickListener { flipCard() }

        binding.previousCardButton.setOnClickListener {
            if (currentWordIndex > 0) {
                currentWordIndex--
                resetCardSide()
                updateCardContent()
                saveProgress()
            }
        }

        binding.nextCardButton.setOnClickListener {
            if (currentWordIndex < vocabularyList.size - 1) {
                currentWordIndex++
                resetCardSide()
                updateCardContent()
                saveProgress()
            }
        }

        binding.speakerIconFlashcard.setOnClickListener {
            speakOut(vocabularyList[currentWordIndex].english)
        }

        binding.quizButton.setOnClickListener {
            val intent = Intent(this, QuizActivity::class.java)
            intent.putExtra("TOPIC_NAME", topicName)
            intent.putExtra("LEVEL", level)
            startActivity(intent)
        }
    }

    private fun flipCard() {
        val flashcardFront = binding.flashcardFrontContainer
        val flashcardBack = binding.flashcardBack

        if (isFront) {
            frontAnim.setTarget(flashcardFront)
            backAnim.setTarget(flashcardBack)
            frontAnim.start()
            backAnim.start()
            isFront = false
            flashcardBack.visibility = View.VISIBLE
            flashcardFront.visibility = View.GONE
        } else {
            frontAnim.setTarget(flashcardBack)
            backAnim.setTarget(flashcardFront)
            backAnim.start()
            frontAnim.start()
            isFront = true
            flashcardFront.visibility = View.VISIBLE
            flashcardBack.visibility = View.GONE
        }
    }

    private fun resetCardSide() {
        if (!isFront) {
            isFront = true
            binding.flashcardFrontContainer.visibility = View.VISIBLE
            binding.flashcardBack.visibility = View.GONE
            frontAnim.end()
            backAnim.end()
        }
    }

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            val result = tts.setLanguage(Locale.US)
            if (result == TextToSpeech.LANG_MISSING_DATA || result == TextToSpeech.LANG_NOT_SUPPORTED) {
                Log.e("TTS", "The Language specified is not supported!")
                binding.speakerIconFlashcard.isEnabled = false
            } else {
                binding.speakerIconFlashcard.isEnabled = true
            }
        } else {
            Log.e("TTS", "Initialization Failed!")
            binding.speakerIconFlashcard.isEnabled = false
        }
    }

    private fun speakOut(text: String?) {
        if (::tts.isInitialized && !text.isNullOrEmpty()) {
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
