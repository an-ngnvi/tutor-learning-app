package com.example.myapplication

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class TopicAdapter(
    private val topics: List<TopicForAdapter>,
    private val onItemClick: (TopicForAdapter) -> Unit
) : RecyclerView.Adapter<TopicAdapter.TopicViewHolder>() {

    class TopicViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvTopicName: TextView = view.findViewById(R.id.tv_topic_name)
        val imgLock: ImageView = view.findViewById(R.id.img_lock)
        val container: View = view.findViewById(R.id.container_topic)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TopicViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_topic_selection, parent, false)
        return TopicViewHolder(view)
    }

    override fun onBindViewHolder(holder: TopicViewHolder, position: Int) {
        val topic = topics[position]
        holder.tvTopicName.text = topic.name

        if (topic.isLocked) {
            holder.imgLock.visibility = View.VISIBLE
            holder.container.isEnabled = false
            holder.container.alpha = 0.5f // Dim the locked item
        } else {
            holder.imgLock.visibility = View.GONE
            holder.container.isEnabled = true
            holder.container.alpha = 1.0f
        }

        holder.itemView.setOnClickListener { 
            if (!topic.isLocked) {
                onItemClick(topic) 
            }
        }
    }

    override fun getItemCount() = topics.size
}