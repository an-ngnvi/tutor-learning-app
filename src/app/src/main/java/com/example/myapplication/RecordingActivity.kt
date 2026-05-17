package com.example.myapplication

import android.Manifest
import android.content.pm.PackageManager
import android.media.MediaPlayer
import android.media.MediaRecorder
import android.net.Uri
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Button
import android.widget.ImageButton
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import android.widget.VideoView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import com.cloudinary.android.MediaManager
import com.cloudinary.android.callback.ErrorInfo
import com.cloudinary.android.callback.UploadCallback
import com.example.myapplication.model.DubbingPost
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import java.io.File
import java.io.IOException
import java.util.Date
import java.util.UUID

class RecordingActivity : AppCompatActivity() {

    private lateinit var videoView: VideoView
    private lateinit var btnRecord: ImageButton
    private lateinit var progressBar: ProgressBar
    private lateinit var tvInstruction: TextView
    private lateinit var actionLayout: LinearLayout
    private lateinit var btnRetry: Button
    private lateinit var btnPlayReview: Button
    private lateinit var btnSubmit: Button
    private lateinit var btnBack: ImageButton

    private var mediaRecorder: MediaRecorder? = null
    private var audioFile: File? = null
    private var isRecording = false
    private var videoUrl: String = ""
    private var videoId: String = ""
    private var videoTitle: String = ""
    private var videoThumbnail: String = ""

    private val auth = FirebaseAuth.getInstance()
    private val db = FirebaseFirestore.getInstance()

    companion object {
        private const val TAG = "RecordingActivity"
        private const val REQUEST_RECORD_AUDIO_PERMISSION = 200
        
        // ĐÃ SỬA LẠI CLOUD NAME CHÍNH XÁC: drcaxuhnw
        private const val CLOUDINARY_CLOUD_NAME = "drcaxuhnw"
        
        private const val CLOUDINARY_UPLOAD_PRESET = "android_upload" 
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_recording)

        // Khởi tạo Cloudinary MediaManager
        try {
             MediaManager.get()
        } catch (e: IllegalStateException) {
            // Chưa khởi tạo
            val config: MutableMap<String, String> = HashMap()
            config["cloud_name"] = CLOUDINARY_CLOUD_NAME
            MediaManager.init(this, config)
        }

        // Get data from Intent
        videoUrl = intent.getStringExtra("VIDEO_URL") ?: ""
        videoId = intent.getStringExtra("VIDEO_ID") ?: ""
        videoTitle = intent.getStringExtra("VIDEO_TITLE") ?: ""
        videoThumbnail = intent.getStringExtra("VIDEO_THUMBNAIL") ?: ""

