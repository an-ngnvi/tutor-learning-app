package com.example.myapplication

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class SelectPetActivity : AppCompatActivity() {

    private lateinit var db: FirebaseFirestore
    private lateinit var auth: FirebaseAuth
    private val ownedPets = mutableListOf<OwnedPet>()
    private lateinit var adapter: OwnedPetAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_select_pet)

        db = FirebaseFirestore.getInstance()
        auth = FirebaseAuth.getInstance()

        val toolbar = findViewById<Toolbar>(R.id.toolbar)
        setSupportActionBar(toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        toolbar.setNavigationOnClickListener { finish() }

        val rvOwnedPets = findViewById<RecyclerView>(R.id.rv_owned_pets)
        rvOwnedPets.layoutManager = LinearLayoutManager(this)
        
        adapter = OwnedPetAdapter(ownedPets) { pet ->
            equipPet(pet)
        }
        rvOwnedPets.adapter = adapter

        loadOwnedPets()
    }

    private fun loadOwnedPets() {
        val userId = auth.currentUser?.uid ?: return
        db.collection("users").document(userId).collection("owned_pets")
            .get()
            .addOnSuccessListener { snapshots ->
                ownedPets.clear()
                if (snapshots.isEmpty) {
                    ownedPets.add(OwnedPet("default_cat", "Mèo Mun", "cat", "ic_cat", "Mèo Mun tinh nghịch và đáng yêu."))
                }
                
                for (doc in snapshots) {
                    // Lấy chính xác trường description từ Firebase
                    val pet = doc.toObject(OwnedPet::class.java)
                    ownedPets.add(pet)
                }
                adapter.notifyDataSetChanged()
            }
    }

    private fun equipPet(pet: OwnedPet) {
        val userId = auth.currentUser?.uid ?: return
        val petRef = db.collection("user_pets").document(userId)

        // CẬP NHẬT: Thêm description vào object lưu trữ Pet hiện tại
        val updates = hashMapOf<String, Any>(
            "name" to pet.name,
            "type" to pet.type,
            "description" to pet.description // Đồng bộ mô tả sang trang chi tiết
        )

        petRef.update(updates)
            .addOnSuccessListener {
                Toast.makeText(this, "Đã chọn ${pet.name}", Toast.LENGTH_SHORT).show()
                finish()
            }
            .addOnFailureListener {
                petRef.set(updates).addOnSuccessListener { finish() }
            }
    }

    class OwnedPetAdapter(
        private val pets: List<OwnedPet>,
        private val onPetSelected: (OwnedPet) -> Unit
    ) : RecyclerView.Adapter<OwnedPetAdapter.ViewHolder>() {

        class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
            val img: ImageView = view.findViewById(R.id.img_pet_thumb)
            val name: TextView = view.findViewById(R.id.tv_pet_name)
            val type: TextView = view.findViewById(R.id.tv_pet_type)
        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
            val view = LayoutInflater.from(parent.context).inflate(R.layout.item_owned_pet, parent, false)
            return ViewHolder(view)
        }

        override fun onBindViewHolder(holder: ViewHolder, position: Int) {
            val pet = pets[position]
            holder.name.text = pet.name
            holder.type.text = if (pet.type == "bo") "Loài: Bò Nắm" else "Loài: Mèo"
            
            val context = holder.itemView.context
            val resId = context.resources.getIdentifier(pet.imageUrl, "drawable", context.packageName)
            if (resId != 0) {
                holder.img.setImageResource(resId)
            } else {
                holder.img.setImageResource(R.drawable.ic_cat)
            }

            holder.itemView.setOnClickListener { onPetSelected(pet) }
        }

        override fun getItemCount() = pets.size
    }
}
