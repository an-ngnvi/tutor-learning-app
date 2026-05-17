package com.example.myapplication

import android.os.Bundle
import android.widget.EditText
import android.widget.ImageButton
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.myapplication.model.Comment
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query

class PostCommentsActivity : AppCompatActivity() {
    private lateinit var db: FirebaseFirestore
    private lateinit var auth: FirebaseAuth
    private lateinit var commentAdapter: CommentAdapter
    private val comments = mutableListOf<Comment>()
    private var postId: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_post_comments)

        // Setup Toolbar
        val toolbar = findViewById<androidx.appcompat.widget.Toolbar>(R.id.toolbar)
        setSupportActionBar(toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        toolbar.setNavigationOnClickListener { onBackPressed() }

        postId = intent.getStringExtra("POST_ID")
        db = FirebaseFirestore.getInstance()
        auth = FirebaseAuth.getInstance()

        val rvComments = findViewById<RecyclerView>(R.id.rv_comments)
        commentAdapter = CommentAdapter(comments)
        rvComments.layoutManager = LinearLayoutManager(this)
        rvComments.adapter = commentAdapter

        loadComments()

        findViewById<ImageButton>(R.id.btn_send_comment).setOnClickListener {
            val etComment = findViewById<EditText>(R.id.et_comment)
            val content = etComment.text.toString().trim()
            if (content.isNotEmpty()) {
                sendComment(content)
            }
        }
    }

    private fun loadComments() {
        postId?.let { id ->
            db.collection("posts").document(id).collection("comments")
                .addSnapshotListener { value, _ ->
                    comments.clear()
                    value?.forEach { doc ->
                        val comment = doc.toObject(Comment::class.java)
                        comments.add(comment)
                    }
                    commentAdapter.updateData(comments)
                }
        }
    }

    private fun sendComment(content: String) {
        val userId = auth.currentUser?.uid ?: return
        postId?.let { id ->
            db.collection("users").document(userId).get().addOnSuccessListener { userDoc ->
                val userName = userDoc.getString("name") ?: "User"
                val userAvatar = userDoc.getString("avatarBase64")
                val role = userDoc.getString("role") ?: "student"
                val isTutor = (role == "tutor")
                
                val commentId = db.collection("posts").document(id).collection("comments").document().id
                val comment = Comment(
                    id = commentId,
                    postId = id,
                    userId = userId,
                    userName = userName,
                    userAvatar = userAvatar,
                    content = content,
                    timestamp = Timestamp.now(),
                    isTutor = isTutor
                )

                db.collection("posts").document(id).collection("comments").document(commentId).set(comment)
                    .addOnSuccessListener {
                        findViewById<EditText>(R.id.et_comment).setText("")
                        db.collection("posts").document(id).update("commentCount", FieldValue.increment(1))
                    }
                    .addOnFailureListener {
                        Toast.makeText(this, "Không thể gửi bình luận", Toast.LENGTH_SHORT).show()
                    }
            }
        }
    }
}
