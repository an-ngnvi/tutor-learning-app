package com.example.myapplication

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.EditText
import android.widget.ImageView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration

class ManageVocabularyActivity : AppCompatActivity() {

    private lateinit var db: FirebaseFirestore
    private lateinit var adapter: AdminTopicAdapter
    private val topicList = mutableListOf<ManageTopicItem>()
    private var firestoreListener: ListenerRegistration? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_manage_vocabulary)

        db = FirebaseFirestore.getInstance()

        val btnBack = findViewById<ImageView>(R.id.btn_back)
        val rvTopics = findViewById<RecyclerView>(R.id.rv_topics)
        val btnAddTopic = findViewById<FloatingActionButton>(R.id.btn_add_topic)

        btnBack.setOnClickListener { finish() }

        adapter = AdminTopicAdapter(topicList, { topic ->
            showEditTopicDialog(topic)
        }, { topic ->
            showDeleteTopicDialog(topic)
        }, { topic ->
            val intent = Intent(this, ManageWordsActivity::class.java)
            intent.putExtra("topicId", topic.id)
            intent.putExtra("topicName", topic.name)
            startActivity(intent)
        })

        rvTopics.layoutManager = LinearLayoutManager(this)
        rvTopics.adapter = adapter

        btnAddTopic.setOnClickListener {
            showAddTopicDialog()
        }

        startListeningToTopics()
    }

    private fun startListeningToTopics() {
        firestoreListener = db.collection("topics")
            .addSnapshotListener { snapshots, e ->
                if (e != null) {
                    Log.e("ManageVocab", "Listen failed.", e)
                    Toast.makeText(this, "Lỗi kết nối Firestore", Toast.LENGTH_SHORT).show()
                    return@addSnapshotListener
                }

                if (snapshots != null) {
                    topicList.clear()
                    for (doc in snapshots) {
                        // Kiểm tra cả 'name' và 'title' để tránh lỗi trắng màn hình do lệch tên trường
                        val name = doc.getString("name") ?: doc.getString("title") ?: "Chủ đề không tên"
                        topicList.add(ManageTopicItem(doc.id, name))
                    }
                    
                    if (topicList.isEmpty()) {
                        Toast.makeText(this, "Chưa có chủ đề nào trong database", Toast.LENGTH_SHORT).show()
                    } else {
                        Log.d("ManageVocab", "Loaded ${topicList.size} topics")
                    }
                    
                    adapter.notifyDataSetChanged()
                }
            }
    }

    override fun onDestroy() {
        super.onDestroy()
        firestoreListener?.remove()
    }

    private fun showAddTopicDialog() {
        val builder = AlertDialog.Builder(this)
        val inflater = layoutInflater
        val dialogLayout = inflater.inflate(R.layout.dialog_add_edit_topic, null)
        val editText = dialogLayout.findViewById<EditText>(R.id.et_topic_name)

        builder.setView(dialogLayout)
        builder.setTitle("Thêm chủ đề mới")
        builder.setPositiveButton("Thêm") { _, _ ->
            val topicName = editText.text.toString().trim()
            if (topicName.isNotEmpty()) {
                // Thêm cả 'name' và 'title' để đồng bộ dữ liệu
                val topic = hashMapOf(
                    "name" to topicName,
                    "title" to topicName
                )
                db.collection("topics").add(topic)
            }
        }
        builder.setNegativeButton("Hủy", null)
        builder.show()
    }

    private fun showEditTopicDialog(topic: ManageTopicItem) {
        val builder = AlertDialog.Builder(this)
        val inflater = layoutInflater
        val dialogLayout = inflater.inflate(R.layout.dialog_add_edit_topic, null)
        val editText = dialogLayout.findViewById<EditText>(R.id.et_topic_name)
        editText.setText(topic.name)

        builder.setView(dialogLayout)
        builder.setTitle("Sửa tên chủ đề")
        builder.setPositiveButton("Lưu") { _, _ ->
            val newTopicName = editText.text.toString().trim()
            if (newTopicName.isNotEmpty()) {
                db.collection("topics").document(topic.id)
                    .update("name", newTopicName, "title", newTopicName)
            }
        }
        builder.setNegativeButton("Hủy", null)
        builder.show()
    }
    
    private fun showDeleteTopicDialog(topic: ManageTopicItem) {
        AlertDialog.Builder(this)
            .setTitle("Xác nhận xóa")
            .setMessage("Bạn có chắc chắn muốn xóa chủ đề '${topic.name}' không?")
            .setPositiveButton("Xóa") { _, _ ->
                db.collection("topics").document(topic.id).delete()
            }
            .setNegativeButton("Hủy", null)
            .show()
    }
}