        initViews()
        setupVideo()
        setupListeners()
    }

    private fun initViews() {
        videoView = findViewById(R.id.video_view)
        btnRecord = findViewById(R.id.btn_record)
        progressBar = findViewById(R.id.progressBar)
        tvInstruction = findViewById(R.id.tv_instruction)
        actionLayout = findViewById(R.id.action_buttons_layout)
        btnRetry = findViewById(R.id.btn_retry)
        btnPlayReview = findViewById(R.id.btn_play_review)
        btnSubmit = findViewById(R.id.btn_submit)
    }

    private fun setupVideo() {
        if (videoUrl.isNotEmpty()) {
            progressBar.visibility = View.VISIBLE
            videoView.setVideoURI(Uri.parse(videoUrl))
            
            videoView.setOnPreparedListener { mp ->
                progressBar.visibility = View.GONE
                mp.setVolume(0f, 0f) // Mute original audio
                mp.isLooping = false
                
                // QUAN TRỌNG: Tua đến frame đầu tiên để không bị màn hình đen
                videoView.seekTo(100) 
            }
            
            videoView.setOnCompletionListener {
                if (isRecording) stopRecording()
            }
            
            videoView.setOnErrorListener { mp, what, extra ->
                progressBar.visibility = View.GONE
                Toast.makeText(this@RecordingActivity, "Không thể tải video. Vui lòng kiểm tra mạng.", Toast.LENGTH_SHORT).show()
                true
            }
        } else {
            Toast.makeText(this@RecordingActivity, "Video URL not found", Toast.LENGTH_SHORT).show()
            progressBar.visibility = View.GONE
        }
    }

    private fun setupListeners() {
        btnRecord.setOnClickListener {
            if (checkPermissions()) {
                if (!isRecording) {
                    startRecording()
                } else {
                    stopRecording()
                }
            } else {
                requestPermissions()
            }
        }

        btnRetry.setOnClickListener {
            resetRecordingState()
        }

        btnPlayReview.setOnClickListener {
            playReview()
        }

        btnSubmit.setOnClickListener {
            if (audioFile != null && audioFile!!.exists() && audioFile!!.length() > 0) {
                Log.d(TAG, "Attempting to upload: ${audioFile?.absolutePath}, exists: ${audioFile?.exists()}, size: ${audioFile?.length()}")
                uploadSubmission()
            } else {
                Toast.makeText(this@RecordingActivity, "Vui lòng ghi âm trước khi gửi! Hoặc file ghi âm bị lỗi.", Toast.LENGTH_SHORT).show()
                Log.e(TAG, "Audio file does not exist or is empty. Path: ${audioFile?.absolutePath}, exists: ${audioFile?.exists()}, size: ${audioFile?.length()}")
            }
        }
    }

    private fun startRecording() {
        // Đảm bảo audioFile cũ đã được dọn dẹp trước khi tạo cái mới
        audioFile?.delete()
        audioFile = null

        val outputDir = externalCacheDir
        try {
            audioFile = File.createTempFile("dubbing_audio", ".3gp", outputDir)
            Log.d(TAG, "Created temp audio file: ${audioFile?.absolutePath}")
        } catch (e: IOException) {
            Log.e(TAG, "Failed to create temp audio file", e)
            Toast.makeText(this@RecordingActivity, "Lỗi tạo file ghi âm: ${e.message}", Toast.LENGTH_SHORT).show()
            return
        }

        mediaRecorder = MediaRecorder().apply {
            setAudioSource(MediaRecorder.AudioSource.MIC)
            setOutputFormat(MediaRecorder.OutputFormat.THREE_GPP)
            setAudioEncoder(MediaRecorder.AudioEncoder.AMR_NB)
            setOutputFile(audioFile?.absolutePath)
            try {
                prepare()
                start()
                isRecording = true
                
                // Update UI
                btnRecord.setImageResource(R.drawable.ic_stop)
                btnRecord.backgroundTintList = ContextCompat.getColorStateList(this@RecordingActivity, R.color.dark_gray)
                tvInstruction.text = "Đang ghi âm..."
                actionLayout.visibility = View.GONE
                
                // Start video from beginning
                videoView.seekTo(0)
                videoView.start()
                
            } catch (e: IOException) {
                Log.e(TAG, "Failed to start recording", e)
                Toast.makeText(this@RecordingActivity, "Lỗi bắt đầu ghi âm: ${e.message}", Toast.LENGTH_SHORT).show()
                e.printStackTrace()
            } catch (e: IllegalStateException) {
                Log.e(TAG, "IllegalStateException when starting recording", e)
                Toast.makeText(this@RecordingActivity, "Lỗi trạng thái ghi âm: ${e.message}", Toast.LENGTH_SHORT).show()
                e.printStackTrace()
            }
        }
    }

    private fun stopRecording() {
        try {
            mediaRecorder?.apply {
                stop()
                release()
            }
            Log.d(TAG, "Stopped recording. File size: ${audioFile?.length()} bytes, path: ${audioFile?.absolutePath}")
        } catch (e: Exception) {
            Log.e(TAG, "Failed to stop recording", e)
            Toast.makeText(this@RecordingActivity, "Lỗi dừng ghi âm: ${e.message}", Toast.LENGTH_SHORT).show()
            e.printStackTrace()
        }
        mediaRecorder = null
        isRecording = false
        
        // Stop video
        if (videoView.isPlaying) {
            videoView.pause()
        }
        videoView.seekTo(0) // Reset to start for review

        // Update UI
        btnRecord.setImageResource(R.drawable.ic_mic)
        btnRecord.backgroundTintList = ContextCompat.getColorStateList(this@RecordingActivity, R.color.color_error) // Red back
        tvInstruction.text = "Đã ghi âm xong"
        actionLayout.visibility = View.VISIBLE
    }

    private fun playReview() {
        // Play video (muted) and audio file together
        videoView.seekTo(0)
        videoView.start()
        
        val mediaPlayer = MediaPlayer()
        try {
            mediaPlayer.setDataSource(audioFile?.absolutePath)
            mediaPlayer.prepare()
            mediaPlayer.start()
            
            Toast.makeText(this@RecordingActivity, "Đang phát lại...", Toast.LENGTH_SHORT).show()
        } catch (e: IOException) {
            Log.e(TAG, "Failed to play review audio", e)
            Toast.makeText(this@RecordingActivity, "Lỗi phát lại audio: ${e.message}", Toast.LENGTH_SHORT).show()
            e.printStackTrace()
        } catch (e: IllegalStateException) {
            Log.e(TAG, "IllegalStateException when playing review audio", e)
            Toast.makeText(this@RecordingActivity, "File ghi âm bị lỗi hoặc không sẵn sàng để phát.", Toast.LENGTH_SHORT).show()
            e.printStackTrace()
        }
    }
    
    private fun resetRecordingState() {
        actionLayout.visibility = View.GONE
        tvInstruction.text = "Nhấn nút micro để bắt đầu lồng tiếng"
        videoView.seekTo(100) // Show thumbnail again
        
        // Reset button color
        btnRecord.backgroundTintList = ContextCompat.getColorStateList(this@RecordingActivity, R.color.color_error)
        // Xóa file audio cũ nếu có
        audioFile?.delete()
        audioFile = null
        Log.d(TAG, "Recording state reset. Audio file deleted.")
    }

    private fun uploadSubmission() {
        val currentUser = auth.currentUser
        if (currentUser == null) {
            Toast.makeText(this@RecordingActivity, "Bạn cần đăng nhập để gửi bài!", Toast.LENGTH_SHORT).show()
            return
        }

        progressBar.visibility = View.VISIBLE
        btnSubmit.isEnabled = false
        actionLayout.visibility = View.GONE
        Toast.makeText(this@RecordingActivity, "Đang tải lên Cloudinary...", Toast.LENGTH_SHORT).show()

        val fileToUpload = audioFile
        if (fileToUpload == null || !fileToUpload.exists() || fileToUpload.length() == 0L) {
            Log.e(TAG, "Audio file is null, does not exist, or is empty before upload attempt. Path: ${fileToUpload?.absolutePath}")
            Toast.makeText(this@RecordingActivity, "Lỗi: File ghi âm không hợp lệ để tải lên.", Toast.LENGTH_SHORT).show()
            progressBar.visibility = View.GONE
            btnSubmit.isEnabled = true
            actionLayout.visibility = View.VISIBLE
            return
        }
        
        // Tải lên Cloudinary VỚI PRESET UNSIGNED
        MediaManager.get().upload(fileToUpload.absolutePath)
            .unsigned(CLOUDINARY_UPLOAD_PRESET) // QUAN TRỌNG: Sử dụng unsigned preset
            .option("resource_type", "auto")
            .option("folder", "dubbing_audios/${currentUser.uid}")
            .option("public_id", "dubbing_audio_${UUID.randomUUID()}")
            .callback(object : UploadCallback {
                override fun onStart(requestId: String?) {
                    Log.d(TAG, "Cloudinary Upload Started")
                }

                override fun onProgress(requestId: String?, bytes: Long, totalBytes: Long) {
                    val progress = (bytes * 100 / totalBytes).toInt()
                    Log.d(TAG, "Cloudinary Upload Progress: $progress%")
                }

                override fun onSuccess(requestId: String?, resultData: Map<Any?, Any?>?) {
                    Log.d(TAG, "Cloudinary Upload Success: $resultData")
                    val audioUrl = resultData?.get("secure_url") as String?
                    if (audioUrl != null) {
                        fileToUpload.delete()
                        savePostToFirestore(audioUrl, currentUser.uid, currentUser.email ?: "Unknown")
                    } else {
                        Log.e(TAG, "Cloudinary: secure_url not found in result.")
                        Toast.makeText(this@RecordingActivity, "Lỗi tải lên Cloudinary: Không tìm thấy URL file.", Toast.LENGTH_SHORT).show()
                        progressBar.visibility = View.GONE
                        btnSubmit.isEnabled = true
                        actionLayout.visibility = View.VISIBLE
                    }
                }

                override fun onError(requestId: String?, error: ErrorInfo?) {
                    Log.e(TAG, "Cloudinary Upload Error: ${error?.description}")
                    Toast.makeText(this@RecordingActivity, "Lỗi tải lên Cloudinary: ${error?.description}", Toast.LENGTH_SHORT).show()
                    progressBar.visibility = View.GONE
                    btnSubmit.isEnabled = true
                    actionLayout.visibility = View.VISIBLE
                }

                override fun onReschedule(requestId: String?, error: ErrorInfo?) {
                     Log.d(TAG, "Cloudinary Upload Rescheduled")
                }
            })
            .dispatch()
    }

    private fun savePostToFirestore(audioUrl: String, userId: String, userName: String) {
        val postId = UUID.randomUUID().toString()
        val displayUserName = auth.currentUser?.displayName ?: userName.substringBefore("@")
        
        val post = DubbingPost(
            id = postId,
            userId = userId,
            userName = displayUserName,
            videoId = videoId,
            videoTitle = videoTitle, 
            thumbnailUrl = videoThumbnail, 
            audioUrl = audioUrl,
            timestamp = Timestamp(Date()),
            voteCount = 0
        )

        db.collection("dubbing_posts").document(postId).set(post)
            .addOnSuccessListener {
                progressBar.visibility = View.GONE
                Toast.makeText(this@RecordingActivity, "Gửi bài thành công!", Toast.LENGTH_SHORT).show()
                finish()
            }
            .addOnFailureListener { e ->
                progressBar.visibility = View.GONE
                btnSubmit.isEnabled = true
                actionLayout.visibility = View.VISIBLE
                Toast.makeText(this@RecordingActivity, "Lỗi lưu bài viết: ${e.message}", Toast.LENGTH_SHORT).show()
                Log.e(TAG, "Save post to Firestore failed", e)
            }
    }

    private fun checkPermissions(): Boolean {
        val recordAudioPermission = ContextCompat.checkSelfPermission(this@RecordingActivity, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED
        val readStoragePermission = ContextCompat.checkSelfPermission(this@RecordingActivity, Manifest.permission.READ_EXTERNAL_STORAGE) == PackageManager.PERMISSION_GRANTED
        val writeStoragePermission = ContextCompat.checkSelfPermission(this@RecordingActivity, Manifest.permission.WRITE_EXTERNAL_STORAGE) == PackageManager.PERMISSION_GRANTED

        return recordAudioPermission && readStoragePermission && writeStoragePermission
    }

    private fun requestPermissions() {
        ActivityCompat.requestPermissions(
            this@RecordingActivity,
            arrayOf(
                Manifest.permission.RECORD_AUDIO,
                Manifest.permission.READ_EXTERNAL_STORAGE,
                Manifest.permission.WRITE_EXTERNAL_STORAGE
            ),
            REQUEST_RECORD_AUDIO_PERMISSION
        )
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == REQUEST_RECORD_AUDIO_PERMISSION) {
            if (grantResults.isNotEmpty() && grantResults.all { it == PackageManager.PERMISSION_GRANTED }) {
                Toast.makeText(this@RecordingActivity, "Quyền đã được cấp.", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(this@RecordingActivity, "Quyền ghi âm và lưu trữ bị từ chối. Không thể lồng tiếng.", Toast.LENGTH_LONG).show()
                finish()
            }
        }
    }
}
