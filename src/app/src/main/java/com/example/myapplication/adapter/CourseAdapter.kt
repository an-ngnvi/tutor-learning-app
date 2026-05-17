package com.example.myapplication.adapter

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageButton
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.recyclerview.widget.RecyclerView
import com.example.myapplication.ChatActivity
import com.example.myapplication.R
import com.example.myapplication.model.Course
import com.google.android.material.progressindicator.LinearProgressIndicator
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore

class CourseAdapter(
    private val courses: List<Course>,
    private val isMyCourse: Boolean = false
) : RecyclerView.Adapter<CourseAdapter.CourseViewHolder>() {

    private val db = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()

    class CourseViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        // Thông tin chung
        val tvTitle: TextView = itemView.findViewById(R.id.tv_course_title)
        val tvSchedule: TextView = itemView.findViewById(R.id.tv_course_schedule)
        val tvPrice: TextView = itemView.findViewById(R.id.tv_course_price)
        val tvDesc: TextView = itemView.findViewById(R.id.tv_course_desc)
        val tvTutorName: TextView = itemView.findViewById(R.id.tv_tutor_name)
        val btnDelete: ImageButton = itemView.findViewById(R.id.btn_delete_course)

        // Khu vực Tiến độ (Chỉ hiện ở My Course)
        val layoutProgress: LinearLayout = itemView.findViewById(R.id.layout_progress_container)
        val pbProgress: LinearProgressIndicator = itemView.findViewById(R.id.pb_course_progress)
        val tvProgressPercent: TextView = itemView.findViewById(R.id.tv_progress_percent)

        // Các nút hành động
        val btnRegister: Button = itemView.findViewById(R.id.btn_register_course)
        val btnEnter: Button = itemView.findViewById(R.id.btn_enter_course)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CourseViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_course, parent, false)
        return CourseViewHolder(view)
    }

    override fun onBindViewHolder(holder: CourseViewHolder, position: Int) {
        val course = courses[position]
        val context = holder.itemView.context // Lấy context an toàn
        val currentUserId = auth.currentUser?.uid ?: ""

        // ===============================================================
        // 1. HIỂN THỊ DỮ LIỆU CƠ BẢN (CHẠY CHO CẢ 2 MÀN HÌNH)
        // ===============================================================

        holder.tvTitle.text = course.title
        holder.tvPrice.text = "${course.price} xu"
        holder.tvDesc.text = course.description

        // --- QUAN TRỌNG: HIỂN THỊ LỊCH HỌC ---
        // Logic này NẰM NGOÀI if(isMyCourse) nên sẽ hiện ở cả màn Tìm kiếm và Của tôi
        val scheduleText = if (course.schedule.isNullOrEmpty()) "Chưa cập nhật" else course.schedule
        holder.tvSchedule.text = "Lịch học: $scheduleText"

        // --- HIỂN THỊ TÊN GIẢNG VIÊN ---
        if (course.tutorId.isNotEmpty()) {
            holder.tvTutorName.text = "GV: Đang tải..."
            db.collection("users").document(course.tutorId).get()
                .addOnSuccessListener { document ->
                    if (document.exists()) {
                        // Ưu tiên lấy fullName, nếu không có thì lấy name
                        val name = document.getString("fullName") ?: document.getString("name") ?: "Ẩn danh"
                        holder.tvTutorName.text = "GV: $name"
                    } else {
                        holder.tvTutorName.text = "GV: Không tồn tại"
                    }
                }
                .addOnFailureListener {
                    holder.tvTutorName.text = "GV: Lỗi tải"
                }
        } else {
            holder.tvTutorName.text = "GV: Admin"
        }

        // ===============================================================
        // 2. XỬ LÝ GIAO DIỆN THEO MÀN HÌNH (ẨN/HIỆN VIEW)
        // ===============================================================

        if (isMyCourse) {
            // ---> MÀN HÌNH "KHÓA HỌC CỦA TÔI"
            // holder.layoutProgress.visibility = View.VISIBLE
            // holder.pbProgress.progress = 30 // TODO: Lấy tiến độ thật từ model nếu có
            // holder.tvProgressPercent.text = "30%"

            // ẨN THANH TIẾN ĐỘ THEO YÊU CẦU
            holder.layoutProgress.visibility = View.GONE

            holder.btnRegister.visibility = View.GONE
            holder.btnEnter.visibility = View.VISIBLE

            holder.btnEnter.setOnClickListener {
                // Logic khi nhấn vào nút "Vào học"
                // Ở đây mình sẽ mở một ChatActivity mới để vào lớp học
                // Có thể tùy chỉnh logic này để mở màn hình bài giảng video nếu cần
                val intent = Intent(context, ChatActivity::class.java)
                intent.putExtra("receiverId", course.id) // ID của khóa học làm ID phòng chat
                intent.putExtra("receiverName", course.title) // Tên khóa học
                intent.putExtra("isGroupChat", true) // Đánh dấu là chat nhóm/lớp học
                intent.putExtra("groupName", course.title)
                context.startActivity(intent)
            }

        } else {
            // ---> MÀN HÌNH "TÌM KIẾM / KHÁM PHÁ"
            holder.layoutProgress.visibility = View.GONE
            holder.btnEnter.visibility = View.GONE
            holder.btnRegister.visibility = View.VISIBLE

            // Kiểm tra trạng thái sở hữu
            if (course.studentIds.contains(currentUserId)) {
                holder.btnRegister.text = "Đã sở hữu"
                holder.btnRegister.isEnabled = false
                holder.btnRegister.alpha = 0.6f
            } else {
                holder.btnRegister.text = "Đăng ký"
                holder.btnRegister.isEnabled = true
                holder.btnRegister.alpha = 1.0f
                holder.btnRegister.setOnClickListener {
                    handleRegistration(course, context)
                }
            }
        }

        // ===============================================================
        // 3. XỬ LÝ NÚT XÓA (QUYỀN CHỦ KHÓA HỌC)
        // ===============================================================
        if (course.tutorId == currentUserId) {
            holder.btnDelete.visibility = View.VISIBLE
            holder.btnDelete.setOnClickListener {
                showDeleteConfirmation(course, context)
            }
        } else {
            holder.btnDelete.visibility = View.GONE
        }
    }

    private fun handleRegistration(course: Course, context: Context) {
        val currentUserId = auth.currentUser?.uid ?: return

        AlertDialog.Builder(context)
            .setTitle("Đăng ký khóa học")
            .setMessage("Bạn có muốn dùng ${course.price} xu để đăng ký khóa học này?")
            .setPositiveButton("Đồng ý") { _, _ ->
                val userRef = db.collection("users").document(currentUserId)

                db.runTransaction { transaction ->
                    val snapshot = transaction.get(userRef)
                    val coins = snapshot.getLong("coins") ?: 0

                    if (coins < course.price) {
                        throw Exception("NOT_ENOUGH_COINS")
                    }

                    // Trừ tiền user
                    transaction.update(userRef, "coins", FieldValue.increment(-course.price))
                    // Thêm user vào danh sách học viên
                    val courseRef = db.collection("courses").document(course.id)
                    transaction.update(courseRef, "studentIds", FieldValue.arrayUnion(currentUserId))

                }.addOnSuccessListener {
                    Toast.makeText(context, "Đăng ký thành công!", Toast.LENGTH_SHORT).show()
                }.addOnFailureListener { e ->
                    if (e.message == "NOT_ENOUGH_COINS") {
                        Toast.makeText(context, "Bạn không đủ xu!", Toast.LENGTH_SHORT).show()
                    } else {
                        Toast.makeText(context, "Lỗi đăng ký: ${e.message}", Toast.LENGTH_SHORT).show()
                    }
                }
            }
            .setNegativeButton("Hủy", null)
            .show()
    }

    private fun showDeleteConfirmation(course: Course, context: Context) {
        AlertDialog.Builder(context)
            .setTitle("Xóa khóa học")
            .setMessage("Bạn có chắc chắn muốn xóa khóa học '${course.title}'?")
            .setPositiveButton("Xóa") { _, _ ->
                db.collection("courses").document(course.id).delete()
                    .addOnSuccessListener {
                        Toast.makeText(context, "Đã xóa thành công", Toast.LENGTH_SHORT).show()
                    }
                    .addOnFailureListener {
                        Toast.makeText(context, "Lỗi khi xóa: ${it.message}", Toast.LENGTH_SHORT).show()
                    }
            }
            .setNegativeButton("Hủy", null)
            .show()
    }

    override fun getItemCount() = courses.size
}