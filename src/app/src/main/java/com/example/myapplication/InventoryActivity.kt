package com.example.myapplication

import android.app.AlertDialog
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import androidx.recyclerview.widget.LinearLayoutManager

data class InventoryDisplayItem(
    val id: String,
    val name: String,
    val description: String,
    val quantity: Long,
    val imageUrl: String,
    val originalPrice: Int,
    val type: String = "item" // Thêm field type
)

class InventoryActivity : BaseActivity() {

    private lateinit var db: FirebaseFirestore
    private lateinit var currentUserId: String

    private lateinit var rvInventory: RecyclerView
    private lateinit var tvEmptyInventory: TextView
    private var inventoryAdapter: InventoryAdapter? = null
    private val shopItemsMap = mutableMapOf<String, ShopItem>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_inventory)

        db = FirebaseFirestore.getInstance()
        currentUserId = FirebaseAuth.getInstance().currentUser?.uid ?: ""

        val toolbar = findViewById<Toolbar>(R.id.toolbar)
        setSupportActionBar(toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        toolbar.setNavigationOnClickListener { onBackPressedDispatcher.onBackPressed() }

        rvInventory = findViewById(R.id.rv_inventory)
        tvEmptyInventory = findViewById(R.id.tv_empty_inventory)

        rvInventory.layoutManager = LinearLayoutManager(this)

        if (currentUserId.isNotEmpty()) {
            loadShopItems()
        } else {
            Toast.makeText(this, "Vui lòng đăng nhập để xem túi đồ", Toast.LENGTH_SHORT).show()
            finish()
        }
    }

    private fun loadShopItems() {
        db.collection("shop_items").get()
            .addOnSuccessListener { documents ->
                shopItemsMap.clear()
                for (document in documents) {
                    val item = document.toObject(ShopItem::class.java).copy(id = document.id)
                    shopItemsMap[item.id] = item
                }
                setupInventoryListener()
            }
            .addOnFailureListener { exception ->
                Log.w("InventoryActivity", "Error getting documents: ", exception)
                setupInventoryListener()
            }
    }

    private fun setupInventoryListener() {
        db.collection("users").document(currentUserId)
            .addSnapshotListener { document, error ->
                if (error != null) {
                    Log.e("InventoryActivity", "Listen failed.", error)
                    return@addSnapshotListener
                }
                if (document != null && document.exists()) {
                    val inventoryMap = document.get("inventory") as? Map<String, Long> ?: emptyMap()
                    val displayList = inventoryMap.mapNotNull { (id, quantity) ->
                        if (quantity > 0) {
                            val shopItem = shopItemsMap[id]
                            if (shopItem != null) {
                                InventoryDisplayItem(
                                    id = shopItem.id,
                                    name = shopItem.name,
                                    description = shopItem.description,
                                    quantity = quantity,
                                    imageUrl = shopItem.imageUrl,
                                    originalPrice = shopItem.price,
                                    type = shopItem.type
                                )
                            } else {
                                InventoryDisplayItem(
                                    id = id,
                                    name = "Vật phẩm: $id",
                                    description = "Không tìm thấy thông tin chi tiết trên máy chủ.",
                                    quantity = quantity,
                                    imageUrl = "",
                                    originalPrice = 0,
                                    type = "item"
                                )
                            }
                        } else null
                    }

                    if (displayList.isEmpty()) {
                        showEmptyView()
                    } else {
                        if (inventoryAdapter == null) {
                            inventoryAdapter = InventoryAdapter(displayList) { item ->
                                showItemDetailDialog(item)
                            }
                            rvInventory.adapter = inventoryAdapter
                        } else {
                            inventoryAdapter?.updateItems(displayList)
                        }
                        showRecyclerView()
                    }
                } else {
                    showEmptyView()
                }
            }
    }
    
    private fun showItemDetailDialog(item: InventoryDisplayItem) {
        val dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_inventory_item_detail, null)
        val dialog = AlertDialog.Builder(this).setView(dialogView).create()

        val ivItemIcon = dialogView.findViewById<ImageView>(R.id.iv_item_icon)
        val tvItemName = dialogView.findViewById<TextView>(R.id.tv_item_name)
        val tvItemDescription = dialogView.findViewById<TextView>(R.id.tv_item_description)
        val btnUse = dialogView.findViewById<Button>(R.id.btn_use)
        val btnSell = dialogView.findViewById<Button>(R.id.btn_sell)
        val btnCancel = dialogView.findViewById<Button>(R.id.btn_cancel)

        tvItemName.text = item.name
        tvItemDescription.text = item.description

        val context = this
        val resId = context.resources.getIdentifier(item.imageUrl.trim(), "drawable", context.packageName)
        if (resId != 0) {
            ivItemIcon.setImageResource(resId)
        } else if (item.imageUrl.isNotEmpty()) {
            Glide.with(this).load(item.imageUrl).into(ivItemIcon)
        } else {
            ivItemIcon.setImageResource(R.drawable.ic_mystery_box)
        }

        btnUse.setOnClickListener {
            dialog.dismiss()
            showUseItemConfirmation(item)
        }

        btnSell.setOnClickListener {
            dialog.dismiss()
            showSellItemConfirmation(item)
        }

        btnCancel.setOnClickListener {
            dialog.dismiss()
        }

        dialog.show()
    }

    private fun showEmptyView() {
        rvInventory.visibility = View.GONE
        tvEmptyInventory.visibility = View.VISIBLE
    }

    private fun showRecyclerView() {
        rvInventory.visibility = View.VISIBLE
        tvEmptyInventory.visibility = View.GONE
    }

    private fun showUseItemConfirmation(item: InventoryDisplayItem) {
        AlertDialog.Builder(this)
            .setTitle("Sử dụng vật phẩm")
            .setMessage("Bạn có chắc muốn sử dụng 1 \"${item.name}\"?")
            .setPositiveButton("Sử dụng") { _, _ -> useItem(item) }
            .setNegativeButton("Hủy", null)
            .show()
    }

    private fun showSellItemConfirmation(item: InventoryDisplayItem) {
        val sellPrice = item.originalPrice / 2
        AlertDialog.Builder(this)
            .setTitle("Bán vật phẩm")
            .setMessage("Bạn có chắc muốn bán 1 \"${item.name}\" với giá $sellPrice xu?")
            .setPositiveButton("Bán") { _, _ -> sellItem(item, sellPrice) }
            .setNegativeButton("Hủy", null)
            .show()
    }

    private fun sellItem(item: InventoryDisplayItem, sellPrice: Int) {
        val userRef = db.collection("users").document(currentUserId)
        db.runTransaction { transaction ->
            val snapshot = transaction.get(userRef)
            val currentQuantity = snapshot.get("inventory.${item.id}") as? Long ?: 0
            if (currentQuantity <= 0) {
                throw FirebaseFirestoreException("Vật phẩm không tồn tại trong kho.", FirebaseFirestoreException.Code.ABORTED)
            }
            transaction.update(userRef, "inventory.${item.id}", FieldValue.increment(-1))
            transaction.update(userRef, "coins", FieldValue.increment(sellPrice.toLong()))
            null
        }.addOnSuccessListener {
            Toast.makeText(this, "Đã bán ${item.name}!", Toast.LENGTH_SHORT).show()
        }.addOnFailureListener { e ->
            Toast.makeText(this, "Không thể bán vật phẩm: ${e.message}", Toast.LENGTH_SHORT).show()
        }
    }

    private fun useItem(item: InventoryDisplayItem) {
        val userRef = db.collection("users").document(currentUserId)

        // LOGIC MỚI: Xử lý vật phẩm loại 'food'
        if (item.type == "food" || item.id == "cat_food") {
            // Tăng 20 EXP cho mỗi lần ăn (hoặc có thể lấy từ thuộc tính item nếu có)
            val expGain = 20
            PetUtils.addExp(currentUserId, expGain)
            userRef.update("inventory.${item.id}", FieldValue.increment(-1))
                .addOnSuccessListener {
                    Toast.makeText(this, "Thú cưng đã ăn ngon và nhận $expGain EXP!", Toast.LENGTH_SHORT).show()
                }.addOnFailureListener { e ->
                    Toast.makeText(this, "Lỗi: ${e.message}", Toast.LENGTH_SHORT).show()
                }
            return
        }

        // Xử lý Hộp quà may mắn
        if (item.id == "lucky_box") {
            db.runTransaction { transaction ->
                val snapshot = transaction.get(userRef)
                val currentQuantity = snapshot.get("inventory.lucky_box") as? Long ?: 0
                if (currentQuantity <= 0) {
                    throw FirebaseFirestoreException("Không có hộp quà để mở.", FirebaseFirestoreException.Code.ABORTED)
                }
                transaction.update(userRef, "inventory.lucky_box", FieldValue.increment(-1))
                null
            }.addOnSuccessListener {
                startActivity(Intent(this, GachaActivity::class.java))
            }.addOnFailureListener { e ->
                Toast.makeText(this, "Lỗi khi mở hộp quà: ${e.message}", Toast.LENGTH_SHORT).show()
            }
            return
        }

        // Các vật phẩm khác
        val updates = hashMapOf<String, Any>(
            "inventory.${item.id}" to FieldValue.increment(-1)
        )

        when (item.id) {
            "streak_freeze" -> updates["activeEffects.streakFreeze"] = true
            "double_xp" -> updates["activeEffects.doubleXp"] = FieldValue.increment(1)
            "arena_ticket" -> updates["dailyStats.arenaPlays"] = FieldValue.increment(-1)
        }

        userRef.update(updates).addOnSuccessListener {
            Toast.makeText(this, "Đã sử dụng ${item.name}!", Toast.LENGTH_SHORT).show()
        }.addOnFailureListener { e ->
            Toast.makeText(this, "Không thể sử dụng vật phẩm: ${e.message}", Toast.LENGTH_SHORT).show()
        }
    }
}

