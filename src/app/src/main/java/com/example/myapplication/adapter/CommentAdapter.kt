package com.example.myapplication.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.myapplication.R
import com.example.myapplication.model.Comment
import de.hdodenhof.circleimageview.CircleImageView

class CommentAdapter(private val commentList: List<Comment>) : RecyclerView.Adapter<CommentAdapter.CommentViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CommentViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_comment, parent, false)
        return CommentViewHolder(view)
    }

    override fun onBindViewHolder(holder: CommentViewHolder, position: Int) {
        val comment = commentList[position]
        holder.bind(comment)
    }

    override fun getItemCount() = commentList.size

    inner class CommentViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val userName: TextView = itemView.findViewById(R.id.user_name)
        private val userAvatar: CircleImageView = itemView.findViewById(R.id.user_avatar)
        private val commentContent: TextView = itemView.findViewById(R.id.comment_content)

        fun bind(comment: Comment) {
            userName.text = comment.userName
            commentContent.text = comment.content
            if (!comment.userAvatar.isNullOrEmpty()) {
                val imageBytes = android.util.Base64.decode(comment.userAvatar, android.util.Base64.DEFAULT)
                Glide.with(itemView.context).load(imageBytes).into(userAvatar)
            } else {
                Glide.with(itemView.context).load(R.drawable.ic_default_avatar).into(userAvatar)
            }
        }
    }
}