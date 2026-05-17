package com.example.myapplication

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.myapplication.adapter.CourseAdapter
import com.example.myapplication.model.Course
import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class MyCoursesActivity : AppCompatActivity() {

    private lateinit var db: FirebaseFirestore
    private lateinit var auth: FirebaseAuth
    private lateinit var courseAdapter: CourseAdapter
    private val courseList = mutableListOf<Course>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_my_courses)

        db = FirebaseFirestore.getInstance()
        auth = FirebaseAuth.getInstance()

        // Setup Toolbar
        val toolbar = findViewById<androidx.appcompat.widget.Toolbar>(R.id.toolbar)
        setSupportActionBar(toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = "Khóa học của tôi"
        toolbar.setNavigationOnClickListener { finish() }

        val rvMyCourses = findViewById<RecyclerView>(R.id.rv_my_courses)

        // Truyền true để kích hoạt giao diện "Của tôi" (Hiện tiến độ, Nút vào học)
        courseAdapter = CourseAdapter(courseList, true)

        rvMyCourses.layoutManager = LinearLayoutManager(this)
        rvMyCourses.adapter = courseAdapter

        loadMyCourses()

        // Logic cho nút Tìm khóa học
        findViewById<ExtendedFloatingActionButton>(R.id.fab_explore).setOnClickListener {
            val intent = Intent(this, SearchCoursesActivity::class.java)
            startActivity(intent)
        }
    }

    private fun loadMyCourses() {
        val currentUserId = auth.currentUser?.uid ?: return

        db.collection("courses")
            .whereArrayContains("studentIds", currentUserId)
            .addSnapshotListener { snapshots, error ->
                if (error != null) return@addSnapshotListener

                courseList.clear()
                snapshots?.forEach { doc ->
                    val course = doc.toObject(Course::class.java)
                    // Cần gán ID thủ công vì toObject không tự map ID của document
                    course.id = doc.id
                    courseList.add(course)
                }
                courseAdapter.notifyDataSetChanged()
            }
    }
}