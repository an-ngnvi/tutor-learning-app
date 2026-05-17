package com.example.myapplication.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.myapplication.R
import com.example.myapplication.model.Course

class CourseGroupAdapter(
    private val groups: List<Course>,
    private val onClick: (Course) -> Unit
) : RecyclerView.Adapter<CourseGroupAdapter.ViewHolder>() {

    class ViewHolder(v: View) : RecyclerView.ViewHolder(v) {
        val title: TextView = v.findViewById(R.id.tv_group_title)
        val studentCount: TextView = v.findViewById(R.id.tv_student_count)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val v = LayoutInflater.from(parent.context).inflate(R.layout.item_course_group, parent, false)
        return ViewHolder(v)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val group = groups[position]
        holder.title.text = group.title
        holder.studentCount.text = "${group.studentIds.size} thành viên"
        holder.itemView.setOnClickListener { onClick(group) }
    }

    override fun getItemCount() = groups.size
}
