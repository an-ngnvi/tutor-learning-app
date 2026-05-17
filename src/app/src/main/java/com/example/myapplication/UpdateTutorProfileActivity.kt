package com.example.myapplication

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.launch
import java.util.UUID

class UpdateTutorProfileActivity : AppCompatActivity() {

    private lateinit var etQualifications: EditText
    private lateinit var etExperience: EditText
    private lateinit var btnUploadProof: Button
    private lateinit var imgProofPreview: ImageView
    private lateinit var btnSubmit: Button

    private var proofImageUri: Uri? = null

    private val pickImage = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            proofImageUri = result.data?.data
            imgProofPreview.setImageURI(proofImageUri)
            imgProofPreview.visibility = ImageView.VISIBLE
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_update_tutor_profile)

        etQualifications = findViewById(R.id.et_qualifications)
        etExperience = findViewById(R.id.et_experience)
        btnUploadProof = findViewById(R.id.btn_upload_proof)
        imgProofPreview = findViewById(R.id.img_proof_preview)
        btnSubmit = findViewById(R.id.btn_submit)

        btnUploadProof.setOnClickListener {
            val intent = Intent(Intent.ACTION_GET_CONTENT)
            intent.type = "image/*"
            pickImage.launch(intent)
        }

        btnSubmit.setOnClickListener {
            uploadTutorInfo()
        }
    }

    private fun uploadTutorInfo() {
        val qualifications = etQualifications.text.toString().trim()
        val experience = etExperience.text.toString().trim()
        val imageUri = proofImageUri

        if (qualifications.isEmpty() || experience.isEmpty() || imageUri == null) {
            Toast.makeText(this, "Please fill all fields and upload proof", Toast.LENGTH_SHORT).show()
            return
        }

        btnSubmit.isEnabled = false

        lifecycleScope.launch {
            val imageBytes = contentResolver.openInputStream(imageUri)?.readBytes()
            if (imageBytes == null) {
                Toast.makeText(this@UpdateTutorProfileActivity, "Could not read image file.", Toast.LENGTH_SHORT).show()
                btnSubmit.isEnabled = true
                return@launch
            }

            val fileName = "tutor_proofs/${UUID.randomUUID()}.png"
            val uploadedUrl = SupabaseClient.uploadImage(
                bucketName = "image", 
                path = fileName,
                imageBytes = imageBytes
            )

            if (uploadedUrl == null) {
                Toast.makeText(this@UpdateTutorProfileActivity, "Failed to upload proof", Toast.LENGTH_SHORT).show()
                btnSubmit.isEnabled = true
                return@launch
            }
            
            val userId = FirebaseAuth.getInstance().currentUser?.uid
            if (userId == null) {
                 Toast.makeText(this@UpdateTutorProfileActivity, "User not logged in", Toast.LENGTH_SHORT).show()
                 btnSubmit.isEnabled = true
                 return@launch
            }

            val db = FirebaseFirestore.getInstance()
            val tutorInfo = hashMapOf(
                "qualifications" to qualifications,
                "experience" to experience,
                "proofUrl" to uploadedUrl,
                "isApproved" to false
            )

            db.collection("tutors").document(userId)
                .set(tutorInfo)
                .addOnSuccessListener {
                    Toast.makeText(this@UpdateTutorProfileActivity, "Information submitted for approval", Toast.LENGTH_LONG).show()
                    finish()
                }
                .addOnFailureListener { e ->
                    Toast.makeText(this@UpdateTutorProfileActivity, "Failed to submit information: ${e.message}", Toast.LENGTH_SHORT).show()
                    btnSubmit.isEnabled = true
                }
        }
    }
}
