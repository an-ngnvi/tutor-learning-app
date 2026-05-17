package com.example.myapplication

import android.os.Bundle
import android.view.View
import android.widget.RadioButton
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.myapplication.databinding.ActivityGrammarExerciseBinding

class GrammarExerciseActivity : AppCompatActivity() {

    private lateinit var binding: ActivityGrammarExerciseBinding
    private lateinit var topicName: String
    private lateinit var level: String // Thêm biến level

    private var questions = listOf<GrammarQuestion>()
    private var currentQuestionIndex = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityGrammarExerciseBinding.inflate(layoutInflater)
        setContentView(binding.root)

        topicName = intent.getStringExtra("TOPIC_NAME") ?: ""
        level = intent.getStringExtra("LEVEL") ?: "Mới bắt đầu" // Lấy level từ Intent

        setupToolbar()
        loadQuestions()
        loadQuestionIntoView()
        
        binding.submitButton.setOnClickListener {
            checkAnswer()
        }
    }

    private fun setupToolbar() {
        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.setDisplayShowTitleEnabled(false)
        binding.toolbar.setNavigationOnClickListener { onBackPressedDispatcher.onBackPressed() }
        binding.toolbarTitle.text = "Bài tập: $topicName ($level)"
    }

    private fun loadQuestions() {
        // Sửa lại lời gọi hàm để truyền cả level
        questions = GrammarData.getGrammarQuestions(topicName, level)
        if (questions.isEmpty()) {
            Toast.makeText(this, "Chưa có bài tập cho chủ đề này", Toast.LENGTH_LONG).show()
            binding.questionText.text = "Bài tập sẽ được cập nhật sớm!"
            binding.optionsGroup.visibility = View.GONE
            binding.submitButton.visibility = View.GONE
        }
    }

    private fun loadQuestionIntoView() {
        if (questions.isNotEmpty() && currentQuestionIndex < questions.size) {
            val question = questions[currentQuestionIndex]
            binding.questionText.text = "${question.question}"
            binding.questionLabel.text = "Câu ${currentQuestionIndex + 1}/${questions.size}"
            
            val optionButtons = listOf(binding.option1, binding.option2, binding.option3, binding.option4)
            for (i in optionButtons.indices) {
                if (i < question.options.size) {
                    optionButtons[i].text = question.options[i]
                    optionButtons[i].visibility = View.VISIBLE
                } else {
                    optionButtons[i].visibility = View.GONE
                }
            }
            
            binding.optionsGroup.clearCheck()
            binding.submitButton.text = if(currentQuestionIndex == questions.size - 1) "Hoàn thành" else "Kiểm tra"
        } else {
            Toast.makeText(this, "Bạn đã hoàn thành bài tập!", Toast.LENGTH_SHORT).show()
            finish()
        }
    }

    private fun checkAnswer() {
        val selectedId = binding.optionsGroup.checkedRadioButtonId
        if (selectedId == -1) {
            Toast.makeText(this, "Vui lòng chọn đáp án", Toast.LENGTH_SHORT).show()
            return
        }

        val selectedRadioButton = findViewById<RadioButton>(selectedId)
        val selectedAnswer = selectedRadioButton.text.toString()
        val correctAnswer = questions[currentQuestionIndex].correctAnswer

        if (selectedAnswer == correctAnswer) {
            Toast.makeText(this, "Chính xác!", Toast.LENGTH_SHORT).show()
            currentQuestionIndex++
            loadQuestionIntoView()
        } else {
            Toast.makeText(this, "Sai rồi, thử lại nhé!", Toast.LENGTH_SHORT).show()
        }
    }
}
