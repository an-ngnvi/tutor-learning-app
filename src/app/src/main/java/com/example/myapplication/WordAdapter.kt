package com.example.myapplication

import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class WordAdapter(
    private val onItemClick: (position: Int) -> Unit
) : RecyclerView.Adapter<WordAdapter.WordViewHolder>() {

    class WordViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvWord: TextView = view.findViewById(R.id.tv_word)
    }

    private var words = mutableListOf<WordData>()
    
    // Backing field for selectedPosition to avoid JVM signature clash with setSelectedPosition function
    private var _selectedPosition = -1
    val selectedPosition: Int
        get() = _selectedPosition

    fun setWords(newWords: List<String>) {
        words.clear()
        newWords.forEach { words.add(WordData(it)) }
        notifyDataSetChanged()
    }

    fun setSelectedPosition(position: Int) {
        val oldSelected = _selectedPosition
        _selectedPosition = position
        if (oldSelected != -1) notifyItemChanged(oldSelected)
        if (_selectedPosition != -1) notifyItemChanged(_selectedPosition)
    }

    fun getWordAt(position: Int): String {
        return words[position].text
    }

    fun updateMatchStatus(position: Int, isMatched: Boolean, isIncorrect: Boolean = false) {
        if (position != -1 && position < words.size) {
            words[position].isMatched = isMatched
            words[position].isIncorrect = isIncorrect
            notifyItemChanged(position)
        }
    }

    fun resetSelection() {
        val oldSelected = _selectedPosition
        _selectedPosition = -1
        if (oldSelected != -1) notifyItemChanged(oldSelected)
    }

    fun getItem(position: Int): WordData {
        return words[position]
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): WordViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_word_matching_exercise, parent, false)
        return WordViewHolder(view)
    }

    override fun onBindViewHolder(holder: WordViewHolder, position: Int) {
        val wordData = words[position]
        holder.tvWord.text = wordData.text

        when {
            wordData.isMatched -> {
                holder.tvWord.setBackgroundColor(Color.GREEN)
                holder.tvWord.setTextColor(Color.WHITE)
            }
            wordData.isIncorrect -> {
                holder.tvWord.setBackgroundColor(Color.RED)
                holder.tvWord.setTextColor(Color.WHITE)
            }
            _selectedPosition == position -> {
                holder.tvWord.setBackgroundColor(Color.LTGRAY)
                holder.tvWord.setTextColor(Color.BLACK)
            }
            else -> {
                holder.tvWord.setBackgroundColor(Color.WHITE)
                holder.tvWord.setTextColor(Color.BLACK)
            }
        }

        holder.itemView.setOnClickListener { 
            if (!wordData.isMatched) { // Only allow selection if not already matched
                onItemClick(position)
            }
        }
    }

    override fun getItemCount() = words.size

    data class WordData(
        val text: String,
        var isMatched: Boolean = false,
        var isIncorrect: Boolean = false
    )
}