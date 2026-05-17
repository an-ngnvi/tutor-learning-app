package com.example.myapplication

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class AdminTopicAdapter(
    private val topics: List<ManageTopicItem>,
    private val onEditClick: (ManageTopicItem) -> Unit,
    private val onDeleteClick: (ManageTopicItem) -> Unit,
    private val onItemClick: (ManageTopicItem) -> Unit
) : RecyclerView.Adapter<AdminTopicAdapter.TopicViewHolder>() {

    class TopicViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvTopicName: TextView = view.findViewById(R.id.tv_topic_name)
        val btnEdit: ImageView = view.findViewById(R.id.btn_edit_topic)
        val btnDelete: ImageView = view.findViewById(R.id.btn_delete_topic)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TopicViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_topic_manage, parent, false)
        return TopicViewHolder(view)
    }

    override fun onBindViewHolder(holder: AdminTopicAdapter.TopicViewHolder, position: Int) {
        val topic = topics[position]
        holder.tvTopicName.text = topic.name

        holder.btnEdit.setOnClickListener { onEditClick(topic) }
        holder.btnDelete.setOnClickListener { onDeleteClick(topic) }
        holder.itemView.setOnClickListener { onItemClick(topic) }
    }

    override fun getItemCount() = topics.size
}