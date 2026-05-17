package com.example.myapplication

import android.os.Bundle
import android.view.LayoutInflater
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.google.firebase.firestore.FirebaseFirestore

class ManageWordsActivity : AppCompatActivity() {

    private lateinit var db: FirebaseFirestore
    private lateinit var adapter: AdminWordManageAdapter
    private val wordList = mutableListOf<WordItem>()
    private lateinit var topicId: String
    private lateinit var topicName: String

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_manage_words)

        db = FirebaseFirestore.getInstance()
        
        topicId = intent.getStringExtra("topicId") ?: return
        topicName = intent.getStringExtra("topicName") ?: "Từ vựng"

        val btnBack = findViewById<ImageView>(R.id.btn_back)
        val tvHeader = findViewById<TextView>(R.id.tv_topic_name_header)
        val rvWords = findViewById<RecyclerView>(R.id.rv_words)
        val btnAddWord = findViewById<FloatingActionButton>(R.id.btn_add_word)

        tvHeader.text = "Từ vựng: $topicName"
        btnBack.setOnClickListener { finish() }

        adapter = AdminWordManageAdapter(wordList, { word ->
            // Edit word
            showAddEditWordDialog(word)
        }, { word ->
            // Delete word
            showDeleteWordDialog(word)
        })

        rvWords.layoutManager = LinearLayoutManager(this)
        rvWords.adapter = adapter

        btnAddWord.setOnClickListener {
            showAddEditWordDialog(null)
        }

        loadWords()
    }

    private fun loadWords() {
        db.collection("topics").document(topicId).collection("words")
            .get()
            .addOnSuccessListener { result ->
                wordList.clear()
                for (document in result) {
                    val word = WordItem(
                        id = document.id,
                        word = document.getString("word") ?: "",
                        meaning = document.getString("meaning") ?: "",
                        pronunciation = document.getString("pronunciation") ?: ""
                    )
                    wordList.add(word)
                }
                adapter.notifyDataSetChanged()
            }
            .addOnFailureListener { e ->
                Toast.makeText(this, "Lỗi khi tải từ vựng: ${e.message}", Toast.LENGTH_SHORT).show()
            }
    }

    private fun showAddEditWordDialog(word: WordItem?) {
        val builder = AlertDialog.Builder(this)
        val inflater = layoutInflater
        val dialogLayout = inflater.inflate(R.layout.dialog_add_edit_word, null)
        
        val etWordEn = dialogLayout.findViewById<EditText>(R.id.et_word_en)
        val etWordVi = dialogLayout.findViewById<EditText>(R.id.et_word_vi)
        val etPronunciation = dialogLayout.findViewById<EditText>(R.id.et_pronunciation)

        if (word != null) {
            etWordEn.setText(word.word)
            etWordVi.setText(word.meaning)
            etPronunciation.setText(word.pronunciation)
            builder.setTitle("Sửa từ vựng")
        } else {
            builder.setTitle("Thêm từ mới")
        }

        builder.setView(dialogLayout)
        builder.setPositiveButton("Lưu") { _, _ ->
            val en = etWordEn.text.toString()
            val vi = etWordVi.text.toString()
            val pron = etPronunciation.text.toString()

            if (en.isNotEmpty() && vi.isNotEmpty()) {
                val data = hashMapOf(
                    "word" to en,
                    "meaning" to vi,
                    "pronunciation" to pron
                )

                if (word != null) {
                    db.collection("topics").document(topicId).collection("words").document(word.id)
                        .update(data as Map<String, Any>)
                        .addOnSuccessListener {
                            Toast.makeText(this, "Cập nhật thành công", Toast.LENGTH_SHORT).show()
                            loadWords()
                        }
                } else {
                    db.collection("topics").document(topicId).collection("words")
                        .add(data)
                        .addOnSuccessListener {
                            Toast.makeText(this, "Thêm thành công", Toast.LENGTH_SHORT).show()
                            loadWords()
                        }
                }
            } else {
                Toast.makeText(this, "Vui lòng nhập đầy đủ thông tin", Toast.LENGTH_SHORT).show()
            }
        }
        builder.setNegativeButton("Hủy", null)
        builder.show()
    }

    private fun showDeleteWordDialog(word: WordItem) {
        AlertDialog.Builder(this)
            .setTitle("Xác nhận xóa")
            .setMessage("Bạn có chắc chắn muốn xóa từ '${word.word}' không?")
            .setPositiveButton("Xóa") { _, _ ->
                db.collection("topics").document(topicId).collection("words").document(word.id)
                    .delete()
                    .addOnSuccessListener {
                        Toast.makeText(this, "Đã xóa từ vựng", Toast.LENGTH_SHORT).show()
                        loadWords()
                    }
            }
            .setNegativeButton("Hủy", null)
            .show()
    }
}