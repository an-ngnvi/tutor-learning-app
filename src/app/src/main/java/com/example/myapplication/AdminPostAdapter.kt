package com.example.myapplication

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.myapplication.model.Post
import java.text.SimpleDateFormat
import java.util.*

class AdminPostAdapter(
    private val posts: List<Post>,
    private val onDeleteClick: (Post) -> Unit
) : RecyclerView.Adapter<AdminPostAdapter.PostViewHolder>() {

    class PostViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val authorAvatar: ImageView = view.findViewById(R.id.iv_author_avatar)
        val authorName: TextView = view.findViewById(R.id.tv_author_name)
        val postTimestamp: TextView = view.findViewById(R.id.tv_post_timestamp)
        val postContent: TextView = view.findViewById(R.id.tv_post_content)
        val postImage: ImageView = view.findViewById(R.id.iv_post_image)
        val deleteButton: ImageView = view.findViewById(R.id.iv_delete_post)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PostViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_post_admin, parent, false)
        return PostViewHolder(view)
    }

    override fun onBindViewHolder(holder: PostViewHolder, position: Int) {
        val post = posts[position]
        holder.authorName.text = post.userName
        holder.postContent.text = post.content

        post.timestamp?.toDate()?.let {
            val sdf = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
            holder.postTimestamp.text = sdf.format(it)
        }

        Glide.with(holder.itemView.context)
            .load(post.userAvatar)
            .placeholder(R.drawable.ic_profile)
            .into(holder.authorAvatar)

        if (!post.imageUrl.isNullOrEmpty()) {
            holder.postImage.visibility = View.VISIBLE
            Glide.with(holder.itemView.context).load(post.imageUrl).into(holder.postImage)
        } else {
            holder.postImage.visibility = View.GONE
        }

        holder.deleteButton.setOnClickListener { onDeleteClick(post) }
    }

    override fun getItemCount() = posts.size
}