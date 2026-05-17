package com.example.myapplication

import android.animation.AnimatorInflater
import android.animation.AnimatorSet
import android.content.Intent
import android.os.Bundle
import android.speech.tts.TextToSpeech
import android.widget.Button
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.widget.Toolbar
import androidx.cardview.widget.CardView
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import java.util.Locale
import kotlin.random.Random

class EnglishHubActivity : BaseActivity(), TextToSpeech.OnInitListener {

    private lateinit var tts: TextToSpeech
    private lateinit var flashcardContainer: CardView
    private lateinit var flashcardFront: CardView
    private lateinit var flashcardBack: CardView
    private lateinit var wordTextView: TextView
    private lateinit var phoneticTextView: TextView
    private lateinit var meaningTextView: TextView
    private lateinit var wordImageView: ImageView
    private lateinit var favoriteButton: ImageButton

    private val flashcards = mutableListOf<Flashcard>()
    private var currentCardIndex = 0
    private var isFront = true

    private lateinit var frontAnim: AnimatorSet
    private lateinit var backAnim: AnimatorSet

    private val lessonCompletionLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == RESULT_OK) {
            handleLessonCompletion()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_english_hub)

        val toolbar = findViewById<Toolbar>(R.id.toolbar)
        setSupportActionBar(toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        toolbar.setNavigationOnClickListener { onBackPressedDispatcher.onBackPressed() }

        tts = TextToSpeech(this, this)

        flashcardContainer = findViewById(R.id.flashcard_container)
        wordTextView = findViewById(R.id.word_text)
        phoneticTextView = findViewById(R.id.phonetic_text)
        meaningTextView = findViewById(R.id.meaning_text)
        wordImageView = findViewById(R.id.word_image)
        favoriteButton = findViewById(R.id.btn_favorite)

        val btnDislike = findViewById<ImageButton>(R.id.btn_dislike)
        val btnLike = findViewById<ImageButton>(R.id.btn_like)
        val btnSpeak = findViewById<ImageButton>(R.id.btn_speak)
        val exerciseButton = findViewById<Button>(R.id.exercise_button)

        flashcardFront = findViewById(R.id.flashcard_front)
        flashcardBack = findViewById(R.id.flashcard_back)

        loadFlashcards()
        setupAnimations()
        displayCurrentCard()

        flashcardContainer.setOnClickListener {
            flipCard()
        }

        btnDislike.setOnClickListener {
            moveToNextCard()
        }

        btnLike.setOnClickListener {
            moveToNextCard()
        }

        favoriteButton.setOnClickListener {
            toggleFavorite()
        }

        btnSpeak.setOnClickListener {
            speakWord()
        }

        exerciseButton.setOnClickListener {
            val intent = Intent(this, LessonSelectionActivity::class.java)
            lessonCompletionLauncher.launch(intent)
        }
    }

    private fun handleLessonCompletion() {
        val userId = FirebaseAuth.getInstance().currentUser?.uid
        if (userId != null) {
            val userDocRef = FirebaseFirestore.getInstance().collection("users").document(userId)

            // Guaranteed cat food
            userDocRef.update("inventory.cat_food", FieldValue.increment(1))
                .addOnSuccessListener {
                    Toast.makeText(this, "🎉 Bạn nhận được 1 Thức ăn cho mèo!", Toast.LENGTH_LONG).show()
                }

            // Guaranteed Lucky Box + 100 Coins
            val updates = mapOf(
                "inventory.lucky_box" to FieldValue.increment(1),
                "coins" to FieldValue.increment(100)
            )

            userDocRef.update(updates)
                .addOnSuccessListener {
                    Toast.makeText(this, "✨ Bạn nhận được 1 Hộp quà may mắn và 100 Xu!", Toast.LENGTH_LONG).show()
                }
            
            // Add EXP to pet
            PetUtils.addExp(userId, 10)
        }
    }

    private fun loadFlashcards() {
        flashcards.add(Flashcard("Ancient", "/ˈeɪnʃənt/", "Cổ xưa, cổ đại", R.drawable.ic_ancient_temple))
        flashcards.add(Flashcard("Technology", "/tɛkˈnɒləʤi/", "Công nghệ", R.drawable.ic_math))
        flashcards.add(Flashcard("Library", "/ˈlaɪbrəri/", "Thư viện", R.drawable.ic_book))
        flashcards.add(Flashcard("Victory", "/ˈvɪktəri/", "Chiến thắng", R.drawable.ic_trophy))
        flashcards.add(Flashcard("Knowledge", "/ˈnɒlɪʤ/", "Kiến thức", R.drawable.ic_book))
        flashcards.add(Flashcard("Future", "/ˈfjuːʧə/", "Tương lai", R.drawable.ic_trending_up))
        flashcards.add(Flashcard("Ephemeral", "/ɪˈfɛmərəl/", "Phù du, chóng tàn", R.drawable.ic_fire))
        flashcards.add(Flashcard("Eloquent", "/ˈɛləkwənt/", "Hùng hồn, có tài hùng biện", R.drawable.ic_dubbing))
        flashcards.add(Flashcard("Benevolent", "/bəˈnɛvələnt/", "Nhân từ, từ tâm", R.drawable.ic_achievement_mentor))
        flashcards.add(Flashcard("Conundrum", "/kəˈnʌndrəm/", "Câu hỏi hóc búa", R.drawable.ic_detective))
        flashcards.add(Flashcard("Diligent", "/ˈdɪlɪʤənt/", "Siêng năng, cần cù", R.drawable.ic_plant))
        flashcards.add(Flashcard("Exquisite", "/ɪkˈskwɪzɪt/", "Thanh tú, tuyệt đẹp", R.drawable.ic_ribbon))
        flashcards.add(Flashcard("Gregarious", "/ɡrɪˈɡɛəriəs/", "Thích giao du, hòa đồng", R.drawable.ic_profile))
        flashcards.add(Flashcard("Harmony", "/ˈhɑːməni/", "Sự hài hòa, hòa hợp", R.drawable.ic_radio))
        flashcards.add(Flashcard("Integrity", "/ɪnˈtɛɡrɪti/", "Chính trực, liêm chính", R.drawable.ic_achievement_crown))
        flashcards.add(Flashcard("Jubilant", "/ˈʤuːbɪlənt/", "Vui sướng, hân hoan", R.drawable.ic_cat))
        flashcards.add(Flashcard("Luminous", "/ˈluːmɪnəs/", "Sáng chói, rực rỡ", R.drawable.ic_fire))
        flashcards.add(Flashcard("Meticulous", "/mɪˈtɪkjʊləs/", "Tỉ mỉ, kỹ càng", R.drawable.ic_science))
        flashcards.add(Flashcard("Nostalgia", "/nɒsˈtælʤə/", "Nỗi nhớ nhà, hoài niệm", R.drawable.ic_radio))
        flashcards.add(Flashcard("Oblivion", "/əˈblɪvɪən/", "Sự lãng quên", R.drawable.ic_mystery_box))
    }

    private fun setupAnimations() {
        val scale = applicationContext.resources.displayMetrics.density
        flashcardFront.cameraDistance = 8000 * scale
        flashcardBack.cameraDistance = 8000 * scale

        frontAnim = AnimatorInflater.loadAnimator(applicationContext, R.animator.flashcard_front_animator) as AnimatorSet
        backAnim = AnimatorInflater.loadAnimator(applicationContext, R.animator.flashcard_back_animator) as AnimatorSet
    }

    private fun displayCurrentCard() {
        if (flashcards.isNotEmpty()) {
            val currentCard = flashcards[currentCardIndex]
            wordTextView.text = currentCard.word
            phoneticTextView.text = currentCard.phonetic
            meaningTextView.text = currentCard.meaning
            wordImageView.setImageResource(currentCard.imageResId)
            updateFavoriteButton()

            if (!isFront) {
                flipCard(true)
            }
        }
    }

    private fun moveToNextCard() {
        if (flashcards.isNotEmpty()) {
            currentCardIndex = (currentCardIndex + 1) % flashcards.size
            displayCurrentCard()
        }
    }

    private fun flipCard(instant: Boolean = false) {
        if (instant) {
            flashcardFront.alpha = 1f
            flashcardBack.alpha = 0f
            isFront = true
            return
        }

        if (isFront) {
            frontAnim.setTarget(flashcardFront)
            backAnim.setTarget(flashcardBack)
            frontAnim.start()
            backAnim.start()
            isFront = false
        } else {
            frontAnim.setTarget(flashcardBack)
            backAnim.setTarget(flashcardFront)
            backAnim.start()
            frontAnim.start()
            isFront = true
        }
    }

    private fun toggleFavorite() {
        if (flashcards.isNotEmpty()) {
            val currentCard = flashcards[currentCardIndex]
            currentCard.isFavorite = !currentCard.isFavorite
            updateFavoriteButton()
            val message = if (currentCard.isFavorite) "Đã thêm vào yêu thích" else "Đã bỏ yêu thích"
            Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
        }
    }

    private fun updateFavoriteButton() {
        if (flashcards.isNotEmpty()) {
            if (flashcards[currentCardIndex].isFavorite) {
                favoriteButton.setImageResource(R.drawable.ic_star_filled)
            } else {
                favoriteButton.setImageResource(R.drawable.ic_star_border)
            }
        }
    }

    private fun speakWord() {
        if (flashcards.isNotEmpty()) {
            val word = flashcards[currentCardIndex].word
            tts.speak(word, TextToSpeech.QUEUE_FLUSH, null, "")
        }
    }

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            val result = tts.setLanguage(Locale.US)
            if (result == TextToSpeech.LANG_MISSING_DATA || result == TextToSpeech.LANG_NOT_SUPPORTED) {
                Toast.makeText(this, "Ngôn ngữ không được hỗ trợ", Toast.LENGTH_SHORT).show()
            }
        } else {
            Toast.makeText(this, "Khởi tạo TextToSpeech thất bại", Toast.LENGTH_SHORT).show()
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
