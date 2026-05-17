package com.example.myapplication

import android.content.Intent
import android.os.Bundle
import android.os.CountDownTimer
import android.util.Log
import android.view.View
import android.widget.Button
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldPath
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.Query
import java.text.NumberFormat
import java.util.Calendar
import java.util.Locale
import java.util.concurrent.TimeUnit

class ArenaActivity : BaseActivity() {

    private lateinit var firebaseAuth: FirebaseAuth
    private lateinit var db: FirebaseFirestore

    private lateinit var btnChallenge: Button
    private lateinit var btnHistory: Button
    private lateinit var btnLeaderboard: Button
    private lateinit var btnFindRandom: Button

    private lateinit var challengeContent: LinearLayout
    private lateinit var historyContent: LinearLayout
    private lateinit var leaderboardContent: LinearLayout
    private lateinit var findOpponentProgress: ProgressBar

    private lateinit var tvBetAmount: TextView
    private lateinit var tvUserCoins: TextView
    private lateinit var tvUserWins: TextView
    private lateinit var tvUserPoints: TextView
    private lateinit var tvUserRank: TextView
    private lateinit var rvHistory: RecyclerView
    private lateinit var rvLeaderboard: RecyclerView
    private lateinit var tvPlaysLeft: TextView
    private lateinit var tvCountdownLeaderboard: TextView

    private lateinit var historyAdapter: HistoryAdapter
    private lateinit var leaderboardAdapter: LeaderboardAdapter

    private var currentBet = 50
    private val betStep = 25
    private val MAX_DAILY_PLAYS = 3

    private var selectedBetButton: Button? = null

