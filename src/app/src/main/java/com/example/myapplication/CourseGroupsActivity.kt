package com.example.myapplication

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.myapplication.adapter.CourseGroupAdapter
import com.example.myapplication.model.Course
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class CourseGroupsActivity : AppCompatActivity() {

    private lateinit var db: FirebaseFirestore
    private lateinit var auth: FirebaseAuth
    private lateinit var adapter: CourseGroupAdapter
    private val groups = mutableListOf<Course>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_course_groups)

        db = FirebaseFirestore.getInstance()
        auth = FirebaseAuth.getInstance()

        setupToolbar()
        setupRecyclerView()
        loadGroups()
    }

    private fun setupToolbar() {
        val toolbar = findViewById<androidx.appcompat.widget.Toolbar>(R.id.toolbar)
        setSupportActionBar(toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        toolbar.setNavigationOnClickListener { finish() }
    }

    private fun setupRecyclerView() {
        val rv = findViewById<RecyclerView>(R.id.rv_course_groups)
        adapter = CourseGroupAdapter(groups) { course ->
            openGroupChat(course)
        }
        rv.layoutManager = LinearLayoutManager(this)
        rv.adapter = adapter
    }

    private fun loadGroups() {
        val userId = auth.currentUser?.uid ?: return
        
        // Truy vấn các khóa học:
        // 1. Nếu là gia sư: Lấy khóa học mình tạo
        // 2. Nếu là học sinh: Lấy khóa học mình đã đăng ký
        db.collection("courses")
            .addSnapshotListener { snapshots, error ->
                if (error != null) return@addSnapshotListener
                
                groups.clear()
                snapshots?.forEach { doc ->
                    val course = doc.toObject(Course::class.java).copy(id = doc.id)
                    if (course.tutorId == userId || course.studentIds.contains(userId)) {
                        groups.add(course)
                    }
                }
                adapter.notifyDataSetChanged()
            }
    }

    private fun openGroupChat(course: Course) {
        // Mở ChatActivity với ID của khóa học để làm phòng chat nhóm
        val intent = Intent(this, ChatActivity::class.java)
        intent.putExtra("receiverId", course.id) // Dùng courseId làm ID phòng chat nhóm
        intent.putExtra("isGroupChat", true)
        intent.putExtra("groupName", course.title)
        startActivity(intent)
    }
}
