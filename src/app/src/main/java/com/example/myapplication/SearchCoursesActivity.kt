package com.example.myapplication

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.SearchView
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.myapplication.adapter.CourseAdapter // Dùng Adapter mới
import com.example.myapplication.model.Course
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import java.util.Locale

class SearchCoursesActivity : AppCompatActivity() {

    private lateinit var db: FirebaseFirestore
    private lateinit var auth: FirebaseAuth

    // Dùng CourseAdapter mới
    private lateinit var courseAdapter: CourseAdapter

    // 1. List hiển thị lên màn hình (được truyền vào Adapter)
    private val displayList = mutableListOf<Course>()

    // 2. List gốc chứa tất cả dữ liệu (dùng để backup khi tìm kiếm)
    private val allCoursesList = mutableListOf<Course>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_search_courses)

        db = FirebaseFirestore.getInstance()
        auth = FirebaseAuth.getInstance()

        val toolbar = findViewById<androidx.appcompat.widget.Toolbar>(R.id.toolbar)
        setSupportActionBar(toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = "Khám phá khóa học"
        toolbar.setNavigationOnClickListener { finish() }

        val rvCourses = findViewById<RecyclerView>(R.id.rv_all_courses)

        // --- KHỞI TẠO ADAPTER MỚI ---
        // Truyền false để báo hiệu đây là màn hình Tìm kiếm (không phải My Course)
        courseAdapter = CourseAdapter(displayList, isMyCourse = false)

        rvCourses.layoutManager = LinearLayoutManager(this)
        rvCourses.adapter = courseAdapter

        val searchView = findViewById<SearchView>(R.id.search_view_course)
        searchView.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String?): Boolean = false

            override fun onQueryTextChange(newText: String?): Boolean {
                // Gọi hàm filter tự viết ở dưới
                filterCourses(newText)
                return true
            }
        })

        loadAllCourses()
    }

    private fun loadAllCourses() {
        db.collection("courses").addSnapshotListener { snapshots, error ->
            if (error != null) return@addSnapshotListener

            allCoursesList.clear() // Xóa list gốc
            displayList.clear()    // Xóa list hiển thị

            snapshots?.forEach { doc ->
                val course = doc.toObject(Course::class.java)
                // Quan trọng: Gán ID từ document ID vì toObject không tự map
                course.id = doc.id

                allCoursesList.add(course)
                displayList.add(course) // Ban đầu hiển thị tất cả
            }
            courseAdapter.notifyDataSetChanged()
        }
    }

    // Hàm xử lý tìm kiếm ngay tại Activity
    private fun filterCourses(query: String?) {
        val searchText = query?.lowercase(Locale.getDefault()) ?: ""

        displayList.clear() // Xóa dữ liệu đang hiển thị

        if (searchText.isEmpty()) {
            // Nếu không nhập gì -> Hiển thị lại toàn bộ từ list gốc
            displayList.addAll(allCoursesList)
        } else {
            // Nếu có nhập -> Lọc từ list gốc
            for (item in allCoursesList) {
                if (item.title.lowercase(Locale.getDefault()).contains(searchText)) {
                    displayList.add(item)
                }
            }
        }
        // Cập nhật giao diện
        courseAdapter.notifyDataSetChanged()
    }

    // Đã XÓA hàm handleRegistration vì Adapter mới đã tự xử lý rồi
}