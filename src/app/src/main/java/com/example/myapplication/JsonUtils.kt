package com.example.myapplication

import android.content.Context
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import java.io.IOException

object JsonUtils {

    /**
     * Đọc và phân tích cú pháp một file JSON từ thư mục assets thành một danh sách các VocabularyItem.
     * @param context Context để truy cập assets.
     * @param fileName Tên của file JSON (ví dụ: "family_vocabulary.json").
     * @return Danh sách các VocabularyItem hoặc null nếu có lỗi.
     */
    fun loadVocabularyFromAsset(context: Context, fileName: String): List<VocabularyItem>? {
        return try {
            val jsonString = context.assets.open(fileName).bufferedReader().use { it.readText() }
            val listType = object : TypeToken<List<VocabularyItem>>() {}.type
            Gson().fromJson(jsonString, listType)
        } catch (ioException: IOException) {
            ioException.printStackTrace()
            null // Trả về null nếu không tìm thấy file hoặc có lỗi đọc
        }
    }
}
