package com.example.myapplication

import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.util.Log
import androidx.appcompat.widget.Toolbar
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.myapplication.adapter.UserAdapter
import com.example.myapplication.model.User
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class UserListActivity : AppCompatActivity() {

    private lateinit var userRecyclerView: RecyclerView
    private lateinit var userAdapter: UserAdapter
    private val userList = mutableListOf<User>()
    private lateinit var db: FirebaseFirestore
    private lateinit var firebaseAuth: FirebaseAuth

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_user_list)

        db = FirebaseFirestore.getInstance()
        firebaseAuth = FirebaseAuth.getInstance()

        val toolbar = findViewById<Toolbar>(R.id.toolbar)
        setSupportActionBar(toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = "Tin nhắn"
        toolbar.setNavigationOnClickListener { finish() }

        userRecyclerView = findViewById(R.id.user_recycler_view)
        userAdapter = UserAdapter(userList) { user ->
            val intent = Intent(this, ChatActivity::class.java)
            intent.putExtra("receiverId", user.uid)
            intent.putExtra("receiverName", user.name)
            if (user.status == "group") {
                intent.putExtra("isGroupChat", true)
                intent.putExtra("groupName", user.name)
            }
            startActivity(intent)
        }

        userRecyclerView.layoutManager = LinearLayoutManager(this)
        userRecyclerView.adapter = userAdapter

        loadChatList()
    }

    private fun loadChatList() {
        val currentUserId = firebaseAuth.currentUser?.uid ?: return
        
        userList.clear()

        // 1. Lấy thông tin bản thân và bạn bè
        db.collection("users").document(currentUserId).get().addOnSuccessListener { currentUserDoc ->
            val friendIds = currentUserDoc.get("friends") as? List<String> ?: emptyList()
            
            // 2. Lấy danh sách các nhóm chat khóa học (nếu đã đăng ký học hoặc là gia sư dạy)
            db.collection("courses").get().addOnSuccessListener { coursesResult ->
                for (doc in coursesResult) {
                    val studentIds = doc.get("studentIds") as? List<String> ?: emptyList()
                    val tutorId = doc.getString("tutorId") ?: ""
                    val title = doc.getString("title") ?: "Nhóm chat"
                    
                    if (studentIds.contains(currentUserId) || tutorId == currentUserId) {
                        // Giả lập nhóm chat thành một đối tượng User để hiển thị trong list
                        val groupAsUser = User(
                            uid = doc.id,
                            name = "[Nhóm] $title",
                            role = "Khóa học",
                            status = "group" // Để adapter biết đây là nhóm
                        )
                        userList.add(groupAsUser)
                    }
                }

                // 3. Lấy các cá nhân đã từng chat (Private Chat)
                db.collection("chats").get().addOnSuccessListener { chatsResult ->
                    val chattedWithIds = mutableSetOf<String>()
                    for (chatDoc in chatsResult) {
                        if (chatDoc.id.contains(currentUserId)) {
                            val ids = chatDoc.id.split("_")
                            val otherId = ids.find { it != currentUserId }
                            if (otherId != null) chattedWithIds.add(otherId)
                        }
                    }

                    val allUserIds = (friendIds + chattedWithIds).distinct()
                    
                    if (allUserIds.isNotEmpty()) {
                        db.collection("users").whereIn("userId", allUserIds).get().addOnSuccessListener { usersResult ->
                            for (userDoc in usersResult) {
                                val user = userDoc.toObject(User::class.java)
                                if (!friendIds.contains(user.uid)) {
                                    user.role = "Người lạ"
                                }
                                userList.add(user)
                            }
                            // Sắp xếp: Nhóm chat lên đầu, sau đó đến người dùng
                            userList.sortWith(compareByDescending<User> { it.status == "group" }.thenBy { it.role == "Người lạ" })
                            userAdapter.notifyDataSetChanged()
                        }
                    } else {
                        userAdapter.notifyDataSetChanged()
                    }
                }
            }
        }
    }
}
