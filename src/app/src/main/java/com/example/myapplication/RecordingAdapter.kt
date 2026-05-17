package com.example.myapplication

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.myapplication.RecordingAdapter.RecordingViewHolder

interface OnRecordingActionListener {
    fun onPlayRecording(recordingPath: String)
    fun onDeleteRecording(recordingPath: String, position: Int)
}

class RecordingAdapter(private val listener: OnRecordingActionListener) : RecyclerView.Adapter<RecordingViewHolder>() {

    private val recordings = mutableListOf<String>()

    fun addRecording(path: String) {
        recordings.add(path)
        notifyItemInserted(recordings.size - 1)
    }

    fun removeRecording(position: Int) {
        recordings.removeAt(position)
        notifyItemRemoved(position)
    }
    
    fun getRecording(position: Int): String {
        return recordings[position]
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecordingViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_recording, parent, false)
        return RecordingViewHolder(view)
    }

    override fun onBindViewHolder(holder: RecordingViewHolder, position: Int) {
        val recordingPath = recordings[position]
        val fileName = recordingPath.substringAfterLast('/')
        holder.recordingNameTextView.text = fileName

        holder.playButton.setOnClickListener { listener.onPlayRecording(recordingPath) }
        holder.deleteButton.setOnClickListener { listener.onDeleteRecording(recordingPath, position) }
    }

    override fun getItemCount(): Int = recordings.size

    class RecordingViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val recordingNameTextView: TextView = itemView.findViewById(R.id.recording_name_text_view)
        val playButton: ImageView = itemView.findViewById(R.id.play_recording_button)
        val deleteButton: ImageView = itemView.findViewById(R.id.delete_recording_button)
    }
}
