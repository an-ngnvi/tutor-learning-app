package com.example.myapplication

import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.os.Bundle
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.example.myapplication.databinding.ActivityQuizBinding
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import java.util.Calendar

class QuizActivity : AppCompatActivity() {

    private lateinit var binding: ActivityQuizBinding

    private lateinit var topicName: String
    private lateinit var level: String
    private var quizItems = listOf<QuizItem>()

    private var currentQuestionIndex = 0
    private var selectedOptionPosition = 0
    private var score = 0
    private var startTime: Long = 0

    private val questionsPerQuiz = 10
    private val coinsForPassing = 100L // Set to 100 coins
    private val pointsForPassing = 100L // 100 EXP

    private lateinit var db: FirebaseFirestore
    private lateinit var userId: String

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityQuizBinding.inflate(layoutInflater)
        setContentView(binding.root)

        startTime = System.currentTimeMillis() // Record start time

        topicName = intent.getStringExtra("TOPIC_NAME") ?: ""
        level = intent.getStringExtra("LEVEL") ?: ""

        db = FirebaseFirestore.getInstance()
        userId = FirebaseAuth.getInstance().currentUser?.uid ?: ""

        setupToolbar()
        generateAndSetQuestions()

        binding.option1Button.setOnClickListener { selectedOptionView(it as TextView, 1) }
        binding.option2Button.setOnClickListener { selectedOptionView(it as TextView, 2) }
        binding.option3Button.setOnClickListener { selectedOptionView(it as TextView, 3) }
        binding.option4Button.setOnClickListener { selectedOptionView(it as TextView, 4) }

