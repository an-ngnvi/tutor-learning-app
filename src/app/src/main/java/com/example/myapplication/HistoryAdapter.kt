package com.example.myapplication

import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.auth.FirebaseAuth
import java.text.SimpleDateFormat
import java.util.Locale

class HistoryAdapter(private var historyItems: List<GameHistoryItem>) : RecyclerView.Adapter<HistoryAdapter.HistoryViewHolder>() {

    private val currentUserId = FirebaseAuth.getInstance().currentUser?.uid

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): HistoryViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_history, parent, false)
        return HistoryViewHolder(view)
    }

    override fun onBindViewHolder(holder: HistoryViewHolder, position: Int) {
        val item = historyItems[position]
        holder.bind(item, currentUserId)
    }

    override fun getItemCount() = historyItems.size

    fun updateData(newHistoryItems: List<GameHistoryItem>) {
        this.historyItems = newHistoryItems
        notifyDataSetChanged()
    }

    class HistoryViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val tvOpponentName: TextView = itemView.findViewById(R.id.tv_opponent_name)
        private val tvResult: TextView = itemView.findViewById(R.id.tv_result)
        private val tvBetAmount: TextView = itemView.findViewById(R.id.tv_bet_amount)
        private val tvTimestamp: TextView = itemView.findViewById(R.id.tv_timestamp)

        fun bind(item: GameHistoryItem, currentUserId: String?) {
            val history = item.gameHistory
            
            // Xử lý hiển thị dựa trên loại trận đấu
            if (history.type == "ai_competition") {
                tvOpponentName.text = "AI Competition" // Hoặc item.opponentName nếu đã set
                
                // Hiển thị điểm số thay vì thắng thua
                val score = history.score ?: 0L
                tvResult.text = "Điểm số: $score"
                tvResult.setTextColor(Color.parseColor("#4CAF50")) // Màu xanh cho điểm số
                
                // Ẩn hoặc đổi text xu vì không có cược
                tvBetAmount.text = "" 
            } else {
                // Logic cũ cho PvP
                tvOpponentName.text = item.opponentName

                val resultText: String
                val betText: String
                var resultColor = Color.BLACK

                if (history.isDraw) {
                    resultText = "Hòa"
                    betText = "0 xu"
                    resultColor = Color.GRAY
                } else if (history.winnerId == currentUserId) {
                    resultText = "Thắng"
                    betText = "+${history.betAmount} xu"
                    resultColor = Color.parseColor("#4CAF50")
                } else {
                    resultText = "Thua"
                    betText = "-${history.betAmount} xu"
                    resultColor = Color.RED
                }

                tvResult.text = resultText
                tvResult.setTextColor(resultColor)
                tvBetAmount.text = betText
            }

            history.timestamp?.let {
                val sdf = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
                tvTimestamp.text = sdf.format(it)
            }
        }
    }
}
