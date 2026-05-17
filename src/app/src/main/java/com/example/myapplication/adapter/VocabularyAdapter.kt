package com.example.myapplication.adapter

import android.graphics.BitmapFactory
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.ProgressBar
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.myapplication.R
import com.example.myapplication.VocabularyItem
import com.example.myapplication.utils.ImageGenerationManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class VocabularyAdapter : ListAdapter<VocabularyItem, VocabularyAdapter.ViewHolder>(VocabularyDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        // IMPORTANT: Make sure you have a layout file named 'item_vocabulary.xml'
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_vocabulary, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = getItem(position)
        holder.bind(item)
    }

    inner class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        // IMPORTANT: Make sure your 'item_vocabulary.xml' has these IDs
        private val ivVocabImage: ImageView = itemView.findViewById(R.id.iv_vocab_image)
        private val tvEnglish: TextView = itemView.findViewById(R.id.tv_english)
        private val tvVietnamese: TextView = itemView.findViewById(R.id.tv_vietnamese)
        private val imageProgressBar: ProgressBar = itemView.findViewById(R.id.image_progress_bar)

        fun bind(item: VocabularyItem) {
            tvEnglish.text = item.english
            tvVietnamese.text = item.vietnamese

            if (item.localImagePath != null) {
                // Image already exists, load it from local storage
                imageProgressBar.visibility = View.GONE
                val bitmap = BitmapFactory.decodeFile(item.localImagePath)
                ivVocabImage.setImageBitmap(bitmap)
            } else {
                // No local image, generate one
                imageProgressBar.visibility = View.VISIBLE
                ivVocabImage.setImageResource(R.drawable.ic_placeholder) // A default placeholder

                CoroutineScope(Dispatchers.Main).launch {
                    val imagePath = ImageGenerationManager.getOrGenerateImage(itemView.context, item.english)
                    if (imagePath != null) {
                        item.localImagePath = imagePath
                        // Re-bind to show the new image
                        notifyItemChanged(adapterPosition)
                    } else {
                        // Handle generation failure
                        imageProgressBar.visibility = View.GONE
                        ivVocabImage.setImageResource(R.drawable.ic_error) // An error icon
                    }
                }
            }
        }
    }
}

class VocabularyDiffCallback : DiffUtil.ItemCallback<VocabularyItem>() {
    override fun areItemsTheSame(oldItem: VocabularyItem, newItem: VocabularyItem): Boolean {
        return oldItem.english == newItem.english
    }

    override fun areContentsTheSame(oldItem: VocabularyItem, newItem: VocabularyItem): Boolean {
        return oldItem == newItem
    }
}