        binding.submitButton.setOnClickListener { handleSubmit() }
    }

    private fun setupToolbar() {
        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayShowTitleEnabled(false)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        binding.toolbar.setNavigationOnClickListener { onBackPressedDispatcher.onBackPressed() }
        binding.toolbarTitle.text = "Kiểm tra: $topicName"
    }

    private fun generateAndSetQuestions() {
        val vocabItems = VocabularyData.getTopicVocabulary(topicName, level)
        val grammarItems = GrammarData.getGrammarQuestions(topicName, level)

        val vocabQuestions = vocabItems.map { vocabItem ->
            val incorrectAnswers = vocabItems
                .filter { it.english != vocabItem.english }
                .shuffled()
                .take(3)
                .map { it.vietnamese }
            val options = (incorrectAnswers + vocabItem.vietnamese).shuffled()
            QuizItem.Vocabulary(vocabItem.english, options, vocabItem.vietnamese)
        }

        val grammarQuestions = grammarItems.map {
            QuizItem.Grammar(it.question, it.options.shuffled(), it.correctAnswer)
        }

        val allQuestions = (vocabQuestions + grammarQuestions).shuffled()

        if (allQuestions.isEmpty()) {
            showErrorAndFinish("Không có câu hỏi nào cho chủ đề này.")
            return
        }

        quizItems = allQuestions.take(minOf(allQuestions.size, questionsPerQuiz))
        setQuestion()
    }

    private fun setQuestion() {
        resetOptionsStyle()

        binding.progressBar.max = quizItems.size
        binding.progressBar.progress = currentQuestionIndex + 1
        binding.progressText.text = "${currentQuestionIndex + 1}/${quizItems.size}"

        when (val currentItem = quizItems[currentQuestionIndex]) {
            is QuizItem.Vocabulary -> {
                binding.questionText.text = currentItem.englishWord
                binding.option1Button.text = currentItem.options.getOrNull(0) ?: ""
                binding.option2Button.text = currentItem.options.getOrNull(1) ?: ""
                binding.option3Button.text = currentItem.options.getOrNull(2) ?: ""
                binding.option4Button.text = currentItem.options.getOrNull(3) ?: ""
            }
            is QuizItem.Grammar -> {
                binding.questionText.text = currentItem.question
                binding.option1Button.text = currentItem.options.getOrNull(0) ?: ""
                binding.option2Button.text = currentItem.options.getOrNull(1) ?: ""
                binding.option3Button.text = currentItem.options.getOrNull(2) ?: ""
                binding.option4Button.text = currentItem.options.getOrNull(3) ?: ""
            }
        }

        binding.submitButton.text = if (currentQuestionIndex == quizItems.size - 1) "HOÀN THÀNH" else "KIỂM TRA"
    }

    private fun handleSubmit() {
        if (selectedOptionPosition == 0) { 
            currentQuestionIndex++
            when {
                currentQuestionIndex < quizItems.size -> setQuestion()
                else -> showResultDialog()
            }
        } else { 
            val currentItem = quizItems[currentQuestionIndex]
            val correctAnswer = when (currentItem) {
                is QuizItem.Vocabulary -> currentItem.correctAnswer
                is QuizItem.Grammar -> currentItem.correctAnswer
            }

            val selectedAnswer = when (selectedOptionPosition) {
                1 -> binding.option1Button.text.toString()
                2 -> binding.option2Button.text.toString()
                3 -> binding.option3Button.text.toString()
                4 -> binding.option4Button.text.toString()
                else -> ""
            }

            if (selectedAnswer == correctAnswer) {
                score++
                answerView(selectedOptionPosition, R.drawable.correct_option_border_bg)
            } else {
                answerView(selectedOptionPosition, R.drawable.wrong_option_border_bg)
                val correctOptionNum = findCorrectOption(correctAnswer)
                if (correctOptionNum != 0) answerView(correctOptionNum, R.drawable.correct_option_border_bg)
            }

            binding.option1Button.isEnabled = false
            binding.option2Button.isEnabled = false
            binding.option3Button.isEnabled = false
            binding.option4Button.isEnabled = false

            binding.submitButton.text = if (currentQuestionIndex == quizItems.size - 1) "KẾT QUẢ" else "CÂU TIẾP THEO"
            selectedOptionPosition = 0
        }
    }

    private fun findCorrectOption(correctAnswer: String): Int {
        return when (correctAnswer) {
            binding.option1Button.text -> 1
            binding.option2Button.text -> 2
            binding.option3Button.text -> 3
            binding.option4Button.text -> 4
            else -> 0
        }
    }

    private fun selectedOptionView(tv: TextView, selectedOptionNum: Int) {
        resetOptionsStyle()
        selectedOptionPosition = selectedOptionNum
        tv.setTextColor(Color.BLACK)
        tv.setTypeface(tv.typeface, Typeface.BOLD)
        tv.background = ContextCompat.getDrawable(this, R.drawable.selected_option_border_bg)
    }

    private fun answerView(answer: Int, drawableView: Int) {
        val option = when (answer) {
            1 -> binding.option1Button
            2 -> binding.option2Button
            3 -> binding.option3Button
            4 -> binding.option4Button
            else -> null
        }
        option?.background = ContextCompat.getDrawable(this, drawableView)
    }

    private fun resetOptionsStyle() {
        val options = listOf(binding.option1Button, binding.option2Button, binding.option3Button, binding.option4Button)
        for (option in options) {
            option.isEnabled = true
            option.typeface = Typeface.DEFAULT
            option.setTextColor(Color.parseColor("#7A8089"))
            option.background = ContextCompat.getDrawable(this, R.drawable.default_option_border_bg)
        }
    }

    private fun showResultDialog() {
        val passed = score.toFloat() / quizItems.size >= 0.8
        val timeSpent = System.currentTimeMillis() - startTime

        saveQuizResult(passed)

        if (passed) {
            updateStreak()
            updateDailyStats(timeSpent)
            updateDailyActivityStats()
        }

        val title = if (passed) "Chúc mừng! Bạn đã vượt qua!" else "Cần cố gắng hơn nhé!"
        val message = "Điểm của bạn là $score/${quizItems.size}."

        AlertDialog.Builder(this)
            .setTitle(title)
            .setMessage(message)
            .setPositiveButton(if(passed) "Học Giao Tiếp" else "Học lại") { dialog, _ ->
                if (passed) {
                    val intent = Intent(this, RealTalkActivity::class.java)
                    intent.putExtra("TOPIC_NAME", topicName)
                    intent.putExtra("LEVEL", level)
                    startActivity(intent)
                }
                finish() 
                dialog.dismiss()
            }
            .setNegativeButton("Thoát") { dialog, _ ->
                dialog.dismiss()
                finish()
            }
            .setCancelable(false)
            .show()
    }

    private fun saveQuizResult(passed: Boolean) {
        if (userId.isEmpty()) return

        val docId = "${topicName}_quiz"
        val data = hashMapOf(
            "passed" to passed,
            "score" to score,
            "totalQuestions" to quizItems.size,
            "lastUpdated" to System.currentTimeMillis()
        )

        db.collection("users").document(userId).collection("progress").document(docId)
            .set(data)
    }

    private fun updateDailyStats(timeSpent: Long) {
        if (userId.isEmpty()) return
        val userRef = db.collection("users").document(userId)
        userRef.update("todayCoins", FieldValue.increment(coinsForPassing))
        userRef.update("todayActivities", FieldValue.increment(1))
        userRef.update("todayStudyTime", FieldValue.increment(timeSpent))
        
        // Add points and update lessons completed
        userRef.update("points", FieldValue.increment(pointsForPassing))
        userRef.update("lessonsCompleted", FieldValue.increment(1))
    }
    
    private fun updateDailyActivityStats() {
        if (userId.isEmpty()) return
        
        val calendar = Calendar.getInstance()
        calendar.set(Calendar.HOUR_OF_DAY, 0)
        calendar.set(Calendar.MINUTE, 0)
        calendar.set(Calendar.SECOND, 0)
        calendar.set(Calendar.MILLISECOND, 0)
        
        val today = calendar.timeInMillis
        val docId = today.toString()
        
        val dailyStatsRef = db.collection("users").document(userId).collection("daily_stats").document(docId)
        
        dailyStatsRef.get().addOnSuccessListener { document ->
            if (document.exists()) {
                dailyStatsRef.update("activities", FieldValue.increment(1))
            } else {
                val data = hashMapOf(
                    "date" to today,
                    "activities" to 1
                )
                dailyStatsRef.set(data)
            }
        }
    }

    private fun updateStreak() {
        if (userId.isEmpty()) return
        val userRef = db.collection("users").document(userId)

        db.runTransaction { transaction ->
            val snapshot = transaction.get(userRef)
            val lastStudyDate = snapshot.getLong("lastStudyDate") ?: 0L
            val currentStreak = snapshot.getLong("streakCount")?.toInt() ?: 0

            val calendar = Calendar.getInstance()
            calendar.set(Calendar.HOUR_OF_DAY, 0)
            calendar.set(Calendar.MINUTE, 0)
            calendar.set(Calendar.SECOND, 0)
            calendar.set(Calendar.MILLISECOND, 0)
            val todayStart = calendar.timeInMillis

            if (lastStudyDate < todayStart) {
                calendar.add(Calendar.DAY_OF_YEAR, -1)
                val yesterdayStart = calendar.timeInMillis
                
                val newStreak = if (lastStudyDate >= yesterdayStart) {
                    currentStreak + 1
                } else {
                    1
                }
                
                transaction.update(userRef, "streakCount", newStreak)
                transaction.update(userRef, "lastStudyDate", System.currentTimeMillis())
            } else {
                transaction.update(userRef, "lastStudyDate", System.currentTimeMillis())
            }
        }.addOnFailureListener { e ->
            e.printStackTrace()
        }
    }

    private fun showErrorAndFinish(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_LONG).show()
        finish()
    }
}
