package com.example.myapplication

import android.content.Intent
import android.os.Bundle
import android.util.Base64
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.android.material.tabs.TabLayout
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore

class FriendsActivity : BaseActivity() {

    private lateinit var tabLayout: TabLayout
    private lateinit var firebaseAuth: FirebaseAuth
    private lateinit var db: FirebaseFirestore
    private var currentUserId: String? = null
    
    private var isChallengeMode: Boolean = false
    private var betAmount: Int = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_friends)

        firebaseAuth = FirebaseAuth.getInstance()
        db = FirebaseFirestore.getInstance()
        currentUserId = firebaseAuth.currentUser?.uid

        isChallengeMode = intent.getBooleanExtra("IS_CHALLENGE_MODE", false)
        betAmount = intent.getIntExtra("BET_AMOUNT", 0)

        if (currentUserId == null) {
            Toast.makeText(this, "Vui lòng đăng nhập", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        findViewById<ImageButton>(R.id.btn_back).setOnClickListener { finish() }
        findViewById<TextView>(R.id.toolbar_title).text = if (isChallengeMode) "Chọn đối thủ" else "Bạn bè"

        tabLayout = findViewById(R.id.tab_layout)
        tabLayout.addTab(tabLayout.newTab().setText("Danh sách bạn bè"))
        tabLayout.addTab(tabLayout.newTab().setText("Lời mời kết bạn"))
        tabLayout.addTab(tabLayout.newTab().setText("Tìm bạn bè"))

        tabLayout.addOnTabSelectedListener(object : TabLayout.OnTabSelectedListener {
            override fun onTabSelected(tab: TabLayout.Tab?) {
                when (tab?.position) {
                    0 -> replaceFragment(FriendsListFragment.newInstance(isChallengeMode, betAmount))
                    1 -> replaceFragment(FriendRequestsFragment())
                    2 -> replaceFragment(SearchFriendsFragment())
                }
            }
            override fun onTabUnselected(tab: TabLayout.Tab?) {}
            override fun onTabReselected(tab: TabLayout.Tab?) {}
        })

        replaceFragment(FriendsListFragment.newInstance(isChallengeMode, betAmount))
    }

    private fun replaceFragment(fragment: Fragment) {
        supportFragmentManager.beginTransaction()
            .replace(R.id.fragment_container, fragment)
            .commit()
    }
}

class FriendsListFragment : Fragment() {
    private lateinit var rvFriends: RecyclerView
    private lateinit var adapter: FriendsAdapter
    private val friendList = mutableListOf<User>()
    private var db = FirebaseFirestore.getInstance()
    private var currentUserId = FirebaseAuth.getInstance().currentUser?.uid
    private lateinit var tvEmpty: TextView
    
    private var isChallengeMode: Boolean = false
    private var betAmount: Int = 0

