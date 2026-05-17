package com.example.myapplication

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.myapplication.model.DubbingPost

class DubbingLeaderboardAdapter(private var posts: List<DubbingPost>) : RecyclerView.Adapter<DubbingLeaderboardAdapter.ViewHolder>() {

    class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvRank: TextView = itemView.findViewById(R.id.tv_rank)
        val tvName: TextView = itemView.findViewById(R.id.tv_player_name)
        val tvInfo: TextView = itemView.findViewById(R.id.tv_player_wins) // Dùng hiển thị tên video
        val tvPoints: TextView = itemView.findViewById(R.id.tv_player_points) // Dùng hiển thị số tim
        val imgAvatar: ImageView = itemView.findViewById(R.id.iv_player_avatar)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_leaderboard, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val post = posts[position]
        holder.tvRank.text = "#${position + 1}"
        holder.tvName.text = post.userName
        holder.tvInfo.text = if (post.videoTitle.isNotEmpty()) post.videoTitle else "Video #${post.videoId}"
        holder.tvPoints.text = "${post.voteCount} ❤"
        
        // Mặc định avatar
        holder.imgAvatar.setImageResource(R.drawable.ic_profile)
    }

    override fun getItemCount() = posts.size
    
    fun updateData(newPosts: List<DubbingPost>) {
        posts = newPosts
        notifyDataSetChanged()
    }
}
