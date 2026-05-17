package com.example.myapplication

import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.widget.EditText
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.widget.Toolbar
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.myapplication.adapter.CommentAdapter
import com.example.myapplication.model.Comment
import com.example.myapplication.model.Post
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query

class PostDetailActivity : AppCompatActivity() {

    private lateinit var postContentTextView: TextView
    private lateinit var postImageView: ImageView
    private lateinit var commentsRecyclerView: RecyclerView
    private lateinit var commentEditText: EditText
    private lateinit var sendCommentButton: ImageButton

    private lateinit var commentAdapter: CommentAdapter
    private val commentList = mutableListOf<Comment>()

    private lateinit var db: FirebaseFirestore
    private lateinit var firebaseAuth: FirebaseAuth

    private var postId: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_post_detail)

        db = FirebaseFirestore.getInstance()
        firebaseAuth = FirebaseAuth.getInstance()

        postId = intent.getStringExtra("postId")

        val toolbar = findViewById<Toolbar>(R.id.toolbar)
        setSupportActionBar(toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        toolbar.setNavigationOnClickListener { finish() }

        postContentTextView = findViewById(R.id.post_content_text_view)
        postImageView = findViewById(R.id.post_image_view)
        commentsRecyclerView = findViewById(R.id.comments_recycler_view)
        commentEditText = findViewById(R.id.comment_edit_text)
        sendCommentButton = findViewById(R.id.send_comment_button)

        commentAdapter = CommentAdapter(commentList)
        commentsRecyclerView.layoutManager = LinearLayoutManager(this)
        commentsRecyclerView.adapter = commentAdapter

        loadPostDetails()
        listenForComments()

        sendCommentButton.setOnClickListener {
            val commentContent = commentEditText.text.toString().trim()
            if (commentContent.isNotEmpty()) {
                addComment(commentContent)
            }
        }
    }

    private fun loadPostDetails() {
        postId?.let {
            db.collection("posts").document(it).get()
                .addOnSuccessListener { document ->
                    if (document != null) {
                        val post = document.toObject(Post::class.java)
                        post?.let {
                            postContentTextView.text = post.content
                            if (!post.imageUrl.isNullOrEmpty()) {
                                Glide.with(this).load(post.imageUrl).into(postImageView)
                            }
                        }
                    }
                }
        }
    }

    private fun listenForComments() {
        postId?.let {
            db.collection("comments")
                .whereEqualTo("postId", it)
                .orderBy("timestamp", Query.Direction.ASCENDING)
                .addSnapshotListener { snapshots, error ->
                    if (error != null) {
                        return@addSnapshotListener
                    }

                    if (snapshots != null) {
                        commentList.clear()
                        for (doc in snapshots.documents) {
                            val comment = doc.toObject(Comment::class.java)
                            comment?.let { commentList.add(it) }
                        }
                        commentAdapter.notifyDataSetChanged()
                    }
                }
        }
    }

    private fun addComment(content: String) {
        val userId = firebaseAuth.currentUser?.uid ?: return
        db.collection("users").document(userId).get().addOnSuccessListener { userDoc ->
            val userName = userDoc.getString("name") ?: "User"
            val userAvatar = userDoc.getString("avatarUrl")

            val commentId = db.collection("comments").document().id
            val comment = Comment(
                id = commentId,
                postId = postId!!,
                userId = userId,
                userName = userName,
                userAvatar = userAvatar,
                content = content
            )

            db.collection("comments").document(commentId).set(comment)
                .addOnSuccessListener {
                    commentEditText.text.clear()
                }
        }
    }
}
