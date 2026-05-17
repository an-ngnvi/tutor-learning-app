package com.example.myapplication

import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Bundle
import android.util.Base64
import android.view.LayoutInflater
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.myapplication.adapter.CourseAdapter
import com.example.myapplication.model.Course
import com.example.myapplication.model.User
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import java.io.ByteArrayOutputStream

class ProfileDetailActivity : AppCompatActivity() {

    private lateinit var db: FirebaseFirestore
    private lateinit var auth: FirebaseAuth
    private var targetUserId: String? = null
    private var isOwnProfile: Boolean = false
    private var isFollowing: Boolean = false

    private lateinit var imgCover: ImageView
    private lateinit var imgAvatar: ImageView
    private lateinit var imgCert: ImageView
    private lateinit var tvName: TextView
    private lateinit var tvBio: TextView
    private lateinit var tvFollowerCount: TextView
    private lateinit var btnFollow: Button
    private lateinit var btnMessage: Button
    private lateinit var rvCourses: RecyclerView
    private val courseList = mutableListOf<Course>()
    private lateinit var courseAdapter: CourseAdapter

    private enum class ImageType { AVATAR, COVER, CERT }
    private var currentPickType = ImageType.AVATAR
    
    private val pickImage = registerForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        uri?.let { uploadImage(it) }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_profile_detail)

        db = FirebaseFirestore.getInstance()
        auth = FirebaseAuth.getInstance()
        targetUserId = intent.getStringExtra("userId") ?: auth.currentUser?.uid
        isOwnProfile = targetUserId == auth.currentUser?.uid

        initViews()
        loadUserData()

        if (isOwnProfile) {
            setupOwnProfileActions()
        } else {
            setupOtherProfileActions()
        }
    }

    private fun initViews() {
        imgCover = findViewById(R.id.img_cover)
        imgAvatar = findViewById(R.id.img_profile_avatar)
        imgCert = findViewById(R.id.img_certification)
        tvName = findViewById(R.id.tv_profile_name)
        tvBio = findViewById(R.id.tv_bio)
        tvFollowerCount = findViewById(R.id.tv_follower_count)
        btnFollow = findViewById(R.id.btn_friend_action)
        btnMessage = findViewById(R.id.btn_message_action)
        rvCourses = findViewById(R.id.rv_courses)
        
        courseAdapter = CourseAdapter(courseList)
        rvCourses.layoutManager = LinearLayoutManager(this)
        rvCourses.adapter = courseAdapter
    }

    private fun loadUserData() {
        val currentUserId = auth.currentUser?.uid ?: return
        targetUserId?.let { id ->
            db.collection("users").document(id).addSnapshotListener { doc, _ ->
                val user = doc?.toObject(User::class.java)
                user?.let {
                    tvName.text = it.name
                    tvBio.text = it.bio
                    
                    // Hiển thị số lượng follower
                    val count = it.followers.size
                    tvFollowerCount.text = "$count người theo dõi"
                    
                    // Cập nhật trạng thái nút theo dõi
                    if (!isOwnProfile) {
                        isFollowing = it.followers.contains(currentUserId)
                        updateFollowButtonUI()
                    }

                    if (!it.avatarBase64.isNullOrEmpty()) {
                        val bytes = Base64.decode(it.avatarBase64, Base64.DEFAULT)
                        Glide.with(this).load(bytes).into(imgAvatar)
                    }
                    
                    if (!it.coverBase64.isNullOrEmpty()) {
                        val bytes = Base64.decode(it.coverBase64, Base64.DEFAULT)
                        Glide.with(this).load(bytes).into(imgCover)
                    }

                    if (it.role == "tutor") {
                        val layoutCert = findViewById<View>(R.id.layout_certification)
                        layoutCert.visibility = if (isOwnProfile || !it.certificationBase64.isNullOrEmpty()) View.VISIBLE else View.GONE
                        
                        if (!it.certificationBase64.isNullOrEmpty()) {
                            val bytes = Base64.decode(it.certificationBase64, Base64.DEFAULT)
                            Glide.with(this).load(bytes).into(imgCert)
                        }
                        
                        findViewById<TextView>(R.id.tv_section_title).apply {
                            visibility = View.VISIBLE
                            text = "Khóa học của gia sư"
                        }
                        loadTutorCourses(it.uid)
                    }
                }
            }
        }
    }

    private fun updateFollowButtonUI() {
        if (isFollowing) {
            btnFollow.text = "Đang theo dõi"
            btnFollow.setBackgroundTintList(android.content.res.ColorStateList.valueOf(android.graphics.Color.parseColor("#E4E6EB")))
            btnFollow.setTextColor(android.graphics.Color.BLACK)
        } else {
            btnFollow.text = "Theo dõi"
            btnFollow.setBackgroundTintList(android.content.res.ColorStateList.valueOf(android.graphics.Color.parseColor("#3A5946")))
            btnFollow.setTextColor(android.graphics.Color.WHITE)
        }
    }

    private fun loadTutorCourses(tutorId: String) {
        db.collection("courses").whereEqualTo("tutorId", tutorId).addSnapshotListener { snapshots, _ ->
            courseList.clear()
            snapshots?.forEach { doc -> courseList.add(doc.toObject(Course::class.java)) }
            courseAdapter.notifyDataSetChanged()
        }
    }

    private fun setupOwnProfileActions() {
        findViewById<View>(R.id.btn_change_cover).visibility = View.VISIBLE
        findViewById<View>(R.id.btn_change_avatar).visibility = View.VISIBLE
        findViewById<View>(R.id.btn_upload_cert).visibility = View.VISIBLE
        btnMessage.visibility = View.GONE
        btnFollow.text = "Chỉnh sửa hồ sơ"
        btnFollow.setOnClickListener { showEditProfileDialog() }
        
        findViewById<View>(R.id.btn_change_cover).setOnClickListener { currentPickType = ImageType.COVER; pickImage.launch("image/*") }
        findViewById<View>(R.id.btn_change_avatar).setOnClickListener { currentPickType = ImageType.AVATAR; pickImage.launch("image/*") }
        findViewById<View>(R.id.btn_upload_cert).setOnClickListener { currentPickType = ImageType.CERT; pickImage.launch("image/*") }
    }

    private fun showEditProfileDialog() {
        val dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_edit_profile, null)
        val etName = dialogView.findViewById<EditText>(R.id.et_edit_name)
        val etBio = dialogView.findViewById<EditText>(R.id.et_edit_bio)
        etName.setText(tvName.text); etBio.setText(tvBio.text)

        AlertDialog.Builder(this).setTitle("Chỉnh sửa hồ sơ").setView(dialogView)
            .setPositiveButton("Lưu") { _, _ ->
                val newName = etName.text.toString().trim(); val newBio = etBio.text.toString().trim()
                if (newName.isNotEmpty()) {
                    db.collection("users").document(auth.currentUser!!.uid).update("name", newName, "bio", newBio)
                }
            }.setNegativeButton("Hủy", null).show()
    }

    private fun setupOtherProfileActions() {
        btnMessage.visibility = View.VISIBLE
        btnMessage.setOnClickListener {
            val intent = Intent(this, ChatActivity::class.java)
            intent.putExtra("receiverId", targetUserId)
            startActivity(intent)
        }
        
        btnFollow.setOnClickListener {
            toggleFollow()
        }
    }

    private fun toggleFollow() {
        val currentUserId = auth.currentUser?.uid ?: return
        val targetId = targetUserId ?: return
        val targetRef = db.collection("users").document(targetId)

        if (isFollowing) {
            // Hủy theo dõi
            targetRef.update("followers", FieldValue.arrayRemove(currentUserId))
                .addOnSuccessListener { 
                    isFollowing = false
                    updateFollowButtonUI()
                    Toast.makeText(this, "Đã bỏ theo dõi", Toast.LENGTH_SHORT).show()
                }
        } else {
            // Theo dõi
            targetRef.update("followers", FieldValue.arrayUnion(currentUserId))
                .addOnSuccessListener { 
                    isFollowing = true
                    updateFollowButtonUI()
                    Toast.makeText(this, "Đã theo dõi gia sư", Toast.LENGTH_SHORT).show()
                }
        }
    }

    private fun uploadImage(uri: Uri) {
        val inputStream = contentResolver.openInputStream(uri)
        val bitmap = BitmapFactory.decodeStream(inputStream)
        val baos = ByteArrayOutputStream()
        bitmap.compress(Bitmap.CompressFormat.JPEG, 60, baos)
        val base64 = Base64.encodeToString(baos.toByteArray(), Base64.DEFAULT)
        val field = when(currentPickType) { ImageType.AVATAR -> "avatarBase64"; ImageType.COVER -> "coverBase64"; ImageType.CERT -> "certificationBase64" }
        db.collection("users").document(auth.currentUser!!.uid).update(field, base64)
    }
}
