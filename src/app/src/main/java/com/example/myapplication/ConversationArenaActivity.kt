package com.example.myapplication

import android.app.AlertDialog
import android.os.Bundle
import android.os.CountDownTimer
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import java.util.concurrent.TimeUnit

class ConversationArenaActivity : AppCompatActivity() {

    private lateinit var db: FirebaseFirestore
    private lateinit var firebaseAuth: FirebaseAuth

    private lateinit var tvTopic: TextView
    private lateinit var tvTimer: TextView
    private lateinit var rvChat: RecyclerView
    private lateinit var etMessage: EditText
    private lateinit var btnSend: Button

    private var gameRoomId: String? = null
    private var topic: String? = null
    private var myUserId: String? = null

    private lateinit var chatAdapter: ArenaChatAdapter
    private val messages = mutableListOf<ArenaChatMessage>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_conversation_arena)

        db = FirebaseFirestore.getInstance()
        firebaseAuth = FirebaseAuth.getInstance()
        myUserId = firebaseAuth.currentUser?.uid

        gameRoomId = intent.getStringExtra("GAME_ROOM_ID")
        topic = intent.getStringExtra("TOPIC")

        if (gameRoomId == null || topic == null || myUserId == null) {
            Toast.makeText(this, "Lỗi: Không thể bắt đầu trận đấu.", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        initializeViews()
        setupRecyclerView()
        setupListeners()
        startTimer()

        tvTopic.text = "Chủ đề: $topic"
    }

    private fun initializeViews() {
        tvTopic = findViewById(R.id.tv_topic)
        tvTimer = findViewById(R.id.tv_timer)
        rvChat = findViewById(R.id.rv_chat)
        etMessage = findViewById(R.id.et_message)
        btnSend = findViewById(R.id.btn_send)
    }

    private fun setupRecyclerView() {
        chatAdapter = ArenaChatAdapter(messages, myUserId!!)
        rvChat.layoutManager = LinearLayoutManager(this).apply {
            stackFromEnd = true
        }
        rvChat.adapter = chatAdapter
    }

    private fun setupListeners() {
        btnSend.setOnClickListener {
            val messageText = etMessage.text.toString().trim()
            if (messageText.isNotEmpty()) {
                sendMessage(messageText)
            }
        }

        listenForMessages()
    }

    private fun sendMessage(messageText: String) {
        val message = ArenaChatMessage(
            senderId = myUserId!!,
            text = messageText,
            timestamp = System.currentTimeMillis()
        )

        gameRoomId?.let {
            db.collection("game_rooms").document(it).collection("messages").add(message)
                .addOnSuccessListener {
                    etMessage.text.clear()
                }
                .addOnFailureListener { e ->
                    Toast.makeText(this, "Không thể gửi tin nhắn: ${e.message}", Toast.LENGTH_SHORT).show()
                }
        }
    }

    private fun listenForMessages() {
        gameRoomId?.let {
            db.collection("game_rooms").document(it).collection("messages")
                .orderBy("timestamp", Query.Direction.ASCENDING)
                .addSnapshotListener { snapshots, e ->
                    if (e != null) {
                        Toast.makeText(this, "Lỗi khi tải tin nhắn.", Toast.LENGTH_SHORT).show()
                        return@addSnapshotListener
                    }

                    snapshots?.documentChanges?.forEach { change ->
                        if (change.type == com.google.firebase.firestore.DocumentChange.Type.ADDED) {
                            val message = change.document.toObject(ArenaChatMessage::class.java)
                            messages.add(message)
                            chatAdapter.notifyItemInserted(messages.size - 1)
                            rvChat.scrollToPosition(messages.size - 1)
                        }
                    }
                }
        }
    }

    private fun startTimer() {
        val timeMillis = TimeUnit.MINUTES.toMillis(5)
        object : CountDownTimer(timeMillis, 1000) {
            override fun onTick(millisUntilFinished: Long) {
                val minutes = TimeUnit.MILLISECONDS.toMinutes(millisUntilFinished)
                val seconds = TimeUnit.MILLISECONDS.toSeconds(millisUntilFinished) % 60
                tvTimer.text = String.format("Thời gian: %02d:%02d", minutes, seconds)
            }

            override fun onFinish() {
                tvTimer.text = "Hết giờ!"
                etMessage.isEnabled = false
                btnSend.isEnabled = false
                evaluateConversation()
            }
        }.start()
    }

    private fun evaluateConversation() {
        Toast.makeText(this, "Đang đánh giá cuộc hội thoại...", Toast.LENGTH_SHORT).show()

        val conversationText = messages.joinToString(separator = "\n") { "[${it.senderId}]: ${it.text}" }

        // **GIẢ LẬP** cuộc gọi AI và nhận kết quả
        // Trong ứng dụng thực tế, bạn sẽ gọi API AI của mình tại đây
        getAiEvaluation(conversationText) { winnerId, explanation ->
            handleGameResult(winnerId, explanation)
        }
    }

    private fun getAiEvaluation(conversation: String, callback: (winnerId: String?, explanation: String) -> Unit) {
        // TODO: Tích hợp API AI thực tế của bạn tại đây.
        // Hiện tại, chúng ta sẽ giả lập kết quả trả về.

        // Giả sử AI phân tích và chọn người chiến thắng một cách ngẫu nhiên
        val allPlayerIds = messages.map { it.senderId }.distinct()
        val winnerId = if (allPlayerIds.isNotEmpty()) allPlayerIds.random() else null
        val explanation = "AI đã phân tích cuộc trò chuyện và xác định người chiến thắng dựa trên các tiêu chí về ngữ pháp, sự trôi chảy và sự liên quan đến chủ đề."

        // Gọi callback với kết quả giả lập
        callback(winnerId, explanation)
    }

    private fun handleGameResult(winnerId: String?, explanation: String) {
        if (gameRoomId == null) return

        val gameRoomRef = db.collection("game_rooms").document(gameRoomId!!)

        db.runTransaction { transaction ->
            val snapshot = transaction.get(gameRoomRef)
            val gameRoom = snapshot.toObject(GameRoom::class.java)
            if (gameRoom != null) {
                // Cập nhật trạng thái game, ví dụ: 'finished'
                transaction.update(gameRoomRef, "status", "finished")

                // Logic xử lý tiền cược sẽ được thêm ở đây
            }
            null
        }.addOnSuccessListener {
            showResultDialog(winnerId, explanation)
        }.addOnFailureListener { e ->
            Toast.makeText(this, "Lỗi khi cập nhật kết quả: ${e.message}", Toast.LENGTH_SHORT).show()
        }
    }

    private fun showResultDialog(winnerId: String?, explanation: String) {
        val title: String
        val message: String

        when {
            winnerId == null -> {
                title = "Hòa!"
                message = "Cả hai người chơi đã thể hiện rất tốt!\n\n$explanation"
            }
            winnerId == myUserId -> {
                title = "Bạn đã thắng!"
                message = "Chúc mừng bạn đã giành chiến thắng!\n\n$explanation"
            }
            else -> {
                title = "Bạn đã thua!"
                message = "Đối thủ đã giành chiến thắng!\n\n$explanation"
            }
        }

        AlertDialog.Builder(this)
            .setTitle(title)
            .setMessage(message)
            .setPositiveButton("OK") { _, _ ->
                finish() // Đóng màn hình chơi game
            }
            .setCancelable(false)
            .show()
    }
}
