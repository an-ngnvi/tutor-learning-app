package com.example.myapplication

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ktx.toObject
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.*

class ManageUsersActivity : AppCompatActivity() {

    private lateinit var db: FirebaseFirestore
    private lateinit var adapter: ManageUserAdapter
    private val userList = mutableListOf<UserItem>()
    private val filteredUserList = mutableListOf<UserItem>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_manage_users)

        db = FirebaseFirestore.getInstance()

        val btnBack = findViewById<ImageView>(R.id.btn_back)
        val etSearch = findViewById<EditText>(R.id.et_search)
        val rvUsers = findViewById<RecyclerView>(R.id.rv_users)

        btnBack.setOnClickListener { finish() }

        adapter = ManageUserAdapter(filteredUserList, {
            // On item click
            showUserDetails(it)
        }, {
            // On ban click
            toggleUserBanStatus(it)
        })
        rvUsers.layoutManager = LinearLayoutManager(this)
        rvUsers.adapter = adapter

        etSearch.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                filterUsers(s.toString())
            }
            override fun afterTextChanged(s: Editable?) {}
        })

        loadUsers()
    }

    private fun filterUsers(query: String) {
        filteredUserList.clear()
        if (query.isEmpty()) {
            filteredUserList.addAll(userList)
        } else {
            val lowerCaseQuery = query.lowercase(Locale.getDefault())
            for (user in userList) {
                if (user.name.lowercase(Locale.getDefault()).contains(lowerCaseQuery) ||
                    user.email.lowercase(Locale.getDefault()).contains(lowerCaseQuery)) {
                    filteredUserList.add(user)
                }
            }
        }
        adapter.notifyDataSetChanged()
    }

    private fun showUserDetails(user: UserItem) {
        val dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_user_details, null)
        val builder = AlertDialog.Builder(this)
        builder.setView(dialogView)
        val dialog = builder.create()
        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)

        val tvName = dialogView.findViewById<TextView>(R.id.dialog_tv_name)
        val tvRole = dialogView.findViewById<TextView>(R.id.dialog_tv_role)
        val tvEmail = dialogView.findViewById<TextView>(R.id.dialog_tv_email)
        val tvLevel = dialogView.findViewById<TextView>(R.id.dialog_tv_level)
        val tvCoins = dialogView.findViewById<TextView>(R.id.dialog_tv_coins)
        val tvStreak = dialogView.findViewById<TextView>(R.id.dialog_tv_streak)
        val tvJoinDate = dialogView.findViewById<TextView>(R.id.dialog_tv_join_date)
        val btnClose = dialogView.findViewById<Button>(R.id.dialog_btn_close)

        val level = (user.points / 1000) + 1
        val joinDate = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(Date(user.joinedAt))
        val coinsFormatted = NumberFormat.getNumberInstance(Locale.getDefault()).format(user.coins)

        tvName.text = user.name
        tvRole.text = if (user.role == "student") "Học sinh" else if (user.role == "tutor") "Gia sư" else user.role
        tvEmail.text = user.email
        tvLevel.text = "Level $level (${user.points} XP)"
        tvCoins.text = "$coinsFormatted Xu"
        tvStreak.text = "Streak: ${user.streak} ngày"
        tvJoinDate.text = "Tham gia: $joinDate"

        btnClose.setOnClickListener {
            dialog.dismiss()
        }

        dialog.show()
    }

    private fun loadUsers() {
        db.collection("users")
            .get()
            .addOnSuccessListener { result ->
                userList.clear()
                for (document in result) {
                    val userDoc = document.toObject<User>()
                    val role = document.getString("role") ?: "student"

                    if (role != "admin") {
                        userList.add(UserItem(
                            id = document.id,
                            name = userDoc.name,
                            email = userDoc.email,
                            role = role,
                            status = document.getString("status") ?: "active",
                            coins = userDoc.coins,
                            points = userDoc.points,
                            streak = document.getLong("streakCount") ?: 0L,
                            joinedAt = document.getTimestamp("createdAt")?.toDate()?.time ?: 0L
                        ))
                    }
                }
                filterUsers("")
            }
            .addOnFailureListener { exception ->
                Log.w("ManageUsersActivity", "Error getting documents.", exception)
                Toast.makeText(this, "Lỗi khi tải danh sách người dùng.", Toast.LENGTH_SHORT).show()
            }
    }

    private fun toggleUserBanStatus(user: UserItem) {
        val newStatus = if (user.status == "banned") "active" else "banned"
        val actionText = if (user.status == "banned") "Mở khóa" else "Khóa"
        
        db.collection("users").document(user.id)
            .update("status", newStatus)
            .addOnSuccessListener {
                Toast.makeText(this, "Đã $actionText tài khoản ${user.name}", Toast.LENGTH_SHORT).show()
                loadUsers() // Reload list
            }
            .addOnFailureListener { e ->
                Toast.makeText(this, "Lỗi: ${e.message}", Toast.LENGTH_SHORT).show()
            }
    }
}

data class UserItem(
    val id: String,
    val name: String,
    val email: String,
    val role: String,
    val status: String,
    val coins: Long,
    val points: Long,
    val streak: Long,
    val joinedAt: Long
)

class ManageUserAdapter(
    private val users: List<UserItem>,
    private val onItemClick: (UserItem) -> Unit,
    private val onActionClick: (UserItem) -> Unit
) : RecyclerView.Adapter<ManageUserAdapter.UserViewHolder>() {

    class UserViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvName: TextView = view.findViewById(R.id.tv_user_name)
        val tvRole: TextView = view.findViewById(R.id.tv_user_role)
        val tvEmail: TextView = view.findViewById(R.id.tv_user_email)
        val tvStatus: TextView = view.findViewById(R.id.tv_user_status)
        val btnAction: Button = view.findViewById(R.id.btn_action)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): UserViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_user_manage, parent, false)
        return UserViewHolder(view)
    }

    override fun onBindViewHolder(holder: UserViewHolder, position: Int) {
        val user = users[position]
        holder.tvName.text = user.name
        holder.tvEmail.text = user.email
        holder.tvStatus.text = "Trạng thái: ${user.status}"

        holder.itemView.setOnClickListener { onItemClick(user) }
        holder.btnAction.setOnClickListener { onActionClick(user) }
        
        // Custom styling for role
        when (user.role) {
            "tutor" -> {
                holder.tvRole.text = "Gia sư"
                holder.tvRole.setBackgroundResource(R.drawable.bg_role_tag_tutor)
            }
            "student" -> {
                holder.tvRole.text = "Học sinh"
                holder.tvRole.setBackgroundResource(R.drawable.bg_role_tag_student)
            }
            else -> {
                holder.tvRole.text = user.role.capitalize()
                holder.tvRole.setBackgroundResource(R.drawable.bg_role_tag)
            }
        }
        
        // Configure Action Button
        if (user.status == "banned") {
            holder.btnAction.text = "Mở khóa"
            holder.btnAction.backgroundTintList = holder.itemView.context.resources.getColorStateList(R.color.green, null)
        } else {
            holder.btnAction.text = "Khóa"
            holder.btnAction.backgroundTintList = holder.itemView.context.resources.getColorStateList(R.color.color_error, null)
        }
    }

    override fun getItemCount() = users.size
}
