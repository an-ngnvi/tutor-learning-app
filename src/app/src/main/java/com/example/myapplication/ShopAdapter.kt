package com.example.myapplication

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide

class ShopAdapter(
    private val items: List<ShopItem>,
    private val onEditClick: (ShopItem) -> Unit,
    private val onDeleteClick: (ShopItem) -> Unit
) : RecyclerView.Adapter<ShopAdapter.ItemViewHolder>() {

    class ItemViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val itemName: TextView = view.findViewById(R.id.tv_item_name)
        val itemDescription: TextView = view.findViewById(R.id.tv_item_description)
        val itemPrice: TextView = view.findViewById(R.id.tv_item_price)
        val itemImage: ImageView = view.findViewById(R.id.iv_item_image)
        val deleteButton: ImageView = view.findViewById(R.id.iv_delete_item)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ItemViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_shop, parent, false)
        return ItemViewHolder(view)
    }

    override fun onBindViewHolder(holder: ItemViewHolder, position: Int) {
        val item = items[position]
        holder.itemName.text = item.name
        holder.itemDescription.text = item.description
        holder.itemPrice.text = "${item.price} GEM"
        
        Glide.with(holder.itemView.context)
            .load(item.imageUrl)
            .placeholder(android.R.drawable.stat_sys_download) // Icon download của Android
            .error(android.R.drawable.ic_dialog_alert) // Icon báo lỗi của Android
            .into(holder.itemImage)

        holder.itemView.setOnClickListener { onEditClick(item) }
        holder.deleteButton.setOnClickListener { onDeleteClick(item) }
    }

    override fun getItemCount() = items.size
}