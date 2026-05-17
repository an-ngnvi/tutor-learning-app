package com.example.myapplication

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class SplashActivity : AppCompatActivity() {

    private lateinit var firebaseAuth: FirebaseAuth

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_splash)

        firebaseAuth = FirebaseAuth.getInstance()

        Handler(Looper.getMainLooper()).postDelayed({
            val currentUser = firebaseAuth.currentUser
            if (currentUser != null) {
                // User is already logged in, check role before redirecting
                checkUserRoleAndRedirect(currentUser.uid)
            } else {
                // User is not logged in, go to LoginActivity
                startActivity(Intent(this, LoginActivity::class.java))
                finish()
            }
        }, 1500) // 1.5 second delay
    }

    private fun checkUserRoleAndRedirect(userId: String) {
        val db = FirebaseFirestore.getInstance()
        db.collection("users").document(userId).get()
            .addOnSuccessListener { document ->
                if (document != null && document.exists()) {
                    val role = document.getString("role") ?: "student"
                    val status = document.getString("status") ?: "active"

                    when (role) {
                        "admin" -> {
                            startActivity(Intent(this, AdminMainActivity::class.java))
                        }
                        "tutor" -> {
                            if (status == "active") {
                                startActivity(Intent(this, TutorMainActivity::class.java))
                            } else {
                                Toast.makeText(this, "Tài khoản gia sư chưa được duyệt hoặc đã bị khóa.", Toast.LENGTH_LONG).show()
                                firebaseAuth.signOut()
                                startActivity(Intent(this, LoginActivity::class.java))
                            }
                        }
                        else -> { // Student or other
                            startActivity(Intent(this, MainActivity::class.java))
                        }
                    }
                } else {
                    // Document not found, default to MainActivity
                    startActivity(Intent(this, MainActivity::class.java))
                }
                finish() // Finish SplashActivity after redirection
            }
            .addOnFailureListener {
                // Error fetching user data, maybe network issue. 
                // For safety, go to LoginActivity or maybe MainActivity.
                // Here we default to MainActivity to allow offline access if appropriate, 
                // or LoginActivity to force re-login. Let's go to MainActivity as a fallback.
                startActivity(Intent(this, MainActivity::class.java))
                finish()
            }
    }
}
