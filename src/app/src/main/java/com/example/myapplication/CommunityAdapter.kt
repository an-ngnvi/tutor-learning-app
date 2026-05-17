package com.example.myapplication

import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.myapplication.model.DubbingPost
import java.text.SimpleDateFormat
import java.util.Locale

class CommunityAdapter(
    private var posts: List<DubbingPost>,
    private val currentUserId: String,
    private val onVoteClick: (DubbingPost) -> Unit,
    private val onPlayClick: (DubbingPost) -> Unit,
    private val onCommentClick: (DubbingPost) -> Unit
) : RecyclerView.Adapter<CommunityAdapter.CommunityViewHolder>() {

    class CommunityViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvUserName: TextView = itemView.findViewById(R.id.tv_user_name)
        val tvTimestamp: TextView = itemView.findViewById(R.id.tv_timestamp)
        val tvContent: TextView = itemView.findViewById(R.id.tv_post_content)
        val tvVoteCount: TextView = itemView.findViewById(R.id.tv_vote_count)
        val btnPlay: ImageButton = itemView.findViewById(R.id.btn_play_audio)
        val layoutVote: View = itemView.findViewById(R.id.layout_vote)
        val imgVote: ImageView = itemView.findViewById(R.id.img_vote)
        val imgThumbnail: ImageView? = itemView.findViewById(R.id.img_thumbnail)
        val layoutComment: LinearLayout? = itemView.findViewById(R.id.layout_comment)
        val tvCommentCount: TextView? = itemView.findViewById(R.id.tv_comment_count)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CommunityViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_dubbing_post, parent, false)
        return CommunityViewHolder(view)
    }

    override fun onBindViewHolder(holder: CommunityViewHolder, position: Int) {
        val post = posts[position]
        holder.tvUserName.text = post.userName
        
        if (post.videoTitle.isNotEmpty()) {
            holder.tvContent.text = "Đã lồng tiếng cho video: ${post.videoTitle}"
        } else {
            holder.tvContent.text = "Đã lồng tiếng cho video #${post.videoId}"
        }
        
        holder.tvVoteCount.text = post.voteCount.toString()
        
        // Bind comment count
        holder.tvCommentCount?.text = if (post.commentCount > 0) "${post.commentCount}" else "Bình luận"
        
        val dateFormat = SimpleDateFormat("dd/MM HH:mm", Locale.getDefault())
        holder.tvTimestamp.text = post.timestamp?.toDate()?.let { dateFormat.format(it) } ?: "Just now"

        val isLiked = post.votes.contains(currentUserId)
        if (isLiked) {
            holder.imgVote.setImageResource(R.drawable.ic_heart_filled)
            holder.imgVote.setColorFilter(Color.RED)
        } else {
            holder.imgVote.setImageResource(R.drawable.ic_heart_outline)
            holder.imgVote.setColorFilter(Color.parseColor("#757575"))
        }

        holder.layoutVote.setOnClickListener {
            onVoteClick(post)
        }
        
        holder.btnPlay.setOnClickListener {
            onPlayClick(post)
        }
        
        holder.layoutComment?.setOnClickListener {
            onCommentClick(post)
        }
        
        if (holder.imgThumbnail != null && post.thumbnailUrl.isNotEmpty()) {
            Glide.with(holder.itemView.context)
                .load(post.thumbnailUrl)
                .placeholder(R.drawable.ic_image_placeholder)
                .into(holder.imgThumbnail)
            holder.imgThumbnail.visibility = View.VISIBLE
        }
    }

    override fun getItemCount() = posts.size

    fun updateData(newPosts: List<DubbingPost>) {
        posts = newPosts
        notifyDataSetChanged()
    }
}
