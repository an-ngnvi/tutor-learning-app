package com.example.myapplication

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.myapplication.databinding.ActivityTopicSelectionBinding
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class TopicSelectionActivity : AppCompatActivity() {

    private lateinit var binding: ActivityTopicSelectionBinding
    private lateinit var topicAdapter: TopicAdapter
    private val topics = mutableListOf<Topic>()
    private var isDubbingFlow = false // Cờ để nhận biết luồng Lồng tiếng
    private lateinit var db: FirebaseFirestore
    private lateinit var userId: String

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityTopicSelectionBinding.inflate(layoutInflater)
        setContentView(binding.root)

        db = FirebaseFirestore.getInstance()
        userId = FirebaseAuth.getInstance().currentUser?.uid ?: ""

        // Nhận cờ từ MainActivity
        isDubbingFlow = intent.getBooleanExtra("IS_DUBBING", false)

        setupTopics()
        setupRecyclerView()
    }

    private fun setupTopics() {
        topics.add(Topic(name = "Chủ đề Gia đình", isLocked = false))
        topics.add(Topic(name = "Chủ đề Động vật", isLocked = false))
        topics.add(Topic(name = "Chủ đề Đồ ăn & Uống", isLocked = false))
        topics.add(Topic(name = "Chủ đề Du lịch", isLocked = false))
        topics.add(Topic(name = "Chủ đề Công nghệ", isLocked = false))
        topics.add(Topic(name = "Chủ đề Khoa học", isLocked = false))
        topics.add(Topic(name = "Chủ đề Thể thao", isLocked = false))
        topics.add(Topic(name = "Chủ đề Âm nhạc", isLocked = false))
        topics.add(Topic(name = "Chủ đề Nghệ thuật", isLocked = false))
        topics.add(Topic(name = "Chủ đề Lịch sử", isLocked = false))
        topics.add(Topic(name = "Chủ đề Địa lý", isLocked = false))
        topics.add(Topic(name = "Chủ đề Kinh doanh", isLocked = false))
        topics.add(Topic(name = "Chủ đề Thiên nhiên", isLocked = false))
        topics.add(Topic(name = "Chủ đề Văn hóa", isLocked = false))
        topics.add(Topic(name = "Chủ đề Công việc", isLocked = false))
        topics.add(Topic(name = "Chủ đề Gia đình Mở rộng", isLocked = false))
        topics.add(Topic(name = "Chủ đề Giải trí", isLocked = false))
        topics.add(Topic(name = "Chủ đề Sức khỏe", isLocked = false))
        topics.add(Topic(name = "Chủ đề Mua sắm", isLocked = false))
        topics.add(Topic(name = "Chủ đề Giáo dục", isLocked = false))
        topics.add(Topic(name = "Chủ đề Môi trường", isLocked = false))
        topics.add(Topic(name = "Chủ đề Xã hội", isLocked = false))
        topics.add(Topic(name = "Chủ đề Cơ thể người", isLocked = false))
        topics.add(Topic(name = "Chủ đề Nhà cửa", isLocked = false))
        topics.add(Topic(name = "Chủ đề Cảm xúc", isLocked = false))
    }

    private fun setupRecyclerView() {
        val topicsForAdapter = topics.map { TopicForAdapter(name = it.name, isLocked = it.isLocked) }
        topicAdapter = TopicAdapter(topicsForAdapter) { topicForAdapter ->
            val originalTopic = topics.find { it.name == topicForAdapter.name }
            if (originalTopic != null) {
                if (originalTopic.isLocked) {
                    Toast.makeText(this, "Chủ đề này đã bị khóa", Toast.LENGTH_SHORT).show()
                } else {
                    showLevelSelectionDialog(originalTopic)
                }
            }
        }
        binding.rvTopics.adapter = topicAdapter
    }

    private fun showLevelSelectionDialog(topic: Topic) {
        val levels = arrayOf("Mới bắt đầu (Beginner)", "Trung bình (Intermediate)", "Nâng cao (Advanced)")

        val completionMap = mutableMapOf<String, Boolean>()
        completionMap["Mới bắt đầu"] = true
        completionMap["Trung bình"] = false
        completionMap["Nâng cao"] = false

        checkLevelCompletion(topic.name, "Mới bắt đầu") { beginnerCompleted ->
            completionMap["Trung bình"] = beginnerCompleted

            checkLevelCompletion(topic.name, "Trung bình") { intermediateCompleted ->
                completionMap["Nâng cao"] = intermediateCompleted

                val levelItems = levels.mapIndexed { index, levelName ->
                    val isLocked = when (index) {
                        0 -> false // Beginner always open
                        1 -> !completionMap["Trung bình"]!!
                        2 -> !completionMap["Nâng cao"]!!
                        else -> true
                    }
                    LevelItem(levelName, isLocked)
                }

                val adapter = LevelAdapter(this, levelItems)

                MaterialAlertDialogBuilder(this)
                    .setTitle("Chọn cấp độ cho chủ đề: ${topic.name}")
                    .setAdapter(adapter) { dialog, which ->
                        val selectedLevelItem = levelItems[which]
                        val selectedLevelFull = selectedLevelItem.name
                        val selectedLevel = selectedLevelFull.substringBefore(" (")

                        if (selectedLevelItem.isLocked) {
                            val requiredLevel = if (which == 1) "Mới bắt đầu" else "Trung bình"
                            Toast.makeText(this, "Bạn cần hoàn thành cấp độ $requiredLevel trước!", Toast.LENGTH_SHORT).show()
                        } else {
                            proceedToLevel(topic.name, selectedLevel)
                        }
                    }
                    .show()
            }
        }
    }

    private fun checkLevelCompletion(topicName: String, level: String, callback: (Boolean) -> Unit) {
        val docId = "${topicName}_${level}_completion"
        db.collection("users").document(userId).collection("level_completion").document(docId)
            .get()
            .addOnSuccessListener { document ->
                val isCompleted = document?.getBoolean("completed") ?: false
                callback(isCompleted)
            }
            .addOnFailureListener {
                callback(false)
            }
    }

    private fun proceedToLevel(topicName: String, level: String) {
        if (isDubbingFlow) {
            val intent = Intent(this, DubbingActivity::class.java)
            intent.putExtra("TOPIC_NAME", topicName)
            intent.putExtra("LEVEL", level)
            startActivity(intent)
        } else {
            val intent = Intent(this, ExerciseMenuActivity::class.java)
            intent.putExtra("TOPIC_NAME", topicName)
            intent.putExtra("LEVEL", level)
            startActivity(intent)
        }
    }
}
