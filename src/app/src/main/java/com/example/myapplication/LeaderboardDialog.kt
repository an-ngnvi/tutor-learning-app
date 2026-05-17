package com.example.myapplication

import android.app.Dialog
import android.content.Context
import android.os.Bundle
import android.os.CountDownTimer
import android.view.Window
import android.widget.TextView
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import java.util.Calendar
import java.util.concurrent.TimeUnit

class LeaderboardDialog(context: Context) : Dialog(context) {

    private lateinit var rvLeaderboard: RecyclerView
    private lateinit var tvCountdown: TextView
    private lateinit var adapter: LeaderboardAdapter
    private val db = FirebaseFirestore.getInstance()
    private var countdownTimer: CountDownTimer? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        requestWindowFeature(Window.FEATURE_NO_TITLE)
        setContentView(R.layout.dialog_dubbing_leaderboard) // Reusing existing layout or create new

        val tvTitle = findViewById<TextView>(R.id.tv_leaderboard_title) // Adjust ID if needed
        if (tvTitle != null) tvTitle.text = "Bảng Xếp Hạng Đấu AI (Ngày)"
        
        rvLeaderboard = findViewById(R.id.rv_dubbing_leaderboard)
        tvCountdown = findViewById(R.id.tv_countdown) // Ensure this ID exists in layout or handle null

        rvLeaderboard.layoutManager = LinearLayoutManager(context)
        adapter = LeaderboardAdapter(emptyList())
        rvLeaderboard.adapter = adapter

        fetchLeaderboard()
        startCountdown()
    }

    private fun fetchLeaderboard() {
        // Query users sorted by dailyAiScore
        // Note: For large datasets, you need an index in Firestore on 'dailyAiScore'
        
        db.collection("users")
            .orderBy("dailyAiScore", Query.Direction.DESCENDING)
            .limit(10)
            .get()
            .addOnSuccessListener { documents ->
                val users = documents.mapNotNull { it.toObject(User::class.java) }
                adapter.updateData(users)
            }
    }

    private fun startCountdown() {
        val now = Calendar.getInstance()
        val midnight = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 24)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        
        val timeLeft = midnight.timeInMillis - now.timeInMillis
        
        countdownTimer = object : CountDownTimer(timeLeft, 1000) {
            override fun onTick(millisUntilFinished: Long) {
                val hours = TimeUnit.MILLISECONDS.toHours(millisUntilFinished)
                val minutes = TimeUnit.MILLISECONDS.toMinutes(millisUntilFinished) % 60
                val seconds = TimeUnit.MILLISECONDS.toSeconds(millisUntilFinished) % 60
                tvCountdown.text = String.format("Kết thúc sau: %02d:%02d:%02d", hours, minutes, seconds)
            }

            override fun onFinish() {
                tvCountdown.text = "Đã kết thúc! Đang tổng kết..."
            }
        }.start()
    }

    override fun onStop() {
        super.onStop()
        countdownTimer?.cancel()
    }
}
