package com.example.myapplication

import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.ImageButton
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.core.content.FileProvider
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import java.io.File
import java.io.FileOutputStream

class InvoiceActivity : BaseActivity() {

    private lateinit var tvCoinsEarned: TextView
    private lateinit var tvTime: TextView
    private lateinit var tvStreak: TextView
    private lateinit var tvBrainCal: TextView
    private lateinit var btnBack: ImageButton
    private lateinit var btnShare: Button
    private lateinit var cardInvoice: View

    private val db = FirebaseFirestore.getInstance()
    private val userId = FirebaseAuth.getInstance().currentUser?.uid

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_invoice)
        
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        initViews()
        
        if (userId != null) {
            // Use a snapshot listener for real-time updates
            db.collection("users").document(userId)
                .addSnapshotListener { snapshot, e ->
                    if (e != null) {
                        Toast.makeText(this, "Lỗi tải dữ liệu", Toast.LENGTH_SHORT).show()
                        updateUI(0, 0, 0)
                        return@addSnapshotListener
                    }

                    if (snapshot != null && snapshot.exists()) {
                        val todayCoins = snapshot.getLong("todayCoins")?.toInt() ?: 0
                        val streakCount = snapshot.getLong("streakCount")?.toInt() ?: 0
                        val todayStudyTime = snapshot.getLong("todayStudyTime")?.toLong() ?: 0L
                        updateUI(todayCoins, streakCount, todayStudyTime)
                    } else {
                        updateUI(0, 0, 0)
                    }
                }
        } else {
            Toast.makeText(this, "Vui lòng đăng nhập để xem thống kê", Toast.LENGTH_SHORT).show()
            finish()
        }

        btnBack.setOnClickListener { finish() }
        btnShare.setOnClickListener { shareInvoice() }
    }

    private fun initViews() {
        tvCoinsEarned = findViewById(R.id.tv_coins_earned)
        tvTime = findViewById(R.id.tv_time)
        tvStreak = findViewById(R.id.tv_streak)
        tvBrainCal = findViewById(R.id.tv_brain_cal)
        btnBack = findViewById(R.id.btn_back)
        btnShare = findViewById(R.id.btn_share)
        cardInvoice = findViewById(R.id.card_invoice)
    }

    private fun updateUI(coins: Int, streak: Int, studyTimeInMillis: Long) {
        tvCoinsEarned.text = "+$coins"
        tvStreak.text = "$streak ngày"

        val totalMinutes = (studyTimeInMillis / 1000) / 60
        val totalHours = totalMinutes / 60
        val displayMinutes = totalMinutes % 60

        val timeString = when {
            totalHours > 0 -> "${totalHours}h ${displayMinutes}p"
            totalMinutes > 0 -> "${totalMinutes}p"
            studyTimeInMillis > 0 -> "1p" // If studied at all, show at least 1 minute
            else -> "0p"
        }
        tvTime.text = timeString
        
        // Brain Calories: (coins * 2) + (streak * 10)
        val calories = (coins * 2) + (streak * 10)
        tvBrainCal.text = "$calories kcal"
    }

    private fun shareInvoice() {
        cardInvoice.isDrawingCacheEnabled = true
        val bitmap = Bitmap.createBitmap(cardInvoice.drawingCache)
        cardInvoice.isDrawingCacheEnabled = false

        try {
            val cachePath = File(applicationContext.cacheDir, "images")
            cachePath.mkdirs()
            val imageFile = File(cachePath, "invoice_to_share.png")
            val stream = FileOutputStream(imageFile)
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, stream)
            stream.close()

            val contentUri = FileProvider.getUriForFile(this, "com.example.myapplication.provider", imageFile)

            if (contentUri != null) {
                val shareIntent = Intent().apply {
                    action = Intent.ACTION_SEND
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                    type = "image/png"
                    putExtra(Intent.EXTRA_STREAM, contentUri)
                }
                startActivity(Intent.createChooser(shareIntent, "Chia sẻ đến"))
            }
        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(this, "Lỗi khi chia sẻ hóa đơn.", Toast.LENGTH_SHORT).show()
        }
    }
}