    companion object {
        fun newInstance(isChallengeMode: Boolean, betAmount: Int): FriendsListFragment {
            val fragment = FriendsListFragment()
            val args = Bundle()
            args.putBoolean("IS_CHALLENGE_MODE", isChallengeMode)
            args.putInt("BET_AMOUNT", betAmount)
            fragment.arguments = args
            return fragment
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        isChallengeMode = arguments?.getBoolean("IS_CHALLENGE_MODE", false) ?: false
        betAmount = arguments?.getInt("BET_AMOUNT", 0) ?: 0
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        val view = inflater.inflate(R.layout.fragment_friends_list, container, false)
        rvFriends = view.findViewById(R.id.rv_friends)
        tvEmpty = view.findViewById(R.id.tv_empty_friends)
        rvFriends.layoutManager = LinearLayoutManager(context)
        adapter = FriendsAdapter(friendList) { friend ->
             if (isChallengeMode) {
                 confirmChallenge(friend)
             } else {
                 showFriendOptions(friend)
             }
        }
        rvFriends.adapter = adapter
        loadFriends()
        return view
    }

    private fun confirmChallenge(friend: User) {
        AlertDialog.Builder(requireContext())
            .setTitle("Xác nhận thách đấu")
            .setMessage("Bạn có chắc muốn thách đấu ${friend.name} với mức cược $betAmount xu không?")
            .setPositiveButton("Thách đấu") { _, _ ->
                sendChallenge(friend)
            }
            .setNegativeButton("Hủy", null)
            .show()
    }

    private fun sendChallenge(friend: User) {
        val myName = FirebaseAuth.getInstance().currentUser?.displayName ?: "Một người chơi"
        val myId = currentUserId!!
        val friendId = friend.id

        // Lời mời gửi cho bạn bè
        val challengeForFriend = Challenge(
            challengerId = myId,
            challengerName = myName,
            betAmount = betAmount,
            status = "pending",
            timestamp = System.currentTimeMillis()
        )

        // Lời mời để mình tự theo dõi
        val challengeForMe = Challenge(
            challengerId = myId,
            challengerName = myName,
            betAmount = betAmount,
            status = "waiting_for_response", // Trạng thái chờ
            timestamp = System.currentTimeMillis()
        )
        
        val batch = db.batch()

        // Document cho người được thách đấu
        val friendChallengeRef = db.collection("users").document(friendId).collection("challenges").document(myId)
        batch.set(friendChallengeRef, challengeForFriend)

        // Document cho chính mình để theo dõi
        val myChallengeRef = db.collection("users").document(myId).collection("challenges").document(friendId)
        batch.set(myChallengeRef, challengeForMe)

        batch.commit()
            .addOnSuccessListener {
                Toast.makeText(context, "Đã gửi lời mời. Đang chờ đối thủ...", Toast.LENGTH_LONG).show()
                activity?.finish()
            }
            .addOnFailureListener {
                Toast.makeText(context, "Gửi lời mời thất bại: ${it.message}", Toast.LENGTH_SHORT).show()
            }
    }
    
    private fun showFriendOptions(friend: User) {
        val dialog = BottomSheetDialog(requireContext())
        val view = layoutInflater.inflate(R.layout.dialog_friend_options, null)
        dialog.setContentView(view)

        view.findViewById<TextView>(R.id.tv_view_profile).setOnClickListener {
            dialog.dismiss()
            val intent = Intent(context, ProfileActivity::class.java)
            intent.putExtra("USER_ID", friend.id)
            startActivity(intent)
        }

        view.findViewById<TextView>(R.id.tv_send_message).setOnClickListener {
            dialog.dismiss()
            val intent = Intent(context, ChatActivity::class.java)
            intent.putExtra("receiverId", friend.id)
            intent.putExtra("receiverName", friend.name)
            startActivity(intent)
        }

        view.findViewById<TextView>(R.id.tv_challenge).setOnClickListener {
            dialog.dismiss()
            val inputEdit = EditText(requireContext())
            inputEdit.inputType = android.text.InputType.TYPE_CLASS_NUMBER
            inputEdit.hint = "Nhập số xu cược"
            
            val container = FrameLayout(requireContext())
            val params = FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
            params.setMargins(50, 0, 50, 0)
            inputEdit.layoutParams = params
            container.addView(inputEdit)

            AlertDialog.Builder(requireContext())
                .setTitle("Thách đấu")
                .setMessage("Nhập số xu bạn muốn cược:")
                .setView(container)
                .setPositiveButton("Thách đấu") { _, _ ->
                    val amount = inputEdit.text.toString().toIntOrNull() ?: 0
                    this.betAmount = amount
                    sendChallenge(friend)
                }
                .setNegativeButton("Hủy", null)
                .show()
        }

        view.findViewById<TextView>(R.id.tv_unfriend).setOnClickListener {
            dialog.dismiss()
            AlertDialog.Builder(requireContext())
                .setTitle("Hủy kết bạn")
                .setMessage("Bạn có chắc muốn hủy kết bạn với ${friend.name}?")
                .setPositiveButton("Hủy kết bạn") { _, _ -> unfriend(friend) }
                .setNegativeButton("Không", null)
                .show()
        }
        dialog.show()
    }
    
    private fun unfriend(friend: User) {
        if (currentUserId == null) return
        val currentUserRef = db.collection("users").document(currentUserId!!)
        val friendRef = db.collection("users").document(friend.id)

        db.runTransaction { transaction ->
            transaction.update(currentUserRef, "friends", FieldValue.arrayRemove(friend.id))
            transaction.update(friendRef, "friends", FieldValue.arrayRemove(currentUserId))
            null
        }.addOnSuccessListener {
            Toast.makeText(context, "Đã hủy kết bạn", Toast.LENGTH_SHORT).show()
        }.addOnFailureListener {
            Toast.makeText(context, "Lỗi: ${it.message}", Toast.LENGTH_SHORT).show()
        }
    }

    private fun loadFriends() {
        if (currentUserId == null) return
        db.collection("users").document(currentUserId!!).addSnapshotListener { snapshot, error ->
            if (snapshot != null && snapshot.exists()) {
                val user = snapshot.toObject(User::class.java)
                val friendIds = user?.friends ?: emptyList()

                if (friendIds.isEmpty()) {
                    friendList.clear()
                    adapter.notifyDataSetChanged()
                    tvEmpty.visibility = View.VISIBLE
                    return@addSnapshotListener
                }

                tvEmpty.visibility = View.GONE
                if (friendIds.isNotEmpty()) {
                     db.collection("users").whereIn(com.google.firebase.firestore.FieldPath.documentId(), friendIds).get()
                         .addOnSuccessListener { documents ->
                             val tempFriends = mutableListOf<User>()
                             for (doc in documents) {
                                 val friend = doc.toObject(User::class.java).apply { id = doc.id }
                                 tempFriends.add(friend)
                             }
                             friendList.clear()
                             friendList.addAll(tempFriends)
                             adapter.notifyDataSetChanged()
                         }
                }
            }
        }
    }
}

class FriendRequestsFragment : Fragment() {
    private lateinit var rvRequests: RecyclerView
    private lateinit var adapter: FriendRequestsAdapter
    private val requestList = mutableListOf<User>()
    private var db = FirebaseFirestore.getInstance()
    private var currentUserId = FirebaseAuth.getInstance().currentUser?.uid
    private lateinit var tvEmpty: TextView

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        val view = inflater.inflate(R.layout.fragment_friend_requests, container, false)
        rvRequests = view.findViewById(R.id.rv_friend_requests)
        tvEmpty = view.findViewById(R.id.tv_empty_requests)
        rvRequests.layoutManager = LinearLayoutManager(context)
        adapter = FriendRequestsAdapter(requestList, 
            onAccept = { user -> acceptRequest(user) },
            onDecline = { user -> declineRequest(user) }
        )
        rvRequests.adapter = adapter
        loadRequests()
        return view
    }

