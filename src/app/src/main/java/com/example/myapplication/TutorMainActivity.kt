package com.example.myapplication

import android.content.Intent
import android.os.Bundle
import android.util.Base64
import android.view.Menu
import android.view.MenuItem
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import androidx.cardview.widget.CardView
import com.bumptech.glide.Glide
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class TutorMainActivity : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth
    private lateinit var db: FirebaseFirestore
    private lateinit var tvTutorName: TextView
    private lateinit var ivTutorAvatar: ImageView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_tutor_main)

        auth = FirebaseAuth.getInstance()
        db = FirebaseFirestore.getInstance()

        val toolbar = findViewById<Toolbar>(R.id.toolbar)
        setSupportActionBar(toolbar)

        tvTutorName = findViewById(R.id.tv_tutor_name)
        ivTutorAvatar = findViewById(R.id.iv_tutor_avatar)
        
        val btnLogout = findViewById<Button>(R.id.btn_logout_tutor)
        val findFriendsCard = findViewById<CardView>(R.id.find_friends_card)
        val updateProfileCard = findViewById<CardView>(R.id.update_profile_card)
        val coursesCard = findViewById<CardView>(R.id.schedules_card)
        val courseGroupsCard = findViewById<CardView>(R.id.course_groups_card)
        val qaCard = findViewById<CardView>(R.id.qa_card)

        btnLogout.setOnClickListener {
            auth.signOut()
            val intent = Intent(this, LoginActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
        }

        findFriendsCard.setOnClickListener {
            val intent = Intent(this, FriendsActivity::class.java)
            intent.putExtra("IS_TUTOR", true) // Gửi flag báo là gia sư đang dùng
            startActivity(intent)
        }

        updateProfileCard.setOnClickListener {
            val intent = Intent(this, ProfileDetailActivity::class.java)
            intent.putExtra("userId", auth.currentUser?.uid)
            startActivity(intent)
        }

        coursesCard.setOnClickListener {
            startActivity(Intent(this, TutorCoursesActivity::class.java))
        }

        courseGroupsCard.setOnClickListener {
            startActivity(Intent(this, CourseGroupsActivity::class.java))
        }

        qaCard.setOnClickListener {
            startActivity(Intent(this, GroupActivity::class.java))
        }
    }

    override fun onResume() {
        super.onResume()
        loadUserProfile()
    }

    private fun loadUserProfile() {
        auth.currentUser?.uid?.let { uid ->
            db.collection("users").document(uid).get().addOnSuccessListener { doc ->
                if (doc != null && doc.exists()) {
                    tvTutorName.text = doc.getString("name") ?: "Gia sư"
                    
                    val avatarBase64 = doc.getString("avatarBase64")
                    if (!avatarBase64.isNullOrEmpty()) {
                        try {
                            val decodedString = Base64.decode(avatarBase64, Base64.DEFAULT)
                            Glide.with(this)
                                .load(decodedString)
                                .placeholder(R.drawable.ic_profile)
                                .error(R.drawable.ic_profile)
                                .into(ivTutorAvatar)
                        } catch (e: Exception) {
                            e.printStackTrace()
                            ivTutorAvatar.setImageResource(R.drawable.ic_profile)
                        }
                    } else {
                        ivTutorAvatar.setImageResource(R.drawable.ic_profile)
                    }
                }
            }
        }
    }

    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.main_menu, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.action_chat -> {
                startActivity(Intent(this, UserListActivity::class.java))
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }
}
