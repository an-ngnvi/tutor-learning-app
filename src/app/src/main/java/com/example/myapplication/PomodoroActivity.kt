package com.example.myapplication

import android.app.AlertDialog
import android.os.Bundle
import android.os.CountDownTimer
import android.widget.Button
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.button.MaterialButtonToggleGroup
import com.google.android.material.progressindicator.LinearProgressIndicator
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import java.util.Locale

class PomodoroActivity : AppCompatActivity() {

    // View References
    private lateinit var tvTimerDisplay: TextView
    private lateinit var pbTimer: ProgressBar
    private lateinit var btnStart: Button
    private lateinit var toggleGroup: MaterialButtonToggleGroup
    
    // Plant UI References
    private lateinit var tvPlantLevel: TextView
    private lateinit var pbXp: LinearProgressIndicator
    private lateinit var tvXpProgress: TextView
    private lateinit var btnSellPlant: Button

    // Logic Variables
    private var timer: CountDownTimer? = null
    private var isRunning = false
    private var timeLeftInMillis: Long = 25 * 60 * 1000 // Default 25 min
    private var totalTimeInMillis: Long = 25 * 60 * 1000
    
    // Firebase
    private lateinit var db: FirebaseFirestore
    private lateinit var currentUserId: String
    private var currentPlantLevel = 1
    private var currentPlantXp = 0L

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_pomodoro)

        // Initialize Firebase
        db = FirebaseFirestore.getInstance()
        currentUserId = FirebaseAuth.getInstance().currentUser?.uid ?: ""

        // Bind Views
        tvTimerDisplay = findViewById(R.id.tv_timer_display)
        pbTimer = findViewById(R.id.pb_timer)
        btnStart = findViewById(R.id.btn_start_pomodoro)
        toggleGroup = findViewById(R.id.time_selection_group)
        
        tvPlantLevel = findViewById(R.id.tv_plant_level)
        pbXp = findViewById(R.id.pb_xp)
        tvXpProgress = findViewById(R.id.tv_xp_progress)
        btnSellPlant = findViewById(R.id.btn_sell_plant)

        // Setup Time Selection
        toggleGroup.addOnButtonCheckedListener { _, checkedId, isChecked ->
            if (isChecked && !isRunning) {
                when (checkedId) {
                    R.id.btn_10_min -> updateTimeSetup(10)
                    R.id.btn_25_min -> updateTimeSetup(25)
                    R.id.btn_45_min -> updateTimeSetup(45)
                }
            }
        }

        // Setup Start Button
        btnStart.setOnClickListener {
            if (isRunning) {
                pauseTimer()
            } else {
                startTimer()
            }
        }
        
        // Setup Sell Button
        btnSellPlant.setOnClickListener {
            if (currentPlantLevel < 2) {
                Toast.makeText(this, "Cây phải đạt cấp 2 trở lên mới có thể bán!", Toast.LENGTH_SHORT).show()
            } else {
                showSellPlantDialog()
            }
        }

        // Initial UI State
        updateTimerText()
        if (currentUserId.isNotEmpty()) {
            loadPlantData()
        }
    }

    override fun onStop() {
        super.onStop()
        val prefs = getSharedPreferences("PomodoroPrefs", MODE_PRIVATE)
        val editor = prefs.edit()
        editor.putLong("timeLeft", timeLeftInMillis)
        editor.putLong("totalTime", totalTimeInMillis)
        editor.putBoolean("isRunning", isRunning)
        editor.putLong("exitTime", System.currentTimeMillis())
        editor.apply()

        timer?.cancel()
    }

    override fun onStart() {
        super.onStart()
        val prefs = getSharedPreferences("PomodoroPrefs", MODE_PRIVATE)
        val savedIsRunning = prefs.getBoolean("isRunning", false)
        val savedExitTime = prefs.getLong("exitTime", 0)
        val savedTimeLeft = prefs.getLong("timeLeft", 0)
        val savedTotalTime = prefs.getLong("totalTime", 0)

        if (savedExitTime != 0L) {
            val currentTime = System.currentTimeMillis()
            val timeGone = currentTime - savedExitTime

            if (savedIsRunning) {
                if (timeGone > 2 * 60 * 1000) { // > 2 mins
                    isRunning = false
                    totalTimeInMillis = savedTotalTime
                    timeLeftInMillis = savedTotalTime
                    updateTimerText()
                    pbTimer.progress = 100
                    btnStart.text = "Bắt đầu"
                    toggleGroup.isEnabled = true
                    Toast.makeText(this, "Bạn đã rời đi quá lâu! Thời gian đã được đặt lại.", Toast.LENGTH_LONG).show()
                } else {
                    totalTimeInMillis = savedTotalTime
                    timeLeftInMillis = savedTimeLeft - timeGone

                    if (timeLeftInMillis <= 0) {
                        finishTimer()
                    } else {
                        startTimer()
                    }
                }
            } else {
                timeLeftInMillis = savedTimeLeft
                totalTimeInMillis = savedTotalTime
                isRunning = false
                updateTimerText()
                updateProgressBar()

                if (timeLeftInMillis != totalTimeInMillis) {
                    btnStart.text = "Tiếp tục"
                    toggleGroup.isEnabled = true
                } else {
                    btnStart.text = "Bắt đầu"
                    toggleGroup.isEnabled = true
                }
            }
        }
    }

    // --- Timer Logic ---

    private fun updateTimeSetup(minutes: Int) {
        timeLeftInMillis = (minutes * 60 * 1000).toLong()
        totalTimeInMillis = timeLeftInMillis
        updateTimerText()
        pbTimer.progress = 100
    }

    private fun startTimer() {
        timer = object : CountDownTimer(timeLeftInMillis, 1000) {
            override fun onTick(millisUntilFinished: Long) {
                timeLeftInMillis = millisUntilFinished
                updateTimerText()
                updateProgressBar()
            }

            override fun onFinish() {
                finishTimer()
            }
        }.start()

        isRunning = true
        btnStart.text = "Dừng lại"
        toggleGroup.isEnabled = false
    }

    private fun finishTimer() {
        isRunning = false
        timeLeftInMillis = 0
        updateTimerText()
        btnStart.text = "Bắt đầu"
        pbTimer.progress = 0
        tvTimerDisplay.text = "00:00"

        val minutes = (totalTimeInMillis / 1000 / 60).toInt()
        val xpEarned = minutes

        Toast.makeText(this, "Hoàn thành! +$xpEarned XP", Toast.LENGTH_SHORT).show()
        addXpToPlant(xpEarned)

        toggleGroup.isEnabled = true
        getSharedPreferences("PomodoroPrefs", MODE_PRIVATE).edit().clear().apply()
    }

    private fun pauseTimer() {
        timer?.cancel()
        isRunning = false
        btnStart.text = "Tiếp tục"
        toggleGroup.isEnabled = true
    }

    private fun updateTimerText() {
        val minutes = (timeLeftInMillis / 1000) / 60
        val seconds = (timeLeftInMillis / 1000) % 60
        tvTimerDisplay.text = String.format(Locale.getDefault(), "%02d:%02d", minutes, seconds)
    }

    private fun updateProgressBar() {
        if (totalTimeInMillis > 0) {
            val progress = ((timeLeftInMillis.toDouble() / totalTimeInMillis) * 100).toInt()
            pbTimer.progress = progress
        }
    }

    // --- Plant & XP Logic ---

    private fun loadPlantData() {
        val userRef = db.collection("users").document(currentUserId)
        userRef.addSnapshotListener { snapshot, e ->
            if (e != null) return@addSnapshotListener
            if (snapshot != null && snapshot.exists()) {
                // Assume structure: users -> { inventory: {...}, plant: { level: 1, xp: 45 } }
                // Or simply fields: plantLevel, plantXp
                // Let's use a 'plant' map for better organization
                val plantMap = snapshot.get("plant") as? Map<String, Any>
                
                currentPlantLevel = (plantMap?.get("level") as? Long)?.toInt() ?: 1
                currentPlantXp = (plantMap?.get("xp") as? Long) ?: 0L
                
                updatePlantUI()
            }
        }
    }

    private fun updatePlantUI() {
        val maxXp = getMaxXpForLevel(currentPlantLevel)
        
        tvPlantLevel.text = "Cây cấp $currentPlantLevel"
        tvXpProgress.text = "$currentPlantXp/$maxXp XP"
        
        val progress = if (maxXp > 0) ((currentPlantXp.toDouble() / maxXp) * 100).toInt() else 0
        pbXp.progress = progress
    }

    private fun addXpToPlant(xp: Int) {
        if (currentUserId.isEmpty()) return
        
        val userRef = db.collection("users").document(currentUserId)
        
        db.runTransaction { transaction ->
            val snapshot = transaction.get(userRef)
            val plantMap = snapshot.get("plant") as? Map<String, Any> ?: emptyMap()
            var level = (plantMap["level"] as? Long)?.toInt() ?: 1
            var currentXp = (plantMap["xp"] as? Long) ?: 0L
            
            currentXp += xp
            
            // Check for Level Up
            var maxXp = getMaxXpForLevel(level)
            while (currentXp >= maxXp) {
                currentXp -= maxXp
                level++
                maxXp = getMaxXpForLevel(level)
            }
            
            val newPlantData = mapOf(
                "level" to level,
                "xp" to currentXp
            )
            
            transaction.update(userRef, "plant", newPlantData)
        }.addOnSuccessListener {
            // UI updates automatically via snapshot listener
        }.addOnFailureListener {
            Toast.makeText(this, "Lỗi cập nhật XP", Toast.LENGTH_SHORT).show()
        }
    }

    private fun getMaxXpForLevel(level: Int): Long {
        return when (level) {
            1 -> 100
            2 -> 250
            3 -> 500
            4 -> 1000
            5 -> 2000
            else -> 5000 // Levels 6+
        }
    }

    // --- Selling Logic ---

    private fun getSellPrice(level: Int): Int {
        return when (level) {
            1 -> 50
            2 -> 150
            3 -> 300
            4 -> 500
            5 -> 800
            6 -> 1500
            7 -> 3000
            else -> if (level > 7) 3000 else 0
        }
    }

    private fun showSellPlantDialog() {
        val price = getSellPrice(currentPlantLevel)
        
        AlertDialog.Builder(this)
            .setTitle("Bán cây?")
            .setMessage("Bạn có muốn bán cây Cấp $currentPlantLevel với giá $price xu không?\n(Cây sẽ được reset về Cấp 1)")
            .setPositiveButton("Bán") { _, _ -> performSellPlant(price) }
            .setNegativeButton("Hủy", null)
            .show()
    }

    private fun performSellPlant(price: Int) {
        val userRef = db.collection("users").document(currentUserId)
        
        db.runTransaction { transaction ->
            // Reset plant to Level 1, 0 XP
            val newPlantData = mapOf(
                "level" to 1,
                "xp" to 0
            )
            transaction.update(userRef, "plant", newPlantData)
            
            // Add coins
            transaction.update(userRef, "coins", FieldValue.increment(price.toLong()))
        }.addOnSuccessListener {
            Toast.makeText(this, "Đã bán cây thành công! +$price xu", Toast.LENGTH_SHORT).show()
        }.addOnFailureListener {
            Toast.makeText(this, "Lỗi khi bán cây", Toast.LENGTH_SHORT).show()
        }
    }
}
