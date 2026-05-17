package com.example.myapplication

data class GameItem(
    val id: String,
    val name: String,
    val description: String,
    val price: Int,
    val iconResId: Int
)

object ItemManager {
    private val items = listOf(
        GameItem("lucky_box", "Hộp quà may mắn", "Cơ hội nhận vật phẩm hiếm", 1000, R.drawable.ic_gift_box),
        GameItem("streak_freeze", "Bảo vệ Streak", "Giữ chuỗi ngày học khi bạn lỡ quên", 500, R.drawable.ic_streak_freeze),
        GameItem("double_xp", "Nhân đôi XP (1 trận)", "Nhận gấp đôi điểm kinh nghiệm khi thắng", 250, R.drawable.ic_double_xp),
        GameItem("arena_ticket", "Thêm lượt đấu trường", "Nhận thêm một lượt chơi trong ngày", 750, R.drawable.ic_swords),
        GameItem("cat_food", "Thức ăn cho mèo", "Tăng độ no cho thú cưng của bạn", 50, R.drawable.ic_cat_food)
    )

    fun getItemById(id: String): GameItem? {
        return items.find { it.id == id }
    }

    fun getAllItems(): List<GameItem> {
        return items
    }
}
