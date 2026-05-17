package com.example.myapplication

import android.os.Bundle
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.myapplication.adapter.UserAdapter
import com.example.myapplication.model.User
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class RegisteredStudentsActivity : AppCompatActivity() {

    private lateinit var db: FirebaseFirestore
    private lateinit var auth: FirebaseAuth
    private lateinit var studentAdapter: UserAdapter
    private val studentList = mutableListOf<User>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_registered_students)

        db = FirebaseFirestore.getInstance()
        auth = FirebaseAuth.getInstance()

        val toolbar = findViewById<androidx.appcompat.widget.Toolbar>(R.id.toolbar)
        setSupportActionBar(toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = "Học sinh đã đăng ký"
        toolbar.setNavigationOnClickListener { finish() }

        val rvStudents = findViewById<RecyclerView>(R.id.rv_registered_students)
        studentAdapter = UserAdapter(studentList) { student ->
            // Khi nhấn vào học sinh có thể mở trang cá nhân của học sinh hoặc chat
            val intent = android.content.Intent(this, ProfileDetailActivity::class.java)
            intent.putExtra("userId", student.uid)
            startActivity(intent)
        }
        rvStudents.layoutManager = LinearLayoutManager(this)
        rvStudents.adapter = studentAdapter

        loadRegisteredStudents()
    }

    private fun loadRegisteredStudents() {
        val tutorId = auth.currentUser?.uid ?: return
        
        // 1. Tìm tất cả khóa học của gia sư này
        db.collection("courses")
            .whereEqualTo("tutorId", tutorId)
            .get()
            .addOnSuccessListener { courses ->
                val allStudentIds = mutableSetOf<String>()
                for (doc in courses) {
                    val ids = doc.get("studentIds") as? List<String> ?: emptyList()
                    allStudentIds.addAll(ids)
                }

                if (allStudentIds.isEmpty()) return@addOnSuccessListener

                // 2. Lấy thông tin chi tiết của các học sinh đó
                db.collection("users")
                    .get()
                    .addOnSuccessListener { users ->
                        studentList.clear()
                        for (userDoc in users) {
                            val student = userDoc.toObject(User::class.java)
                            if (allStudentIds.contains(student.uid)) {
                                studentList.add(student)
                            }
                        }
                        studentAdapter.notifyDataSetChanged()
                    }
            }
    }
}