    private fun loadRequests() {
         if (currentUserId == null) return
        db.collection("users").document(currentUserId!!).addSnapshotListener { snapshot, error ->
            if (snapshot != null && snapshot.exists()) {
                val user = snapshot.toObject(User::class.java)
                val requestIds = user?.friendRequests ?: emptyList()

                if (requestIds.isEmpty()) {
                    requestList.clear()
                    adapter.notifyDataSetChanged()
                    tvEmpty.visibility = View.VISIBLE
                    return@addSnapshotListener
                }

                tvEmpty.visibility = View.GONE
                db.collection("users").whereIn(com.google.firebase.firestore.FieldPath.documentId(), requestIds).get()
                    .addOnSuccessListener { documents ->
                        val tempRequests = mutableListOf<User>()
                        for (doc in documents) {
                            val requester = doc.toObject(User::class.java).apply { id = doc.id }
                            tempRequests.add(requester)
                        }
                        requestList.clear()
                        requestList.addAll(tempRequests)
                        adapter.notifyDataSetChanged()
                    }
            }
        }
    }

    private fun acceptRequest(user: User) {
        if (currentUserId == null) return
        val batch = db.batch()
        val currentUserRef = db.collection("users").document(currentUserId!!)
        val requesterRef = db.collection("users").document(user.id)

        batch.update(currentUserRef, "friends", FieldValue.arrayUnion(user.id))
        batch.update(currentUserRef, "friendRequests", FieldValue.arrayRemove(user.id))
        batch.update(requesterRef, "friends", FieldValue.arrayUnion(currentUserId))

        batch.commit()
    }

    private fun declineRequest(user: User) {
        if (currentUserId == null) return
        db.collection("users").document(currentUserId!!)
            .update("friendRequests", FieldValue.arrayRemove(user.id))
    }
}

