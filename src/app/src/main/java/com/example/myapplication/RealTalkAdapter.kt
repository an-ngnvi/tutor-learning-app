package com.example.myapplication

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.example.myapplication.databinding.ItemRealTalkCardBinding

class RealTalkAdapter(
    private var items: List<RealTalkItem>,
    private val listener: RealTalkActionListener
) : RecyclerView.Adapter<RealTalkAdapter.RealTalkViewHolder>() {

    interface RealTalkActionListener {
        fun onPlaySampleAudio(item: RealTalkItem)
        fun onPlayUserRecording(item: RealTalkItem)
        fun onToggleRecording(item: RealTalkItem, position: Int)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RealTalkViewHolder {
        val binding = ItemRealTalkCardBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return RealTalkViewHolder(binding)
    }

    override fun onBindViewHolder(holder: RealTalkViewHolder, position: Int) {
        holder.bind(items[position])
    }

    override fun getItemCount(): Int = items.size

    inner class RealTalkViewHolder(private val binding: ItemRealTalkCardBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(item: RealTalkItem) {
            binding.schoolEnglishText.text = item.schoolEnglish
            binding.realLifeText.text = item.realLifeEnglish
            binding.tipText.text = "💡 Tip: ${item.tip}"

            binding.playAudioButton.setOnClickListener {
                 if (item.userRecordingPath != null) {
                    listener.onPlayUserRecording(item)
                 } else {
                    listener.onPlaySampleAudio(item)
                 }
            }
            
            // Change play icon if user recording exists
            if (item.userRecordingPath != null) {
                binding.playAudioButton.setImageResource(R.drawable.ic_play_circle)
                binding.playAudioButton.imageTintList = ContextCompat.getColorStateList(itemView.context, R.color.color_secondary)
            } else {
                binding.playAudioButton.setImageResource(R.drawable.ic_volume_up)
                 binding.playAudioButton.imageTintList = ContextCompat.getColorStateList(itemView.context, R.color.green)
            }

            binding.recordButton.setOnClickListener {
                listener.onToggleRecording(item, adapterPosition)
            }

            if (item.isRecording) {
                binding.recordingProgressBar.visibility = View.VISIBLE
                binding.recordButton.setImageResource(R.drawable.ic_stop)
            } else {
                binding.recordingProgressBar.visibility = View.GONE
                binding.recordButton.setImageResource(R.drawable.ic_mic)
            }
        }
    }
}
