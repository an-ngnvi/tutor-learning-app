package com.example.myapplication

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.PopupMenu
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.myapplication.model.Post
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.android.material.imageview.ShapeableImageView
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.Query

class GroupActivity : BaseActivity() {

    private lateinit var firebaseAuth: FirebaseAuth
    private lateinit var db: FirebaseFirestore
    private lateinit var postAdapter: PostAdapter
    private val posts = mutableListOf<Post>()
    private var postsListener: ListenerRegistration? = null
    private var currentTab = "suggested"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_group)

        firebaseAuth = FirebaseAuth.getInstance()
        db = FirebaseFirestore.getInstance()

        setupRecyclerView()
        setupBottomNavigation()
        loadCurrentUser()
        loadPosts("suggested")

        findViewById<TextView>(R.id.tv_create_post_hint).setOnClickListener {
            startActivity(Intent(this, CreatePostActivity::class.java))
        }

        findViewById<View>(R.id.btn_add_photo).setOnClickListener {
            startActivity(Intent(this, CreatePostActivity::class.java))
        }
    }

    private fun setupRecyclerView() {
        val rvPosts = findViewById<RecyclerView>(R.id.rv_posts)
        postAdapter = PostAdapter(
            posts,
            firebaseAuth.currentUser?.uid ?: "",
            onLikeClick = { post -> handleLike(post) },
            onCommentClick = { post -> openComments(post) },
            onMoreClick = { post, view -> showPostOptions(post, view) },
            onPostClick = { post -> openPostDetails(post) }
        )
        rvPosts.layoutManager = LinearLayoutManager(this)
        rvPosts.adapter = postAdapter
    }

    private fun setupBottomNavigation() {
        val bottomNav = findViewById<BottomNavigationView>(R.id.bottom_navigation)
        bottomNav.setOnItemSelectedListener { item ->
            val selectedType = when (item.itemId) {
                R.id.nav_suggested -> "suggested"
                R.id.nav_friends -> "friends"
                R.id.nav_mine -> "mine"
                else -> "suggested"
            }
            
            if (currentTab != selectedType) {
                currentTab = selectedType
                findViewById<View>(R.id.card_create_post).visibility = 
                    if (selectedType == "friends") View.GONE else View.VISIBLE
                loadPosts(selectedType)
            }
            true
        }
    }

    private fun loadCurrentUser() {
        val userId = firebaseAuth.currentUser?.uid ?: return
        val imgAvatar = findViewById<ShapeableImageView>(R.id.img_current_user_avatar)
        
        db.collection("users").document(userId).get().addOnSuccessListener { document ->
            val avatarUrl = document.getString("avatarUrl")
            if (!avatarUrl.isNullOrEmpty()) {
                Glide.with(this).load(avatarUrl).into(imgAvatar)
            }
        }
    }

    private fun loadPosts(type: String) {
        postsListener?.remove()
        val userId = firebaseAuth.currentUser?.uid ?: return
        
        val collection = db.collection("posts")

        when (type) {
            "mine" -> {
                listenToQuery(collection.whereEqualTo("userId", userId)
                    .orderBy("timestamp", Query.Direction.DESCENDING))
            }
            "friends" -> {
                db.collection("users").document(userId).get().addOnSuccessListener { doc ->
                    val friends = doc.get("friends") as? List<String> ?: emptyList()
                    if (friends.isNotEmpty()) {
                        listenToQuery(collection.whereIn("userId", friends)
                            .orderBy("timestamp", Query.Direction.DESCENDING))
                    } else {
                        posts.clear()
                        postAdapter.updateData(posts)
                    }
                }.addOnFailureListener {
                    Toast.makeText(this, "Không thể tải danh sách bạn bè", Toast.LENGTH_SHORT).show()
                }
            }
            else -> {
                listenToQuery(collection.orderBy("timestamp", Query.Direction.DESCENDING))
            }
        }
    }

    private fun listenToQuery(query: Query) {
        postsListener = query.addSnapshotListener { value, error ->
            if (error != null) {
                Log.e("FirestoreError", "Lỗi tải bài đăng: ${error.message}")
                Toast.makeText(this, "Lỗi tải dữ liệu. Hãy kiểm tra Index Firestore trong Logcat.", Toast.LENGTH_LONG).show()
                return@addSnapshotListener
            }

            posts.clear()
            value?.forEach { doc ->
                val post = doc.toObject(Post::class.java)
                posts.add(post)
            }
            postAdapter.updateData(posts)
        }
    }

    private fun showPostOptions(post: Post, view: View) {
        val popup = PopupMenu(this, view)
        if (post.userId == firebaseAuth.currentUser?.uid) {
            popup.menu.add("Sửa bài đăng")
            popup.menu.add("Xóa bài đăng")
        } else {
            popup.menu.add("Báo cáo")
        }

        popup.setOnMenuItemClickListener { item ->
            when (item.title) {
                "Sửa bài đăng" -> {
                    val intent = Intent(this, CreatePostActivity::class.java)
                    intent.putExtra("POST_ID", post.id)
                    startActivity(intent)
                }
                "Xóa bài đăng" -> confirmDeletePost(post)
                "Báo cáo" -> Toast.makeText(this, "Đã gửi báo cáo", Toast.LENGTH_SHORT).show()
            }
            true
        }
        popup.show()
    }

    private fun confirmDeletePost(post: Post) {
        AlertDialog.Builder(this)
            .setTitle("Xóa bài đăng")
            .setMessage("Bạn có chắc chắn muốn xóa bài đăng này không?")
            .setPositiveButton("Xóa") { _, _ ->
                db.collection("posts").document(post.id).delete()
                    .addOnSuccessListener {
                        Toast.makeText(this, "Đã xóa bài đăng", Toast.LENGTH_SHORT).show()
                    }
            }
            .setNegativeButton("Hủy", null)
            .show()
    }

    private fun handleLike(post: Post) {
        val userId = firebaseAuth.currentUser?.uid ?: return
        val postRef = db.collection("posts").document(post.id)
        
        if (post.likedBy.contains(userId)) {
            postRef.update(
                "likedBy", FieldValue.arrayRemove(userId),
                "likeCount", FieldValue.increment(-1)
            )
        } else {
            postRef.update(
                "likedBy", FieldValue.arrayUnion(userId),
                "likeCount", FieldValue.increment(1)
            )
        }
    }

    private fun openComments(post: Post) {
        val intent = Intent(this, PostCommentsActivity::class.java)
        intent.putExtra("POST_ID", post.id)
        startActivity(intent)
    }

    private fun openPostDetails(post: Post) {
        val intent = Intent(this, PostDetailActivity::class.java)
        intent.putExtra("postId", post.id)
        startActivity(intent)
    }

    override fun onDestroy() {
        super.onDestroy()
        postsListener?.remove()
    }
}
