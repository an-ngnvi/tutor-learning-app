package com.example.myapplication

import android.os.Bundle
import android.view.LayoutInflater
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.android.flexbox.FlexboxLayout
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class DarkTranslationActivity : AppCompatActivity() {

    private lateinit var topicName: String
    private lateinit var level: String
    private var sentenceList = listOf<SentenceItem>()
    private var currentSentenceIndex = 0

    private lateinit var tvSentenceToTranslate: TextView
    private lateinit var flexboxAnswerArea: FlexboxLayout
    private lateinit var flexboxWordBank: FlexboxLayout
    private lateinit var btnCheckAnswer: Button

    private val answerWords = mutableListOf<String>()
    
    private lateinit var db: FirebaseFirestore
    private lateinit var userId: String

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_dark_translation)

        topicName = intent.getStringExtra("TOPIC_NAME") ?: ""
        level = intent.getStringExtra("LEVEL") ?: ""
        
        db = FirebaseFirestore.getInstance()
        userId = FirebaseAuth.getInstance().currentUser?.uid ?: ""

        tvSentenceToTranslate = findViewById(R.id.tv_sentence_to_translate)
        flexboxAnswerArea = findViewById(R.id.flexbox_answer_area)
        flexboxWordBank = findViewById(R.id.flexbox_word_bank)
        btnCheckAnswer = findViewById(R.id.btn_check_answer)

        loadSentences()
        loadSavedProgress()

        btnCheckAnswer.setOnClickListener {
            checkAnswer()
        }
    }

    private fun loadSentences() {
        sentenceList = SentenceData.getSentences(topicName, level)
        if (sentenceList.isEmpty()) {
            Toast.makeText(this, "Không có câu cho bài tập này", Toast.LENGTH_LONG).show()
            finish()
        }
    }
    
    private fun loadSavedProgress() {
        if (userId.isEmpty()) {
            setupNewSentence()
            return
        }

        // CẤU TRÚC MỚI: users -> {userId} -> progress -> {docId}
        val docId = "${topicName}_dark_translation" // ID ngắn gọn hơn vì đã nằm trong sub-collection của user
        
        db.collection("users").document(userId).collection("progress").document(docId).get()
            .addOnSuccessListener { document ->
                if (document != null && document.exists()) {
                    val savedIndex = document.getLong("currentIndex")?.toInt() ?: 0
                    if (savedIndex < sentenceList.size) {
                        currentSentenceIndex = savedIndex
                    } else {
                         currentSentenceIndex = savedIndex
                    }
                }
                setupNewSentence()
            }
            .addOnFailureListener {
                setupNewSentence()
            }
    }

    private fun setupNewSentence() {
        if (currentSentenceIndex >= sentenceList.size) {
            Toast.makeText(this, "Bạn đã hoàn thành tất cả các câu!", Toast.LENGTH_LONG).show()
            saveProgress(100)
            finish()
            return
        }
        
        if (sentenceList.isNotEmpty()) {
             val progress = (currentSentenceIndex.toFloat() / sentenceList.size * 100).toInt()
             saveProgress(progress)
        }

        val currentSentence = sentenceList[currentSentenceIndex]
        
        tvSentenceToTranslate.text = currentSentence.vietnamese

        answerWords.clear()
        flexboxAnswerArea.removeAllViews()
        flexboxWordBank.removeAllViews()

        setupWordBank(currentSentence.english)
    }

    private fun setupWordBank(correctTranslation: String) {
        val cleanTranslation = correctTranslation.replace(Regex("[^a-zA-Z0-9 ]"), "")
        val correctWords = cleanTranslation.split(" ").filter { it.isNotBlank() }
        
        val noiseWords = listOf("the", "a", "an", "is", "are", "have", "do", "does", "my", "your").shuffled().take(3)
        val wordBankList = (correctWords + noiseWords).shuffled()

        for (word in wordBankList) {
            addWordToFlexbox(word, flexboxWordBank, isWordBank = true)
        }
    }

    private fun addWordToFlexbox(word: String, flexbox: FlexboxLayout, isWordBank: Boolean) {
        val wordView = LayoutInflater.from(this).inflate(R.layout.item_word_chip_dark, flexbox, false) as TextView
        wordView.text = word
        wordView.setOnClickListener {
            onWordChipClicked(it as TextView, isWordBank)
        }
        flexbox.addView(wordView)
    }

    private fun onWordChipClicked(wordView: TextView, isFromWordBank: Boolean) {
        if (isFromWordBank) {
            flexboxWordBank.removeView(wordView)
            addWordToFlexbox(wordView.text.toString(), flexboxAnswerArea, isWordBank = false)
            answerWords.add(wordView.text.toString())
        } else {
            flexboxAnswerArea.removeView(wordView)
            addWordToFlexbox(wordView.text.toString(), flexboxWordBank, isWordBank = true)
            answerWords.remove(wordView.text.toString())
        }
    }

    private fun checkAnswer() {
        val userAnswer = answerWords.joinToString(" ")
        val currentSentence = sentenceList[currentSentenceIndex]
        val normalize = { s: String -> s.replace(Regex("[^a-zA-Z0-9 ]"), "").trim() }
        
        if (normalize(userAnswer).equals(normalize(currentSentence.english), ignoreCase = true)) {
            Toast.makeText(this, "Chính xác!", Toast.LENGTH_SHORT).show()
            currentSentenceIndex++
            
            if (sentenceList.isNotEmpty()) {
                 val progress = (currentSentenceIndex.toFloat() / sentenceList.size * 100).toInt()
                 saveProgress(progress)
            }
            
            btnCheckAnswer.postDelayed({ setupNewSentence() }, 1000)
        } else {
            Toast.makeText(this, "Chưa đúng, hãy thử lại!", Toast.LENGTH_SHORT).show()
        }
    }
    
    private fun saveProgress(percentage: Int) {
        if (userId.isEmpty()) return
        
        val data = hashMapOf(
            "topicName" to topicName, // Không cần lưu userId vào trong data nữa vì nằm trong path
            "level" to level,
            "exerciseType" to "dark_translation",
            "progressPercentage" to percentage,
            "currentIndex" to currentSentenceIndex,
            "lastUpdated" to System.currentTimeMillis()
        )
        
        // CẤU TRÚC MỚI
        val docId = "${topicName}_dark_translation"
        db.collection("users").document(userId).collection("progress").document(docId).set(data)
    }
}