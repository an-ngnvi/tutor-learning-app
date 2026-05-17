package com.example.myapplication

import android.graphics.Color
import android.os.Bundle
import android.os.CountDownTimer
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.view.View
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.core.content.ContextCompat
import com.google.android.material.card.MaterialCardView
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import java.util.Calendar
import java.util.concurrent.TimeUnit
import kotlin.random.Random

class GameActivity : BaseActivity() {

    private lateinit var currentUserId: String

    private lateinit var tvTimer: TextView
    private lateinit var tvQuestion: TextView
    private lateinit var tvPlayer1Name: TextView
    private lateinit var tvPlayer2Name: TextView
    private lateinit var tvPlayer1Score: TextView
    private lateinit var tvPlayer2Score: TextView
    private lateinit var statusPlayer1: View
    private lateinit var statusPlayer2: View
    private lateinit var btnAnswer1: Button
    private lateinit var btnAnswer2: Button
    private lateinit var btnAnswer3: Button
    private lateinit var btnAnswer4: Button
    private lateinit var flashcard: MaterialCardView

    private val db = FirebaseFirestore.getInstance()
    private var questionTimer: CountDownTimer? = null
    
    // Game State
    private val questions = mutableListOf<Question>()
    private var currentQuestionIndex = 0
    private var myScore = 0L
    private var aiScore = 0L
    private var myHasAnswered = false
    private var aiHasAnswered = false
    private var isGameEnding = false
    
