package com.example.myapplication

import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Button
import android.widget.ImageButton
import android.widget.RadioButton
import android.widget.RadioGroup
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.example.myapplication.network.Content
import com.example.myapplication.network.GeminiRequest
import com.example.myapplication.network.Part
import com.example.myapplication.network.RetrofitClient
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class DetectiveActivity : AppCompatActivity() {

    private val GEMINI_API_KEY = BuildConfig.GEMINI_API_KEY
    
    // UI
    private lateinit var tvCaseId: TextView
    private lateinit var tvStory: TextView
    private lateinit var rgSuspects: RadioGroup
    private lateinit var rbSuspectA: RadioButton
    private lateinit var rbSuspectB: RadioButton
    private lateinit var rbSuspectC: RadioButton
    private lateinit var btnSolve: Button
    private lateinit var btnNewCase: Button
    private lateinit var btnBack: ImageButton
    
    // Data
    private var correctAnswer = ""
    private var explanation = ""
    private var isSolved = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_detective)

        initViews()
        setupListeners()
        loadNewCase()
    }

    private fun initViews() {
        tvCaseId = findViewById(R.id.tv_case_id)
        tvStory = findViewById(R.id.tv_story)
        rgSuspects = findViewById(R.id.rg_suspects)
        rbSuspectA = findViewById(R.id.rb_suspect_a)
        rbSuspectB = findViewById(R.id.rb_suspect_b)
        rbSuspectC = findViewById(R.id.rb_suspect_c)
        btnSolve = findViewById(R.id.btn_solve)
        btnNewCase = findViewById(R.id.btn_new_case)
        btnBack = findViewById(R.id.btn_back)
    }

    private fun setupListeners() {
        btnBack.setOnClickListener { finish() }
        
        btnSolve.setOnClickListener {
            checkAnswer()
        }
        
        btnNewCase.setOnClickListener {
            loadNewCase()
        }
    }

    private fun loadNewCase() {
        // Reset UI
        isSolved = false
        btnSolve.isEnabled = false
        btnSolve.text = "ĐANG TẢI DỮ LIỆU..."
        btnNewCase.visibility = View.GONE
        tvStory.text = "Đang kết nối với trụ sở thám tử..."
        tvStory.setTextColor(ContextCompat.getColor(this, R.color.black)) // Reset text color
        tvCaseId.text = "Case ID: #${System.currentTimeMillis() % 10000}"
        rgSuspects.clearCheck()
        
        // Reset button colors
        rbSuspectA.backgroundTintList = ContextCompat.getColorStateList(this, R.color.dark_gray)
        rbSuspectB.backgroundTintList = ContextCompat.getColorStateList(this, R.color.dark_gray)
        rbSuspectC.backgroundTintList = ContextCompat.getColorStateList(this, R.color.dark_gray)

        rbSuspectA.text = "Loading..."
        rbSuspectB.text = "Loading..."
        rbSuspectC.text = "Loading..."
        
        val themes = listOf(
            "missing diamond ring at a party",
            "stolen famous painting from a museum",
            "broken vase in a locked room",
            "missing secret recipe from a bakery",
            "disappeared lucky charm before a match",
            "stolen rare book from the library"
        )
        val randomTheme = themes.random()

        val prompt = """
            You are a Game Master for a Detective Mystery Game. 
            Create a unique short mystery case (about 100-150 words) about: $randomTheme.
            Make it different from previous cases.
            The case must have:
            1. A setting and a crime (theft, missing item, etc - keep it non-violent).
            2. Three suspects with their statements/alibis. One is lying or has a flaw in their logic.
            3. A clear solution based on logic or a clue in the text.
            
            Strictly follow this output format (do not use markdown, just raw text with separators):
            [STORY] The full story description here.
            [SUSPECT A] Name: Statement
            [SUSPECT B] Name: Statement
            [SUSPECT C] Name: Statement
            [ANSWER] A (or B or C)
            [EXPLANATION] Explanation why they are the culprit.
        """.trimIndent()

        val chatHistory = listOf(Content(parts = listOf(Part(prompt)), role = "user"))
        val request = GeminiRequest(chatHistory)

        CoroutineScope(Dispatchers.IO).launch {
            try {
                val response = RetrofitClient.geminiApiService.generateContent(GEMINI_API_KEY, request)
                val aiResponseText = response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text
                
                withContext(Dispatchers.Main) {
                    if (aiResponseText != null) {
                        parseAndDisplayCase(aiResponseText)
                    } else {
                        tvStory.text = "Lỗi: Không nhận được dữ liệu từ HQ."
                        btnSolve.text = "THỬ LẠI"
                        btnSolve.isEnabled = true
                        btnSolve.setOnClickListener { loadNewCase() }
                    }
                }
            } catch (e: Exception) {
                Log.e("DetectiveActivity", "Error", e)
                withContext(Dispatchers.Main) {
                    tvStory.text = "Lỗi kết nối: ${e.message}"
                    btnSolve.text = "THỬ LẠI"
                    btnSolve.isEnabled = true
                    btnSolve.setOnClickListener { loadNewCase() }
                }
            }
        }
    }

    private fun parseAndDisplayCase(text: String) {
        try {
            val storyPart = text.substringAfter("[STORY]").substringBefore("[SUSPECT A]").trim()
            val suspectA = text.substringAfter("[SUSPECT A]").substringBefore("[SUSPECT B]").trim()
            val suspectB = text.substringAfter("[SUSPECT B]").substringBefore("[SUSPECT C]").trim()
            val suspectC = text.substringAfter("[SUSPECT C]").substringBefore("[ANSWER]").trim()
            val answer = text.substringAfter("[ANSWER]").substringBefore("[EXPLANATION]").trim()
            val explain = text.substringAfter("[EXPLANATION]").trim()

            tvStory.text = storyPart
            rbSuspectA.text = suspectA
            rbSuspectB.text = suspectB
            rbSuspectC.text = suspectC
            
            correctAnswer = answer
            explanation = explain
            
            btnSolve.text = "PHÁ ÁN"
            btnSolve.isEnabled = true
            btnSolve.setOnClickListener { checkAnswer() }

        } catch (e: Exception) {
             Log.e("DetectiveActivity", "Parse Error", e)
             tvStory.text = "Lỗi dữ liệu vụ án. Vui lòng thử lại.\nRaw: $text"
             btnSolve.text = "THỬ LẠI"
             btnSolve.isEnabled = true
             btnSolve.setOnClickListener { loadNewCase() }
        }
    }

    private fun checkAnswer() {
        val selectedId = rgSuspects.checkedRadioButtonId
        if (selectedId == -1) {
            Toast.makeText(this, "Vui lòng chọn một nghi phạm!", Toast.LENGTH_SHORT).show()
            return
        }

        val selectedButton = findViewById<RadioButton>(selectedId)
        val selectedAnswerIndex = when(selectedButton) {
            rbSuspectA -> "A"
            rbSuspectB -> "B"
            rbSuspectC -> "C"
            else -> ""
        }

        isSolved = true
        btnSolve.isEnabled = false
        btnNewCase.visibility = View.VISIBLE

        if (selectedAnswerIndex.equals(correctAnswer, ignoreCase = true)) {
            // Correct
            tvStory.text = "CHÍNH XÁC!\n\n$explanation"
            tvStory.setTextColor(ContextCompat.getColor(this, R.color.green))
            selectedButton.backgroundTintList = ContextCompat.getColorStateList(this, R.color.green)
        } else {
            // Wrong
            tvStory.text = "SAI RỒI! Thủ phạm thực sự là $correctAnswer.\n\n$explanation"
            tvStory.setTextColor(ContextCompat.getColor(this, R.color.color_error))
            selectedButton.backgroundTintList = ContextCompat.getColorStateList(this, R.color.color_error)
        }
    }
}