package com.example.myapplication.fragment

import android.app.Dialog
import android.content.Intent
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.net.Uri
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.Window
import android.widget.EditText
import android.widget.ImageButton
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.myapplication.CommentAdapter
import com.example.myapplication.CommunityAdapter
import com.example.myapplication.R
import com.example.myapplication.model.Comment
import com.example.myapplication.model.DubbingPost
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.Query
import java.util.Date
import java.util.UUID

class CommunityFragment : Fragment() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var progressBar: ProgressBar
    private lateinit var tvEmpty: TextView
    private lateinit var adapter: CommunityAdapter
    
    private val db = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()
    private var firestoreListener: ListenerRegistration? = null
    private var commentListener: ListenerRegistration? = null

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_dubbing_community, container, false)
        
        recyclerView = view.findViewById(R.id.rv_community_posts)
        progressBar = view.findViewById(R.id.progressBar)
        tvEmpty = view.findViewById(R.id.tv_empty)
        
        setupRecyclerView()
        
        return view
    }
    
    override fun onResume() {
        super.onResume()
        loadPosts()
    }
    
    override fun onPause() {
        super.onPause()
        firestoreListener?.remove()
        commentListener?.remove()
    }

    private fun setupRecyclerView() {
        val currentUserId = auth.currentUser?.uid ?: ""
        adapter = CommunityAdapter(emptyList(), currentUserId,
            onVoteClick = { post ->
                handleVote(post)
            },
            onPlayClick = { post ->
                if (post.audioUrl.isNotEmpty()) {
                    val intent = Intent(Intent.ACTION_VIEW)
                    intent.setDataAndType(Uri.parse(post.audioUrl), "audio/*")
                    try {
                        startActivity(intent)
                    } catch (e: Exception) {
                        Toast.makeText(context, "Không tìm thấy ứng dụng phát nhạc", Toast.LENGTH_SHORT).show()
                    }
                } else {
                    Toast.makeText(context, "Chưa có file ghi âm", Toast.LENGTH_SHORT).show()
                }
            },
            onCommentClick = { post ->
                showCommentDialog(post)
            }
        )
        recyclerView.layoutManager = LinearLayoutManager(context)
        recyclerView.adapter = adapter
    }

    private fun handleVote(post: DubbingPost) {
        val currentUserId = auth.currentUser?.uid
        if (currentUserId == null) {
            Toast.makeText(context, "Vui lòng đăng nhập để thả tim", Toast.LENGTH_SHORT).show()
            return
        }

        val postRef = db.collection("dubbing_posts").document(post.id)
        
        db.runTransaction { transaction ->
            val snapshot = transaction.get(postRef)
            val currentVotes = snapshot.get("votes") as? List<String> ?: listOf()
            val currentCount = snapshot.getLong("voteCount") ?: 0
            
            val newVotes = ArrayList(currentVotes)
            val newCount: Long
            
            if (currentVotes.contains(currentUserId)) {
                newVotes.remove(currentUserId)
                newCount = if (currentCount > 0) currentCount - 1 else 0
            } else {
                newVotes.add(currentUserId)
                newCount = currentCount + 1
            }
            
            transaction.update(postRef, "votes", newVotes)
            transaction.update(postRef, "voteCount", newCount)
        }.addOnSuccessListener {
            // Firestore listener will update the UI
        }.addOnFailureListener { e ->
            Log.e("CommunityFragment", "Vote failed", e)
            Toast.makeText(context, "Lỗi: ${e.message}", Toast.LENGTH_SHORT).show()
        }
    }
    
    private fun showCommentDialog(post: DubbingPost) {
        val context = context ?: return
        val dialog = BottomSheetDialog(context)
        dialog.setContentView(R.layout.dialog_comment)
        
        val rvComments = dialog.findViewById<RecyclerView>(R.id.rv_comments)
        val etComment = dialog.findViewById<EditText>(R.id.et_comment)
        val btnSend = dialog.findViewById<ImageButton>(R.id.btn_send_comment)
        val tvNoComments = dialog.findViewById<TextView>(R.id.tv_no_comments)
        
        rvComments?.layoutManager = LinearLayoutManager(context)
        val commentAdapter = CommentAdapter(emptyList())
        rvComments?.adapter = commentAdapter
        
        // Load comments
        val commentsRef = db.collection("dubbing_posts").document(post.id).collection("comments")
        commentListener = commentsRef.orderBy("timestamp", Query.Direction.ASCENDING)
            .addSnapshotListener { snapshots, e ->
                if (e != null) {
                    Log.w("CommunityFragment", "Listen failed.", e)
                    return@addSnapshotListener
                }

                if (snapshots != null && !snapshots.isEmpty) {
                    val comments = snapshots.toObjects(Comment::class.java)
                    commentAdapter.updateData(comments)
                    tvNoComments?.visibility = View.GONE
                    rvComments?.scrollToPosition(comments.size - 1)
                } else {
                    commentAdapter.updateData(emptyList())
                    tvNoComments?.visibility = View.VISIBLE
                }
            }
            
        btnSend?.setOnClickListener {
            val content = etComment?.text.toString().trim()
            if (content.isNotEmpty()) {
                val currentUser = auth.currentUser
                if (currentUser != null) {
                    val commentId = UUID.randomUUID().toString()
                    val comment = Comment(
                        id = commentId,
                        userId = currentUser.uid,
                        userName = currentUser.displayName ?: "User",
                        content = content,
                        timestamp = Timestamp(Date())
                    )
                    
                    commentsRef.document(commentId).set(comment)
                        .addOnSuccessListener {
                            etComment?.setText("")
                            // Cập nhật số lượng comment
                            db.collection("dubbing_posts").document(post.id)
                                .update("commentCount", com.google.firebase.firestore.FieldValue.increment(1))
                        }
                        .addOnFailureListener {
                            Toast.makeText(context, "Lỗi gửi bình luận", Toast.LENGTH_SHORT).show()
                        }
                } else {
                    Toast.makeText(context, "Vui lòng đăng nhập", Toast.LENGTH_SHORT).show()
                }
            }
        }
        
        dialog.setOnDismissListener {
            commentListener?.remove()
            commentListener = null
        }
        
        dialog.show()
    }

    private fun loadPosts() {
        progressBar.visibility = View.VISIBLE
        
        // Sắp xếp theo thời gian giảm dần
        val query = db.collection("dubbing_posts").orderBy("timestamp", Query.Direction.DESCENDING)

        firestoreListener = query.addSnapshotListener { snapshots, e ->
            if (!isAdded || context == null) return@addSnapshotListener

            progressBar.visibility = View.GONE
            
            if (e != null) {
                Log.e("CommunityFragment", "Listen failed.", e)
                // Nếu lỗi index, thử query không sort
                if (e.message?.contains("index") == true) {
                     loadPostsNoSort()
                } else {
                     Toast.makeText(context, "Lỗi tải: ${e.message}", Toast.LENGTH_SHORT).show()
                }
                return@addSnapshotListener
            }

            if (snapshots != null && !snapshots.isEmpty) {
                val posts = ArrayList<DubbingPost>()
                for (doc in snapshots) {
                    try {
                        val post = doc.toObject(DubbingPost::class.java)
                        val postWithId = post.copy(id = doc.id)
                        posts.add(postWithId)
                    } catch (e: Exception) {
                        Log.e("CommunityFragment", "Error converting doc", e)
                    }
                }
                
                adapter.updateData(posts)
                tvEmpty.visibility = View.GONE
            } else {
                adapter.updateData(emptyList())
                tvEmpty.visibility = View.VISIBLE
            }
        }
    }
    
    private fun loadPostsNoSort() {
        val query = db.collection("dubbing_posts")
        firestoreListener = query.addSnapshotListener { snapshots, e ->
             if (!isAdded || context == null) return@addSnapshotListener
             progressBar.visibility = View.GONE
             if (snapshots != null && !snapshots.isEmpty) {
                val posts = ArrayList<DubbingPost>()
                for (doc in snapshots) {
                    val post = doc.toObject(DubbingPost::class.java).copy(id = doc.id)
                    posts.add(post)
                }
                posts.reverse() // Basic reverse for now
                adapter.updateData(posts)
                tvEmpty.visibility = View.GONE
             }
        }
    }
}
