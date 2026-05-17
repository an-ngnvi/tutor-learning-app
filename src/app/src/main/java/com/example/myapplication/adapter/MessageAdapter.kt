package com.example.myapplication.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.myapplication.R
import com.example.myapplication.model.Message
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import de.hdodenhof.circleimageview.CircleImageView
import java.text.SimpleDateFormat
import java.util.Locale

class MessageAdapter(private val messageList: List<Message>) : RecyclerView.Adapter<MessageAdapter.MessageViewHolder>() {

    private val currentUser = FirebaseAuth.getInstance().currentUser
    private val db = FirebaseFirestore.getInstance()

    companion object {
        const val VIEW_TYPE_SENT = 1
        const val VIEW_TYPE_RECEIVED = 2
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MessageViewHolder {
        val inflater = LayoutInflater.from(parent.context)
        return if (viewType == VIEW_TYPE_SENT) {
            val view = inflater.inflate(R.layout.item_message_sent, parent, false)
            MessageViewHolder(view)
        } else {
            val view = inflater.inflate(R.layout.item_message_received, parent, false)
            MessageViewHolder(view)
        }
    }

    override fun onBindViewHolder(holder: MessageViewHolder, position: Int) {
        val message = messageList[position]
        holder.bind(message)
    }

    override fun getItemCount() = messageList.size

    override fun getItemViewType(position: Int): Int {
        return if (messageList[position].senderId == currentUser?.uid) {
            VIEW_TYPE_SENT
        } else {
            VIEW_TYPE_RECEIVED
        }
    }

    inner class MessageViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val messageText: TextView = itemView.findViewById(R.id.message_text_view)
        private val messageImage: ImageView = itemView.findViewById(R.id.chat_image_view)
        private val senderName: TextView? = itemView.findViewById(R.id.sender_name_text_view)
        private val timestamp: TextView? = itemView.findViewById(R.id.timestamp_text_view)
        // Thêm avatar cho tin nhắn nhận
        private val userAvatar: CircleImageView? = itemView.findViewById(R.id.message_user_avatar)

        fun bind(message: Message) {
            // Hiển thị tên nếu là tin nhắn nhận được và có tên người gửi
            if (senderName != null) {
                if (!message.senderName.isNullOrEmpty()) {
                    senderName.text = message.senderName
                    senderName.visibility = View.VISIBLE
                } else {
                    senderName.visibility = View.GONE
                }
            }

            // Load Avatar cho tin nhắn nhận
            if (userAvatar != null) {
                if (message.senderId.isNotEmpty()) {
                    db.collection("users").document(message.senderId).get()
                        .addOnSuccessListener { document ->
                            if (document != null) {
                                val avatarBase64 = document.getString("avatarBase64")
                                if (!avatarBase64.isNullOrEmpty()) {
                                    try {
                                        val imageBytes = android.util.Base64.decode(avatarBase64, android.util.Base64.DEFAULT)
                                        Glide.with(itemView.context)
                                            .load(imageBytes)
                                            .placeholder(R.drawable.ic_profile)
                                            .into(userAvatar)
                                    } catch (e: Exception) {
                                        userAvatar.setImageResource(R.drawable.ic_profile)
                                    }
                                } else {
                                    userAvatar.setImageResource(R.drawable.ic_profile)
                                }
                            }
                        }
                        .addOnFailureListener {
                             userAvatar.setImageResource(R.drawable.ic_profile)
                        }
                } else {
                    userAvatar.setImageResource(R.drawable.ic_profile)
                }
            }

            // Hiển thị thời gian
            timestamp?.text = if (message.timestamp != null) {
                SimpleDateFormat("hh:mm a", Locale.getDefault()).format(message.timestamp!!.toDate())
            } else {
                ""
            }

            if (message.imageUrl != null) {
                messageText.visibility = View.GONE
                messageImage.visibility = View.VISIBLE
                Glide.with(itemView.context)
                    .load(message.imageUrl)
                    .placeholder(R.drawable.bg_image_rounded)
                    .into(messageImage)
            } else {
                messageText.visibility = View.VISIBLE
                messageImage.visibility = View.GONE
                messageText.text = message.message
            }
        }
    }
}
