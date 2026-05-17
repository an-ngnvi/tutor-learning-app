package com.example.myapplication

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.google.firebase.firestore.FirebaseFirestore

class ManageItemsActivity : AppCompatActivity() {

    private lateinit var db: FirebaseFirestore
    private lateinit var shopAdapter: ShopAdapter
    private val itemList = mutableListOf<ShopItem>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_manage_items)

        db = FirebaseFirestore.getInstance()

        val rvItems = findViewById<RecyclerView>(R.id.rv_items)
        rvItems.layoutManager = LinearLayoutManager(this)
        shopAdapter = ShopAdapter(itemList,
            onEditClick = { item ->
                // Start AddEditItemActivity with item ID
                val intent = Intent(this, AddEditItemActivity::class.java)
                intent.putExtra("ITEM_ID", item.id)
                startActivity(intent)
            },
            onDeleteClick = { item ->
                showDeleteConfirmationDialog(item)
            }
        )
        rvItems.adapter = shopAdapter

        findViewById<FloatingActionButton>(R.id.fab_add_item).setOnClickListener {
            startActivity(Intent(this, AddEditItemActivity::class.java))
        }

        loadItems()
    }

    private fun loadItems() {
        db.collection("shop_items").addSnapshotListener { snapshots, e ->
            if (e != null) {
                Toast.makeText(this, "Lỗi khi tải vật phẩm", Toast.LENGTH_SHORT).show()
                return@addSnapshotListener
            }

            itemList.clear()
            snapshots?.forEach { doc ->
                val item = doc.toObject(ShopItem::class.java).copy(id = doc.id)
                itemList.add(item)
            }
            shopAdapter.notifyDataSetChanged()
        }
    }
    
    private fun showDeleteConfirmationDialog(item: ShopItem) {
        AlertDialog.Builder(this)
            .setTitle("Xác nhận xóa")
            .setMessage("Bạn có chắc chắn muốn xóa vật phẩm '${item.name}' không?")
            .setPositiveButton("Xóa") { _, _ ->
                deleteItem(item)
            }
            .setNegativeButton("Hủy", null)
            .show()
    }

    private fun deleteItem(item: ShopItem) {
        db.collection("shop_items").document(item.id)
            .delete()
            .addOnSuccessListener {
                Toast.makeText(this, "Đã xóa vật phẩm", Toast.LENGTH_SHORT).show()
            }
            .addOnFailureListener {
                Toast.makeText(this, "Lỗi khi xóa vật phẩm", Toast.LENGTH_SHORT).show()
            }
    }
}