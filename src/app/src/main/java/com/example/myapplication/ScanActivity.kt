package com.example.myapplication

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.drawable.BitmapDrawable
import android.net.Uri
import android.os.Bundle
import android.provider.MediaStore
import android.util.Base64
import android.util.Log
import android.view.View
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.example.myapplication.network.Content
import com.example.myapplication.network.GeminiRequest
import com.example.myapplication.network.InlineData
import com.example.myapplication.network.Part
import com.example.myapplication.network.RetrofitClient
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.progressindicator.LinearProgressIndicator
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream

class ScanActivity : AppCompatActivity() {

    private lateinit var previewImage: ImageView
    private lateinit var previewText: TextView
    private lateinit var resultText: TextView
    private lateinit var solveButton: Button
    private lateinit var progressBar: LinearProgressIndicator
    private lateinit var toolbar: MaterialToolbar

    private val GEMINI_API_KEY = BuildConfig.GEMINI_API_KEY

    private val takePictureLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == RESULT_OK) {
            val imageBitmap = result.data?.extras?.get("data") as Bitmap
            previewImage.setImageBitmap(imageBitmap)
            previewText.visibility = View.GONE
            resultText.text = "Hình ảnh đã sẵn sàng, nhấn 'Giải Bài Tập'."
            solveButton.isEnabled = true
        }
    }

    private val pickImageLauncher = registerForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        if (uri != null) {
            previewImage.setImageURI(uri)
            previewText.visibility = View.GONE
            resultText.text = "Hình ảnh đã sẵn sàng, nhấn 'Giải Bài Tập'."
            solveButton.isEnabled = true
        }
    }

    private val requestPermissionLauncher = registerForActivityResult(ActivityResultContracts.RequestPermission()) { isGranted ->
        if (isGranted) {
            openCamera()
        } else {
            Toast.makeText(this, "Permission denied", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_scan)

        initViews()
        setupToolbar()
        setupListeners()
    }

    private fun initViews() {
        toolbar = findViewById(R.id.toolbar)
        previewImage = findViewById(R.id.preview_image)
        previewText = findViewById(R.id.preview_text)
        resultText = findViewById(R.id.result_text)
        solveButton = findViewById(R.id.solve_button)
        progressBar = findViewById(R.id.progress_bar)

        // Initially, the solve button is disabled until an image is loaded
        solveButton.isEnabled = false
    }

    private fun setupToolbar() {
        setSupportActionBar(toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        toolbar.setNavigationOnClickListener { finish() }
    }

    private fun setupListeners() {
        findViewById<Button>(R.id.capture_button).setOnClickListener {
            when {
                ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED -> {
                    openCamera()
                }
                else -> {
                    requestPermissionLauncher.launch(Manifest.permission.CAMERA)
                }
            }
        }

        findViewById<Button>(R.id.upload_button).setOnClickListener {
            pickImageLauncher.launch("image/*")
        }

        solveButton.setOnClickListener {
            val drawable = previewImage.drawable
            if (drawable != null && drawable is BitmapDrawable) {
                val bitmap = drawable.bitmap
                solveWithGemini(bitmap)
            } else {
                Toast.makeText(this, "Vui lòng chọn hoặc chụp ảnh trước", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun openCamera() {
        val takePictureIntent = Intent(MediaStore.ACTION_IMAGE_CAPTURE)
        try {
            takePictureLauncher.launch(takePictureIntent)
        } catch (e: Exception) {
            Toast.makeText(this, "Could not open camera", Toast.LENGTH_SHORT).show()
        }
    }

    private fun solveWithGemini(bitmap: Bitmap) {
        progressBar.visibility = View.VISIBLE
        solveButton.isEnabled = false
        resultText.text = "Gia sư AI đang phân tích, vui lòng chờ..."

        CoroutineScope(Dispatchers.IO).launch {
            try {
                val base64Image = encodeBitmapToBase64(bitmap)

                val promptText = """
                    Bạn là một gia sư tiếng Anh giỏi. Hãy nhìn vào hình ảnh bài tập này và:
                    1. Nhận diện các câu hỏi trong ảnh.
                    2. Đưa ra đáp án chính xác cho từng câu.
                    3. Giải thích ngắn gọn tại sao lại chọn đáp án đó (ngữ pháp, từ vựng).
                    4. Dịch các câu đó sang tiếng Việt.
                    Trình bày câu trả lời một cách rõ ràng, dễ đọc, sử dụng xuống dòng để phân tách các phần.
                """.trimIndent()

                val request = GeminiRequest(
                    contents = listOf(
                        Content(
                            parts = listOf(
                                Part(text = promptText),
                                Part(
                                    inlineData = InlineData(mimeType = "image/jpeg", data = base64Image)
                                )
                            )
                        )
                    )
                )

                val response = RetrofitClient.geminiApiService.generateContent(GEMINI_API_KEY, request)
                val answer = response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text

                withContext(Dispatchers.Main) {
                    progressBar.visibility = View.GONE
                    solveButton.isEnabled = true
                    resultText.text = answer ?: "Không nhận được lời giải từ AI."
                }

            } catch (e: Exception) {
                Log.e("ScanActivity", "Gemini API Error", e)
                withContext(Dispatchers.Main) {
                    progressBar.visibility = View.GONE
                    solveButton.isEnabled = true
                    resultText.text = "Đã xảy ra lỗi: ${e.message}"
                }
            }
        }
    }

    private fun encodeBitmapToBase64(bitmap: Bitmap): String {
        val outputStream = ByteArrayOutputStream()
        bitmap.compress(Bitmap.CompressFormat.JPEG, 80, outputStream)
        val byteArray = outputStream.toByteArray()
        return Base64.encodeToString(byteArray, Base64.NO_WRAP)
    }
}
