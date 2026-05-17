package com.example.myapplication

import android.os.Bundle
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.myapplication.view.PieChartView
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query

class AdminAnalyticsActivity : AppCompatActivity() {

    private lateinit var db: FirebaseFirestore
    
    // UI Elements
    private lateinit var tvTotalUsers: TextView
    private lateinit var tvUserBreakdown: TextView
    private lateinit var tvTotalLessonsCompleted: TextView
    private lateinit var tvTopUser: TextView
    private lateinit var tvTotalCoins: TextView
    private lateinit var tvTodayCoins: TextView
    private lateinit var pieChartUserRoles: PieChartView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_admin_analytics)

        db = FirebaseFirestore.getInstance()
        
        initViews()
        loadAnalyticsData()
    }

    private fun initViews() {
        val btnBack = findViewById<ImageView>(R.id.btn_back)
        btnBack.setOnClickListener { finish() }

        tvTotalUsers = findViewById(R.id.tv_total_users)
        tvUserBreakdown = findViewById(R.id.tv_user_breakdown)
        tvTotalLessonsCompleted = findViewById(R.id.tv_total_lessons_completed)
        tvTopUser = findViewById(R.id.tv_top_user)
        tvTotalCoins = findViewById(R.id.tv_total_coins)
        tvTodayCoins = findViewById(R.id.tv_today_coins)
        
        pieChartUserRoles = findViewById(R.id.pie_chart_user_roles)
    }

    private fun loadAnalyticsData() {
        // Fetch all users to calculate statistics
        // Note: For very large databases, this should be done via Cloud Functions or aggregated counters.
        // For this app scale, client-side aggregation is acceptable.
        
        db.collection("users")
            .get()
            .addOnSuccessListener { result ->
                var totalUsers = 0
                var tutorCount = 0
                var studentCount = 0
                var totalLessons = 0L
                var totalCoinsCirculation = 0L
                var totalCoinsToday = 0L
                
                var maxPoints = -1L
                var topUserName = "Chưa có dữ liệu"

                for (document in result) {
                    totalUsers++
                    
                    // User Role Breakdown
                    val role = document.getString("role") ?: "student"
                    if (role == "tutor") {
                        tutorCount++
                    } else {
                        studentCount++
                    }

                    // Learning Stats
                    val lessons = document.getLong("lessonsCompleted") ?: 0L
                    totalLessons += lessons

                    // Top User logic
                    val points = document.getLong("points") ?: 0L
                    if (points > maxPoints) {
                        maxPoints = points
                        topUserName = "${document.getString("name") ?: "Unknown"} (${points} EXP)"
                    }

                    // Economic Stats
                    val coins = document.getLong("coins") ?: 0L
                    totalCoinsCirculation += coins

                    val todayCoins = document.getLong("todayCoins") ?: 0L
                    totalCoinsToday += todayCoins
                }

                // Update UI
                updateUI(
                    totalUsers, 
                    tutorCount, 
                    studentCount, 
                    totalLessons, 
                    topUserName, 
                    totalCoinsCirculation, 
                    totalCoinsToday
                )
                
                // Update Chart
                updateChart(tutorCount, studentCount)
            }
            .addOnFailureListener { e ->
                Toast.makeText(this, "Lỗi tải dữ liệu thống kê: ${e.message}", Toast.LENGTH_SHORT).show()
            }
    }

    private fun updateUI(
        totalUsers: Int,
        tutorCount: Int,
        studentCount: Int,
        totalLessons: Long,
        topUser: String,
        totalCoins: Long,
        todayCoins: Long
    ) {
        tvTotalUsers.text = totalUsers.toString()
        tvUserBreakdown.text = "$tutorCount / $studentCount"
        tvTotalLessonsCompleted.text = totalLessons.toString()
        tvTopUser.text = topUser
        tvTotalCoins.text = String.format("%,d", totalCoins) // Format with thousand separators
        tvTodayCoins.text = String.format("+%,d", todayCoins)
    }
    
    private fun updateChart(tutorCount: Int, studentCount: Int) {
        val data = listOf(
            PieChartView.PieData("Gia sư", tutorCount.toFloat()),
            PieChartView.PieData("Học sinh", studentCount.toFloat())
        )
        pieChartUserRoles.setData(data)
    }
}
