package com.example.myapplication

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.firestore.FirebaseFirestore

class ManageLessonsActivity : AppCompatActivity() {

    private lateinit var db: FirebaseFirestore
    private lateinit var adapter: ManageLessonAdapter
    private val lessonList = mutableListOf<LessonItem>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_manage_lessons)

        db = FirebaseFirestore.getInstance()

        val btnBack = findViewById<ImageView>(R.id.btn_back)
        val btnAddLesson = findViewById<ImageView>(R.id.btn_add_lesson)
        val rvLessons = findViewById<RecyclerView>(R.id.rv_lessons)

        btnBack.setOnClickListener {
            finish()
        }

        // Hiện hộp thoại thêm bài học
        btnAddLesson.setOnClickListener {
            showAddLessonDialog()
        }

        adapter = ManageLessonAdapter(lessonList, 
            onEditClick = { lesson -> 
                showEditLessonDialog(lesson)
            },
            onDeleteClick = { lesson ->
                showDeleteConfirmation(lesson)
            }
        )
        rvLessons.layoutManager = LinearLayoutManager(this)
        rvLessons.adapter = adapter

        loadLessons()
    }

    private fun showAddLessonDialog() {
        val builder = AlertDialog.Builder(this)
        builder.setTitle("Thêm bài học mới")

        // Tạo layout cho dialog
        val view = layoutInflater.inflate(R.layout.dialog_add_lesson, null)
        val etTitle = view.findViewById<EditText>(R.id.et_lesson_title_input)
        val etDesc = view.findViewById<EditText>(R.id.et_lesson_desc_input)

        builder.setView(view)

        builder.setPositiveButton("Thêm") { _, _ ->
            val title = etTitle.text.toString().trim()
            val desc = etDesc.text.toString().trim()

            if (title.isNotEmpty()) {
                addNewLesson(title, desc)
            } else {
                Toast.makeText(this, "Tiêu đề không được để trống", Toast.LENGTH_SHORT).show()
            }
        }
        builder.setNegativeButton("Hủy", null)
        builder.show()
    }

    private fun showEditLessonDialog(lesson: LessonItem) {
        val builder = AlertDialog.Builder(this)
        builder.setTitle("Sửa bài học")

        val view = layoutInflater.inflate(R.layout.dialog_add_lesson, null)
        val etTitle = view.findViewById<EditText>(R.id.et_lesson_title_input)
        val etDesc = view.findViewById<EditText>(R.id.et_lesson_desc_input)

        etTitle.setText(lesson.title)
        etDesc.setText(lesson.description)

        builder.setView(view)

        builder.setPositiveButton("Lưu") { _, _ ->
            val newTitle = etTitle.text.toString().trim()
            val newDesc = etDesc.text.toString().trim()

            if (newTitle.isNotEmpty()) {
                updateLesson(lesson.id, newTitle, newDesc)
            } else {
                Toast.makeText(this, "Tiêu đề không được để trống", Toast.LENGTH_SHORT).show()
            }
        }
        builder.setNegativeButton("Hủy", null)
        builder.show()
    }

    private fun addNewLesson(title: String, description: String) {
        val newLesson = hashMapOf(
            "title" to title,
            "description" to description
        )

        db.collection("lessons")
            .add(newLesson)
            .addOnSuccessListener { documentReference ->
                Toast.makeText(this, "Thêm bài học thành công!", Toast.LENGTH_SHORT).show()
                loadLessons() // Tải lại danh sách
            }
            .addOnFailureListener { e ->
                Toast.makeText(this, "Lỗi khi thêm: ${e.message}", Toast.LENGTH_SHORT).show()
            }
    }

    private fun updateLesson(id: String, title: String, description: String) {
        db.collection("lessons").document(id)
            .update(mapOf("title" to title, "description" to description))
            .addOnSuccessListener {
                Toast.makeText(this, "Cập nhật thành công!", Toast.LENGTH_SHORT).show()
                loadLessons()
            }
            .addOnFailureListener { e ->
                Toast.makeText(this, "Lỗi cập nhật: ${e.message}", Toast.LENGTH_SHORT).show()
            }
    }

    private fun showDeleteConfirmation(lesson: LessonItem) {
        AlertDialog.Builder(this)
            .setTitle("Xóa bài học")
            .setMessage("Bạn có chắc chắn muốn xóa bài học '${lesson.title}' không?")
            .setPositiveButton("Xóa") { _, _ ->
                deleteLesson(lesson)
            }
            .setNegativeButton("Hủy", null)
            .show()
    }

    private fun loadLessons() {
        db.collection("lessons")
            .get()
            .addOnSuccessListener { result ->
                lessonList.clear()
                for (document in result) {
                    val id = document.id
                    val title = document.getString("title") ?: "Untitled Lesson"
                    val description = document.getString("description") ?: ""
                    
                    lessonList.add(LessonItem(id, title, description))
                }
                adapter.notifyDataSetChanged()
            }
            .addOnFailureListener { exception ->
                Log.w("ManageLessonsActivity", "Error getting documents.", exception)
                Toast.makeText(this, "Lỗi khi tải bài học.", Toast.LENGTH_SHORT).show()
            }
    }

    private fun deleteLesson(lesson: LessonItem) {
        db.collection("lessons").document(lesson.id)
            .delete()
            .addOnSuccessListener {
                Toast.makeText(this, "Đã xóa bài học", Toast.LENGTH_SHORT).show()
                lessonList.remove(lesson)
                adapter.notifyDataSetChanged()
            }
            .addOnFailureListener { e ->
                Toast.makeText(this, "Lỗi xóa bài học: ${e.message}", Toast.LENGTH_SHORT).show()
            }
    }
}

data class LessonItem(
    val id: String,
    val title: String,
    val description: String
)

class ManageLessonAdapter(
    private val lessons: List<LessonItem>,
    private val onEditClick: (LessonItem) -> Unit,
    private val onDeleteClick: (LessonItem) -> Unit
) : RecyclerView.Adapter<ManageLessonAdapter.LessonViewHolder>() {

    class LessonViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvTitle: TextView = view.findViewById(R.id.tv_lesson_title)
        val tvDescription: TextView = view.findViewById(R.id.tv_lesson_description)
        val btnEdit: ImageView = view.findViewById(R.id.btn_edit_lesson)
        val btnDelete: ImageView = view.findViewById(R.id.btn_delete_lesson)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): LessonViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_lesson_manage, parent, false)
        return LessonViewHolder(view)
    }

    override fun onBindViewHolder(holder: LessonViewHolder, position: Int) {
        val lesson = lessons[position]
        holder.tvTitle.text = lesson.title
        holder.tvDescription.text = lesson.description

        holder.btnEdit.setOnClickListener { onEditClick(lesson) }
        holder.btnDelete.setOnClickListener { onDeleteClick(lesson) }
    }

    override fun getItemCount() = lessons.size
}
