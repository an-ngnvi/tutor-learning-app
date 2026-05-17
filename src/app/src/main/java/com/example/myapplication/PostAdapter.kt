package com.example.myapplication

import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.cardview.widget.CardView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.myapplication.model.Post
import com.google.android.material.imageview.ShapeableImageView
import java.text.SimpleDateFormat
import java.util.Locale

class PostAdapter(
    private var posts: List<Post>,
    private val currentUserId: String,
    private val onLikeClick: (Post) -> Unit,
    private val onCommentClick: (Post) -> Unit,
    private val onMoreClick: (Post, View) -> Unit,
    private val onPostClick: (Post) -> Unit
) : RecyclerView.Adapter<PostAdapter.PostViewHolder>() {

    class PostViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val imgUserAvatar: ShapeableImageView = itemView.findViewById(R.id.img_user_avatar)
        val tvUserName: TextView = itemView.findViewById(R.id.tv_user_name)
        val tvTimestamp: TextView = itemView.findViewById(R.id.tv_timestamp)
        val btnMore: ImageButton = itemView.findViewById(R.id.btn_more)
        val tvPostContent: TextView = itemView.findViewById(R.id.tv_post_content)
        val imgPostImage: ImageView = itemView.findViewById(R.id.img_post_image)
        val cardPostImage: CardView = itemView.findViewById(R.id.card_post_image) // Thêm dòng này
        val layoutLike: LinearLayout = itemView.findViewById(R.id.layout_like)
        val imgLike: ImageView = itemView.findViewById(R.id.img_like)
        val tvLikeCount: TextView = itemView.findViewById(R.id.tv_like_count)
        val layoutComment: LinearLayout = itemView.findViewById(R.id.layout_comment)
        val tvCommentCount: TextView = itemView.findViewById(R.id.tv_comment_count)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PostViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_post, parent, false)
        return PostViewHolder(view)
    }

    override fun onBindViewHolder(holder: PostViewHolder, position: Int) {
        val post = posts[position]

        holder.tvUserName.text = post.userName
        holder.tvPostContent.text = post.content

        val dateFormat = SimpleDateFormat("dd/MM HH:mm", Locale.getDefault())
        holder.tvTimestamp.text = post.timestamp?.toDate()?.let { dateFormat.format(it) } ?: "Vừa xong"

        if (!post.userAvatar.isNullOrEmpty()) {
             Glide.with(holder.itemView.context)
                .load(post.userAvatar)
                .placeholder(R.drawable.ic_profile)
                .into(holder.imgUserAvatar)
        } else {
            holder.imgUserAvatar.setImageResource(R.drawable.ic_profile)
        }

        // Sửa lỗi hiển thị hình ảnh ở đây
        if (!post.imageUrl.isNullOrEmpty()) {
            holder.cardPostImage.visibility = View.VISIBLE // Hiện khung chứa ảnh
            Glide.with(holder.itemView.context)
                .load(post.imageUrl)
                .into(holder.imgPostImage)
        } else {
            holder.cardPostImage.visibility = View.GONE // Ẩn khung chứa ảnh
        }

        val isLiked = post.likedBy.contains(currentUserId)
        if (isLiked) {
            holder.imgLike.setImageResource(R.drawable.ic_heart_filled)
            holder.imgLike.setColorFilter(android.graphics.Color.RED)
            holder.tvLikeCount.setTextColor(android.graphics.Color.RED)
        } else {
            holder.imgLike.setImageResource(R.drawable.ic_heart_outline)
            holder.imgLike.setColorFilter(android.graphics.Color.parseColor("#757575"))
            holder.tvLikeCount.setTextColor(android.graphics.Color.parseColor("#757575"))
        }

        holder.tvLikeCount.text = if (post.likeCount > 0) post.likeCount.toString() else "Thích"
        holder.tvCommentCount.text = if (post.commentCount > 0) "${post.commentCount} Bình luận" else "Bình luận"

        holder.layoutLike.setOnClickListener { onLikeClick(post) }
        holder.layoutComment.setOnClickListener { onCommentClick(post) }
        holder.btnMore.setOnClickListener { onMoreClick(post, holder.btnMore) }
        holder.itemView.setOnClickListener { onPostClick(post) }
    }

    override fun getItemCount(): Int = posts.size

    fun updateData(newPosts: List<Post>) {
        posts = newPosts
        notifyDataSetChanged()
    }
}
