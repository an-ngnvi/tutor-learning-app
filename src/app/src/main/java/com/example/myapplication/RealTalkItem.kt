package com.example.myapplication

/**
 * Đại diện cho một mục "Giao tiếp thực tế".
 * @param schoolEnglish Phiên bản "sách giáo khoa".
 * @param realLifeEnglish Phiên bản "đời thực".
 * @param tip Một mẹo hoặc giải thích về sự khác biệt.
 * @param audioFileName Tên file âm thanh cho câu nói đời thực (tùy chọn).
 * @param isRecording Trạng thái cho biết mục này có đang được ghi âm hay không.
 * @param userRecordingPath Đường dẫn đến file ghi âm của người dùng.
 */
data class RealTalkItem(
    val schoolEnglish: String,
    val realLifeEnglish: String,
    val tip: String,
    val audioFileName: String? = null,
    var isRecording: Boolean = false,
    var userRecordingPath: String? = null
)