    private var userDataListener: ListenerRegistration? = null
    private var leaderboardListener: ListenerRegistration? = null
    private var myUserId: String? = null
    private var countdownTimer: CountDownTimer? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_arena)

        firebaseAuth = FirebaseAuth.getInstance()
        db = FirebaseFirestore.getInstance()
        myUserId = firebaseAuth.currentUser?.uid

        initializeViews()
        setupAdapters()
        setupListeners()

        selectTab(btnChallenge)
        updateBetDisplay()
        setBet(50, findViewById(R.id.btn_bet_50))

        if (myUserId != null) {
            setupUserDataListener()
        } else {
            Toast.makeText(this, "Vui lòng đăng nhập", Toast.LENGTH_SHORT).show()
            finish()
            return
        }
    }

    private fun initializeViews() {
        btnChallenge = findViewById(R.id.btn_challenge)
        btnHistory = findViewById(R.id.btn_history)
        btnLeaderboard = findViewById(R.id.btn_leaderboard)
        challengeContent = findViewById(R.id.challenge_content)
        historyContent = findViewById(R.id.history_content)
        leaderboardContent = findViewById(R.id.leaderboard_content)
        tvBetAmount = findViewById(R.id.tv_bet_amount)
        tvUserCoins = findViewById(R.id.tv_user_coins)
        tvUserWins = findViewById(R.id.tv_user_wins)
        tvUserPoints = findViewById(R.id.tv_user_points)
        tvUserRank = findViewById(R.id.tv_user_rank)
        btnFindRandom = findViewById(R.id.btn_find_random_opponent)
        findOpponentProgress = findViewById(R.id.find_opponent_progress)
        rvHistory = findViewById(R.id.rv_history)
        rvLeaderboard = findViewById(R.id.rv_leaderboard)
        tvPlaysLeft = findViewById(R.id.tv_plays_left)
        tvCountdownLeaderboard = findViewById(R.id.tv_countdown_leaderboard)
        
        btnFindRandom.text = "Bắt đầu thi đấu với AI"
    }

    private fun setupAdapters() {
        historyAdapter = HistoryAdapter(emptyList())
        rvHistory.layoutManager = LinearLayoutManager(this)
        rvHistory.adapter = historyAdapter

        leaderboardAdapter = LeaderboardAdapter(emptyList())
        rvLeaderboard.layoutManager = LinearLayoutManager(this)
        rvLeaderboard.adapter = leaderboardAdapter
    }

    private fun setupUserDataListener() {
        myUserId?.let { userId ->
            val userRef = db.collection("users").document(userId)
            userDataListener = userRef.addSnapshotListener { snapshot, error ->
                if (snapshot != null && snapshot.exists()) {
                    val user = snapshot.toObject(User::class.java)?.apply { id = snapshot.id }
                    user?.let {
                        val formatter = NumberFormat.getNumberInstance(Locale.GERMANY)
                        tvUserCoins.text = formatter.format(it.coins)
                        
                        // Cập nhật điểm từ chính user object để đảm bảo đồng bộ
                        val scoreToDisplay = if (isSameDay(it.lastAiScoreDate, System.currentTimeMillis())) {
                            it.dailyAiScore
                        } else {
                            0
                        }
                        tvUserPoints.text = formatter.format(scoreToDisplay)
                        
                        tvUserWins.text = it.totalAiMatches.toString()

                        val now = System.currentTimeMillis()
                        val plays = if (isSameDay(it.lastAiPlayDate, now)) it.dailyAiPlays else 0
                        val playsLeft = (MAX_DAILY_PLAYS - plays).coerceAtLeast(0)
                        tvPlaysLeft.text = "Số lượt chơi còn lại: $playsLeft/$MAX_DAILY_PLAYS"
                        
                        btnFindRandom.isEnabled = playsLeft > 0
                        if (playsLeft == 0) {
                            btnFindRandom.text = "Hết lượt chơi hôm nay"
                            btnFindRandom.backgroundTintList = ContextCompat.getColorStateList(this, android.R.color.darker_gray)
                        } else {
                            btnFindRandom.text = "Bắt đầu thi đấu với AI"
                            btnFindRandom.backgroundTintList = ContextCompat.getColorStateList(this, R.color.correct_answer)
                        }
                    }
                }
            }
        }
    }
    
    private fun isSameDay(t1: Long, t2: Long): Boolean {
        if (t1 == 0L || t2 == 0L) return false
        val c1 = Calendar.getInstance().apply { timeInMillis = t1 }
        val c2 = Calendar.getInstance().apply { timeInMillis = t2 }
        return c1.get(Calendar.YEAR) == c2.get(Calendar.YEAR) &&
               c1.get(Calendar.DAY_OF_YEAR) == c2.get(Calendar.DAY_OF_YEAR)
    }

    private fun setupListeners() {
        btnChallenge.setOnClickListener { selectTab(it as Button) }
        btnHistory.setOnClickListener { selectTab(it as Button) }
        btnLeaderboard.setOnClickListener { selectTab(it as Button) }

        findViewById<FrameLayout>(R.id.btn_minus_bet).setOnClickListener { updateBet(-betStep) }
        findViewById<FrameLayout>(R.id.btn_plus_bet).setOnClickListener { updateBet(betStep) }
        findViewById<Button>(R.id.btn_bet_25).setOnClickListener { setBet(25, it as Button) }
        findViewById<Button>(R.id.btn_bet_50).setOnClickListener { setBet(50, it as Button) }
        findViewById<Button>(R.id.btn_bet_100).setOnClickListener { setBet(100, it as Button) }
        findViewById<Button>(R.id.btn_bet_200).setOnClickListener { setBet(200, it as Button) }

        btnFindRandom.setOnClickListener {
            val intent = Intent(this, RealTalkActivity::class.java)
            intent.putExtra("IS_ARENA_MODE", true)
            intent.putExtra("TOPIC_NAME", "Daily Life")
            startActivity(intent)
        }
        
        findViewById<Button>(R.id.btn_challenge_friends).setOnClickListener {
            val intent = Intent(this, FriendsActivity::class.java)
            intent.putExtra("IS_CHALLENGE_MODE", true)
            intent.putExtra("BET_AMOUNT", currentBet)
            startActivity(intent)
        }
    }

    private fun loadHistory() {
        if (myUserId == null) return
        db.collection("history").whereArrayContains("playerIds", myUserId!!)
            .orderBy("timestamp", Query.Direction.DESCENDING).limit(30).get()
            .addOnSuccessListener { documents ->
                val historyItems = mutableListOf<GameHistoryItem>()
                val userIdsToFetch = mutableSetOf<String>()
                val gameHistories = documents.toObjects(GameHistory::class.java)

                for (history in gameHistories) {
                    if (history.type == "friend_match") {
                        val opponentId = history.playerIds.firstOrNull { it != myUserId && it != "AI_MASTER" }
                        if (opponentId != null) {
                            userIdsToFetch.add(opponentId)
                            historyItems.add(GameHistoryItem(history, opponentId))
                        }
                    } else {
                        historyItems.add(GameHistoryItem(history, "AI Competition"))
                    }
                }

                if (userIdsToFetch.isNotEmpty()) {
                    db.collection("users").whereIn(FieldPath.documentId(), userIdsToFetch.toList()).get()
                        .addOnSuccessListener { userDocs ->
                            val userMap = userDocs.documents.associate { it.id to it.toObject(User::class.java)?.name }
                            historyItems.forEach { item ->
                                if (item.gameHistory.type == "friend_match") {
                                    item.opponentName = "Đấu với ${userMap[item.opponentName] ?: "Đối thủ"}"
                                }
                            }
                            historyAdapter.updateData(historyItems)
                        }
                } else {
                    historyAdapter.updateData(historyItems)
                }
            }
    }

    private fun loadLeaderboard() {
        leaderboardListener?.remove()
        
        val startOfDay = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis

        // Query for users who played today, WITHOUT ordering on the server
        val query = db.collection("users")
            .whereGreaterThanOrEqualTo("lastAiScoreDate", startOfDay)
            
        leaderboardListener = query.addSnapshotListener { snapshots, error ->
            if (error != null) {
                Log.e("ArenaActivity", "Leaderboard listen failed", error)
                return@addSnapshotListener
            }
            if (snapshots == null) return@addSnapshotListener

            // Map to User objects, then sort on the client side
            val playerList = snapshots.map { it.toObject(User::class.java).apply { id = it.id } }
                .filter { it.dailyAiScore > 0 }
                .sortedByDescending { it.dailyAiScore }
                .take(100)

            leaderboardAdapter.updateData(playerList)
            
            val myRank = playerList.indexOfFirst { it.id == myUserId } + 1
            tvUserRank.text = if (myRank > 0) "#$myRank" else "N/A"
        }
        startCountdownLeaderboard()
    }
    
    private fun startCountdownLeaderboard() {
        val now = Calendar.getInstance()
        val midnight = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 24)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        
        val timeLeft = midnight.timeInMillis - now.timeInMillis
        
        countdownTimer?.cancel()
        countdownTimer = object : CountDownTimer(timeLeft, 1000) {
            override fun onTick(millisUntilFinished: Long) {
                val hours = TimeUnit.MILLISECONDS.toHours(millisUntilFinished)
                val minutes = TimeUnit.MILLISECONDS.toMinutes(millisUntilFinished) % 60
                val seconds = TimeUnit.MILLISECONDS.toSeconds(millisUntilFinished) % 60
                tvCountdownLeaderboard.text = String.format("Kết thúc sau: %02d:%02d:%02d", hours, minutes, seconds)
            }
            override fun onFinish() {
                tvCountdownLeaderboard.text = "Đã kết thúc! Đang tổng kết..."
            }
        }.start()
    }

    private fun selectTab(selectedButton: Button) {
        btnChallenge.isSelected = false
        btnHistory.isSelected = false
        btnLeaderboard.isSelected = false
        challengeContent.visibility = View.GONE
        historyContent.visibility = View.GONE
        leaderboardContent.visibility = View.GONE

        btnChallenge.backgroundTintList = ContextCompat.getColorStateList(this, R.color.tab_inactive_color)
        btnHistory.backgroundTintList = ContextCompat.getColorStateList(this, R.color.tab_inactive_color)
        btnLeaderboard.backgroundTintList = ContextCompat.getColorStateList(this, R.color.tab_inactive_color)

        selectedButton.isSelected = true
        selectedButton.backgroundTintList = ContextCompat.getColorStateList(this, R.color.tab_active_color)

        when (selectedButton.id) {
            R.id.btn_challenge -> challengeContent.visibility = View.VISIBLE
            R.id.btn_history -> { historyContent.visibility = View.VISIBLE; loadHistory() }
            R.id.btn_leaderboard -> { leaderboardContent.visibility = View.VISIBLE; loadLeaderboard() }
        }
    }

    private fun updateBet(amount: Int) {
        currentBet = (currentBet + amount).coerceAtLeast(25)
        updateBetDisplay()
        clearQuickBetSelection()
    }

    private fun updateBetDisplay() {
        tvBetAmount.text = "$currentBet"
    }

    private fun setBet(amount: Int, clickedButton: Button) {
        currentBet = amount
        updateBetDisplay()
        selectedBetButton?.backgroundTintList = ContextCompat.getColorStateList(this, R.color.button_secondary_color)
        clickedButton.backgroundTintList = ContextCompat.getColorStateList(this, R.color.button_primary_color)
        selectedBetButton = clickedButton
    }

    private fun clearQuickBetSelection() {
        selectedBetButton?.backgroundTintList = ContextCompat.getColorStateList(this, R.color.button_secondary_color)
        selectedBetButton = null
    }

    override fun onStop() {
        super.onStop()
        userDataListener?.remove()
        leaderboardListener?.remove()
        countdownTimer?.cancel()
    }
}
