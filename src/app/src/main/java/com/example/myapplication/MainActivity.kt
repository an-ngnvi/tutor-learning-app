package com.example.myapplication

import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.media.MediaPlayer
import android.os.Bundle
import android.view.View
import android.view.animation.AnimationUtils
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import androidx.cardview.widget.CardView
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.myapplication.databinding.ActivityMainBinding
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.Query
import java.util.Calendar

class MainActivity : BaseActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var firebaseAuth: FirebaseAuth
    private lateinit var db: FirebaseFirestore
    private var petListener: ListenerRegistration? = null
    
    private var layoutStreak: LinearLayout? = null
    private var tvStreakBadge: TextView? = null
    
    private var mediaPlayer: MediaPlayer? = null
    private var isPlaying = false

    private lateinit var sharedPreferences: SharedPreferences

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val toolbar = findViewById<Toolbar>(R.id.toolbar)
        setSupportActionBar(toolbar)

        firebaseAuth = FirebaseAuth.getInstance()
        db = FirebaseFirestore.getInstance()
        sharedPreferences = getSharedPreferences("AppPrefs", Context.MODE_PRIVATE)
        
        layoutStreak = findViewById(R.id.layout_streak)
        tvStreakBadge = findViewById(R.id.tv_streak_badge)

        val currentUser = firebaseAuth.currentUser
        if (currentUser != null) {
            val userId = currentUser.uid
            loadUserData(userId)
            setupPetListener(userId)
            loadContinueTask(userId)
            loadWeeklyActivity(userId)
        } else {
            binding.tvUserName.text = "Khách"
            binding.continueTaskCard.visibility = View.GONE
            layoutStreak?.visibility = View.GONE
        }

        setupNavigation()
        setupClickListeners()
    }
    
    override fun onResume() {
        super.onResume()
        val currentUser = firebaseAuth.currentUser
        if (currentUser != null) {
            val userId = currentUser.uid
            loadUserData(userId)
            checkAndResetStreak(userId)
            loadWeeklyActivity(userId)
        }
    }

    private fun loadUserData(userId: String) {
        db.collection("users").document(userId).addSnapshotListener { document, error ->
            if (error != null) return@addSnapshotListener
            
            if (document != null && document.exists()) {
                val name = document.getString("name")
                binding.tvUserName.text = name ?: "Người dùng mới"
                
                val streakCount = document.getLong("streakCount")?.toInt() ?: 0
                tvStreakBadge?.text = streakCount.toString()

                val lessons = document.getLong("lessonsCompleted") ?: 0L
                val wins = document.getLong("wins") ?: 0L
                val points = document.getLong("points") ?: 0L
                
                binding.weeklyStatsCard.findViewById<TextView>(R.id.tv_weekly_lessons_value)?.text = lessons.toString()
                binding.weeklyStatsCard.findViewById<TextView>(R.id.tv_weekly_xp_value)?.text = points.toString()
                binding.weeklyStatsCard.findViewById<TextView>(R.id.tv_weekly_wins_value)?.text = "$wins/7"

            } else {
                binding.tvUserName.text = firebaseAuth.currentUser?.displayName ?: "Người dùng mới"
            }
        }
    }

    private fun loadWeeklyActivity(userId: String) {
        val calendar = Calendar.getInstance()
        calendar.firstDayOfWeek = Calendar.MONDAY
        calendar.set(Calendar.DAY_OF_WEEK, Calendar.MONDAY)
        calendar.set(Calendar.HOUR_OF_DAY, 0)
        calendar.set(Calendar.MINUTE, 0)
        calendar.set(Calendar.SECOND, 0)
        calendar.set(Calendar.MILLISECOND, 0)
        
        val startOfWeek = calendar.timeInMillis
        calendar.add(Calendar.WEEK_OF_YEAR, 1)
        val endOfWeek = calendar.timeInMillis
        
        db.collection("users").document(userId).collection("daily_stats")
            .whereGreaterThanOrEqualTo("date", startOfWeek)
            .whereLessThan("date", endOfWeek)
            .get()
            .addOnSuccessListener { documents ->
                val dailyActivityMap = HashMap<Int, Int>()
                for (i in Calendar.SUNDAY..Calendar.SATURDAY) {
                    dailyActivityMap[i] = 0
                }
                for (doc in documents) {
                    val date = doc.getLong("date") ?: 0L
                    val activities = doc.getLong("activities")?.toInt() ?: 0
                    val cal = Calendar.getInstance()
                    cal.timeInMillis = date
                    val dayOfWeek = cal.get(Calendar.DAY_OF_WEEK)
                    dailyActivityMap[dayOfWeek] = activities
                }
                updateWeeklyChart(dailyActivityMap)
            }
    }
    
    private fun updateWeeklyChart(activityMap: Map<Int, Int>) {
        val maxActivity = 10 
        updateBar(R.id.pb_mon, activityMap[Calendar.MONDAY] ?: 0, maxActivity)
        updateBar(R.id.pb_tue, activityMap[Calendar.TUESDAY] ?: 0, maxActivity)
        updateBar(R.id.pb_wed, activityMap[Calendar.WEDNESDAY] ?: 0, maxActivity)
        updateBar(R.id.pb_thu, activityMap[Calendar.THURSDAY] ?: 0, maxActivity)
        updateBar(R.id.pb_fri, activityMap[Calendar.FRIDAY] ?: 0, maxActivity)
        updateBar(R.id.pb_sat, activityMap[Calendar.SATURDAY] ?: 0, maxActivity)
        updateBar(R.id.pb_sun, activityMap[Calendar.SUNDAY] ?: 0, maxActivity)
    }
    
    private fun updateBar(barId: Int, value: Int, max: Int) {
        val progressBar = binding.weeklyStatsCard.findViewById<ProgressBar>(barId)
        if (progressBar != null) {
            progressBar.max = max
            progressBar.progress = value
        }
    }

    private fun checkAndResetStreak(userId: String) {
        db.collection("users").document(userId).get().addOnSuccessListener { document ->
            if (document != null) {
                val lastStudyDate = document.getLong("lastStudyDate") ?: 0L
                val streakCount = document.getLong("streakCount")?.toInt() ?: 0
                val isProtectionEnabled = sharedPreferences.getBoolean("streak_protection_$userId", false)

                val calendar = Calendar.getInstance()
                calendar.set(Calendar.HOUR_OF_DAY, 0)
                calendar.set(Calendar.MINUTE, 0)
                calendar.set(Calendar.SECOND, 0)
                calendar.set(Calendar.MILLISECOND, 0)
                calendar.add(Calendar.DAY_OF_YEAR, -1)
                val yesterdayStart = calendar.timeInMillis

                if (lastStudyDate < yesterdayStart && streakCount > 0) {
                    if (!isProtectionEnabled) {
                        db.collection("users").document(userId).update("streakCount", 0)
                    }
                }
            }
        }
    }

    private fun setupPetListener(userId: String) {
        val petRef = db.collection("user_pets").document(userId)
        petListener = petRef.addSnapshotListener { snapshot, error ->
            if (error != null || snapshot == null || !snapshot.exists()) {
                return@addSnapshotListener
            }
            // Use snapshot data directly instead of toObject to be safer
            val type = snapshot.getString("type") ?: "cat"
            val level = snapshot.getLong("level")?.toInt() ?: 1
            val hunger = snapshot.getLong("hunger")?.toInt() ?: 50
            val name = snapshot.getString("name") ?: "Thú cưng"
            
            updatePetCard(type, level, hunger, name)
        }
    }

    private fun loadContinueTask(userId: String) {
        db.collection("user_lesson_progress")
            .whereEqualTo("userId", userId)
            .whereEqualTo("isCompleted", false)
            .orderBy("lastAccessed", Query.Direction.DESCENDING)
            .limit(1)
            .get()
            .addOnSuccessListener { documents ->
                if (documents != null && !documents.isEmpty) {
                    val lastLesson = documents.documents[0]
                    val topicName = lastLesson.getString("topicName") ?: ""
                    val completed = lastLesson.getLong("questionsCompleted")?.toInt() ?: 0
                    val total = lastLesson.getLong("totalQuestions")?.toInt() ?: 0

                    if (total > 0) {
                        binding.continueTaskTopicName.text = topicName
                        binding.continueTaskProgressText.text = "Tiến độ: $completed/$total câu"
                        binding.continueTaskProgressBar.max = total
                        binding.continueTaskProgressBar.progress = completed
                        binding.continueTaskCard.visibility = View.VISIBLE
                    } else {
                        binding.continueTaskCard.visibility = View.GONE
                    }
                } else {
                    binding.continueTaskCard.visibility = View.GONE
                }
            }
            .addOnFailureListener {
                binding.continueTaskCard.visibility = View.GONE
            }
    }

    private fun updatePetCard(type: String, level: Int, hunger: Int, name: String) {
        val resId = if (type == "bo") {
            resources.getIdentifier("bo$level", "drawable", packageName)
        } else {
            when (level) {
                1 -> R.drawable.ic_cat
                2 -> R.drawable.ic_cat_level_2
                3 -> R.drawable.ic_cat_level_3
                4 -> R.drawable.ic_cat_level_4
                5 -> R.drawable.ic_cat_level_5
                6 -> R.drawable.ic_cat_level_6
                7 -> R.drawable.ic_cat_level_7
                else -> R.drawable.ic_cat
            }
        }
        
        if (resId != 0) {
            binding.petImage.setImageResource(resId)
        }

        // Logic cũ: đói < 50. Logic mới có thể điều chỉnh sau
        if (hunger < 50) {
            binding.petStatusText.text = "$name đang đói!"
            binding.petHintText.text = "Hoàn thành bài học để cho $name ăn!"
        } else {
            binding.petStatusText.text = "$name đang vui vẻ!"
            binding.petHintText.text = "Hãy tiếp tục học tập nhé!"
        }
        
        // Hiển thị EXP thay vì độ đói (theo yêu cầu mới về Pet)
        // Tuy nhiên UI hiện tại là hunger progress bar, tạm thời giữ nguyên hoặc mapping
        // Nếu muốn hiển thị EXP ở đây, cần sửa layout hoặc logic map hunger -> exp
        // Tạm thời hiển thị hunger như cũ để tránh lỗi UI
        binding.petProgressBar.progress = hunger
        
        // Bấm vào card mở chi tiết Pet
        binding.petCard.setOnClickListener {
            startActivity(Intent(this, PetDetailsActivity::class.java))
        }
    }

    private fun setupNavigation() {
        binding.bottomNavigation.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.navigation_home -> true
                R.id.navigation_scan -> {
                    startActivity(Intent(this, ScanActivity::class.java))
                    true
                }
                R.id.navigation_english -> {
                    startActivity(Intent(this, TopicSelectionActivity::class.java))
                    true
                }
                R.id.navigation_group -> {
                    startActivity(Intent(this, GroupActivity::class.java))
                    true
                }
                R.id.navigation_profile -> {
                    startActivity(Intent(this, ProfileActivity::class.java))
                    true
                }
                else -> false
            }
        }
    }

    private fun setupClickListeners() {
        binding.scanButton.setOnClickListener { startActivity(Intent(this, ScanActivity::class.java)) }
        binding.previousButton.setOnClickListener { restartMusic() }
        binding.playButton.setOnClickListener { if (isPlaying) pauseMusic() else playMusic() }

        findViewById<FloatingActionButton>(R.id.fab_leaf)?.setOnClickListener { startActivity(Intent(this, PomodoroActivity::class.java)) }
        findViewById<FloatingActionButton>(R.id.fab_dollar)?.setOnClickListener { startActivity(Intent(this, RewardsActivity::class.java)) }
        findViewById<FloatingActionButton>(R.id.fab_box)?.setOnClickListener { startActivity(Intent(this, InventoryActivity::class.java)) } // Đổi sang InventoryActivity

        binding.englishHubCard.setOnClickListener { startActivity(Intent(this, TopicSelectionActivity::class.java)) }
        binding.arenaCard.setOnClickListener { startActivity(Intent(this, ArenaActivity::class.java)) }
        binding.rewardsCard.setOnClickListener { startActivity(Intent(this, RewardsActivity::class.java)) }
        binding.dictionaryCard.setOnClickListener { startActivity(Intent(this, DictionaryActivity::class.java)) }
        binding.pomodoroCard.setOnClickListener { startActivity(Intent(this, PomodoroActivity::class.java)) }
        binding.flexStoryCard.setOnClickListener { startActivity(Intent(this, InvoiceActivity::class.java)) }
        binding.gachaCard.setOnClickListener { startActivity(Intent(this, GachaActivity::class.java)) }
        binding.dubbingCard.setOnClickListener { startActivity(Intent(this, DubbingActivity::class.java)) }
        binding.radioCard.setOnClickListener { startActivity(Intent(this, RadioActivity::class.java)) }
        binding.detectiveCard.setOnClickListener { startActivity(Intent(this, DetectiveActivity::class.java)) }
        binding.findTutorCard.setOnClickListener { startActivity(Intent(this, TutorListActivity::class.java)) }
        
        findViewById<CardView>(R.id.search_courses_card)?.setOnClickListener {
            startActivity(Intent(this, SearchCoursesActivity::class.java))
        }
        layoutStreak?.setOnClickListener { showStreakDialog() }
    }
    
    private fun showStreakDialog() {
        AlertDialog.Builder(this)
            .setTitle("Streak là gì?")
            .setMessage("Streak là số ngày liên tiếp bạn học tập trên ứng dụng. Hãy học mỗi ngày để duy trì Streak và nhận quà nhé!")
            .setPositiveButton("Đã hiểu") { dialog, _ -> dialog.dismiss() }
            .show()
    }

    private fun playMusic() {
        if (mediaPlayer == null) {
            try {
                mediaPlayer = MediaPlayer.create(this, R.raw.chill_study_beat)
                mediaPlayer?.isLooping = true
            } catch (e: Exception) {
                Toast.makeText(this, "Không tìm thấy file nhạc", Toast.LENGTH_SHORT).show()
                return
            }
        }
        mediaPlayer?.start()
        isPlaying = true
        binding.playButton.setImageResource(R.drawable.ic_pause)
    }

    private fun pauseMusic() {
        mediaPlayer?.pause()
        isPlaying = false
        binding.playButton.setImageResource(R.drawable.ic_play)
    }

    private fun restartMusic() {
        mediaPlayer?.seekTo(0)
        if (!isPlaying) playMusic()
    }

    override fun onDestroy() {
        super.onDestroy()
        mediaPlayer?.release()
        mediaPlayer = null
        petListener?.remove()
    }
}