class SearchFriendsFragment : Fragment() {
    private lateinit var etSearch: EditText
    private lateinit var btnSearch: Button
    private lateinit var rvResults: RecyclerView
    private lateinit var progressBar: ProgressBar
    private lateinit var adapter: SearchUserAdapter
    private val searchResults = mutableListOf<User>()
    private var db = FirebaseFirestore.getInstance()
    private var currentUserId = FirebaseAuth.getInstance().currentUser?.uid

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        val view = inflater.inflate(R.layout.fragment_search_friends, container, false)
        etSearch = view.findViewById(R.id.et_search)
        btnSearch = view.findViewById(R.id.btn_search)
        rvResults = view.findViewById(R.id.rv_search_results)
        progressBar = view.findViewById(R.id.progress_search)
        
        rvResults.layoutManager = LinearLayoutManager(context)
        adapter = SearchUserAdapter(searchResults) { user ->
            sendFriendRequest(user)
        }
        rvResults.adapter = adapter

        btnSearch.setOnClickListener {
            val query = etSearch.text.toString().trim()
            if (query.isNotEmpty()) {
                searchUsers(query)
            }
        }
        return view
    }

    private fun searchUsers(query: String) {
        progressBar.visibility = View.VISIBLE
        searchResults.clear()
        adapter.notifyDataSetChanged()

        db.collection("users")
            .whereGreaterThanOrEqualTo("name", query)
            .whereLessThanOrEqualTo("name", query + "\uf8ff")
            .limit(20)
            .get()
            .addOnSuccessListener { documents ->
                progressBar.visibility = View.GONE
                val foundUsers = mutableListOf<User>()
                for (doc in documents) {
                    if (doc.id != currentUserId) {
                        val user = doc.toObject(User::class.java).apply { id = doc.id }
                        foundUsers.add(user)
                    }
                }
                searchResults.addAll(foundUsers)
                if (searchResults.isEmpty()) {
                     Toast.makeText(context, "Không tìm thấy", Toast.LENGTH_SHORT).show()
                }
                adapter.notifyDataSetChanged()
            }
            .addOnFailureListener {
                progressBar.visibility = View.GONE
                Toast.makeText(context, "Lỗi: ${it.message}", Toast.LENGTH_SHORT).show()
            }
    }

    private fun sendFriendRequest(user: User) {
        if (currentUserId == null) return
        
        db.collection("users").document(user.id)
            .update("friendRequests", FieldValue.arrayUnion(currentUserId))
            .addOnSuccessListener {
                Toast.makeText(context, "Đã gửi lời mời", Toast.LENGTH_SHORT).show()
            }
    }
}

class FriendsAdapter(private val friends: List<User>, private val onItemClick: (User) -> Unit) : RecyclerView.Adapter<FriendsAdapter.ViewHolder>() {
    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvName: TextView = view.findViewById(R.id.tv_friend_name)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_friend, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val friend = friends[position]
        holder.tvName.text = friend.name
        holder.itemView.setOnClickListener { onItemClick(friend) }
    }

    override fun getItemCount() = friends.size
}

class FriendRequestsAdapter(private val requests: List<User>, private val onAccept: (User) -> Unit, private val onDecline: (User) -> Unit) : RecyclerView.Adapter<FriendRequestsAdapter.ViewHolder>() {
    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvName: TextView = view.findViewById(R.id.tv_request_name)
        val btnAccept: Button = view.findViewById(R.id.btn_accept)
        val btnDecline: Button = view.findViewById(R.id.btn_decline)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_friend_request, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val user = requests[position]
        holder.tvName.text = user.name
        holder.btnAccept.setOnClickListener { onAccept(user) }
        holder.btnDecline.setOnClickListener { onDecline(user) }
    }

    override fun getItemCount() = requests.size
}

class SearchUserAdapter(private val users: List<User>, private val onAddFriend: (User) -> Unit) : RecyclerView.Adapter<SearchUserAdapter.ViewHolder>() {
    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvName: TextView = view.findViewById(R.id.tv_search_name)
        val btnAdd: Button = view.findViewById(R.id.btn_add_friend)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_search_user, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val user = users[position]
        holder.tvName.text = user.name
        holder.btnAdd.setOnClickListener { onAddFriend(user) }
    }
    override fun getItemCount() = users.size
}
