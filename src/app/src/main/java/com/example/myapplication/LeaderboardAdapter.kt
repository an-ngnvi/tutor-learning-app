package com.example.myapplication

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class LeaderboardAdapter(private var playerList: List<User>) : RecyclerView.Adapter<LeaderboardAdapter.LeaderboardViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): LeaderboardViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_leaderboard, parent, false)
        return LeaderboardViewHolder(view)
    }

    override fun onBindViewHolder(holder: LeaderboardViewHolder, position: Int) {
        val player = playerList[position]
        holder.bind(player, position + 1)
    }

    override fun getItemCount() = playerList.size

    fun updateData(newPlayerList: List<User>) {
        this.playerList = newPlayerList
        notifyDataSetChanged()
    }

    class LeaderboardViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val tvRank: TextView = itemView.findViewById(R.id.tv_rank)
        private val tvPlayerName: TextView = itemView.findViewById(R.id.tv_player_name)
        private val tvPlayerWins: TextView = itemView.findViewById(R.id.tv_player_wins)
        private val tvPlayerPoints: TextView = itemView.findViewById(R.id.tv_player_points)

        fun bind(player: User, rank: Int) {
            tvRank.text = "#$rank"
            tvPlayerName.text = player.name
            
            // Hiển thị số trận thắng AI
            tvPlayerWins.text = "${player.totalAiMatches} trận"
            
            // QUAN TRỌNG: Hiển thị dailyAiScore thay vì points tổng
            tvPlayerPoints.text = player.dailyAiScore.toString()
        }
    }
}
