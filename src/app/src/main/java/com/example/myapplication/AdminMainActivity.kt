package com.example.myapplication

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.AppCompatButton
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class AdminMainActivity : AppCompatActivity() {

    private lateinit var db: FirebaseFirestore
    private lateinit var adapter: PendingTutorAdapter
    private val pendingTutors = mutableListOf<TutorUser>()
    
    // UI for stats
    private lateinit var tvCountStudents: TextView
    private lateinit var tvCountTutors: TextView
    private lateinit var tvPendingCount: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_admin_main)

        db = FirebaseFirestore.getInstance()

        // Bind views
        val btnLogout = findViewById<View>(R.id.btn_logout_admin)
        val rvPendingTutors = findViewById<RecyclerView>(R.id.rv_pending_tutors)
        tvCountStudents = findViewById(R.id.tv_count_students)
        tvCountTutors = findViewById(R.id.tv_count_tutors)
        tvPendingCount = findViewById(R.id.tv_pending_count)
        
        val btnManageUsers = findViewById<View>(R.id.btn_manage_users)
        val btnManageContent = findViewById<View>(R.id.btn_manage_content)
        val btnManagePosts = findViewById<View>(R.id.btn_manage_posts)
        val btnManageItems = findViewById<View>(R.id.btn_manage_items)
        val btnAnalytics = findViewById<View>(R.id.btn_analytics)

        // Setup RecyclerView
        adapter = PendingTutorAdapter(pendingTutors) { tutor ->
            approveTutor(tutor)
        }
        rvPendingTutors.layoutManager = LinearLayoutManager(this)
        rvPendingTutors.adapter = adapter

        // Load data
        loadDashboardStats()
        loadPendingTutors()

        // Set Listeners
        btnLogout.setOnClickListener {
            FirebaseAuth.getInstance().signOut()
            val intent = Intent(this, LoginActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
        }

        btnManageUsers.setOnClickListener {
            startActivity(Intent(this, ManageUsersActivity::class.java))
        }

        btnManageContent.setOnClickListener {
            startActivity(Intent(this, ManageContentActivity::class.java))
        }

        btnManagePosts.setOnClickListener {
            startActivity(Intent(this, ManagePostsActivity::class.java))
        }

        btnManageItems.setOnClickListener {
            startActivity(Intent(this, ManageItemsActivity::class.java))
        }

        btnAnalytics.setOnClickListener {
            startActivity(Intent(this, AdminAnalyticsActivity::class.java))
        }
    }

    private fun loadDashboardStats() {
        // Count Students
        db.collection("users")
            .whereEqualTo("role", "student")
            .addSnapshotListener { snapshots, e ->
                if (e != null) {
                    Log.w("AdminActivity", "Listen failed.", e)
                    return@addSnapshotListener
                }
                val count = snapshots?.size() ?: 0
                tvCountStudents.text = count.toString()
            }

        // Count Tutors (Active)
        db.collection("users")
            .whereEqualTo("role", "tutor")
            .addSnapshotListener { snapshots, e ->
                if (e != null) {
                    Log.w("AdminActivity", "Listen failed.", e)
                    return@addSnapshotListener
                }
                val count = snapshots?.size() ?: 0
                tvCountTutors.text = count.toString()
            }
    }

    private fun loadPendingTutors() {
        db.collection("users")
            .whereEqualTo("role", "tutor")
            .whereEqualTo("status", "pending")
            .addSnapshotListener { snapshots, e ->
                if (e != null) {
                    Log.w("AdminMainActivity", "Listen failed.", e)
                    return@addSnapshotListener
                }

                pendingTutors.clear()
                for (doc in snapshots!!) {
                    val tutor = TutorUser(
                        id = doc.id,
                        name = doc.getString("name") ?: "",
                        email = doc.getString("email") ?: "",
                        qualification = doc.getString("qualification") ?: "",
                        experience = doc.getString("experience") ?: ""
                    )
                    pendingTutors.add(tutor)
                }
                adapter.notifyDataSetChanged()
                
                // Cập nhật số lượng đơn chờ duyệt
                tvPendingCount.text = "${pendingTutors.size} đơn"
            }
    }

    private fun approveTutor(tutor: TutorUser) {
        db.collection("users").document(tutor.id)
            .update("status", "active")
            .addOnSuccessListener {
                Toast.makeText(this, "Đã duyệt gia sư ${tutor.name}", Toast.LENGTH_SHORT).show()
                // Danh sách sẽ tự cập nhật nhờ addSnapshotListener
            }
            .addOnFailureListener { e ->
                Toast.makeText(this, "Lỗi khi duyệt: ${e.message}", Toast.LENGTH_SHORT).show()
            }
    }
}

data class TutorUser(
    val id: String,
    val name: String,
    val email: String,
    val qualification: String,
    val experience: String
)

class PendingTutorAdapter(
    private val tutors: List<TutorUser>,
    private val onApproveClick: (TutorUser) -> Unit
) : RecyclerView.Adapter<PendingTutorAdapter.TutorViewHolder>() {

    class TutorViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvName: TextView = view.findViewById(R.id.tv_tutor_name)
        val tvEmail: TextView = view.findViewById(R.id.tv_tutor_email)
        val tvQualification: TextView = view.findViewById(R.id.tv_tutor_qualification)
        val tvExperience: TextView = view.findViewById(R.id.tv_tutor_experience)
        val btnApprove: Button = view.findViewById(R.id.btn_approve_tutor)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TutorViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_pending_tutor, parent, false)
        return TutorViewHolder(view)
    }

    override fun onBindViewHolder(holder: TutorViewHolder, position: Int) {
        val tutor = tutors[position]
        holder.tvName.text = tutor.name
        holder.tvEmail.text = tutor.email
        holder.tvQualification.text = tutor.qualification
        holder.tvExperience.text = tutor.experience
        
        holder.btnApprove.setOnClickListener {
            onApproveClick(tutor)
        }
    }

    override fun getItemCount() = tutors.size
}