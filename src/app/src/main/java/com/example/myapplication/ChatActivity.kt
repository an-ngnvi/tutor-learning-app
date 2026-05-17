package com.example.myapplication

import android.net.Uri
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.widget.EditText
import android.widget.ImageButton
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.widget.Toolbar
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.myapplication.adapter.MessageAdapter
import com.example.myapplication.model.Message
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.google.firebase.Timestamp
import kotlinx.coroutines.launch

class ChatActivity : AppCompatActivity() {

    private lateinit var messageRecyclerView: RecyclerView
    private lateinit var messageEditText: EditText
    private lateinit var sendButton: ImageButton
    private lateinit var selectImageButton: ImageButton
    private lateinit var messageAdapter: MessageAdapter
    private val messageList = mutableListOf<Message>()

    private lateinit var db: FirebaseFirestore
    private lateinit var firebaseAuth: FirebaseAuth

    private var receiverId: String? = null
    private var senderId: String? = null
    private var chatRoomId: String? = null
    private var isGroupChat: Boolean = false
    private var currentUserName: String = "User"

    private val pickImage = registerForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        uri?.let {
            uploadImageAndSend(it)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_chat)

        db = FirebaseFirestore.getInstance()
        firebaseAuth = FirebaseAuth.getInstance()

        senderId = firebaseAuth.currentUser?.uid
        // Lấy tên từ Profile của Firebase làm mặc định ban đầu
        currentUserName = firebaseAuth.currentUser?.displayName ?: "User"

        receiverId = intent.getStringExtra("receiverId")
        val receiverName = intent.getStringExtra("receiverName")
        
        isGroupChat = intent.getBooleanExtra("isGroupChat", false)
        val groupName = intent.getStringExtra("groupName")

        val toolbar = findViewById<Toolbar>(R.id.toolbar)
        setSupportActionBar(toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = if (isGroupChat) groupName else (receiverName ?: "Chat")
        toolbar.setNavigationOnClickListener { finish() }

        messageRecyclerView = findViewById(R.id.chat_recycler_view)
        messageEditText = findViewById(R.id.message_edit_text)
        sendButton = findViewById(R.id.send_button)
        selectImageButton = findViewById(R.id.btn_select_image)

        // Truyền flag isGroupChat vào adapter để biết khi nào cần hiện tên
        messageAdapter = MessageAdapter(messageList)
        messageRecyclerView.layoutManager = LinearLayoutManager(this)
        messageRecyclerView.adapter = messageAdapter

        loadCurrentUserName()

        if (senderId != null && receiverId != null) {
            chatRoomId = if (isGroupChat) {
                receiverId
            } else {
                getChatRoomId(senderId!!, receiverId!!)
            }
            listenForMessages()
        }

        sendButton.setOnClickListener {
            val message = messageEditText.text.toString().trim()
            if (message.isNotEmpty()) {
                sendMessage(message)
            }
        }

        selectImageButton.setOnClickListener {
            pickImage.launch("image/*")
        }
    }

    private fun loadCurrentUserName() {
        senderId?.let { uid ->
            db.collection("users").document(uid).get().addOnSuccessListener { doc ->
                val name = doc.getString("name")
                if (!name.isNullOrEmpty()) {
                    currentUserName = name
                }
            }
        }
    }

    private fun getChatRoomId(userId1: String, userId2: String): String {
        return if (userId1 < userId2) {
            "${userId1}_${userId2}"
        } else {
            "${userId2}_${userId1}"
        }
    }

    private fun sendMessage(message: String, imageUrl: String? = null) {
        if (chatRoomId != null) {
            val timestamp = Timestamp.now()
            val messageObject = Message(
                senderId = senderId!!,
                receiverId = receiverId!!,
                senderName = currentUserName, // Tên được lưu ở đây
                message = message,
                timestamp = timestamp,
                imageUrl = imageUrl
            )
            
            db.collection("chats").document(chatRoomId!!).collection("messages").add(messageObject)
            
            val lastMessage = if (imageUrl != null) "[Hình ảnh]" else message
            val chatRoomUpdate = hashMapOf<String, Any?>(
                "lastMessage" to lastMessage,
                "lastTimestamp" to timestamp,
                "isGroupChat" to isGroupChat
            )
            
            if (!isGroupChat) {
                chatRoomUpdate["participants"] = listOf(senderId, receiverId)
            }
            
            db.collection("chats").document(chatRoomId!!).set(chatRoomUpdate, com.google.firebase.firestore.SetOptions.merge())
            
            messageEditText.text.clear()
        }
    }

    private fun uploadImageAndSend(imageUri: Uri) {
        lifecycleScope.launch {
            val imageBytes = contentResolver.openInputStream(imageUri)?.readBytes()
            if (imageBytes != null) {
                val imageName = "${System.currentTimeMillis()}.jpg"
                val imageUrl = SupabaseClient.uploadImage("image", "chat_images/$imageName", imageBytes)
                if (imageUrl != null) {
                    sendMessage("", imageUrl)
                } else {
                    Toast.makeText(this@ChatActivity, "Lỗi tải ảnh lên", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    private fun listenForMessages() {
        if (chatRoomId != null) {
            db.collection("chats").document(chatRoomId!!).collection("messages")
                .orderBy("timestamp", Query.Direction.ASCENDING)
                .addSnapshotListener { snapshots, error ->
                    if (error != null) return@addSnapshotListener

                    if (snapshots != null) {
                        messageList.clear()
                        for (doc in snapshots.documents) {
                            val message = doc.toObject(Message::class.java)
                            if (message != null) messageList.add(message)
                        }
                        messageAdapter.notifyDataSetChanged()
                        if (messageList.isNotEmpty()) {
                            messageRecyclerView.scrollToPosition(messageList.size - 1)
                        }
                    }
                }
        }
    }
}
