package com.example.myapplication

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.ImageView
import android.widget.TextView
import android.content.Context

data class LevelItem(val name: String, val isLocked: Boolean)

class LevelAdapter(context: Context, private val items: List<LevelItem>) : 
    ArrayAdapter<LevelItem>(context, 0, items) {

    override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
        return createItemView(position, convertView, parent)
    }

    override fun getDropDownView(position: Int, convertView: View?, parent: ViewGroup): View {
        return createItemView(position, convertView, parent)
    }

    private fun createItemView(position: Int, convertView: View?, parent: ViewGroup): View {
        val view = convertView ?: LayoutInflater.from(context)
            .inflate(R.layout.item_level_selection, parent, false)

        val item = getItem(position)
        val tvName = view.findViewById<TextView>(R.id.tvLevelName)
        val ivLock = view.findViewById<ImageView>(R.id.ivLock)

        tvName.text = item?.name
        ivLock.visibility = if (item?.isLocked == true) View.VISIBLE else View.GONE
        
        // Make visual indication of disabled state
        tvName.alpha = if (item?.isLocked == true) 0.5f else 1.0f

        return view
    }
}