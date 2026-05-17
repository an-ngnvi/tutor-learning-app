package com.example.myapplication

import android.app.DatePickerDialog
import android.net.Uri
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.RadioButton
import android.widget.RadioGroup
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import androidx.lifecycle.lifecycleScope
import com.bumptech.glide.Glide
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.launch
import java.io.InputStream
import java.util.Calendar

class UpdateProfileActivity : AppCompatActivity() {

    private lateinit var firebaseAuth: FirebaseAuth
    private lateinit var db: FirebaseFirestore

    private lateinit var avatarImage: ImageView
    private lateinit var etName: EditText
    private lateinit var etFullName: EditText
    private lateinit var etPhoneNumber: EditText
    private lateinit var etBirthDate: EditText
    private lateinit var rgGender: RadioGroup
    private lateinit var etBio: EditText

    private var selectedImageUri: Uri? = null

    private val pickImage = registerForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        uri?.let {
            selectedImageUri = it
            Glide.with(this).load(it).into(avatarImage)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_update_profile)

        firebaseAuth = FirebaseAuth.getInstance()
        db = FirebaseFirestore.getInstance()

        val toolbar = findViewById<Toolbar>(R.id.toolbar)
        setSupportActionBar(toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        toolbar.setNavigationOnClickListener { onBackPressedDispatcher.onBackPressed() }

        avatarImage = findViewById(R.id.avatar_image)
        etName = findViewById(R.id.et_name)
        etFullName = findViewById(R.id.et_full_name)
        etPhoneNumber = findViewById(R.id.et_phone_number)
        etBirthDate = findViewById(R.id.et_birth_date)
        rgGender = findViewById(R.id.rg_gender)
        etBio = findViewById(R.id.et_bio)
        val btnChangeAvatar = findViewById<Button>(R.id.btn_change_avatar)
        val btnSave = findViewById<Button>(R.id.btn_save)

        loadUserData()

        btnChangeAvatar.setOnClickListener {
            pickImage.launch("image/*")
        }

        etBirthDate.setOnClickListener {
            showDatePickerDialog()
        }

        btnSave.setOnClickListener {
            saveProfile()
        }
    }

    private fun showDatePickerDialog() {
        val calendar = Calendar.getInstance()
        val year = calendar.get(Calendar.YEAR)
        val month = calendar.get(Calendar.MONTH)
        val day = calendar.get(Calendar.DAY_OF_MONTH)

        DatePickerDialog(this, { _, selectedYear, selectedMonth, selectedDay ->
            etBirthDate.setText("$selectedDay/${selectedMonth + 1}/$selectedYear")
        }, year, month, day).show()
    }

    private fun loadUserData() {
        val userId = firebaseAuth.currentUser?.uid
        if (userId != null) {
            db.collection("users").document(userId).get().addOnSuccessListener { document ->
                if (document != null) {
                    etName.setText(document.getString("name"))
                    etFullName.setText(document.getString("fullName"))
                    etPhoneNumber.setText(document.getString("phoneNumber"))
                    etBirthDate.setText(document.getString("birthDate"))
                    etBio.setText(document.getString("bio"))

                    when (document.getString("gender")) {
                        "Nam" -> rgGender.check(R.id.rb_male)
                        "Nữ" -> rgGender.check(R.id.rb_female)
                        "Khác" -> rgGender.check(R.id.rb_other)
                    }

                    val avatarUrl = document.getString("avatarUrl")
                    if (!avatarUrl.isNullOrEmpty()) {
                        Glide.with(this).load(avatarUrl).into(avatarImage)
                    }
                }
            }
        }
    }

    private fun saveProfile() {
        val name = etName.text.toString().trim()
        if (name.isEmpty()) {
            Toast.makeText(this, "Vui lòng nhập tên", Toast.LENGTH_SHORT).show()
            return
        }

        val imageUri = selectedImageUri
        if (imageUri != null) {
            lifecycleScope.launch {
                val imageBytes = contentResolver.openInputStream(imageUri)?.readBytes()
                if (imageBytes != null) {
                    val userId = firebaseAuth.currentUser!!.uid
                    val avatarUrl = SupabaseClient.uploadImage("image", "avatars/$userId.png", imageBytes)
                    if (avatarUrl != null) {
                        saveProfileData(name, avatarUrl)
                    } else {
                        Toast.makeText(this@UpdateProfileActivity, "Lỗi tải ảnh lên", Toast.LENGTH_SHORT).show()
                    }
                } else {
                    Toast.makeText(this@UpdateProfileActivity, "Không thể đọc được ảnh", Toast.LENGTH_SHORT).show()
                }
            }
        } else {
            saveProfileData(name, null)
        }
    }

    private fun saveProfileData(name: String, newAvatarUrl: String?) {
        val userId = firebaseAuth.currentUser!!.uid
        val userUpdates = mutableMapOf<String, Any>(
            "name" to name,
            "fullName" to etFullName.text.toString().trim(),
            "phoneNumber" to etPhoneNumber.text.toString().trim(),
            "birthDate" to etBirthDate.text.toString().trim(),
            "bio" to etBio.text.toString().trim()
        )

        val selectedGenderId = rgGender.checkedRadioButtonId
        if (selectedGenderId != -1) {
            val selectedRadioButton = findViewById<RadioButton>(selectedGenderId)
            userUpdates["gender"] = selectedRadioButton.text.toString()
        }

        if (newAvatarUrl != null) {
            userUpdates["avatarUrl"] = newAvatarUrl
        }

        db.collection("users").document(userId).update(userUpdates)
            .addOnSuccessListener {
                Toast.makeText(this, "Cập nhật thông tin thành công", Toast.LENGTH_SHORT).show()
                finish()
            }
            .addOnFailureListener { e ->
                Toast.makeText(this, "Cập nhật thất bại: ${e.message}", Toast.LENGTH_SHORT).show()
            }
    }
}
