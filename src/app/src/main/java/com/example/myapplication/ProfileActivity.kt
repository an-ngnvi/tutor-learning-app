package com.example.myapplication

import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Bundle
import android.util.Base64
import android.view.View
import android.widget.Button
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import com.bumptech.glide.Glide
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import java.io.ByteArrayOutputStream
import java.text.NumberFormat
import java.util.Calendar
import java.util.Locale

class ProfileActivity : BaseActivity() {

    private lateinit var firebaseAuth: FirebaseAuth
    private lateinit var db: FirebaseFirestore
    private lateinit var avatarImage: ImageView
    private var petListenerRegistration: ListenerRegistration? = null
    private var isOwnProfile = true

    private val pickImage = registerForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        uri?.let { convertAndUploadImage(it) }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_profile)

        firebaseAuth = FirebaseAuth.getInstance()
        db = FirebaseFirestore.getInstance()
        val currentUser = firebaseAuth.currentUser

        avatarImage = findViewById(R.id.avatar_image)

        val userId = intent.getStringExtra("USER_ID") ?: currentUser?.uid

        if (userId != null) {
            isOwnProfile = userId == currentUser?.uid
            loadUserData(userId)
            if (isOwnProfile) {
                attachPetListener(userId)
            } else {
                findViewById<View>(R.id.pet_card)?.visibility = View.GONE
                findViewById<View>(R.id.settings_button)?.visibility = View.GONE
            }
        }

        if (isOwnProfile) {
            findViewById<ImageButton>(R.id.settings_button)?.setOnClickListener {
                startActivity(Intent(this, SettingsActivity::class.java))
            }

            avatarImage.setOnClickListener {
                pickImage.launch("image/*")
            }
        }

        findViewById<Button>(R.id.btn_friends).setOnClickListener {
            startActivity(Intent(this, FriendsActivity::class.java))
        }

        findViewById<Button>(R.id.btn_my_courses).setOnClickListener {
            startActivity(Intent(this, MyCoursesActivity::class.java))
        }

        setupPetButtons()
        initAchievements()
    }
    
    override fun onResume() {
        super.onResume()
        val userId = intent.getStringExtra("USER_ID") ?: firebaseAuth.currentUser?.uid
        if (userId != null) {
            loadWeeklyActivity(userId)
        }
    }

    private fun loadUserData(userId: String) {
        db.collection("users").document(userId).addSnapshotListener { document, error ->
            if (error != null) return@addSnapshotListener
            
            if (document != null && document.exists()) {
                findViewById<TextView>(R.id.name_text).text = document.getString("name") ?: "Người dùng"
                
                val streakCount = document.getLong("streakCount")?.toInt() ?: 0
                val streakTextView = findViewById<TextView>(R.id.streak_text)
                streakTextView.text = "⚡ Streak: $streakCount ngày"
                
                val avatarBase64 = document.getString("avatarBase64")
                if (!avatarBase64.isNullOrEmpty()) {
                    try {
                        val imageBytes = Base64.decode(avatarBase64, Base64.DEFAULT)
                        Glide.with(this).load(imageBytes).into(avatarImage)
                    } catch (e: Exception) {}
                }

                val lessons = document.getLong("lessonsCompleted") ?: 0L
                val wins = document.getLong("wins") ?: 0L
                val points = document.getLong("points") ?: 0L
                val badgesCount = (document.get("badges") as? List<*>)?.size ?: 0

                val level = (points / 1000) + 1
                val currentXp = points % 1000
                val maxXp = 1000

                findViewById<TextView>(R.id.level_text).text = "Level $level"
                findViewById<TextView>(R.id.xp_text).text = "$currentXp / $maxXp XP"
                findViewById<ProgressBar>(R.id.xp_progress).apply {
                    max = maxXp
                    progress = currentXp.toInt()
                }

                val userClass = document.getString("class") ?: "Thành viên"
                findViewById<TextView>(R.id.class_text).text = userClass

                updateStat(R.id.stat_lessons, R.drawable.ic_book, lessons.toString(), "Bài học")
                updateStat(R.id.stat_wins, R.drawable.ic_trophy, wins.toString(), "Thắng")
                updateStat(R.id.stat_badges, R.drawable.ic_ribbon, "$badgesCount/6", "Huy hiệu")
                updateStat(R.id.stat_points, R.drawable.ic_trending_up, NumberFormat.getInstance().format(points), "Điểm")
            }
        }
    }
    
    private fun loadWeeklyActivity(userId: String) {
        val calendar = Calendar.getInstance()
        calendar.set(Calendar.HOUR_OF_DAY, 0)
        calendar.set(Calendar.MINUTE, 0)
        calendar.set(Calendar.SECOND, 0)
        calendar.set(Calendar.MILLISECOND, 0)

        val currentDay = calendar.get(Calendar.DAY_OF_WEEK)
        val daysToSubtract = if (currentDay == Calendar.SUNDAY) 6 else currentDay - Calendar.MONDAY
        calendar.add(Calendar.DAY_OF_YEAR, -daysToSubtract)
        
        val startOfWeek = calendar.timeInMillis
        calendar.add(Calendar.DAY_OF_YEAR, 7)
        val endOfWeek = calendar.timeInMillis
        
        db.collection("users").document(userId).collection("daily_stats")
            .whereGreaterThanOrEqualTo("date", startOfWeek)
            .whereLessThan("date", endOfWeek)
            .get()
            .addOnSuccessListener { documents ->
                val dailyActivityMap = HashMap<Int, Int>()
                for (i in Calendar.SUNDAY..Calendar.SATURDAY) {
                    dailyActivityMap[i] = 0
                }
                for (doc in documents) {
                    val date = doc.getLong("date") ?: 0L
                    val activities = doc.getLong("activities")?.toInt() ?: 0
                    val cal = Calendar.getInstance()
                    cal.timeInMillis = date
                    val dayOfWeek = cal.get(Calendar.DAY_OF_WEEK)
                    dailyActivityMap[dayOfWeek] = activities
                }
                updateWeeklyChart(dailyActivityMap)
            }
    }
    
    private fun updateWeeklyChart(activityMap: Map<Int, Int>) {
        val maxActivity = 10 
        updateBar(R.id.pb_mon, activityMap[Calendar.MONDAY] ?: 0, maxActivity)
        updateBar(R.id.pb_tue, activityMap[Calendar.TUESDAY] ?: 0, maxActivity)
        updateBar(R.id.pb_wed, activityMap[Calendar.WEDNESDAY] ?: 0, maxActivity)
        updateBar(R.id.pb_thu, activityMap[Calendar.THURSDAY] ?: 0, maxActivity)
        updateBar(R.id.pb_fri, activityMap[Calendar.FRIDAY] ?: 0, maxActivity)
        updateBar(R.id.pb_sat, activityMap[Calendar.SATURDAY] ?: 0, maxActivity)
        updateBar(R.id.pb_sun, activityMap[Calendar.SUNDAY] ?: 0, maxActivity)
    }
    
    private fun updateBar(barId: Int, value: Int, max: Int) {
        val progressBar = findViewById<ProgressBar>(barId)
        if (progressBar != null) {
            progressBar.max = max
            progressBar.progress = value
        }
    }

    private fun initAchievements() {
        updateAchievement(R.id.achievement_1, R.drawable.ic_book, "Thánh Từ Vựng", "Chinh phục 1000 từ")
        updateAchievement(R.id.achievement_2, R.drawable.ic_math, "Kẻ Hủy Diệt", "Hoàn thành 500 bài toán")
        updateAchievement(R.id.achievement_3, R.drawable.ic_swords, "Chiến Thần", "Thắng 100 trận")
        updateAchievement(R.id.achievement_4, R.drawable.ic_fire, "Streak Master", "Duy trì 30 ngày")
        updateAchievement(R.id.achievement_5, R.drawable.ic_achievement_mentor, "Gia Sư Vàng", "Giúp đỡ 50 bạn")
        updateAchievement(R.id.achievement_6, R.drawable.ic_achievement_crown, "Bá Chủ", "Dẫn đầu bảng")
    }

    private fun updateStat(viewId: Int, iconRes: Int, value: String, label: String) {
        val view = findViewById<View>(viewId)
        view.findViewById<ImageView>(R.id.stat_icon).setImageResource(iconRes)
        view.findViewById<TextView>(R.id.stat_value).text = value
        view.findViewById<TextView>(R.id.stat_label).text = label
    }

    private fun updateAchievement(viewId: Int, iconRes: Int, title: String, desc: String) {
        val view = findViewById<View>(viewId)
        view.findViewById<ImageView>(R.id.achievement_icon).setImageResource(iconRes)
        view.findViewById<TextView>(R.id.achievement_title).text = title
        view.findViewById<TextView>(R.id.achievement_description).text = desc
    }

    private fun attachPetListener(userId: String) {
        petListenerRegistration = db.collection("user_pets").document(userId)
            .addSnapshotListener { snapshot, _ ->
                if (snapshot != null && snapshot.exists()) {
                    findViewById<TextView>(R.id.pet_name_text).text = snapshot.getString("name") ?: "Mèo Mun"
                    
                    val type = snapshot.getString("type") ?: "cat"
                    val level = snapshot.getLong("level")?.toInt() ?: 1
                    val hunger = snapshot.getLong("hunger")?.toInt() ?: 0
                    val happiness = snapshot.getLong("happiness")?.toInt() ?: 0
                    
                    findViewById<ProgressBar>(R.id.hunger_progress).progress = hunger
                    findViewById<ProgressBar>(R.id.happiness_progress).progress = happiness

                    // Cập nhật hình ảnh Pet trên Profile
                    val petImageView = findViewById<ImageView>(R.id.pet_image)
                    val resId = if (type == "bo") {
                        resources.getIdentifier("bo$level", "drawable", packageName)
                    } else {
                        // Logic cho mèo cũ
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
                    if (resId != 0) {
                        petImageView.setImageResource(resId)
                    }
                }
            }
    }

    private fun setupPetButtons() {
        findViewById<ImageButton>(R.id.pet_info_button)?.setOnClickListener {
            startActivity(Intent(this, PetDetailsActivity::class.java))
        }

        findViewById<Button>(R.id.feed_button)?.setOnClickListener { 
            // Logic cho ăn nhanh (Auto Feed)
            autoFeedPet()
        }
        
        findViewById<Button>(R.id.play_button)?.setOnClickListener { 
            Toast.makeText(this, "Đang chơi...", Toast.LENGTH_SHORT).show() 
        }
        
        findViewById<Button>(R.id.change_pet_button)?.setOnClickListener {
            startActivity(Intent(this, SelectPetActivity::class.java))
        }
    }

    // Hàm tự động cho ăn
    private fun autoFeedPet() {
        val userId = firebaseAuth.currentUser?.uid ?: return
        val userRef = db.collection("users").document(userId)
        
        // 1. Lấy danh sách các vật phẩm là thức ăn từ Shop
        db.collection("shop_items")
            .whereEqualTo("type", "food")
            .get()
            .addOnSuccessListener { querySnapshot ->
                // Danh sách ID của các vật phẩm loại thức ăn
                val foodIds = querySnapshot.documents.map { it.id }.toSet()
                val foodNames = querySnapshot.documents.associate { it.id to (it.getString("name") ?: "Thức ăn") }

                // 2. Kiểm tra trong túi đồ của user có item nào thuộc danh sách trên không
                userRef.get().addOnSuccessListener { document ->
                    if (document.exists()) {
                        val inventory = document.get("inventory") as? Map<String, Long> ?: emptyMap()
                        
                        var foundFoodId: String? = null
                        var foundFoodName = "Thức ăn"

                        // Ưu tiên kiểm tra ID cứng "cat_food" (nếu có từ trước)
                        if ((inventory["cat_food"] ?: 0L) > 0L) {
                            foundFoodId = "cat_food"
                        } else {
                            // Tìm trong inventory xem có ID nào khớp với foodIds không
                            for ((itemId, quantity) in inventory) {
                                if (quantity > 0 && foodIds.contains(itemId)) {
                                    foundFoodId = itemId
                                    foundFoodName = foodNames[itemId] ?: "Thức ăn"
                                    break
                                }
                            }
                        }
                        
                        if (foundFoodId != null) {
                            // 3. Trừ item và cộng EXP
                             db.runTransaction { transaction ->
                                transaction.update(userRef, "inventory.$foundFoodId", FieldValue.increment(-1))
                                null
                            }.addOnSuccessListener {
                                PetUtils.addExp(userId, 20)
                                Toast.makeText(this, "Đã cho thú cưng ăn $foundFoodName! (+20 EXP)", Toast.LENGTH_SHORT).show()
                            }.addOnFailureListener {
                                Toast.makeText(this, "Lỗi khi cho ăn: ${it.message}", Toast.LENGTH_SHORT).show()
                            }
                        } else {
                            Toast.makeText(this, "Bạn đã hết thức ăn! Hãy mua thêm trong Shop.", Toast.LENGTH_LONG).show()
                        }
                    }
                }
            }
            .addOnFailureListener {
                Toast.makeText(this, "Lỗi kết nối: ${it.message}", Toast.LENGTH_SHORT).show()
            }
    }

    private fun convertAndUploadImage(uri: Uri) {
        val inputStream = contentResolver.openInputStream(uri)
        val bitmap = BitmapFactory.decodeStream(inputStream)
        val baos = ByteArrayOutputStream()
        bitmap.compress(Bitmap.CompressFormat.JPEG, 50, baos)
        val base64 = Base64.encodeToString(baos.toByteArray(), Base64.DEFAULT)
        db.collection("users").document(firebaseAuth.currentUser!!.uid).update("avatarBase64", base64)
            .addOnSuccessListener { loadUserData(firebaseAuth.currentUser!!.uid) }
    }

    override fun onDestroy() {
        super.onDestroy()
        petListenerRegistration?.remove()
    }
}
