package com.example.myapplication

import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import androidx.lifecycle.lifecycleScope
import com.bumptech.glide.Glide
import com.example.myapplication.model.Post
import com.google.android.material.imageview.ShapeableImageView
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.launch
import java.util.UUID

class CreatePostActivity : AppCompatActivity() {

    private lateinit var firebaseAuth: FirebaseAuth
    private lateinit var db: FirebaseFirestore

    private lateinit var etPostContent: EditText
    private lateinit var imgSelectedImage: ImageView
    private lateinit var btnRemoveImage: ImageButton
    private lateinit var imgUserAvatar: ShapeableImageView
    private lateinit var tvUserName: TextView
    private lateinit var btnPost: Button

    private var selectedImageUri: Uri? = null
    private var editingPostId: String? = null
    private var existingImageUrl: String? = null

    private val pickImage = registerForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        uri?.let {
            selectedImageUri = it
            existingImageUrl = null
            imgSelectedImage.visibility = View.VISIBLE
            btnRemoveImage.visibility = View.VISIBLE
            Glide.with(this).load(it).into(imgSelectedImage)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_create_post)

        firebaseAuth = FirebaseAuth.getInstance()
        db = FirebaseFirestore.getInstance()

        val toolbar = findViewById<Toolbar>(R.id.toolbar)
        setSupportActionBar(toolbar)
        supportActionBar?.setDisplayShowTitleEnabled(true) // Cho phép hiển thị title mặc định của toolbar
        toolbar.setNavigationOnClickListener { finish() }

        etPostContent = findViewById(R.id.et_post_content)
        imgSelectedImage = findViewById(R.id.img_selected_image)
        btnRemoveImage = findViewById(R.id.btn_remove_image)
        imgUserAvatar = findViewById(R.id.img_user_avatar)
        tvUserName = findViewById(R.id.tv_user_name)
        btnPost = findViewById(R.id.btn_post)
        val btnSelectImage = findViewById<LinearLayout>(R.id.btn_select_image)

        editingPostId = intent.getStringExtra("POST_ID")
        if (editingPostId != null) {
            supportActionBar?.title = "Chỉnh sửa bài đăng"
            btnPost.text = "CẬP NHẬT"
            loadPostData(editingPostId!!)
        } else {
            supportActionBar?.title = "Tạo bài viết"
            loadUserData()
        }

        btnSelectImage.setOnClickListener {
            pickImage.launch("image/*")
        }

        btnRemoveImage.setOnClickListener {
            selectedImageUri = null
            existingImageUrl = null
            imgSelectedImage.visibility = View.GONE
            btnRemoveImage.visibility = View.GONE
        }

        btnPost.setOnClickListener {
            uploadPost()
        }
    }

    private fun loadPostData(postId: String) {
        db.collection("posts").document(postId).get().addOnSuccessListener { doc ->
            val post = doc.toObject(Post::class.java)
            if (post != null) {
                etPostContent.setText(post.content)
                tvUserName.text = post.userName
                if (!post.userAvatar.isNullOrEmpty()) {
                    Glide.with(this).load(post.userAvatar).into(imgUserAvatar)
                }
                if (!post.imageUrl.isNullOrEmpty()) {
                    existingImageUrl = post.imageUrl
                    imgSelectedImage.visibility = View.VISIBLE
                    btnRemoveImage.visibility = View.VISIBLE
                    Glide.with(this).load(post.imageUrl).into(imgSelectedImage)
                }
            }
        }
    }

    private fun loadUserData() {
        val userId = firebaseAuth.currentUser?.uid ?: return
        db.collection("users").document(userId).get().addOnSuccessListener { document ->
            if (document != null) {
                tvUserName.text = document.getString("name") ?: "User"
                val avatarUrl = document.getString("avatarUrl")
                if (!avatarUrl.isNullOrEmpty()) {
                    Glide.with(this).load(avatarUrl).into(imgUserAvatar)
                }
            }
        }
    }

    private fun uploadPost() {
        val content = etPostContent.text.toString().trim()
        
        if (content.isEmpty() && selectedImageUri == null && existingImageUrl == null) {
            Toast.makeText(this, "Vui lòng nhập nội dung hoặc chọn ảnh", Toast.LENGTH_SHORT).show()
            return
        }

        btnPost.isEnabled = false

        if (selectedImageUri != null) {
            lifecycleScope.launch {
                try {
                    val imageBytes = contentResolver.openInputStream(selectedImageUri!!)?.readBytes()
                    if (imageBytes != null) {
                        val fileName = "posts/${UUID.randomUUID()}.jpg"
                        val imageUrl = SupabaseClient.uploadImage("image", fileName, imageBytes)
                        if (imageUrl != null) {
                            saveToFirestore(content, imageUrl)
                        } else {
                            btnPost.isEnabled = true
                            Toast.makeText(this@CreatePostActivity, "Lỗi tải ảnh lên", Toast.LENGTH_SHORT).show()
                        }
                    }
                } catch (e: Exception) {
                    btnPost.isEnabled = true
                    Toast.makeText(this@CreatePostActivity, "Lỗi: ${e.message}", Toast.LENGTH_SHORT).show()
                }
            }
        } else {
            saveToFirestore(content, existingImageUrl)
        }
    }

    private fun saveToFirestore(content: String, imageUrl: String?) {
        val userId = firebaseAuth.currentUser?.uid ?: return
        val postId = editingPostId ?: db.collection("posts").document().id
        
        db.collection("users").document(userId).get().addOnSuccessListener { userDoc ->
            val userName = userDoc.getString("name") ?: "User"
            val userAvatar = userDoc.getString("avatarUrl")

            if (editingPostId != null) {
                // Logic cập nhật
                val updates = hashMapOf<String, Any?>(
                    "content" to content,
                    "imageUrl" to imageUrl,
                    "userName" to userName,
                    "userAvatar" to userAvatar
                )
                
                db.collection("posts").document(postId).update(updates)
                    .addOnSuccessListener {
                        Toast.makeText(this, "Đã cập nhật", Toast.LENGTH_SHORT).show()
                        finish()
                    }
                    .addOnFailureListener { e ->
                        btnPost.isEnabled = true
                        Toast.makeText(this, "Lỗi cập nhật: ${e.message}", Toast.LENGTH_SHORT).show()
                    }
            } else {
                // Logic tạo mới
                val post = Post(
                    id = postId,
                    userId = userId,
                    userName = userName,
                    userAvatar = userAvatar,
                    content = content,
                    imageUrl = imageUrl,
                    timestamp = Timestamp.now()
                )

                db.collection("posts").document(postId).set(post)
                    .addOnSuccessListener {
                        Toast.makeText(this, "Đã đăng bài", Toast.LENGTH_SHORT).show()
                        finish()
                    }
                    .addOnFailureListener { e ->
                        btnPost.isEnabled = true
                        Toast.makeText(this, "Lỗi đăng bài: ${e.message}", Toast.LENGTH_SHORT).show()
                    }
            }
        }
    }
}
