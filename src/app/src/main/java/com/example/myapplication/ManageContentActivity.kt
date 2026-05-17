package com.example.myapplication

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.ImageView
import androidx.appcompat.app.AppCompatActivity

class ManageContentActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_manage_content)

        val btnBack = findViewById<ImageView>(R.id.btn_back)
        val cardVocabulary = findViewById<View>(R.id.card_vocabulary)
        val cardQuiz = findViewById<View>(R.id.card_quiz)

        btnBack.setOnClickListener { finish() }

        cardVocabulary.setOnClickListener {
            startActivity(Intent(this, ManageVocabularyActivity::class.java))
        }

        cardQuiz.setOnClickListener {
            startActivity(Intent(this, ManageQuizActivity::class.java))
        }
    }
}
