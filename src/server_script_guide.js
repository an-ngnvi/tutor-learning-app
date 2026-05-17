/**
 * HƯỚNG DẪN CÀI ĐẶT SERVER SCRIPT (FIREBASE CLOUD FUNCTIONS)
 * 
 * Vì tôi (AI) đang làm việc trong môi trường Android Studio, tôi không thể trực tiếp deploy code lên server Firebase của bạn.
 * Tuy nhiên, tôi đã viết sẵn đoạn code Cloud Function (Node.js) cần thiết để tự động trao thưởng hàng ngày.
 * 
 * BẠN CẦN LÀM:
 * 1. Cài đặt Firebase CLI và khởi tạo Cloud Functions trong thư mục dự án (nếu chưa có).
 *    (Mở terminal, chạy `firebase init functions` và chọn Javascript).
 * 2. Copy đoạn code bên dưới dán vào file `functions/index.js`.
 * 3. Deploy lên server bằng lệnh: `firebase deploy --only functions`.
 * 
 * LOGIC HOẠT ĐỘNG:
 * - Script chạy tự động vào 00:00 hàng ngày.
 * - Tìm các user có `lastAiScoreDate` nằm trong ngày hôm qua.
 * - Sắp xếp theo `dailyAiScore` giảm dần.
 * - Top 1 nhận 500 xu, Top 2 nhận 300 xu, Top 3 nhận 100 xu.
 * - Gửi thông báo vào collection `notifications` của user.
 */

const functions = require("firebase-functions");
const admin = require("firebase-admin");

// Khởi tạo Firebase Admin SDK
if (admin.apps.length === 0) {
  admin.initializeApp();
}

exports.dailyLeaderboardReward = functions.pubsub.schedule('0 0 * * *')
  .timeZone('Asia/Ho_Chi_Minh') // Múi giờ Việt Nam
  .onRun(async (context) => {
    const db = admin.firestore();
    
    // 1. Xác định khoảng thời gian của ngày hôm qua (00:00:00 -> 23:59:59)
    const now = new Date();
    const yesterday = new Date(now);
    yesterday.setDate(yesterday.getDate() - 1);
    
    const startOfYesterday = new Date(yesterday);
    startOfYesterday.setHours(0, 0, 0, 0);
    
    const endOfYesterday = new Date(yesterday);
    endOfYesterday.setHours(23, 59, 59, 999);

    console.log(`[DailyReward] Bắt đầu tổng kết bảng xếp hạng ngày: ${startOfYesterday.toISOString()}`);

    // Timestamp dùng để query Firestore
    const startTimestamp = startOfYesterday.getTime();
    const endTimestamp = endOfYesterday.getTime();

    try {
        // 2. Lấy danh sách user đã chơi hôm qua
        // Query những user có lastAiScoreDate trong khoảng thời gian hôm qua
        const usersSnapshot = await db.collection('users')
          .where('lastAiScoreDate', '>=', startTimestamp)
          .where('lastAiScoreDate', '<=', endTimestamp)
          .get();
          
        let players = [];
        usersSnapshot.forEach(doc => {
          const data = doc.data();
          players.push({
            id: doc.id,
            score: data.dailyAiScore || 0,
            name: data.name || "Unknown"
          });
        });

        if (players.length === 0) {
            console.log("[DailyReward] Không có người chơi nào trong ngày hôm qua.");
            return null;
        }

        // 3. Xếp hạng (Điểm cao -> thấp)
        players.sort((a, b) => b.score - a.score);

        // 4. Lấy Top 3 và trao thưởng
        const top3 = players.slice(0, 3);
        const rewards = [500, 300, 100]; // Xu thưởng: Top 1, 2, 3
        
        const batch = db.batch();

        for (let i = 0; i < top3.length; i++) {
          const winner = top3[i];
          const reward = rewards[i];
          
          const userRef = db.collection('users').doc(winner.id);
          
          // Cộng tiền vào tài khoản user
          batch.update(userRef, {
            coins: admin.firestore.FieldValue.increment(reward)
          });
          
          // Tạo thông báo cho user
          const notifRef = db.collection('users').doc(winner.id).collection('notifications').doc();
          batch.set(notifRef, {
            title: "🏆 Kết quả Đấu trường AI",
            message: `Chúc mừng! Bạn đã đạt Top ${i+1} ngày hôm qua với ${winner.score} điểm. Phần thưởng: ${reward} xu.`,
            timestamp: admin.firestore.FieldValue.serverTimestamp(),
            isRead: false,
            type: "reward"
          });
          
          console.log(`[DailyReward] Trao ${reward} xu cho user ${winner.id} (${winner.name}) - Rank ${i+1}`);
        }

        await batch.commit();
        console.log("[DailyReward] Hoàn tất trao thưởng.");
        
    } catch (error) {
        console.error("[DailyReward] Lỗi khi chạy script:", error);
    }
    
    return null;
});
