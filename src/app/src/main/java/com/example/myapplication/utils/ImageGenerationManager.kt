package com.example.myapplication.utils

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.Base64
import android.util.Log
import com.example.myapplication.BuildConfig
import com.example.myapplication.network.ImageGenerationRequest
import com.example.myapplication.network.ImageParameters
import com.example.myapplication.network.ImagePrompt
import com.example.myapplication.network.RetrofitClient
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.lang.IllegalArgumentException

object ImageGenerationManager {

    private const val TAG = "ImageGenerationManager"
    private val GEMINI_API_KEY = BuildConfig.GEMINI_API_KEY

    /**
     * Tạo, lưu và trả về đường dẫn đến ảnh.
     * Nếu ảnh đã tồn tại, nó chỉ trả về đường dẫn.
     */
    suspend fun getOrGenerateImage(context: Context, vocabularyWord: String): String? {
        val imageFile = getImageFile(context, vocabularyWord)

        // Nếu file đã tồn tại, trả về đường dẫn của nó
        if (imageFile.exists() && imageFile.length() > 0) {
            Log.d(TAG, "Image for '$vocabularyWord' already exists. Path: ${imageFile.absolutePath}")
            return imageFile.absolutePath
        }

        // Nếu chưa tồn tại, tạo ảnh mới
        Log.d(TAG, "Generating new image for '$vocabularyWord'...")
        val prompt = "A cute, simple, cartoon-style drawing of a '$vocabularyWord', on a clean white background."
        val request = ImageGenerationRequest(
            instances = listOf(ImagePrompt(prompt)),
            parameters = ImageParameters(sampleCount = 1, aspectRatio = "1:1")
        )

        return try {
            val response = RetrofitClient.geminiApiService.generateImage(GEMINI_API_KEY, request)
            val base64String = response.predictions?.firstOrNull()?.bytesBase64Encoded

            if (base64String != null) {
                val bitmap = decodeBase64ToBitmap(base64String)
                saveBitmapToFile(imageFile, bitmap)
            } else {
                Log.e(TAG, "Failed to generate image: No prediction found in response.")
                null
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error during image generation API call", e)
            null
        }
    }

    /**
     * Lấy file ảnh dựa trên tên từ vựng.
     */
    private fun getImageFile(context: Context, vocabularyWord: String): File {
        val imageDir = File(context.filesDir, "vocab_images")
        if (!imageDir.exists()) {
            imageDir.mkdirs()
        }
        val safeFileName = vocabularyWord.replace(Regex("[^a-zA-Z0-9]"), "_").toLowerCase() + ".png"
        return File(imageDir, safeFileName)
    }

    /**
     * Giải mã chuỗi Base64 thành Bitmap.
     */
    private fun decodeBase64ToBitmap(base64String: String): Bitmap? {
        return try {
            val imageBytes = Base64.decode(base64String, Base64.DEFAULT)
            BitmapFactory.decodeByteArray(imageBytes, 0, imageBytes.size)
        } catch (e: IllegalArgumentException) {
            Log.e(TAG, "Base64 decoding failed", e)
            null
        }
    }

    /**
     * Lưu Bitmap vào file.
     */
    private suspend fun saveBitmapToFile(file: File, bitmap: Bitmap?): String? {
        if (bitmap == null) return null
        return withContext(Dispatchers.IO) {
            try {
                FileOutputStream(file).use {
                    bitmap.compress(Bitmap.CompressFormat.PNG, 90, it)
                }
                Log.d(TAG, "Successfully saved image to ${file.absolutePath}")
                file.absolutePath
            } catch (e: IOException) {
                Log.e(TAG, "Failed to save bitmap to file", e)
                null
            }
        }
    }
}
