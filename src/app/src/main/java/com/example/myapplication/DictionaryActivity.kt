package com.example.myapplication

import android.media.AudioAttributes
import android.media.MediaPlayer
import android.os.Bundle
import android.text.SpannableStringBuilder
import android.text.style.StyleSpan
import android.view.View
import android.view.inputmethod.EditorInfo
import android.widget.EditText
import android.widget.ImageButton
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.core.widget.NestedScrollView
import com.google.android.flexbox.FlexboxLayout
import com.google.android.material.card.MaterialCardView
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.util.concurrent.Executors

class DictionaryActivity : BaseActivity() {

    private lateinit var etWord: EditText
    private lateinit var btnSearch: ImageButton
    private lateinit var tvWord: TextView
    private lateinit var tvPhonetic: TextView
    private lateinit var btnPlayAudio: ImageButton
    private lateinit var tvDefinition: TextView
    private lateinit var resultCard: MaterialCardView
    private lateinit var resultScrollView: NestedScrollView
    private lateinit var emptyStateLayout: LinearLayout
    private lateinit var btnBack: ImageButton
    private lateinit var flexSuggestions: FlexboxLayout
    private lateinit var tvSuggestionsLabel: TextView

    private var mediaPlayer: MediaPlayer? = null
    private var audioUrl: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_dictionary)

        initializeViews()
        setupSuggestions()

        btnBack.setOnClickListener {
            finish()
        }

        btnSearch.setOnClickListener {
            performSearch()
        }

        etWord.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                performSearch()
                true
            } else {
                false
            }
        }

        btnPlayAudio.setOnClickListener {
            playAudio()
        }
    }

    private fun initializeViews() {
        etWord = findViewById(R.id.et_word)
        btnSearch = findViewById(R.id.btn_search)
        tvWord = findViewById(R.id.tv_word)
        tvPhonetic = findViewById(R.id.tv_phonetic)
        btnPlayAudio = findViewById(R.id.btn_play_audio)
        tvDefinition = findViewById(R.id.tv_definition)
        resultCard = findViewById(R.id.result_card)
        resultScrollView = findViewById(R.id.result_scroll_view)
        emptyStateLayout = findViewById(R.id.empty_state_layout)
        btnBack = findViewById(R.id.btn_back)
        flexSuggestions = findViewById(R.id.flex_suggestions)
        tvSuggestionsLabel = findViewById(R.id.tv_suggestions_label)
    }

    private fun setupSuggestions() {
        val count = flexSuggestions.childCount
        for (i in 0 until count) {
            val child = flexSuggestions.getChildAt(i)
            if (child is TextView) {
                child.setOnClickListener {
                    val word = child.text.toString()
                    etWord.setText(word)
                    searchWord(word)
                }
            }
        }
    }

    private fun performSearch() {
        val word = etWord.text.toString().trim()
        if (word.isNotEmpty()) {
            searchWord(word)
        } else {
            Toast.makeText(this, "Vui lòng nhập từ", Toast.LENGTH_SHORT).show()
        }
    }

    private fun searchWord(word: String) {
        // Update EditText if searching from suggestion
        if (etWord.text.toString() != word) {
            etWord.setText(word)
        }

        val executor = Executors.newSingleThreadExecutor()
        executor.execute {
            try {
                val url = URL("https://api.dictionaryapi.dev/api/v2/entries/en/$word")
                val connection = url.openConnection() as HttpURLConnection
                val response = connection.inputStream.bufferedReader().use { it.readText() }
                connection.disconnect()

                val jsonArray = JSONArray(response)
                if (jsonArray.length() == 0) throw Exception("Word not found")

                val firstResult = jsonArray.getJSONObject(0)
                val wordText = firstResult.optString("word", word)

                var phonetic = ""
                var tempAudioUrl: String? = null
                firstResult.optJSONArray("phonetics")?.let {
                    for (i in 0 until it.length()) {
                        val phoneticObj = it.optJSONObject(i)
                        if (phoneticObj != null) {
                            if (phonetic.isEmpty() && !phoneticObj.optString("text").isNullOrEmpty()) {
                                phonetic = phoneticObj.optString("text")
                            }
                            if (tempAudioUrl == null && !phoneticObj.optString("audio").isNullOrEmpty()) {
                                tempAudioUrl = phoneticObj.optString("audio")
                            }
                        }
                        if (phonetic.isNotEmpty() && tempAudioUrl != null) break
                    }
                }
                audioUrl = tempAudioUrl

                val allMeaningsBuilder = SpannableStringBuilder()
                firstResult.optJSONArray("meanings")?.let {
                    for (i in 0 until it.length()) {
                        it.optJSONObject(i)?.let { meaning ->
                            // Không hiển thị partOfSpeech nữa theo yêu cầu thiết kế mới (hoặc hiển thị tinh tế hơn nếu cần)
                            // Hiện tại thiết kế mẫu không có partOfSpeech rõ ràng, nhưng giữ lại trong text cũng được

                            /*
                            val partOfSpeech = meaning.optString("partOfSpeech")
                            if (partOfSpeech.isNotEmpty()) {
                                val start = allMeaningsBuilder.length
                                allMeaningsBuilder.append("($partOfSpeech)\n")
                                allMeaningsBuilder.setSpan(StyleSpan(android.graphics.Typeface.ITALIC), start, allMeaningsBuilder.length, 0)
                            }
                            */

                            meaning.optJSONArray("definitions")?.let { defs ->
                                for (j in 0 until defs.length()) {
                                    defs.optJSONObject(j)?.optString("definition")?.let { def ->
                                        if (def.isNotEmpty()) {
                                            // Dùng bullet point đẹp hơn
                                            allMeaningsBuilder.append("• $def\n")
                                        }
                                    }
                                }
                            }
                            allMeaningsBuilder.append("\n")
                        }
                    }
                }

                val finalDefinition = if (allMeaningsBuilder.isBlank()) "No definition found." else allMeaningsBuilder

                runOnUiThread {
                    updateUi(wordText, phonetic, finalDefinition, audioUrl != null)
                    translateWord(wordText) // Translate the main word
                }

            } catch (e: Exception) {
                e.printStackTrace()
                runOnUiThread {
                    Toast.makeText(this, "Không tìm thấy từ hoặc lỗi mạng", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    private fun translateWord(wordToTranslate: String) {
        val executor = Executors.newSingleThreadExecutor()
        executor.execute {
            try {
                val encodedText = URLEncoder.encode(wordToTranslate, "UTF-8")
                val url = URL("https://api.mymemory.translated.net/get?q=$encodedText&langpair=en|vi")
                val connection = url.openConnection() as HttpURLConnection
                val response = connection.inputStream.bufferedReader().use { it.readText() }
                connection.disconnect()

                val translatedWord = JSONObject(response).optJSONObject("responseData")?.optString("translatedText")

                runOnUiThread {
                    if (!translatedWord.isNullOrEmpty()) {
                        // Cập nhật định nghĩa với bản dịch tiếng Việt trước (giống mẫu)
                        val currentDefinition = tvDefinition.text
                        val newDefinition = SpannableStringBuilder()

                        newDefinition.append("• $translatedWord\n")
                        newDefinition.append(currentDefinition)

                        tvDefinition.text = newDefinition
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace() // Fail silently for this optional translation
            }
        }
    }

    private fun updateUi(word: String, phonetic: String, definition: CharSequence, hasAudio: Boolean) {
        // Capitalize first letter
        tvWord.text = word.replaceFirstChar { if (it.isLowerCase()) it.titlecase() else it.toString() }
        tvPhonetic.text = if (phonetic.isNotEmpty()) phonetic else ""
        tvDefinition.text = definition
        btnPlayAudio.visibility = if (hasAudio) View.VISIBLE else View.GONE

        emptyStateLayout.visibility = View.GONE
        resultScrollView.visibility = View.VISIBLE

        // Hide suggestions when result is shown? Or keep them?
        // Based on design, suggestions are below result card.
        // So we keep them visible in the ScrollView layout.

        resultCard.alpha = 0f
        resultCard.animate().alpha(1f).setDuration(300).start()
    }

    private fun playAudio() {
        audioUrl?.let {
            mediaPlayer?.release()
            mediaPlayer = MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .build()
                )
                setDataSource(it)
                prepareAsync()
                setOnPreparedListener { mp -> mp.start() }
                setOnCompletionListener { mp ->
                    mp.release()
                    mediaPlayer = null
                }
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        mediaPlayer?.release()
        mediaPlayer = null
    }
}
