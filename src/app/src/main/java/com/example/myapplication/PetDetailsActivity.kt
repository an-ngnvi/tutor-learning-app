package com.example.myapplication

import android.os.Bundle
import android.widget.ImageView
import android.widget.ProgressBar
import android.widget.TextView
import androidx.appcompat.widget.Toolbar
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration

class PetDetailsActivity : BaseActivity() {

    private lateinit var db: FirebaseFirestore
    private lateinit var currentUserId: String
    private var petListener: ListenerRegistration? = null

    private lateinit var petImageDetails: ImageView
    private lateinit var petNameDetails: TextView
    private lateinit var petLevelDetails: TextView
    private lateinit var petExpProgress: ProgressBar
    private lateinit var petExpText: TextView
    private lateinit var tvPetDescription: TextView // Khai báo TextView mô tả

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_pet_details)

        db = FirebaseFirestore.getInstance()
        currentUserId = FirebaseAuth.getInstance().currentUser?.uid ?: ""

        val toolbar = findViewById<Toolbar>(R.id.toolbar)
        setSupportActionBar(toolbar)
        supportActionBar?.title = "Thông tin thú cưng"
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        toolbar.setNavigationOnClickListener { onBackPressedDispatcher.onBackPressed() }

        petImageDetails = findViewById(R.id.pet_image_details)
        petNameDetails = findViewById(R.id.pet_name_details)
        petLevelDetails = findViewById(R.id.pet_level_details)
        petExpProgress = findViewById(R.id.pet_exp_progress)
        petExpText = findViewById(R.id.pet_exp_text)
        tvPetDescription = findViewById(R.id.tv_pet_description) // Ánh xạ mô tả

        if (currentUserId.isNotEmpty()) {
            setupPetListener()
        } else {
            finish()
        }
    }

    private fun setupPetListener() {
        val petRef = db.collection("user_pets").document(currentUserId)
        petListener = petRef.addSnapshotListener { snapshot, error ->
            if (error != null || snapshot == null || !snapshot.exists()) {
                return@addSnapshotListener
            }
            
            val petName = snapshot.getString("name") ?: "Thú cưng"
            val type = snapshot.getString("type") ?: "cat"
            val level = snapshot.getLong("level")?.toInt() ?: 1
            // Use getDouble for exp to avoid potential cast exceptions, then convert to Int
            val exp = snapshot.getDouble("exp")?.toInt() ?: 0
            
            // Lấy mô tả: Nếu trong user_pets không có, ta sẽ hiện mặc định dựa trên loại
            val description = snapshot.getString("description") ?: getDefaultDescription(type)

            updateUi(petName, type, level, exp, description)
        }
    }

    private fun getDefaultDescription(type: String): String {
        return if (type == "bo") {
            "Bò Nắm là một người bạn vô cùng chăm chỉ. Càng học tập nhiều, Bò Nắm sẽ càng lớn nhanh và trở nên mạnh mẽ hơn để bảo vệ hành trình chinh phục tri thức của bạn!"
        } else {
            "Mèo Mun tinh nghịch và đáng yêu. Chú mèo này sẽ luôn bên cạnh cổ vũ bạn trong mỗi giờ học căng thẳng."
        }
    }

    private fun updateUi(name: String, type: String, level: Int, exp: Int, description: String) {
        val expForNextLevel = PetUtils.getExpForNextLevel(level)
        petNameDetails.text = name
        petLevelDetails.text = "Level $level"
        tvPetDescription.text = description // Hiển thị nội dung mô tả

        if (level >= PetUtils.MAX_LEVEL) {
            petExpProgress.max = 1
            petExpProgress.progress = 1
            petExpText.text = "Max Level"
        } else {
            petExpProgress.max = expForNextLevel
            petExpProgress.progress = exp
            petExpText.text = "$exp / $expForNextLevel EXP"
        }

        val imageResId = if (type == "bo") {
            resources.getIdentifier("bo$level", "drawable", packageName)
        } else {
            when (level) {
                1 -> R.drawable.ic_cat
                2 -> R.drawable.ic_cat_level_2
                3 -> R.drawable.ic_cat_level_3
                4 -> R.drawable.ic_cat_level_4
                5 -> R.drawable.ic_cat_level_5
                6 -> R.drawable.ic_cat_level_6
                7 -> R.drawable.ic_cat_level_7
                else -> R.drawable.ic_cat
            }
        }
        
        if (imageResId != 0) {
            petImageDetails.setImageResource(imageResId)
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        petListener?.remove()
    }
}
