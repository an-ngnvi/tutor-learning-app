package com.example.myapplication.fragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ProgressBar
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.myapplication.ChallengeAdapter
import com.example.myapplication.R
import com.example.myapplication.model.DubbingVideo

class ChallengeFragment : Fragment() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var progressBar: ProgressBar
    private lateinit var adapter: ChallengeAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_dubbing_challenge, container, false)

        recyclerView = view.findViewById(R.id.rv_challenges)
        progressBar = view.findViewById(R.id.progressBar)

        setupRecyclerView()
        loadChallenges()

        return view
    }

    private fun setupRecyclerView() {
        adapter = ChallengeAdapter(emptyList()) { video ->
            // Logic handled in Adapter
        }
        recyclerView.layoutManager = LinearLayoutManager(context)
        recyclerView.adapter = adapter
    }

    private fun loadChallenges() {
        progressBar.visibility = View.GONE

        // Using more stable image URLs to avoid 4xx errors
        val sampleVideos = listOf(
            DubbingVideo(
                id = "v1",
                title = "Big Buck Bunny",
                description = "Một chú thỏ khổng lồ tốt bụng và những người bạn.",
                level = "Easy",
                duration = 60,
                videoUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/BigBuckBunny.mp4",
                thumbnailUrl = "https://peach.blender.org/wp-content/uploads/poster_bunny_big.jpg"
            ),
            DubbingVideo(
                id = "v2",
                title = "Elephant Dream",
                description = "Câu chuyện về giấc mơ kỳ lạ của máy móc.",
                level = "Medium",
                duration = 45,
                videoUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ElephantsDream.mp4",
                thumbnailUrl = "https://orange.blender.org/wp-content/themes/orange/images/media/gallery_05_elephants-dream-poster.jpg"
            ),
            DubbingVideo(
                id = "v3",
                title = "Sintel",
                description = "Hành trình tìm kiếm người bạn rồng nhỏ.",
                level = "Hard",
                duration = 50,
                videoUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/Sintel.mp4",
                thumbnailUrl = "https://durian.blender.org/wp-content/uploads/2010/06/sintel_poster_small.jpg"
            )
        )
        adapter.updateData(sampleVideos)
    }
}
