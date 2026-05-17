package com.example.myapplication

import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.myapplication.model.DubbingVideo

class ChallengeAdapter(
    private var videos: List<DubbingVideo>,
    private val onDubClick: (DubbingVideo) -> Unit
) : RecyclerView.Adapter<ChallengeAdapter.ChallengeViewHolder>() {

    class ChallengeViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvTitle: TextView = itemView.findViewById(R.id.tv_title)
        val tvDesc: TextView = itemView.findViewById(R.id.tv_description)
        val tvDuration: TextView = itemView.findViewById(R.id.tv_duration)
        val tvLevel: TextView = itemView.findViewById(R.id.tv_level)
        val btnDub: Button = itemView.findViewById(R.id.btn_dub_now)
        val imgThumbnail: ImageView = itemView.findViewById(R.id.img_thumbnail)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ChallengeViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_dubbing_video, parent, false)
        return ChallengeViewHolder(view)
    }

    override fun onBindViewHolder(holder: ChallengeViewHolder, position: Int) {
        val video = videos[position]
        holder.tvTitle.text = video.title
        holder.tvDesc.text = video.description
        holder.tvLevel.text = video.level
        holder.tvDuration.text = formatDuration(video.duration)
        
        holder.btnDub.setOnClickListener {
             val intent = Intent(holder.itemView.context, RecordingActivity::class.java)
             intent.putExtra("VIDEO_URL", video.videoUrl)
             intent.putExtra("VIDEO_ID", video.id)
             intent.putExtra("VIDEO_TITLE", video.title)
             intent.putExtra("VIDEO_THUMBNAIL", video.thumbnailUrl)
             holder.itemView.context.startActivity(intent)
        }
        
        if (video.thumbnailUrl.isNotEmpty()) {
            Glide.with(holder.itemView.context)
                .load(video.thumbnailUrl)
                .placeholder(R.drawable.ic_image_placeholder)
                .into(holder.imgThumbnail)
        } else {
            holder.imgThumbnail.setImageResource(R.drawable.ic_image_placeholder)
        }
    }

    override fun getItemCount() = videos.size

    fun updateData(newVideos: List<DubbingVideo>) {
        videos = newVideos
        notifyDataSetChanged()
    }
    
    private fun formatDuration(seconds: Int): String {
        val m = seconds / 60
        val s = seconds % 60
        return String.format("%02d:%02d", m, s)
    }
}
