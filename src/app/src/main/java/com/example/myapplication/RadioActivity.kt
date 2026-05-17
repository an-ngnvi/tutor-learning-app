package com.example.myapplication

import android.animation.ObjectAnimator
import android.os.Bundle
import android.speech.tts.TextToSpeech
import android.util.Log
import android.view.View
import android.view.animation.LinearInterpolator
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.LinearLayout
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
import java.util.Locale

class RadioActivity : BaseActivity(), TextToSpeech.OnInitListener {

    private lateinit var tts: TextToSpeech
    private val GEMINI_API_KEY = BuildConfig.GEMINI_API_KEY
    
    // UI Components
    private lateinit var reelLeft: View
    private lateinit var reelRight: View
    private lateinit var btnPlayPause: ImageButton
    private lateinit var btnPrev: ImageButton
    private lateinit var btnNext: ImageButton
    private lateinit var tvNowPlayingSong: TextView
    private lateinit var tvCassetteLabel: TextView
    private lateinit var tvFmFrequency: TextView
    private lateinit var tvDifficultyBadge: TextView
    private lateinit var playlistContainer: LinearLayout
    
    private var isPlaying = false
    private var currentChannelIndex = -1
    private var currentContentText = ""
    
    // Animation
    private var leftAnim: ObjectAnimator? = null
    private var rightAnim: ObjectAnimator? = null

    data class RadioChannel(
        val title: String,
        val description: String,
        val prompt: String,
        val frequency: String,
        val level: String,
        val colorColor: Int = 0 // Placeholder for specific colors if needed
    )

    private val channels = listOf(
        RadioChannel(
            "Morning News", 
            "Bản tin sáng cập nhật", 
            "You are a news anchor. Generate a short 3-sentence news briefing about interesting technology or science facts for English learners. Keep it simple and engaging.", 
            "FM 98.5", 
            "Intermediate"
        ),
        RadioChannel(
            "Story Time", 
            "Truyện ngắn thú vị", 
            "You are a storyteller. Tell a very short, funny story in English (about 80-100 words) suitable for beginners. Keep sentences simple.", 
            "FM 102.0", 
            "Beginner"
        ),
        RadioChannel(
            "Daily Vocab", 
            "3 từ vựng mỗi ngày", 
            "You are an English teacher. Teach 3 useful English idioms with short examples. Explain them clearly in simple English.", 
            "AM 850", 
            "All Levels"
        ),
        RadioChannel(
            "Motivation Station", 
            "Động lực cuộc sống", 
            "You are a motivational speaker. Give a short, inspiring speech (3-4 sentences) to encourage someone to study hard and never give up.", 
            "FM 108.0", 
            "Advanced"
        )
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_radio)

        tts = TextToSpeech(this, this)
        
