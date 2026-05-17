package com.example.myapplication

import android.os.Bundle
import android.view.View
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.myapplication.model.Post
import com.google.firebase.Timestamp
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query

class ManagePostsActivity : AppCompatActivity() {

    private lateinit var db: FirebaseFirestore
    private lateinit var adapter: AdminPostAdapter
    private val postList = mutableListOf<Post>()
    private lateinit var tvEmpty: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_manage_posts)

        db = FirebaseFirestore.getInstance()

        val btnBack = findViewById<ImageView>(R.id.btn_back)
        val rvPosts = findViewById<RecyclerView>(R.id.rv_posts)
        tvEmpty = findViewById(R.id.tv_empty)

        btnBack.setOnClickListener { finish() }

        adapter = AdminPostAdapter(postList) { post ->
            // Delete post
            deletePost(post)
        }

        rvPosts.layoutManager = LinearLayoutManager(this)
        rvPosts.adapter = adapter

        loadPosts()
    }

    private fun loadPosts() {
        // Assuming collection name is 'posts' based on common practice. 
        // If it was 'forum_posts', change it here.
        // Using Query.Direction.DESCENDING to show newest posts first
        db.collection("posts")
            .orderBy("timestamp", Query.Direction.DESCENDING)
            .get()
            .addOnSuccessListener { result ->
                postList.clear()
                for (document in result) {
                    try {
                        // Manually mapping to handle potential nulls or type mismatches safely
                        val id = document.id
                        val userId = document.getString("userId") ?: ""
                        val userName = document.getString("userName") ?: "Unknown"
                        val userAvatar = document.getString("userAvatar")
                        val content = document.getString("content") ?: ""
                        val imageUrl = document.getString("imageUrl")
                        val timestamp = document.getTimestamp("timestamp")
                        val likeCount = document.getLong("likeCount")?.toInt() ?: 0
                        val commentCount = document.getLong("commentCount")?.toInt() ?: 0
                        val likedBy = document.get("likedBy") as? List<String> ?: listOf()

                        val post = Post(
                            id = id,
                            userId = userId,
                            userName = userName,
                            userAvatar = userAvatar,
                            content = content,
                            imageUrl = imageUrl,
                            timestamp = timestamp,
                            likeCount = likeCount,
                            commentCount = commentCount,
                            likedBy = likedBy
                        )
                        postList.add(post)
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                }
                
                if (postList.isEmpty()) {
                    tvEmpty.visibility = View.VISIBLE
                    tvEmpty.text = "Không có bài đăng nào."
                } else {
                    tvEmpty.visibility = View.GONE
                }
                adapter.notifyDataSetChanged()
            }
            .addOnFailureListener { e ->
                Toast.makeText(this, "Lỗi khi tải bài viết: ${e.message}", Toast.LENGTH_SHORT).show()
                // Fallback: try without ordering if index is missing
                loadPostsNoOrder()
            }
    }

    private fun loadPostsNoOrder() {
        db.collection("posts")
            .get()
            .addOnSuccessListener { result ->
                postList.clear()
                for (document in result) {
                     try {
                        val post = document.toObject(Post::class.java).copy(id = document.id)
                        postList.add(post)
                    } catch (e: Exception) {
                        // Manual mapping fallback
                         val id = document.id
                        val userId = document.getString("userId") ?: ""
                        val userName = document.getString("userName") ?: "Unknown"
                        val content = document.getString("content") ?: ""
                        val timestamp = document.getTimestamp("timestamp")
                        
                        val post = Post(id = id, userId = userId, userName = userName, content = content, timestamp = timestamp)
                        postList.add(post)
                    }
                }
                adapter.notifyDataSetChanged()
            }
    }

    private fun deletePost(post: Post) {
        AlertDialog.Builder(this)
            .setTitle("Xác nhận xóa")
            .setMessage("Bạn có chắc chắn muốn xóa bài viết này của '${post.userName}' không?")
            .setPositiveButton("Xóa") { _, _ ->
                db.collection("posts").document(post.id)
                    .delete()
                    .addOnSuccessListener {
                        Toast.makeText(this, "Đã xóa bài viết", Toast.LENGTH_SHORT).show()
                        loadPosts() // Reload list
                    }
                    .addOnFailureListener { e ->
                        Toast.makeText(this, "Lỗi khi xóa: ${e.message}", Toast.LENGTH_SHORT).show()
                    }
            }
            .setNegativeButton("Hủy", null)
            .show()
    }
}