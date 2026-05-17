package com.example.myapplication

import android.app.Dialog
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.util.Log
import android.view.View
import android.view.animation.AnimationUtils
import android.widget.Button
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.core.graphics.drawable.toDrawable
import androidx.core.graphics.toColorInt
import com.bumptech.glide.Glide
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import kotlin.random.Random

class GachaActivity : BaseActivity() {

    // Using a Map to represent items to avoid IDE cache issues with data classes.
    private val gachaPool: List<Map<String, Any>> = listOf(
        mapOf("id" to "witch_hat", "name" to "Mũ Phù Thủy Tí Hon", "rarity" to Rarity.COMMON, "imageUrl" to "https://media.istockphoto.com/id/1417438079/vi/vec-to/wizard-hat-b%E1%BB%8B-c%C3%B4-l%E1%BA%ADp-tr%C3%AAn-n%E1%BB%81n-tr%E1%BA%AFng.jpg?s=612x612&w=0&k=20&c=Bmv05KQb6Z8y_EaLtrmCIDYm6RI8dnluoyxncgBKW7o="),
        mapOf("id" to "streak_freeze", "name" to "Khiên Bảo Vệ Chuỗi Học", "rarity" to Rarity.RARE, "imageUrl" to "https://img.freepik.com/vector-cao-cap/minh-hoa-vector-logo-khien-bao-ve-tot-nhat-bieu-tuong-khien-logo-truu-tuong-bao-ve-khien-eps_146105-24441.jpg"),
        mapOf("id" to "double_coin_30m", "name" to "Lọ X2 Xu (30 phút)", "rarity" to Rarity.RARE, "imageUrl" to "https://media.istockphoto.com/id/1720100389/vector/energy-drink-vector-thick-line-filled-colors-icon-for-personal-and-commercial-use.jpg?s=612x612&w=is&k=20&c=f9vpZYcaki8biaskytenH0DgvdH-fyq3M2E4TYUjY1g="),
        mapOf("id" to "mystery_chest", "name" to "Rương Báu Bí Ẩn", "rarity" to Rarity.EPIC, "imageUrl" to "https://png.pngtree.com/png-clipart/20250111/original/pngtree-sparkling-gems-and-coins-in-a-treasure-box-png-image_19904706.png"),
        mapOf("id" to "skip_ticket", "name" to "Vé \"Bỏ Qua Thử Thách\"", "rarity" to Rarity.LEGENDARY, "imageUrl" to "https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcTNqfLpJxVV2wKRW5h_UebOZS0FtoBC8Dc6yA&s")
    )

    private var boxCount = 0
    private lateinit var tvBoxCount: TextView
    private lateinit var layoutBoxes: LinearLayout
    private lateinit var ivGachaAnimation: ImageView
    private lateinit var btnOpenBox: Button

    private lateinit var db: FirebaseFirestore
    private lateinit var currentUserId: String

    enum class Rarity(val color: String) {
        COMMON("#9E9E9E"), RARE("#2196F3"), EPIC("#9C27B0"), LEGENDARY("#FFC107")
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_gacha)

        db = FirebaseFirestore.getInstance()
        currentUserId = FirebaseAuth.getInstance().currentUser?.uid ?: ""

        tvBoxCount = findViewById(R.id.tv_box_count)
        layoutBoxes = findViewById(R.id.layout_boxes)
        ivGachaAnimation = findViewById(R.id.iv_gacha_animation)
        btnOpenBox = findViewById(R.id.btn_open_box)