        initViews()
        setupPlaylist()
        setupClickListeners()
    }

    private fun initViews() {
        reelLeft = findViewById(R.id.reel_left)
        reelRight = findViewById(R.id.reel_right)
        btnPlayPause = findViewById(R.id.btn_play_pause)
        btnPrev = findViewById(R.id.btn_prev)
        btnNext = findViewById(R.id.btn_next)
        tvNowPlayingSong = findViewById(R.id.now_playing_song)
        tvCassetteLabel = findViewById(R.id.tv_cassette_label)
        tvFmFrequency = findViewById(R.id.tv_fm_frequency)
        tvDifficultyBadge = findViewById(R.id.difficulty_badge)
        playlistContainer = findViewById(R.id.playlist_container)

        // Setup animations
        leftAnim = ObjectAnimator.ofFloat(reelLeft, "rotation", 0f, 360f).apply {
            duration = 2000
            repeatCount = ObjectAnimator.INFINITE
            interpolator = LinearInterpolator()
        }
        rightAnim = ObjectAnimator.ofFloat(reelRight, "rotation", 0f, 360f).apply {
            duration = 2000
            repeatCount = ObjectAnimator.INFINITE
            interpolator = LinearInterpolator()
        }
    }

    private fun setupPlaylist() {
        playlistContainer.removeAllViews()

        channels.forEachIndexed { index, channel ->
            val view = layoutInflater.inflate(R.layout.item_radio_channel, playlistContainer, false)
            val tvTitle = view.findViewById<TextView>(R.id.tv_channel_title)
            val tvDesc = view.findViewById<TextView>(R.id.tv_channel_desc)
            val imgStatus = view.findViewById<ImageView>(R.id.img_play_status)
            
            tvTitle.text = channel.title
            tvDesc.text = channel.description
            
            // Highlight selected channel
            if (index == currentChannelIndex) {
                 imgStatus.setImageResource(R.drawable.ic_check_circle) // Or a playing icon
                 imgStatus.setColorFilter(ContextCompat.getColor(this, R.color.green_text))
            } else {
                 imgStatus.setImageResource(R.drawable.ic_play)
                 imgStatus.setColorFilter(ContextCompat.getColor(this, R.color.dark_gray))
            }
            
            view.setOnClickListener {
                if (currentChannelIndex != index) {
                    playChannel(index)
                }
            }
            
            playlistContainer.addView(view)
        }
    }

    private fun setupClickListeners() {
        btnPlayPause.setOnClickListener {
            if (currentChannelIndex == -1) {
                Toast.makeText(this, "Vui lòng chọn kênh để phát", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (isPlaying) {
                pausePlayback()
            } else {
                resumePlayback()
            }
        }
        
        btnPrev.setOnClickListener {
            if (currentChannelIndex > 0) {
                playChannel(currentChannelIndex - 1)
            }
        }
        
        btnNext.setOnClickListener {
            if (currentChannelIndex < channels.size - 1) {
                playChannel(currentChannelIndex + 1)
            }
        }
    }

    private fun playChannel(index: Int) {
        currentChannelIndex = index
        val channel = channels[index]
        
        // Update UI
        tvFmFrequency.text = "${channel.frequency} - ${channel.title}"
        tvCassetteLabel.text = "Đang tải dữ liệu..."
        tvNowPlayingSong.text = channel.title
        tvDifficultyBadge.text = channel.level
        setupPlaylist() // Refresh list UI to show active item

        // Stop current
        stopPlayback()
        
        // Fetch content from AI
        fetchContentFromAI(channel.prompt)
    }

    private fun fetchContentFromAI(prompt: String) {
        btnPlayPause.isEnabled = false
        
        val chatHistory = listOf(Content(parts = listOf(Part(prompt)), role = "user"))
        val request = GeminiRequest(chatHistory)

        CoroutineScope(Dispatchers.IO).launch {
            try {
                val response = RetrofitClient.geminiApiService.generateContent(GEMINI_API_KEY, request)
                val aiResponseText = response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text
                
                withContext(Dispatchers.Main) {
                    btnPlayPause.isEnabled = true
                    if (aiResponseText != null) {
                        currentContentText = aiResponseText
                        // Show a snippet on the label or just start playing
                        tvCassetteLabel.text = "Đang phát..."
                        startSpeaking(currentContentText)
                    } else {
                        tvCassetteLabel.text = "Lỗi tải nội dung"
                        Toast.makeText(this@RadioActivity, "Không thể tải nội dung Radio", Toast.LENGTH_SHORT).show()
                    }
                }
            } catch (e: Exception) {
                Log.e("RadioActivity", "AI Error", e)
                withContext(Dispatchers.Main) {
                    btnPlayPause.isEnabled = true
                    tvCassetteLabel.text = "Lỗi kết nối"
                    Toast.makeText(this@RadioActivity, "Lỗi kết nối: ${e.message}", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    private fun startSpeaking(text: String) {
        if (::tts.isInitialized) {
            val params = Bundle()
            params.putString(TextToSpeech.Engine.KEY_PARAM_UTTERANCE_ID, "RADIO_TTS")
            
            // Start speaking
            tts.speak(text, TextToSpeech.QUEUE_FLUSH, params, "RADIO_TTS")
            
            // Update UI state
            isPlaying = true
            btnPlayPause.setImageResource(R.drawable.ic_pause) // Ensure you have ic_pause or reuse standard android resource
            startAnimation()
        }
    }

    private fun pausePlayback() {
        if (tts.isSpeaking) {
            tts.stop()
        }
        isPlaying = false
        btnPlayPause.setImageResource(R.drawable.ic_play)
        stopAnimation()
        tvCassetteLabel.text = "Đã tạm dừng"
    }

    private fun resumePlayback() {
        // TTS doesn't support resume from exact position easily without complex logic.
        // For simplicity, we restart or just continue if we had saved position (complex).
        // Let's restart the current text for this MVP version or assume "Resume" means "Play"
        startSpeaking(currentContentText)
    }

    private fun stopPlayback() {
        if (::tts.isInitialized && tts.isSpeaking) {
            tts.stop()
        }
        isPlaying = false
        btnPlayPause.setImageResource(R.drawable.ic_play)
        stopAnimation()
    }

    private fun startAnimation() {
        if (leftAnim?.isStarted == false) leftAnim?.start() else leftAnim?.resume()
        if (rightAnim?.isStarted == false) rightAnim?.start() else rightAnim?.resume()
    }

    private fun stopAnimation() {
        leftAnim?.pause()
        rightAnim?.pause()
    }

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            val result = tts.setLanguage(Locale.US)
            if (result == TextToSpeech.LANG_MISSING_DATA || result == TextToSpeech.LANG_NOT_SUPPORTED) {
                Toast.makeText(this, "Ngôn ngữ không được hỗ trợ", Toast.LENGTH_SHORT).show()
            } else {
                // TTS Ready
            }
        } else {
            Toast.makeText(this, "Khởi tạo giọng nói thất bại", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onDestroy() {
        if (::tts.isInitialized) {
            tts.stop()
            tts.shutdown()
        }
        super.onDestroy()
    }
}
