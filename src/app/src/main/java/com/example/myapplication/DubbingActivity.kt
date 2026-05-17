package com.example.myapplication

import android.app.Dialog
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import android.view.View
import android.view.ViewGroup
import android.view.Window
import android.widget.Button
import android.widget.ProgressBar
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.viewpager2.adapter.FragmentStateAdapter
import com.example.myapplication.databinding.ActivityDubbingBinding
import com.example.myapplication.fragment.ChallengeFragment
import com.example.myapplication.fragment.CommunityFragment
import com.example.myapplication.model.DubbingPost
import com.google.android.material.tabs.TabLayoutMediator
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query

class DubbingActivity : AppCompatActivity() {

    private lateinit var binding: ActivityDubbingBinding
    private val db = FirebaseFirestore.getInstance()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityDubbingBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupToolbar()
        setupViewPager()
        setupFab()
    }

    private fun setupToolbar() {
        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.setDisplayShowTitleEnabled(false)
        binding.toolbar.setNavigationOnClickListener { onBackPressedDispatcher.onBackPressed() }
    }

    private fun setupViewPager() {
        val adapter = DubbingPagerAdapter(this)
        binding.viewPager.adapter = adapter

        TabLayoutMediator(binding.tabLayout, binding.viewPager) { tab, position ->
            tab.text = when (position) {
                0 -> "Thử Thách"
                1 -> "Cộng Đồng"
                else -> ""
            }
        }.attach()
    }

    private fun setupFab() {
        binding.fabLeaderboard.setOnClickListener {
            showLeaderboardDialog()
        }
    }

    private fun showLeaderboardDialog() {
        val dialog = Dialog(this)
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog.setContentView(R.layout.dialog_dubbing_leaderboard)
        dialog.window?.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
        dialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))

        val rvLeaderboard = dialog.findViewById<RecyclerView>(R.id.rv_dubbing_leaderboard)
        val progressBar = dialog.findViewById<ProgressBar>(R.id.progressBarLeaderboard)
        val btnClose = dialog.findViewById<Button>(R.id.btn_close_leaderboard)

        rvLeaderboard.layoutManager = LinearLayoutManager(this)
        val adapter = DubbingLeaderboardAdapter(emptyList())
        rvLeaderboard.adapter = adapter

        btnClose.setOnClickListener { dialog.dismiss() }

        // Fetch data
        db.collection("dubbing_posts")
            .orderBy("voteCount", Query.Direction.DESCENDING)
            .limit(20)
            .get()
            .addOnSuccessListener { documents ->
                val posts = ArrayList<DubbingPost>()
                for (doc in documents) {
                    val post = doc.toObject(DubbingPost::class.java).copy(id = doc.id)
                    posts.add(post)
                }
                adapter.updateData(posts)
                progressBar.visibility = View.GONE
            }
            .addOnFailureListener { e ->
                Toast.makeText(this, "Lỗi tải bảng xếp hạng: ${e.message}", Toast.LENGTH_SHORT).show()
                progressBar.visibility = View.GONE
                
                // Fallback if index missing
                if (e.message?.contains("index") == true) {
                    loadLeaderboardNoSort(adapter, progressBar)
                }
            }

        dialog.show()
    }
    
    private fun loadLeaderboardNoSort(adapter: DubbingLeaderboardAdapter, progressBar: ProgressBar) {
        db.collection("dubbing_posts")
            .get()
            .addOnSuccessListener { documents ->
                val posts = ArrayList<DubbingPost>()
                for (doc in documents) {
                    val post = doc.toObject(DubbingPost::class.java).copy(id = doc.id)
                    posts.add(post)
                }
                // Sort client side
                posts.sortByDescending { it.voteCount }
                adapter.updateData(posts.take(20))
                progressBar.visibility = View.GONE
            }
            .addOnFailureListener { 
                progressBar.visibility = View.GONE
            }
    }

    inner class DubbingPagerAdapter(activity: AppCompatActivity) : FragmentStateAdapter(activity) {
        override fun getItemCount(): Int = 2

        override fun createFragment(position: Int): Fragment {
            return when (position) {
                0 -> ChallengeFragment()
                1 -> CommunityFragment()
                else -> ChallengeFragment()
            }
        }
    }
}
