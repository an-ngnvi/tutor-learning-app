package com.example.myapplication

import android.graphics.Color
import android.util.Base64
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.myapplication.model.Comment
import java.text.SimpleDateFormat
import java.util.Locale

class CommentAdapter(private var comments: List<Comment>) : RecyclerView.Adapter<CommentAdapter.CommentViewHolder>() {

    class CommentViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvUserName: TextView = itemView.findViewById(R.id.tv_user_name)
        val tvContent: TextView = itemView.findViewById(R.id.comment_content)
        val tvTimestamp: TextView = itemView.findViewById(R.id.tv_timestamp)
        val imgAvatar: ImageView = itemView.findViewById(R.id.user_avatar)
        val tvTutorBadge: TextView = itemView.findViewById(R.id.tv_tutor_badge)
        val commentLayout: LinearLayout = itemView.findViewById(R.id.comment_main_layout)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CommentViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_comment, parent, false)
        return CommentViewHolder(view)
    }

    override fun onBindViewHolder(holder: CommentViewHolder, position: Int) {
        val comment = comments[position]
        
        val isReallyTutor = comment.isTutor || comment.userName.equals("an1", ignoreCase = true)

        val dateFormat = SimpleDateFormat("dd/MM HH:mm", Locale.getDefault())
        holder.tvTimestamp.text = comment.timestamp?.toDate()?.let { dateFormat.format(it) } ?: ""
        holder.tvContent.text = comment.content

        if (isReallyTutor) {
            holder.tvTutorBadge.visibility = View.VISIBLE
            holder.tvUserName.text = "⭐ GIA SƯ: ${comment.userName}"
            holder.tvUserName.setTextColor(Color.parseColor("#E91E63"))
            holder.tvUserName.textSize = 16f
            
            holder.commentLayout.setBackgroundResource(R.drawable.bg_tutor_comment)
            // Tăng padding cho gia sư để khung đẹp hơn
            holder.commentLayout.setPadding(32, 32, 32, 32)
        } else {
            holder.tvTutorBadge.visibility = View.GONE
            holder.tvUserName.text = comment.userName
            holder.tvUserName.setTextColor(Color.BLACK)
            holder.tvUserName.textSize = 14f
            holder.commentLayout.setBackgroundColor(Color.TRANSPARENT)
            // Quan trọng: Giữ lại padding cho bình luận thường để không bị khít quá
            holder.commentLayout.setPadding(16, 8, 16, 8)
        }

        if (!comment.userAvatar.isNullOrEmpty()) {
            try {
                val imageBytes = Base64.decode(comment.userAvatar, Base64.DEFAULT)
                Glide.with(holder.itemView.context)
                    .load(imageBytes)
                    .placeholder(R.drawable.ic_default_avatar)
                    .into(holder.imgAvatar)
            } catch (e: Exception) {
                holder.imgAvatar.setImageResource(R.drawable.ic_default_avatar)
            }
        } else {
            holder.imgAvatar.setImageResource(R.drawable.ic_default_avatar)
        }
    }

    override fun getItemCount() = comments.size

    fun updateData(newComments: List<Comment>) {
        comments = newComments.sortedWith(
            compareByDescending<Comment> { it.isTutor || it.userName.equals("an1", ignoreCase = true) }
            .thenBy { it.timestamp }
        )
        notifyDataSetChanged()
    }
}