        if (currentUserId.isEmpty()) {
            Toast.makeText(this, "Vui lòng đăng nhập để mở hộp quà.", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        setupBoxCountListener()

        btnOpenBox.setOnClickListener {
            if (boxCount > 0) openBox() else Toast.makeText(this, "Bạn không có hộp quà để mở!", Toast.LENGTH_SHORT).show()
        }
    }

    private fun setupBoxCountListener() {
        db.collection("users").document(currentUserId).addSnapshotListener { snapshot, error ->
            if (error != null) {
                Log.w("GachaActivity", "Listen failed.", error)
                return@addSnapshotListener
            }
            boxCount = (snapshot?.getLong("inventory.lucky_box") ?: 0L).toInt()
            updateBoxCountDisplay()
        }
    }

    private fun openBox() {
        btnOpenBox.isEnabled = false
        val shakeAnimation = AnimationUtils.loadAnimation(this, R.anim.shake)
        ivGachaAnimation.startAnimation(shakeAnimation)
        ivGachaAnimation.postDelayed({ addRewardToInventory(spinWheel()) }, shakeAnimation.duration)
    }

    private fun spinWheel(): Map<String, Any> {
        val randomValue = Random.nextInt(100)
        val rarity = when {
            randomValue < 5 -> Rarity.LEGENDARY // 5%
            randomValue < 15 -> Rarity.EPIC // 10%
            randomValue < 45 -> Rarity.RARE // 30%
            else -> Rarity.COMMON // 55%
        }
        
        // Filter pool by rarity. If no items in that rarity, fallback to Common (or random from all).
        val filteredPool = gachaPool.filter { it["rarity"] == rarity }
        return if (filteredPool.isNotEmpty()) {
            filteredPool.random()
        } else {
            // Fallback: pick any item if the rarity bucket is empty (just in case)
            gachaPool.random()
        }
    }

    private fun addRewardToInventory(item: Map<String, Any>) {
        val userRef = db.collection("users").document(currentUserId)
        val itemId = item["id"] as String

        val field: String
        val update: FieldValue

        if (itemId.startsWith("coins_")) {
            field = "coins"
            update = FieldValue.increment(itemId.split("_").getOrNull(1)?.toLongOrNull() ?: 0)
        } else {
            field = "inventory.$itemId"
            update = FieldValue.increment(1)
        }

        val batch = db.batch()
        batch.update(userRef, "inventory.lucky_box", FieldValue.increment(-1))
        
        if (itemId.startsWith("coins_")) {
             batch.update(userRef, "inventory.$itemId", FieldValue.increment(1))
        } else {
             batch.update(userRef, "inventory.$itemId", FieldValue.increment(1))
        }

        batch.commit()
            .addOnSuccessListener { showRewardDialog(item) }
            .addOnFailureListener { e ->
                Toast.makeText(this, "Lỗi khi nhận phần thưởng.", Toast.LENGTH_SHORT).show()
                btnOpenBox.isEnabled = true
            }
    }

    private fun showRewardDialog(item: Map<String, Any>) {
        val dialog = Dialog(this)
        dialog.setContentView(R.layout.dialog_reward)
        dialog.window?.setBackgroundDrawable(Color.TRANSPARENT.toDrawable())

        val rarity = item["rarity"] as Rarity
        val rewardImage = dialog.findViewById<ImageView>(R.id.iv_reward_item)
        
        if (item.containsKey("imageUrl")) {
            Glide.with(this).load(item["imageUrl"] as String).into(rewardImage)
        } else {
            rewardImage.setImageResource(item["imageResId"] as Int)
        }

        (dialog.findViewById<TextView>(R.id.tv_reward_name)).text = item["name"] as String
        (dialog.findViewById<TextView>(R.id.tv_reward_rarity)).apply {
            text = rarity.name
            (background as? GradientDrawable)?.setColor(rarity.color.toColorInt())
        }

        dialog.findViewById<Button>(R.id.btn_collect).setOnClickListener { dialog.dismiss() }
        dialog.setOnDismissListener { btnOpenBox.isEnabled = true }
        dialog.show()
    }

    private fun updateBoxCountDisplay() {
        tvBoxCount.text = getString(R.string.box_count_format, boxCount)
        layoutBoxes.removeAllViews()
        if (boxCount > 0) {
            layoutBoxes.visibility = View.VISIBLE
            repeat(boxCount) {
                val boxImage = ImageView(this).apply {
                    layoutParams = LinearLayout.LayoutParams(dpToPx(50), dpToPx(50)).also { it.setMargins(dpToPx(4), 0, dpToPx(4), 0) }
                    setImageResource(R.drawable.ic_mystery_box)
                }
                layoutBoxes.addView(boxImage)
            }
        } else {
            layoutBoxes.visibility = View.GONE
        }
    }

    private fun dpToPx(dp: Int): Int = (dp * resources.displayMetrics.density).toInt()
}
