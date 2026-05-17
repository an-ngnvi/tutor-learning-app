package com.example.myapplication

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.RadioButton
import android.widget.RadioGroup
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.UserProfileChangeRequest
import com.google.firebase.firestore.FirebaseFirestore

class RegisterActivity : AppCompatActivity() {

    private lateinit var firebaseAuth: FirebaseAuth
    private lateinit var db: FirebaseFirestore

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_register)

        firebaseAuth = FirebaseAuth.getInstance()
        db = FirebaseFirestore.getInstance()

        val btnRegister = findViewById<Button>(R.id.btn_register)
        val tvLogin = findViewById<TextView>(R.id.tv_login)
        val etName = findViewById<EditText>(R.id.et_name)
        val etEmail = findViewById<EditText>(R.id.et_email)
        val etPassword = findViewById<EditText>(R.id.et_password)
        val etConfirmPassword = findViewById<EditText>(R.id.et_confirm_password)
        
        // Tutor fields
        val rgRole = findViewById<RadioGroup>(R.id.rg_role)
        val rbStudent = findViewById<RadioButton>(R.id.rb_student)
        val rbTutor = findViewById<RadioButton>(R.id.rb_tutor)
        val layoutTutorInfo = findViewById<LinearLayout>(R.id.layout_tutor_info)
        val etQualification = findViewById<EditText>(R.id.et_qualification)
        val etExperience = findViewById<EditText>(R.id.et_experience)

        rgRole.setOnCheckedChangeListener { _, checkedId ->
            if (checkedId == R.id.rb_tutor) {
                layoutTutorInfo.visibility = View.VISIBLE
            } else {
                layoutTutorInfo.visibility = View.GONE
            }
        }

        btnRegister.setOnClickListener {
            val name = etName.text.toString().trim()
            val email = etEmail.text.toString().trim()
            val password = etPassword.text.toString().trim()
            val confirmPassword = etConfirmPassword.text.toString().trim()
            val isTutor = rbTutor.isChecked

            if (name.isEmpty() || email.isEmpty() || password.isEmpty() || confirmPassword.isEmpty()) {
                Toast.makeText(this, "Vui lòng điền đầy đủ thông tin", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (password != confirmPassword) {
                Toast.makeText(this, "Mật khẩu không khớp", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // Validate tutor info if selected
            var qualification = ""
            var experience = ""
            if (isTutor) {
                qualification = etQualification.text.toString().trim()
                experience = etExperience.text.toString().trim()
                if (qualification.isEmpty() || experience.isEmpty()) {
                    Toast.makeText(this, "Vui lòng điền thông tin bằng cấp và kinh nghiệm", Toast.LENGTH_SHORT).show()
                    return@setOnClickListener
                }
            }

            firebaseAuth.createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener { task ->
                    if (task.isSuccessful) {
                        val firebaseUser = firebaseAuth.currentUser
                        val userId = firebaseUser!!.uid

                        val profileUpdates = UserProfileChangeRequest.Builder()
                            .setDisplayName(name)
                            .build()

                        firebaseUser.updateProfile(profileUpdates)
                            .addOnCompleteListener { profileTask ->
                                if (profileTask.isSuccessful) {
                                    Log.d("RegisterActivity", "User profile updated.")
                                }
                            }

                        val user = hashMapOf(
                            "userId" to userId,
                            "name" to name,
                            "email" to email,
                            "coins" to 0,
                            "role" to if (isTutor) "tutor" else "student",
                            "status" to if (isTutor) "pending" else "active" // Tutors need approval
                        )

                        if (isTutor) {
                            user["qualification"] = qualification
                            user["experience"] = experience
                        }

                        db.collection("users").document(userId)
                            .set(user)
                            .addOnSuccessListener {
                                Log.d("RegisterActivity", "User profile created for $userId")
                                val message = if (isTutor) 
                                    "Đăng ký thành công! Vui lòng chờ Admin duyệt tài khoản." 
                                else 
                                    "Đăng ký thành công! Vui lòng đăng nhập."
                                
                                Toast.makeText(this, message, Toast.LENGTH_LONG).show()
                                finish()
                            }
                            .addOnFailureListener { e ->
                                Log.e("RegisterActivity", "Error creating user profile", e)
                                Toast.makeText(this, "Lỗi khi tạo hồ sơ: ${e.message}", Toast.LENGTH_LONG).show()
                            }
                    } else {
                        Toast.makeText(this, "Đăng ký thất bại: ${task.exception?.message}", Toast.LENGTH_LONG).show()
                    }
                }
        }

        tvLogin.setOnClickListener {
            finish()
        }
    }
}
