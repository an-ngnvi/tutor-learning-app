package com.example.myapplication.adapter

import android.util.Base64
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.myapplication.R
import com.example.myapplication.model.Course
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class CourseSearchAdapter(
    private var fullList: List<Course>,
    private val onRegister: (Course) -> Unit
) : RecyclerView.Adapter<CourseSearchAdapter.ViewHolder>() {

    private var displayedList = fullList.toMutableList()
    private val db = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()

    class ViewHolder(v: View) : RecyclerView.ViewHolder(v) {
        val title: TextView = v.findViewById(R.id.tv_course_title)
        val tutorName: TextView = v.findViewById(R.id.tv_tutor_name)
        val tutorAvatar: ImageView = v.findViewById(R.id.img_tutor_avatar)
        val price: TextView = v.findViewById(R.id.tv_course_price)
        val description: TextView = v.findViewById(R.id.tv_course_desc)
        val btnRegister: Button = v.findViewById(R.id.btn_register_course)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) = 
        ViewHolder(LayoutInflater.from(parent.context).inflate(R.layout.item_course, parent, false))

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = displayedList[position]
        val currentUserId = auth.currentUser?.uid ?: ""
        
        // 1. Hiển thị thông tin khóa học
        holder.title.text = item.title
        holder.price.text = "${item.price} xu"
        holder.description.text = if (item.description.isNotEmpty()) item.description else "Không có mô tả chi tiết."
        
        // 2. Lấy thông tin gia sư
        db.collection("users").document(item.tutorId).get().addOnSuccessListener { document ->
            if (document != null && document.exists()) {
                holder.tutorName.text = "Gia sư: ${document.getString("name") ?: "Ẩn danh"}"
                val avatarBase64 = document.getString("avatarBase64")
                if (!avatarBase64.isNullOrEmpty()) {
                    try {
                        val imageBytes = Base64.decode(avatarBase64, Base64.DEFAULT)
                        Glide.with(holder.itemView.context).load(imageBytes)
                            .placeholder(R.drawable.ic_default_avatar).into(holder.tutorAvatar)
                    } catch (e: Exception) {}
                }
            }
        }

        // 3. KIỂM TRA TRẠNG THÁI ĐĂNG KÝ
        if (item.studentIds.contains(currentUserId)) {
            holder.btnRegister.text = "Đã đăng ký học"
            holder.btnRegister.isEnabled = false
            holder.btnRegister.alpha = 0.5f
            holder.btnRegister.setOnClickListener(null)
        } else {
            holder.btnRegister.text = "Đăng ký học ngay"
            holder.btnRegister.isEnabled = true
            holder.btnRegister.alpha = 1.0f
            holder.btnRegister.setOnClickListener { onRegister(item) }
        }
    }

    override fun getItemCount() = displayedList.size

    fun filter(q: String) {
        displayedList = if (q.isEmpty()) fullList.toMutableList() 
        else fullList.filter { it.title.contains(q, true) }.toMutableList()
        notifyDataSetChanged()
    }

    fun updateData(newList: List<Course>) {
        fullList = newList
        displayedList = newList.toMutableList()
        notifyDataSetChanged()
    }
}
