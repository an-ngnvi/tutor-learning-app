package com.example.myapplication

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import java.text.SimpleDateFormat
import java.util.*

data class PostItem(
    val id: String,
    val authorName: String,
    val content: String,
    val createdAt: Long
)

class ForumPostApprovalAdapter(
    private val posts: List<PostItem>,
    private val onApproveClick: (PostItem) -> Unit,
    private val onDeleteClick: (PostItem) -> Unit
) : RecyclerView.Adapter<ForumPostApprovalAdapter.PostViewHolder>() {

    class PostViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvAuthor: TextView = view.findViewById(R.id.tv_post_author)
        val tvTime: TextView = view.findViewById(R.id.tv_post_time)
        val tvContent: TextView = view.findViewById(R.id.tv_post_content)
        val btnApprove: Button = view.findViewById(R.id.btn_approve_post)
        val btnDelete: Button = view.findViewById(R.id.btn_delete_post)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PostViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_post_manage, parent, false)
        return PostViewHolder(view)
    }

    override fun onBindViewHolder(holder: PostViewHolder, position: Int) {
        val post = posts[position]
        holder.tvAuthor.text = post.authorName
        holder.tvContent.text = post.content
        
        val sdf = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
        holder.tvTime.text = sdf.format(Date(post.createdAt))

        holder.btnApprove.setOnClickListener { onApproveClick(post) }
        holder.btnDelete.setOnClickListener { onDeleteClick(post) }
    }

    override fun getItemCount() = posts.size
}