class InventoryAdapter(
    private var items: List<InventoryDisplayItem>,
    private val onItemClicked: (InventoryDisplayItem) -> Unit
) : RecyclerView.Adapter<InventoryAdapter.InventoryViewHolder>() {

    class InventoryViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val icon: ImageView = view.findViewById(R.id.iv_inventory_item_icon)
        val name: TextView = view.findViewById(R.id.tv_inventory_item_name)
        val quantity: TextView = view.findViewById(R.id.tv_inventory_item_quantity)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): InventoryViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_inventory, parent, false)
        return InventoryViewHolder(view)
    }

    override fun onBindViewHolder(holder: InventoryViewHolder, position: Int) {
        val item = items[position]
        val context = holder.itemView.context
        
        val resId = context.resources.getIdentifier(item.imageUrl.trim(), "drawable", context.packageName)
        if (resId != 0) {
            holder.icon.setImageResource(resId)
        } else if (item.imageUrl.isNotEmpty()) {
            Glide.with(context).load(item.imageUrl).into(holder.icon)
        } else {
            holder.icon.setImageResource(R.drawable.ic_mystery_box)
        }
        
        holder.name.text = item.name
        holder.quantity.text = "x${item.quantity}"
        holder.itemView.setOnClickListener { onItemClicked(item) }
    }

    override fun getItemCount() = items.size

    fun updateItems(newItems: List<InventoryDisplayItem>) {
        this.items = newItems
        notifyDataSetChanged()
    }
}
