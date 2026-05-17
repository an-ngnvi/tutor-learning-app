package com.example.myapplication

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.myapplication.model.Course
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class CreateCourseActivity : AppCompatActivity() {

    private lateinit var db: FirebaseFirestore
    private lateinit var auth: FirebaseAuth

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_create_course)

        db = FirebaseFirestore.getInstance()
        auth = FirebaseAuth.getInstance()

        val toolbar = findViewById<androidx.appcompat.widget.Toolbar>(R.id.toolbar)
        setSupportActionBar(toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        toolbar.setNavigationOnClickListener { finish() }

        val etTitle = findViewById<EditText>(R.id.et_course_title)
        val etSchedule = findViewById<EditText>(R.id.et_course_schedule)
        val etPrice = findViewById<EditText>(R.id.et_course_price)
        val etDesc = findViewById<EditText>(R.id.et_course_description)
        val btnSave = findViewById<Button>(R.id.btn_save_course)

        btnSave.setOnClickListener {
            val title = etTitle.text.toString().trim()
            val schedule = etSchedule.text.toString().trim()
            val priceStr = etPrice.text.toString().trim()
            val desc = etDesc.text.toString().trim()
            val tutorId = auth.currentUser?.uid ?: return@setOnClickListener

            if (title.isEmpty() || schedule.isEmpty() || priceStr.isEmpty()) {
                Toast.makeText(this, "Vui lòng nhập đầy đủ thông tin", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val price = priceStr.toLong()
            val courseId = db.collection("courses").document().id
            // Thêm lịch học vào mô tả hoặc lưu trường riêng tùy bạn, ở đây tôi gộp vào object Course
            val course = hashMapOf(
                "id" to courseId,
                "tutorId" to tutorId,
                "title" to title,
                "schedule" to schedule,
                "price" to price,
                "description" to desc,
                "studentIds" to emptyList<String>()
            )

            db.collection("courses").document(courseId).set(course)
                .addOnSuccessListener {
                    Toast.makeText(this, "Đã đăng khóa học thành công!", Toast.LENGTH_SHORT).show()
                    finish()
                }
                .addOnFailureListener {
                    Toast.makeText(this, "Lỗi khi đăng khóa học", Toast.LENGTH_SHORT).show()
                }
        }
    }
}
