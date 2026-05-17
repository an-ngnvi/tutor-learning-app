package com.example.myapplication

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.myapplication.adapter.CourseAdapter
import com.example.myapplication.model.Course
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class TutorCoursesActivity : AppCompatActivity() {

    private lateinit var db: FirebaseFirestore
    private lateinit var auth: FirebaseAuth
    private lateinit var adapter: CourseAdapter
    private val courseList = mutableListOf<Course>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_tutor_courses)

        db = FirebaseFirestore.getInstance()
        auth = FirebaseAuth.getInstance()

        setupToolbar()
        setupRecyclerView()
        setupFab()
        loadTutorCourses()
    }

    private fun setupToolbar() {
        val toolbar = findViewById<androidx.appcompat.widget.Toolbar>(R.id.toolbar)
        setSupportActionBar(toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        toolbar.setNavigationOnClickListener { finish() }
    }

    private fun setupRecyclerView() {
        val rv = findViewById<RecyclerView>(R.id.rv_tutor_courses)
        // Lưu ý: CourseAdapter sẽ xử lý việc xóa và chuyển đến trang sửa
        adapter = CourseAdapter(courseList)
        rv.layoutManager = LinearLayoutManager(this)
        rv.adapter = adapter
    }

    private fun setupFab() {
        findViewById<FloatingActionButton>(R.id.fab_add_course).setOnClickListener {
            // Mở trang tạo khóa học
            val intent = Intent(this, CreateCourseActivity::class.java)
            startActivity(intent)
        }
    }

    private fun loadTutorCourses() {
        val currentUserId = auth.currentUser?.uid ?: return
        db.collection("courses")
            .whereEqualTo("tutorId", currentUserId)
            .addSnapshotListener { snapshots, _ ->
                courseList.clear()
                snapshots?.forEach { doc ->
                    val course = doc.toObject(Course::class.java).copy(id = doc.id)
                    courseList.add(course)
                }
                adapter.notifyDataSetChanged()
            }
    }
}