    // AI Logic
    private val aiName = "AI Master"
    private var aiAnswerDelayHandler = Handler(Looper.getMainLooper())
    private var aiAnswerRunnable: Runnable? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_game)

        currentUserId = FirebaseAuth.getInstance().currentUser?.uid ?: ""

        if (currentUserId.isEmpty()) {
            Toast.makeText(this, "Vui lòng đăng nhập.", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        initializeViews()
        checkDailyReward() // Check for rewards before starting
        fetchRandomQuestions()
        startCountdownTimer()
    }

    private fun initializeViews() {
        tvTimer = findViewById(R.id.tv_timer)
        tvQuestion = findViewById(R.id.tv_question)
        btnAnswer1 = findViewById(R.id.btn_answer1)
        btnAnswer2 = findViewById(R.id.btn_answer2)
        btnAnswer3 = findViewById(R.id.btn_answer3)
        btnAnswer4 = findViewById(R.id.btn_answer4)
        flashcard = findViewById(R.id.flashcard)
        tvPlayer1Name = findViewById(R.id.tv_player1_name)
        tvPlayer2Name = findViewById(R.id.tv_player2_name)
        tvPlayer1Score = findViewById(R.id.tv_player1_score)
        tvPlayer2Score = findViewById(R.id.tv_player2_score)
        statusPlayer1 = findViewById(R.id.status_player1)
        statusPlayer2 = findViewById(R.id.status_player2)
        
        tvPlayer1Name.text = "Bạn"
        tvPlayer2Name.text = aiName
        
        updateScoreUI()

        btnAnswer1.setOnClickListener { submitAnswer("A") }
        btnAnswer2.setOnClickListener { submitAnswer("B") }
        btnAnswer3.setOnClickListener { submitAnswer("C") }
        btnAnswer4.setOnClickListener { submitAnswer("D") }
    }
    
    private fun startCountdownTimer() {
        val now = Calendar.getInstance()
        val midnight = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 24)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        
        val timeLeft = midnight.timeInMillis - now.timeInMillis
        val hours = TimeUnit.MILLISECONDS.toHours(timeLeft)
        val minutes = TimeUnit.MILLISECONDS.toMinutes(timeLeft) % 60
        // Optional: Update a UI element if available
    }

    private fun fetchRandomQuestions() {
        db.collection("questions").limit(20).get()
            .addOnSuccessListener { documents ->
                if (documents != null && !documents.isEmpty) {
                    val allQuestions = documents.mapNotNull { it.toObject(Question::class.java) }
                    questions.clear()
                    questions.addAll(allQuestions.shuffled().take(5))
                    
                    if (questions.isNotEmpty()) {
                        displayQuestion(0)
                    } else {
                        handleGameEnd("Không có câu hỏi.")
                    }
                } else {
                    handleGameEnd("Lỗi tải câu hỏi.")
                }
            }
            .addOnFailureListener {
                handleGameEnd("Lỗi kết nối.")
            }
    }

    private fun updateScoreUI() {
        tvPlayer1Score.text = myScore.toString()
        tvPlayer2Score.text = aiScore.toString()

        statusPlayer1.setBackgroundColor(if (myHasAnswered) Color.GREEN else Color.GRAY)
        statusPlayer2.setBackgroundColor(if (aiHasAnswered) Color.GREEN else Color.GRAY)
    }

    private fun displayQuestion(index: Int) {
        if (index >= questions.size) {
            endGame()
            return
        }
        
        currentQuestionIndex = index
        val question = questions[index]
        
        tvQuestion.text = question.questionText
        btnAnswer1.text = question.answers["A"] ?: ""
        btnAnswer2.text = question.answers["B"] ?: ""
        btnAnswer3.text = question.answers["C"] ?: ""
        btnAnswer4.text = question.answers["D"] ?: ""

        myHasAnswered = false
        aiHasAnswered = false
        updateScoreUI()
        resetButtonColors()
        setButtonsEnabled(true)

        flashcard.visibility = View.VISIBLE
        flashcard.alpha = 0f
        flashcard.animate().alpha(1f).setDuration(300).start()

        startTimer()
        scheduleAiAnswer()
    }
    
    private fun scheduleAiAnswer() {
        val delay = Random.nextLong(3000, 8000)
        aiAnswerRunnable = Runnable {
            if (isGameEnding) return@Runnable
            performAiAnswer()
        }
        aiAnswerDelayHandler.postDelayed(aiAnswerRunnable!!, delay)
    }
    
    private fun performAiAnswer() {
        if (currentQuestionIndex >= questions.size) return
        
        val isCorrect = Random.nextFloat() < 0.7f
        val question = questions[currentQuestionIndex]
        
        val aiAnswer = if (isCorrect) {
            question.correctAnswer
        } else {
            val wrongAnswers = listOf("A", "B", "C", "D").filter { it != question.correctAnswer }
            wrongAnswers.random()
        }
        
        aiHasAnswered = true
        if (aiAnswer == question.correctAnswer) {
            aiScore++
        }
        updateScoreUI()
        checkIfRoundComplete()
    }

    private fun submitAnswer(answerId: String) {
        if (isGameEnding || myHasAnswered) return
        
        myHasAnswered = true
        setButtonsEnabled(false)

        val question = questions[currentQuestionIndex]
        val isCorrect = answerId == question.correctAnswer

        val selectedButton = when (answerId) {
            "A" -> btnAnswer1; "B" -> btnAnswer2; "C" -> btnAnswer3; "D" -> btnAnswer4
            else -> null
        }
        selectedButton?.setBackgroundColor(if (isCorrect) ContextCompat.getColor(this, R.color.correct_answer) else ContextCompat.getColor(this, R.color.incorrect_answer))

        if (isCorrect) myScore++
        updateScoreUI()
        checkIfRoundComplete()
    }

    private fun checkIfRoundComplete() {
        if (myHasAnswered && aiHasAnswered) {
            questionTimer?.cancel()
            revealCorrectAnswer()
            Handler(Looper.getMainLooper()).postDelayed({ moveToNextQuestion() }, 2000)
        }
    }

    private fun moveToNextQuestion() {
        if (isGameEnding) return
        displayQuestion(currentQuestionIndex + 1)
    }

    private fun revealCorrectAnswer() {
        val question = questions[currentQuestionIndex]
        val correctButton = when (question.correctAnswer) {
            "A" -> btnAnswer1; "B" -> btnAnswer2; "C" -> btnAnswer3; "D" -> btnAnswer4
            else -> null
        }
        correctButton?.setBackgroundColor(ContextCompat.getColor(this, R.color.reveal_answer))
    }

    private fun setButtonsEnabled(enabled: Boolean) {
        btnAnswer1.isEnabled = enabled
        btnAnswer2.isEnabled = enabled
        btnAnswer3.isEnabled = enabled
        btnAnswer4.isEnabled = enabled
    }

    private fun resetButtonColors() {
        val defaultColor = ContextCompat.getColor(this, com.google.android.material.R.color.design_default_color_primary)
        listOf(btnAnswer1, btnAnswer2, btnAnswer3, btnAnswer4).forEach { it.setBackgroundColor(defaultColor) }
    }

    private fun startTimer() {
        questionTimer?.cancel()
        questionTimer = object : CountDownTimer(15000, 1000) {
            override fun onTick(millisUntilFinished: Long) {
                tvTimer.text = TimeUnit.MILLISECONDS.toSeconds(millisUntilFinished).toString()
            }

            override fun onFinish() {
                if (!isGameEnding && !myHasAnswered) submitAnswer("timeout")
            }
        }.start()
    }

    private fun endGame() {
        if (isGameEnding) return
        isGameEnding = true

        questionTimer?.cancel()
        aiAnswerRunnable?.let { aiAnswerDelayHandler.removeCallbacks(it) }

        val resultMessage = when {
            myScore > aiScore -> "Bạn thắng!"
            myScore < aiScore -> "Bạn thua!"
            else -> "Hòa!"
        }
        
        saveDailyScore()

        AlertDialog.Builder(this)
            .setTitle("Kết thúc")
            .setMessage("$resultMessage\nĐiểm của bạn: $myScore\nĐiểm AI: $aiScore")
            .setPositiveButton("Xem Bảng Xếp Hạng") { _, _ ->
                showLeaderboard()
            }
            .setNegativeButton("Thoát") { _, _ ->
                finish()
            }
            .setCancelable(false)
            .show()
    }
    
    private fun saveDailyScore() {
        val userRef = db.collection("users").document(currentUserId)
        val now = System.currentTimeMillis()
        
        db.runTransaction { transaction ->
            val snapshot = transaction.get(userRef)
            val currentDailyScore = snapshot.getLong("dailyAiScore") ?: 0L
            val lastDate = snapshot.getLong("lastAiScoreDate") ?: 0L
            
            val isSameDay = isSameDay(lastDate, now)
            
            if (isSameDay) {
                // Still today, just add score
                transaction.update(userRef, "dailyAiScore", currentDailyScore + myScore)
                transaction.update(userRef, "lastAiScoreDate", now)
            } else {
                // New day! Move old score to previousDayScore and reset dailyAiScore
                transaction.update(userRef, "previousDayScore", currentDailyScore)
                transaction.update(userRef, "previousDayDate", lastDate)
                
                // Set new score for today
                transaction.update(userRef, "dailyAiScore", myScore)
                transaction.update(userRef, "lastAiScoreDate", now)
            }
        }.addOnSuccessListener {
            Log.d("GameActivity", "Score saved successfully")
        }.addOnFailureListener { e ->
             Log.e("GameActivity", "Error saving score", e)
        }
    }
    
    private fun checkDailyReward() {
        val userRef = db.collection("users").document(currentUserId)
        userRef.get().addOnSuccessListener { document ->
            if (!document.exists()) return@addOnSuccessListener
            
            val lastClaimDate = document.getLong("lastRewardClaimDate") ?: 0L
            val previousDayScore = document.getLong("previousDayScore") ?: 0L
            
            if (isSameDay(lastClaimDate, System.currentTimeMillis())) {
                // Already claimed today
                return@addOnSuccessListener
            }
            
            // Check if user has a score from yesterday (or previous session)
            if (previousDayScore > 0) {
                 // Query Top 3 users based on previousDayScore
                 // NOTE: This relies on all users having updated their previousDayScore, which happens when they play their first game of the day.
                 // This is an approximation. A true system needs a server job.
                 // Here we just check if the user is in the top 3 of the *currently updated* list.
                 
                 db.collection("users")
                    .orderBy("previousDayScore", Query.Direction.DESCENDING)
                    .limit(3)
                    .get()
                    .addOnSuccessListener { topUsers ->
                        var rank = -1
                        for ((index, doc) in topUsers.withIndex()) {
                            if (doc.id == currentUserId) {
                                rank = index + 1
                                break
                            }
                        }
                        
                        if (rank != -1) {
                            awardCoins(rank)
                        }
                    }
            }
        }
    }
    
    private fun awardCoins(rank: Int) {
        val reward = when (rank) {
            1 -> 500L
            2 -> 300L
            3 -> 100L
            else -> 0L
        }
        
        if (reward > 0) {
            val userRef = db.collection("users").document(currentUserId)
            db.runTransaction { transaction ->
                transaction.update(userRef, "coins", FieldValue.increment(reward))
                transaction.update(userRef, "lastRewardClaimDate", System.currentTimeMillis())
            }.addOnSuccessListener {
                showRewardDialog(rank, reward)
            }
        }
    }
    
    private fun showRewardDialog(rank: Int, coins: Long) {
        AlertDialog.Builder(this)
            .setTitle("🎉 Chúc Mừng! 🎉")
            .setMessage("Bạn đã đạt Top $rank ngày hôm qua!\nPhần thưởng: $coins xu")
            .setPositiveButton("Nhận ngay") { dialog, _ -> dialog.dismiss() }
            .show()
    }
    
    private fun isSameDay(t1: Long, t2: Long): Boolean {
        if (t1 == 0L || t2 == 0L) return false
        val c1 = Calendar.getInstance().apply { timeInMillis = t1 }
        val c2 = Calendar.getInstance().apply { timeInMillis = t2 }
        return c1.get(Calendar.YEAR) == c2.get(Calendar.YEAR) &&
               c1.get(Calendar.DAY_OF_YEAR) == c2.get(Calendar.DAY_OF_YEAR)
    }

    private fun showLeaderboard() {
         val dialog = LeaderboardDialog(this)
         dialog.show()
    }

    private fun handleGameEnd(message: String, delayMillis: Long = 2000L) {
        if (!isFinishing) {
            Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
            Handler(Looper.getMainLooper()).postDelayed({ finish() }, delayMillis)
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        questionTimer?.cancel()
        aiAnswerRunnable?.let { aiAnswerDelayHandler.removeCallbacks(it) }
    }
}
