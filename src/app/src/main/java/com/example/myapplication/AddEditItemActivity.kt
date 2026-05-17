package com.example.myapplication

import android.os.Bundle
import android.widget.Button
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.textfield.TextInputEditText
import com.google.firebase.firestore.FirebaseFirestore

class AddEditItemActivity : AppCompatActivity() {

    private lateinit var db: FirebaseFirestore
    private var itemId: String? = null

    private lateinit var etItemName: TextInputEditText
    private lateinit var etItemDescription: TextInputEditText
    private lateinit var etItemPrice: TextInputEditText
    private lateinit var etItemImageUrl: TextInputEditText
    private lateinit var etItemType: TextInputEditText 

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_add_edit_item)

        db = FirebaseFirestore.getInstance()
        itemId = intent.getStringExtra("ITEM_ID")

        etItemName = findViewById(R.id.et_item_name)
        etItemDescription = findViewById(R.id.et_item_description)
        etItemPrice = findViewById(R.id.et_item_price)
        etItemImageUrl = findViewById(R.id.et_item_image_url)
        etItemType = findViewById(R.id.et_item_type) 

        if (itemId != null) {
            title = "Sửa vật phẩm"
            loadItemData()
        } else {
            title = "Thêm vật phẩm"
        }

        findViewById<Button>(R.id.btn_save_item).setOnClickListener {
            saveItem()
        }
    }

    private fun loadItemData() {
        itemId?.let {
            db.collection("shop_items").document(it).get()
                .addOnSuccessListener { doc ->
                    if (doc != null) {
                        etItemName.setText(doc.getString("name"))
                        etItemDescription.setText(doc.getString("description"))
                        etItemPrice.setText(doc.getLong("price")?.toString())
                        etItemImageUrl.setText(doc.getString("imageUrl"))
                        etItemType.setText(doc.getString("type") ?: "item")
                    }
                }
        }
    }

    private fun saveItem() {
        val name = etItemName.text.toString().trim()
        val description = etItemDescription.text.toString().trim() // Mô tả vật phẩm
        val price = etItemPrice.text.toString().toIntOrNull()
        val imageUrl = etItemImageUrl.text.toString().trim()
        val type = etItemType.text.toString().trim().lowercase()

        if (name.isEmpty() || price == null || imageUrl.isEmpty()) {
            Toast.makeText(this, "Vui lòng điền đầy đủ thông tin", Toast.LENGTH_SHORT).show()
            return
        }
        
        // Nếu là thức ăn, hãy ghi trong mô tả số lượng exp cộng thêm.
        // Ví dụ: description = "Thức ăn ngon cho pet. Tăng 20 EXP."

        val itemMap = hashMapOf(
            "name" to name,
            "description" to description,
            "price" to price,
            "imageUrl" to imageUrl,
            "type" to type
        )

        val task = if (itemId == null) {
            db.collection("shop_items").add(itemMap)
        } else {
            db.collection("shop_items").document(itemId!!).set(itemMap)
        }

        task.addOnSuccessListener {
            Toast.makeText(this, "Đã lưu vật phẩm thành công", Toast.LENGTH_SHORT).show()
            finish()
        }.addOnFailureListener {
            Toast.makeText(this, "Lỗi khi lưu dữ liệu", Toast.LENGTH_SHORT).show()
        }
    }
}
