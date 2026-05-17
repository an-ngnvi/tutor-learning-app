package com.example.myapplication

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.RadioButton
import android.widget.RadioGroup
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.firestore.FirebaseFirestore

class ManageQuizActivity : AppCompatActivity() {

    private lateinit var db: FirebaseFirestore
    private lateinit var adapter: QuizAdapter
    private val quizList = mutableListOf<ManageQuizQuestion>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_manage_quiz)

        db = FirebaseFirestore.getInstance()

        val btnBack = findViewById<ImageView>(R.id.btn_back)
        val rvQuizzes = findViewById<RecyclerView>(R.id.rv_quizzes)
        val btnAddQuiz = findViewById<View>(R.id.btn_add_quiz)

        btnBack.setOnClickListener { finish() }

        adapter = QuizAdapter(quizList, { quiz ->
            // Edit quiz
            showAddEditQuizDialog(quiz)
        }, { quiz ->
            // Delete quiz
            showDeleteQuizDialog(quiz)
        })

        rvQuizzes.layoutManager = LinearLayoutManager(this)
        rvQuizzes.adapter = adapter

        btnAddQuiz.setOnClickListener {
            showAddEditQuizDialog(null)
        }

        loadQuizzes()
    }

    private fun loadQuizzes() {
        db.collection("quizzes")
            .get()
            .addOnSuccessListener { result ->
                quizList.clear()
                for (document in result) {
                    val options = document.get("options") as? List<String> ?: listOf()
                    val quiz = ManageQuizQuestion(
                        id = document.id,
                        question = document.getString("question") ?: "",
                        options = options,
                        correctAnswerIndex = document.getLong("correctAnswerIndex")?.toInt() ?: 0
                    )
                    quizList.add(quiz)
                }
                adapter.notifyDataSetChanged()
            }
            .addOnFailureListener { e ->
                Toast.makeText(this, "Lỗi khi tải câu hỏi: ${e.message}", Toast.LENGTH_SHORT).show()
            }
    }

    private fun showAddEditQuizDialog(quiz: ManageQuizQuestion?) {
        val builder = AlertDialog.Builder(this)
        val inflater = layoutInflater
        val dialogLayout = inflater.inflate(R.layout.dialog_add_edit_quiz, null)

        val etQuestion = dialogLayout.findViewById<EditText>(R.id.et_question)
        val etOptionA = dialogLayout.findViewById<EditText>(R.id.et_option_a)
        val etOptionB = dialogLayout.findViewById<EditText>(R.id.et_option_b)
        val etOptionC = dialogLayout.findViewById<EditText>(R.id.et_option_c)
        val etOptionD = dialogLayout.findViewById<EditText>(R.id.et_option_d)
        val rgCorrectAnswer = dialogLayout.findViewById<RadioGroup>(R.id.rg_correct_answer)

        if (quiz != null) {
            etQuestion.setText(quiz.question)
            if (quiz.options.size >= 4) {
                etOptionA.setText(quiz.options[0])
                etOptionB.setText(quiz.options[1])
                etOptionC.setText(quiz.options[2])
                etOptionD.setText(quiz.options[3])
            }
            
            when (quiz.correctAnswerIndex) {
                0 -> rgCorrectAnswer.check(R.id.rb_option_a)
                1 -> rgCorrectAnswer.check(R.id.rb_option_b)
                2 -> rgCorrectAnswer.check(R.id.rb_option_c)
                3 -> rgCorrectAnswer.check(R.id.rb_option_d)
            }
            builder.setTitle("Sửa câu hỏi")
        } else {
            builder.setTitle("Thêm câu hỏi mới")
        }

        builder.setView(dialogLayout)
        builder.setPositiveButton("Lưu") { _, _ ->
            val question = etQuestion.text.toString()
            val optA = etOptionA.text.toString()
            val optB = etOptionB.text.toString()
            val optC = etOptionC.text.toString()
            val optD = etOptionD.text.toString()

            val correctIndex = when (rgCorrectAnswer.checkedRadioButtonId) {
                R.id.rb_option_a -> 0
                R.id.rb_option_b -> 1
                R.id.rb_option_c -> 2
                R.id.rb_option_d -> 3
                else -> 0
            }

            if (question.isNotEmpty() && optA.isNotEmpty() && optB.isNotEmpty() && optC.isNotEmpty() && optD.isNotEmpty()) {
                val data = hashMapOf(
                    "question" to question,
                    "options" to listOf(optA, optB, optC, optD),
                    "correctAnswerIndex" to correctIndex
                )

                if (quiz != null) {
                    db.collection("quizzes").document(quiz.id)
                        .update(data)
                        .addOnSuccessListener {
                            Toast.makeText(this, "Cập nhật thành công", Toast.LENGTH_SHORT).show()
                            loadQuizzes()
                        }
                } else {
                    db.collection("quizzes")
                        .add(data)
                        .addOnSuccessListener {
                            Toast.makeText(this, "Thêm thành công", Toast.LENGTH_SHORT).show()
                            loadQuizzes()
                        }
                }
            } else {
                Toast.makeText(this, "Vui lòng nhập đầy đủ thông tin", Toast.LENGTH_SHORT).show()
            }
        }
        builder.setNegativeButton("Hủy", null)
        builder.show()
    }

    private fun showDeleteQuizDialog(quiz: ManageQuizQuestion) {
        AlertDialog.Builder(this)
            .setTitle("Xác nhận xóa")
            .setMessage("Bạn có chắc chắn muốn xóa câu hỏi này không?")
            .setPositiveButton("Xóa") { _, _ ->
                db.collection("quizzes").document(quiz.id)
                    .delete()
                    .addOnSuccessListener {
                        Toast.makeText(this, "Xóa thành công", Toast.LENGTH_SHORT).show()
                        loadQuizzes()
                    }
            }
            .setNegativeButton("Hủy", null)
            .show()
    }
}

data class ManageQuizQuestion(
    val id: String,
    val question: String,
    val options: List<String>,
    val correctAnswerIndex: Int
)
