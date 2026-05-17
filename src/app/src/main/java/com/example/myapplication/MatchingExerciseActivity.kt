package com.example.myapplication

import android.app.Activity
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.widget.Toast
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.myapplication.databinding.ActivityMatchingExerciseBinding

class MatchingExerciseActivity : BaseActivity() {

    private lateinit var binding: ActivityMatchingExerciseBinding

    private var wordList = mutableListOf<VocabularyItem>()
    private lateinit var englishAdapter: WordAdapter
    private lateinit var vietnameseAdapter: WordAdapter

    private lateinit var topicName: String
    private lateinit var level: String

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMatchingExerciseBinding.inflate(layoutInflater)
        setContentView(binding.root)

        topicName = intent.getStringExtra("TOPIC_NAME") ?: ""
        level = intent.getStringExtra("LEVEL") ?: ""

        setupRecyclerViews()
        loadWords()
    }

    private fun setupRecyclerViews() {
        binding.englishWordsRecyclerView.layoutManager = LinearLayoutManager(this)
        binding.vietnameseWordsRecyclerView.layoutManager = LinearLayoutManager(this)

        englishAdapter = WordAdapter { position -> onWordSelected(englishAdapter, position) }
        vietnameseAdapter = WordAdapter { position -> onWordSelected(vietnameseAdapter, position) }

        binding.englishWordsRecyclerView.adapter = englishAdapter
        binding.vietnameseWordsRecyclerView.adapter = vietnameseAdapter
    }

    private fun loadWords() {
        val vocabulary = VocabularyData.getTopicVocabulary(topicName, level)
        if (vocabulary.size < 6) {
            Toast.makeText(this, "Không đủ từ vựng cho bài tập này", Toast.LENGTH_SHORT).show()
            finish()
            return
        }
        wordList.clear()
        wordList.addAll(vocabulary.shuffled().take(6))
        displayWords()
    }

    private fun displayWords() {
        val englishWords = wordList.map { it.english }
        val vietnameseWords = wordList.map { it.vietnamese }.shuffled()

        englishAdapter.setWords(englishWords)
        vietnameseAdapter.setWords(vietnameseWords)
    }

    private fun onWordSelected(adapter: WordAdapter, position: Int) {
        adapter.setSelectedPosition(position)
        checkMatches()
    }

    private fun checkMatches() {
        val englishSelection = englishAdapter.selectedPosition
        val vietnameseSelection = vietnameseAdapter.selectedPosition

        if (englishSelection != -1 && vietnameseSelection != -1) {
            val selectedEnglishWord = englishAdapter.getWordAt(englishSelection)
            val correctMeaning = wordList.find { it.english == selectedEnglishWord }?.vietnamese
            val selectedVietnameseWord = vietnameseAdapter.getWordAt(vietnameseSelection)

            if (correctMeaning == selectedVietnameseWord) {
                englishAdapter.updateMatchStatus(englishSelection, isMatched = true)
                vietnameseAdapter.updateMatchStatus(vietnameseSelection, isMatched = true)

                englishAdapter.resetSelection()
                vietnameseAdapter.resetSelection()

                val allMatched = (0 until englishAdapter.itemCount).all { englishAdapter.getItem(it).isMatched }
                if (allMatched) {
                    Toast.makeText(this, "Chúc mừng bạn đã hoàn thành!", Toast.LENGTH_LONG).show()
                    setResult(Activity.RESULT_OK) // Set result before finishing
                    Handler(Looper.getMainLooper()).postDelayed({ finish() }, 2000)
                }
            } else {
                englishAdapter.updateMatchStatus(englishSelection, isMatched = false, isIncorrect = true)
                vietnameseAdapter.updateMatchStatus(vietnameseSelection, isMatched = false, isIncorrect = true)

                Handler(Looper.getMainLooper()).postDelayed({
                    englishAdapter.updateMatchStatus(englishSelection, isMatched = false, isIncorrect = false)
                    vietnameseAdapter.updateMatchStatus(vietnameseSelection, isMatched = false, isIncorrect = false)
                    englishAdapter.resetSelection()
                    vietnameseAdapter.resetSelection()
                }, 1000)
            }
        }
    }
}
