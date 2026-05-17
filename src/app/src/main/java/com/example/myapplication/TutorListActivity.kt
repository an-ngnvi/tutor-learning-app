package com.example.myapplication

import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.view.Menu
import androidx.appcompat.widget.SearchView
import androidx.appcompat.widget.Toolbar
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.myapplication.adapter.UserAdapter
import com.example.myapplication.model.User
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class TutorListActivity : AppCompatActivity() {

    private lateinit var userRecyclerView: RecyclerView
    private lateinit var userAdapter: UserAdapter
    private val userList = mutableListOf<User>()
    private val filteredUserList = mutableListOf<User>()
    private lateinit var db: FirebaseFirestore
    private lateinit var firebaseAuth: FirebaseAuth

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_tutor_list)

        db = FirebaseFirestore.getInstance()
        firebaseAuth = FirebaseAuth.getInstance()

        val toolbar = findViewById<Toolbar>(R.id.toolbar)
        setSupportActionBar(toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = "Tìm gia sư"
        toolbar.setNavigationOnClickListener { finish() }

        userRecyclerView = findViewById(R.id.user_recycler_view)
        
        // Đã sửa đổi ở đây: Chuyển sang ProfileDetailActivity thay vì ChatActivity
        userAdapter = UserAdapter(filteredUserList) { user ->
            val intent = Intent(this, ProfileDetailActivity::class.java)
            intent.putExtra("userId", user.uid)
            startActivity(intent)
        }

        userRecyclerView.layoutManager = LinearLayoutManager(this)
        userRecyclerView.adapter = userAdapter

        loadTutors()
    }

    private fun loadTutors() {
        db.collection("users")
            .whereEqualTo("role", "tutor")
            .get()
            .addOnSuccessListener { result ->
                userList.clear()
                filteredUserList.clear()
                for (document in result) {
                    val user = document.toObject(User::class.java)
                    if (user.uid != firebaseAuth.currentUser?.uid) {
                        userList.add(user)
                    }
                }
                filteredUserList.addAll(userList)
                userAdapter.notifyDataSetChanged()
            }
    }

    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.tutor_search_menu, menu)
        val searchItem = menu?.findItem(R.id.action_search)
        val searchView = searchItem?.actionView as? SearchView

        searchView?.queryHint = "Nhập tên gia sư..."
        searchView?.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String?): Boolean {
                return false
            }

            override fun onQueryTextChange(newText: String?): Boolean {
                filterTutors(newText)
                return true
            }
        })

        return true
    }

    private fun filterTutors(query: String?) {
        filteredUserList.clear()
        if (query.isNullOrEmpty()) {
            filteredUserList.addAll(userList)
        } else {
            val lowercaseQuery = query.lowercase().trim()
            userList.forEach { user ->
                if (user.name.lowercase().contains(lowercaseQuery)) {
                    filteredUserList.add(user)
                }
            }
        }
        userAdapter.notifyDataSetChanged()
    }
}
