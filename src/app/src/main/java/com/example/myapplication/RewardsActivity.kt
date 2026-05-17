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
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.ListenerRegistration
import java.text.NumberFormat
import java.util.Locale

class RewardsActivity : AppCompatActivity() {

    private lateinit var db: FirebaseFirestore
    private lateinit var currentUserId: String
    private var userDataListener: ListenerRegistration? = null
    private var currentUserCoins: Long = 0

    private lateinit var tvUserCoins: TextView
    private lateinit var rvRewards: RecyclerView
    private lateinit var rvPetsStore: RecyclerView
    private lateinit var btnGoToInventory: Button
    
    private lateinit var itemAdapter: RewardAdapter
    private lateinit var petAdapter: RewardAdapter
    
    private val itemList = mutableListOf<ShopItem>()
    private val petStoreList = mutableListOf<ShopItem>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_rewards)

        db = FirebaseFirestore.getInstance()
        currentUserId = FirebaseAuth.getInstance().currentUser?.uid ?: ""

        val toolbar = findViewById<Toolbar>(R.id.toolbar)
        setSupportActionBar(toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        toolbar.setNavigationOnClickListener { onBackPressedDispatcher.onBackPressed() }

        tvUserCoins = findViewById(R.id.tv_user_coins)
        rvRewards = findViewById(R.id.rv_rewards)
        rvPetsStore = findViewById(R.id.rv_pets_store)
        btnGoToInventory = findViewById(R.id.btn_go_to_inventory)

        btnGoToInventory.setOnClickListener {
            startActivity(Intent(this, InventoryActivity::class.java))
        }

        if (currentUserId.isNotEmpty()) {
            setupUserDataListener()
            setupRecyclerViews()
            loadShopData()
        } else {
            Toast.makeText(this, "Vui lòng đăng nhập để xem phần thưởng", Toast.LENGTH_SHORT).show()
            finish()
        }
    }

    private fun setupUserDataListener() {
        db.collection("users").document(currentUserId).addSnapshotListener { snapshot, _ ->
            if (snapshot != null && snapshot.exists()) {
                currentUserCoins = snapshot.getLong("coins") ?: 0L
                val formatter = NumberFormat.getNumberInstance(Locale.GERMANY)
                tvUserCoins.text = "${formatter.format(currentUserCoins)} Xu"
            }
        }
    }

    private fun setupRecyclerViews() {
        rvRewards.layoutManager = LinearLayoutManager(this)
        itemAdapter = RewardAdapter(itemList) { item -> showConfirmationDialog(item) }
        rvRewards.adapter = itemAdapter

        rvPetsStore.layoutManager = LinearLayoutManager(this)
        petAdapter = RewardAdapter(petStoreList) { pet -> showConfirmationDialog(pet) }
        rvPetsStore.adapter = petAdapter
    }
    
    private fun loadShopData() {
        db.collection("shop_items").addSnapshotListener { snapshots, e ->
            if (e != null) return@addSnapshotListener

            itemList.clear()
            petStoreList.clear()
            
            snapshots?.forEach { doc ->
                val name = doc.getString("name") ?: ""
                val description = doc.getString("description") ?: ""
                val price = try {
                    doc.getLong("price")?.toInt() ?: doc.getString("price")?.toInt() ?: 0
                } catch (ex: Exception) { 0 }
                val imageUrl = doc.getString("imageUrl") ?: ""
                val type = doc.getString("type") ?: "item"

                val item = ShopItem(doc.id, name, description, price, imageUrl, type)
                
                if (type.lowercase().trim() == "pet") {
                    petStoreList.add(item)
                } else {
                    itemList.add(item)
                }
            }
            itemAdapter.notifyDataSetChanged()
            petAdapter.notifyDataSetChanged()
        }
    }

    private fun showConfirmationDialog(item: ShopItem) {
        val title = if (item.type.lowercase().trim() == "pet") "Nhận nuôi thú cưng" else "Mua vật phẩm"
        AlertDialog.Builder(this)
            .setTitle(title)
            .setMessage("Bạn có chắc muốn dùng ${item.price} xu cho \"${item.name}\"?")
            .setPositiveButton("Xác nhận") { _, _ -> purchaseItem(item) }
            .setNegativeButton("Hủy", null)
            .show()
    }

    private fun purchaseItem(item: ShopItem) {
        if (currentUserCoins < item.price) {
            Toast.makeText(this, "Bạn không đủ xu!", Toast.LENGTH_SHORT).show()
            return
        }

        val userRef = db.collection("users").document(currentUserId)
        val petOwnedRef = db.collection("users").document(currentUserId).collection("owned_pets").document(item.id)

        db.runTransaction { transaction ->
            val snapshot = transaction.get(userRef)
            val currentCoins = snapshot.getLong("coins") ?: 0L
            if (currentCoins < item.price) throw Exception("Không đủ xu")

            transaction.update(userRef, "coins", FieldValue.increment(-item.price.toLong()))

            if (item.type.lowercase().trim() == "pet") {
                val petType = if (item.name.contains("Bò", true) || item.imageUrl.startsWith("bo")) "bo" else "cat"
                // LƯU Ý: Lấy item.description từ shop_items để lưu vào owned_pets
                val petData = hashMapOf(
                    "id" to item.id,
                    "name" to item.name,
                    "type" to petType,
                    "imageUrl" to item.imageUrl,
                    "description" to item.description, // Đã lấy từ cột description
                    "purchasedAt" to System.currentTimeMillis()
                )
                transaction.set(petOwnedRef, petData)
            } else {
                transaction.update(userRef, "inventory.${item.id}", FieldValue.increment(1))
            }
            null
        }.addOnSuccessListener {
            Toast.makeText(this, "Mua thành công!", Toast.LENGTH_SHORT).show()
        }.addOnFailureListener { e ->
            Toast.makeText(this, "Lỗi: ${e.message}", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        userDataListener?.remove()
    }
}

class RewardAdapter(
    private val rewards: List<ShopItem>,
    private val onBuyClicked: (ShopItem) -> Unit
) : RecyclerView.Adapter<RewardAdapter.RewardViewHolder>() {

    class RewardViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val icon: ImageView = view.findViewById(R.id.iv_reward_icon)
        val name: TextView = view.findViewById(R.id.tv_reward_name)
        val description: TextView = view.findViewById(R.id.tv_reward_description)
        val buyButton: Button = view.findViewById(R.id.btn_buy_reward)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RewardViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_reward, parent, false)
        return RewardViewHolder(view)
    }

    override fun onBindViewHolder(holder: RewardViewHolder, position: Int) {
        val reward = rewards[position]
        holder.name.text = reward.name
        holder.description.text = reward.description
        
        val context = holder.itemView.context
        val resId = context.resources.getIdentifier(reward.imageUrl.trim(), "drawable", context.packageName)
        
        if (resId != 0) {
            Glide.with(context).load(resId).into(holder.icon)
        } else {
            Glide.with(context).load(reward.imageUrl).placeholder(R.drawable.ic_cat).into(holder.icon)
        }
        
        holder.buyButton.text = "${reward.price} Xu"
        holder.buyButton.setOnClickListener { onBuyClicked(reward) }
    }

    override fun getItemCount() = rewards.size
}
