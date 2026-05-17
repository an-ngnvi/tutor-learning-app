package com.example.myapplication

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class AdminWordManageAdapter(
    private val words: List<WordItem>,
    private val onEditClick: (WordItem) -> Unit,
    private val onDeleteClick: (WordItem) -> Unit
) : RecyclerView.Adapter<AdminWordManageAdapter.WordViewHolder>() {

    class WordViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvWordEn: TextView = view.findViewById(R.id.tv_word_en)
        val tvWordVi: TextView = view.findViewById(R.id.tv_word_vi)
        val tvPronunciation: TextView = view.findViewById(R.id.tv_pronunciation)
        val btnEdit: ImageView = view.findViewById(R.id.btn_edit_word)
        val btnDelete: ImageView = view.findViewById(R.id.btn_delete_word)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): WordViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_word_manage, parent, false)
        return WordViewHolder(view)
    }

    override fun onBindViewHolder(holder: AdminWordManageAdapter.WordViewHolder, position: Int) {
        val word = words[position]
        holder.tvWordEn.text = word.word
        holder.tvWordVi.text = word.meaning
        holder.tvPronunciation.text = word.pronunciation

        holder.btnEdit.setOnClickListener { onEditClick(word) }
        holder.btnDelete.setOnClickListener { onDeleteClick(word) }
    }

    override fun getItemCount() = words.size
}