package com.example.myapplication.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.myapplication.R
import com.example.myapplication.model.User
import de.hdodenhof.circleimageview.CircleImageView

class UserAdapter(
    private val userList: List<User>,
    private val onUserClicked: (User) -> Unit
) : RecyclerView.Adapter<UserAdapter.UserViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): UserViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_user, parent, false)
        return UserViewHolder(view)
    }

    override fun onBindViewHolder(holder: UserViewHolder, position: Int) {
        val user = userList[position]
        holder.bind(user)
        holder.itemView.setOnClickListener { onUserClicked(user) }
    }

    override fun getItemCount() = userList.size

    inner class UserViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val userName: TextView = itemView.findViewById(R.id.user_name)
        private val userAvatar: CircleImageView = itemView.findViewById(R.id.user_avatar)
        private val userRole: TextView = itemView.findViewById(R.id.user_role)

        fun bind(user: User) {
            userName.text = user.name
            // Sử dụng user.role thay vì userType
            userRole.text = user.role.ifEmpty { "Gia sư" }.replaceFirstChar { it.uppercase() }
            
            if (!user.avatarBase64.isNullOrEmpty()) {
                try {
                    val imageBytes = android.util.Base64.decode(user.avatarBase64, android.util.Base64.DEFAULT)
                    Glide.with(itemView.context).load(imageBytes).into(userAvatar)
                } catch (e: Exception) {
                    userAvatar.setImageResource(R.drawable.ic_default_avatar)
                }
            } else {
                userAvatar.setImageResource(R.drawable.ic_default_avatar)
            }
        }
    }
}
