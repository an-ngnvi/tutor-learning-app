package com.example.myapplication

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.example.myapplication.databinding.ActivityExerciseMenuBinding
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.DocumentReference
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FieldValue
import java.util.Calendar

class ExerciseMenuActivity : AppCompatActivity() {

    private lateinit var binding: ActivityExerciseMenuBinding
    private lateinit var topicName: String
    private lateinit var level: String

    private lateinit var db: FirebaseFirestore
    private lateinit var userId: String

    private var flashcardProgress = 0
    private var quizPassed = false
    private var listeningPracticeCompleted = false
    private var reflexPracticeCompleted = false
    private var realTalkCompleted = false

    private val listeningPracticeLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            listeningPracticeCompleted = true
            updateUI()
        }
    }

    private val reflexPracticeLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            reflexPracticeCompleted = true
            updateUI()
            loadReflexPracticeProgress()
        }
    }

    private val realTalkLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            realTalkCompleted = true
            updateUI()
            loadRealTalkProgress()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityExerciseMenuBinding.inflate(layoutInflater)
        setContentView(binding.root)

        topicName = intent.getStringExtra("TOPIC_NAME") ?: ""
        level = intent.getStringExtra("LEVEL") ?: ""

        db = FirebaseFirestore.getInstance()
        userId = FirebaseAuth.getInstance().currentUser?.uid ?: ""

        setupToolbar()
        setupClickListeners()
    }

    override fun onResume() {
        super.onResume()
        loadProgress()
    }

    private fun setupToolbar() {
        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.setDisplayShowTitleEnabled(false)
        binding.toolbar.setNavigationOnClickListener { onBackPressedDispatcher.onBackPressed() }
        binding.toolbarTitle.text = topicName
    }

    private fun loadProgress() {
        if (userId.isEmpty()) {
            updateUI()
            return
        }

        flashcardProgress = 0
        quizPassed = false
        listeningPracticeCompleted = false
        reflexPracticeCompleted = false
        realTalkCompleted = false

        val flashcardDocId = "${topicName}_flashcard"
        val progressRef = db.collection("users").document(userId).collection("progress").document(flashcardDocId)

        progressRef.get()
            .addOnSuccessListener { document ->
                if (document != null && document.exists()) {
                    flashcardProgress = document.getLong("progressPercentage")?.toInt() ?: 0
                    val rewardClaimed = document.getBoolean("rewardClaimed") ?: false

                    if (flashcardProgress == 100 && !rewardClaimed) {
                        awardStageReward(progressRef, 1)
                    }
                }
                loadQuizProgress()
            }
            .addOnFailureListener {
                loadQuizProgress()
            }
    }

    private fun loadQuizProgress() {
        val quizDocId = "${topicName}_quiz"
        val progressRef = db.collection("users").document(userId).collection("progress").document(quizDocId)
        progressRef.get()
            .addOnSuccessListener { document ->
                if (document != null && document.exists()) {
                    quizPassed = document.getBoolean("passed") ?: false
                    val rewardClaimed = document.getBoolean("rewardClaimed") ?: false
                    if (quizPassed && !rewardClaimed) {
                        awardStageReward(progressRef, 2)
                    }
                }
                loadListeningPracticeProgress()
            }
            .addOnFailureListener {
                loadListeningPracticeProgress()
            }
    }

    private fun loadListeningPracticeProgress() {
        val listeningDocId = "${topicName}_listening"
        val progressRef = db.collection("users").document(userId).collection("progress").document(listeningDocId)
        progressRef.get()
            .addOnSuccessListener { document ->
                if (document != null && document.exists()) {
                    listeningPracticeCompleted = document.getBoolean("completed") ?: false
                    val rewardClaimed = document.getBoolean("rewardClaimed") ?: false
                    if (listeningPracticeCompleted && !rewardClaimed) {
                        awardStageReward(progressRef, 3)
                    }
                }
                loadReflexPracticeProgress()
            }
            .addOnFailureListener {
                loadReflexPracticeProgress()
            }
    }

    private fun loadReflexPracticeProgress() {
        val reflexDocId = "${topicName}_reflex"
        val progressRef = db.collection("users").document(userId).collection("progress").document(reflexDocId)
        progressRef.get()
            .addOnSuccessListener { document ->
                if (document != null && document.exists()) {
                    reflexPracticeCompleted = document.getBoolean("completed") ?: false
                    val rewardClaimed = document.getBoolean("rewardClaimed") ?: false
                    if (reflexPracticeCompleted && !rewardClaimed) {
                        awardStageReward(progressRef, 4)
                    }
                }
                loadRealTalkProgress()
            }
            .addOnFailureListener {
                loadRealTalkProgress()
            }
    }

    private fun loadRealTalkProgress() {
        val realTalkDocId = "${topicName}_realtalk"
        val progressRef = db.collection("users").document(userId).collection("progress").document(realTalkDocId)
        progressRef.get()
            .addOnSuccessListener { document ->
                if (document != null && document.exists()) {
                    realTalkCompleted = document.getBoolean("completed") ?: false
                    val rewardClaimed = document.getBoolean("rewardClaimed") ?: false
                    if (realTalkCompleted && !rewardClaimed) {
                        awardStageReward(progressRef, 5)
                    }
                }
                updateUI()
            }
            .addOnFailureListener {
                updateUI()
            }
    }

    private fun awardStageReward(progressRef: DocumentReference, stage: Int) {
        val userRef = db.collection("users").document(userId)
        db.runTransaction { transaction ->
            transaction.update(userRef, "coins", FieldValue.increment(100))
            transaction.update(userRef, "inventory.lucky_box", FieldValue.increment(1))
            
            // Add points for completing stage
            transaction.update(userRef, "points", FieldValue.increment(100))

            transaction.update(progressRef, "rewardClaimed", true)
            null
        }.addOnSuccessListener {
            updateDailyActivityStats()
            Toast.makeText(this, "Bạn đã nhận được 1 hộp mù, 100 xu và 100 exp khi hoàn thành Giai đoạn $stage!", Toast.LENGTH_LONG).show()
        }.addOnFailureListener { e ->
            // Handle failure
        }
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
    
    private fun updateUI() {
        // Stage 1
        binding.stage1Status.text = "Tiến độ: $flashcardProgress%"
        binding.stage1Status.setTextColor(ContextCompat.getColor(this, if (flashcardProgress == 100) R.color.green else R.color.dark_gray))

        // Stage 2
        val isStage2Unlocked = flashcardProgress == 100
        binding.stage2Card.isEnabled = isStage2Unlocked
        binding.stage2Card.alpha = if (isStage2Unlocked) 1.0f else 0.5f
        if (isStage2Unlocked) {
            binding.stage2Icon.setImageResource(if (quizPassed) R.drawable.ic_check_circle else R.drawable.ic_quiz)
            binding.stage2Status.text = if (quizPassed) "Trạng thái: Đã vượt qua" else "Sẵn sàng để làm bài"
            binding.stage2Status.setTextColor(ContextCompat.getColor(this, if (quizPassed) R.color.green else R.color.black))
        } else {
            binding.stage2Icon.setImageResource(R.drawable.ic_lock)
            binding.stage2Status.text = "Hoàn thành Giai đoạn 1 để mở khóa"
            binding.stage2Status.setTextColor(ContextCompat.getColor(this, R.color.dark_gray))
        }

        // Stage 3
        val isStage3Unlocked = quizPassed
        binding.stage3Card.isEnabled = isStage3Unlocked
        binding.stage3Card.alpha = if (isStage3Unlocked) 1.0f else 0.5f
        if (isStage3Unlocked) {
            binding.stage3Icon.setImageResource(if (listeningPracticeCompleted) R.drawable.ic_check_circle else R.drawable.ic_headphone)
            binding.stage3Status.text = if (listeningPracticeCompleted) "Trạng thái: Đã hoàn thành" else "Sẵn sàng để luyện tập"
            binding.stage3Status.setTextColor(ContextCompat.getColor(this, if (listeningPracticeCompleted) R.color.green else R.color.black))
        } else {
            binding.stage3Icon.setImageResource(R.drawable.ic_lock)
            binding.stage3Status.text = "Vượt qua Giai đoạn 2 để mở khóa"
            binding.stage3Status.setTextColor(ContextCompat.getColor(this, R.color.dark_gray))
        }

        // Stage 4
        val isStage4Unlocked = listeningPracticeCompleted
        binding.stage4Card.isEnabled = isStage4Unlocked
        binding.stage4Card.alpha = if (isStage4Unlocked) 1.0f else 0.5f
        if (isStage4Unlocked) {
            binding.stage4Icon.setImageResource(if (reflexPracticeCompleted) R.drawable.ic_check_circle else R.drawable.ic_swords)
            binding.stage4Status.text = if (reflexPracticeCompleted) "Trạng thái: Đã hoàn thành" else "Sẵn sàng để luyện tập"
            binding.stage4Status.setTextColor(ContextCompat.getColor(this, if (reflexPracticeCompleted) R.color.green else R.color.black))
        } else {
            binding.stage4Icon.setImageResource(R.drawable.ic_lock)
            binding.stage4Status.text = "Vượt qua Giai đoạn 3 để mở khóa"
            binding.stage4Status.setTextColor(ContextCompat.getColor(this, R.color.dark_gray))
        }

        // Stage 5
        val isStage5Unlocked = reflexPracticeCompleted
        binding.stage5Card.isEnabled = isStage5Unlocked
        binding.stage5Card.alpha = if (isStage5Unlocked) 1.0f else 0.5f
        if (isStage5Unlocked) {
            binding.stage5Icon.setImageResource(if (realTalkCompleted) R.drawable.ic_check_circle else R.drawable.ic_chat)
            binding.stage5Status.text = if (realTalkCompleted) "Trạng thái: Đã hoàn thành" else "Sẵn sàng để luyện tập"
            binding.stage5Status.setTextColor(ContextCompat.getColor(this, if (realTalkCompleted) R.color.green else R.color.black))
        } else {
            binding.stage5Icon.setImageResource(R.drawable.ic_lock)
            binding.stage5Status.text = "Vượt qua Giai đoạn 4 để mở khóa"
            binding.stage5Status.setTextColor(ContextCompat.getColor(this, R.color.dark_gray))
        }
    }

    private fun setupClickListeners() {
        binding.stage1Card.setOnClickListener {
            val options = arrayOf("Học Từ Vựng", "Học Ngữ Pháp")
            androidx.appcompat.app.AlertDialog.Builder(this)
                .setTitle("Chọn nội dung học")
                .setItems(options) { dialog, which ->
                    when (which) {
                        0 -> {
                            val intent = Intent(this, VocabularyFlashcardActivity::class.java)
                            intent.putExtra("TOPIC_NAME", topicName)
                            intent.putExtra("LEVEL", level)
                            startActivity(intent)
                        }
                        1 -> {
                            val intent = Intent(this, GrammarActivity::class.java)
                            intent.putExtra("TOPIC_NAME", topicName)
                            intent.putExtra("LEVEL", level)
                            startActivity(intent)
                        }
                    }
                }
                .show()
        }

        binding.stage2Card.setOnClickListener {
            if (binding.stage2Card.isEnabled) {
                val intent = Intent(this, QuizActivity::class.java)
                intent.putExtra("TOPIC_NAME", topicName)
                intent.putExtra("LEVEL", level)
                startActivity(intent)
            } else {
                Toast.makeText(this, "Vui lòng hoàn thành Giai đoạn 1 trước", Toast.LENGTH_SHORT).show()
            }
        }

        binding.stage3Card.setOnClickListener {
            if (binding.stage3Card.isEnabled) {
                val intent = Intent(this, ListeningPracticeActivity::class.java)
                intent.putExtra("TOPIC_NAME", topicName)
                intent.putExtra("LEVEL", level)
                listeningPracticeLauncher.launch(intent)
            } else {
                 Toast.makeText(this, "Vui lòng vượt qua bài kiểm tra ở Giai đoạn 2", Toast.LENGTH_SHORT).show()
            }
        }

        binding.stage4Card.setOnClickListener {
            if (binding.stage4Card.isEnabled) {
                val intent = Intent(this, ReflexPracticeActivity::class.java)
                intent.putExtra("TOPIC_NAME", topicName)
                intent.putExtra("LEVEL", level)
                reflexPracticeLauncher.launch(intent)
            } else {
                Toast.makeText(this, "Vui lòng hoàn thành Giai đoạn 3 trước", Toast.LENGTH_SHORT).show()
            }
        }

        binding.stage5Card.setOnClickListener {
             if (binding.stage5Card.isEnabled) {
                val intent = Intent(this, RealTalkActivity::class.java)
                intent.putExtra("TOPIC_NAME", topicName)
                intent.putExtra("LEVEL", level)
                realTalkLauncher.launch(intent)
            } else {
                Toast.makeText(this, "Vui lòng hoàn thành Giai đoạn 4 trước", Toast.LENGTH_SHORT).show()
            }
        }
    }
}
