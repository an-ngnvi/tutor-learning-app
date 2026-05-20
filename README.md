# 📱 Ứng Dụng Gia Sư và Học Tập

**Đồ án môn học:** Lập trình di động  
**Học kỳ - Năm học:** Học kỳ 1 (2025 - 2026)  
**Trường:** Đại học Sư phạm Kỹ thuật TP.HCM (HCMUTE)  
**GVHD:** Th.S Nguyễn Thủy An

---

## 📝 Giới thiệu dự án

Ứng dụng Android kết hợp nền tảng **kết nối gia sư – học viên** với hệ thống **học tập tiếng Anh gamified** đa tính năng. Người dùng có thể tìm gia sư, đăng ký khóa học, đồng thời luyện tập ngôn ngữ qua nhiều minigame và công cụ học tập tương tác.

### Tính năng chính:

**Nền tảng gia sư:**
- Phân quyền 3 vai trò: Học viên, Gia sư, Admin
- Tìm kiếm & đăng ký khóa học, quản lý lịch dạy
- Chat trực tiếp, nhóm học, live room, hóa đơn thanh toán
- Admin dashboard: quản lý người dùng, bài đăng, nội dung, thống kê

**Học tập tiếng Anh:**
- Từ vựng: Flashcard, lộ trình chủ đề, từ điển tích hợp, scan ảnh nhận diện từ
- Ngữ pháp: Bài học theo chủ đề + bài tập trắc nghiệm
- Nghe: Luyện nghe, đài radio học tiếng Anh
- Nói: RealTalk (nhận dạng giọng nói), lồng tiếng video (Dubbing), hội thoại AI
- Minigame: Đấu trường từ vựng (Arena), thám tử (Detective), phản xạ (Reflex), dịch tối (Dark Translation)

**Gamification:**
- Hệ thống XP, streak, thành tích, bảng xếp hạng
- Pet đồng hành, vườn học tập, Gacha (hộp mù), Shop vật phẩm
- Pomodoro timer, Focus mode
- Mô phỏng kinh tế: thị trường chứng khoán, đấu giá, cầm đồ

## 🛠️ Công nghệ sử dụng

- **Ngôn ngữ:** Kotlin (Android, minSdk 24, targetSdk 34)
- **IDE:** Android Studio
- **Backend & Auth:** Firebase (Authentication, Firestore), Supabase (Storage, Postgrest)
- **AI:** Google Gemini API
- **Media:** Cloudinary (lưu trữ ảnh/video), Google Speech-to-Text API
- **Thư viện:** Retrofit2, Glide, Ktor, Flexbox, CircleImageView

## 🚀 Hướng dẫn cài đặt

### 1. Clone project
```bash
git clone https://github.com/Baopham1607/Laptrinhdidong_cuoiki.git
cd Laptrinhdidong_cuoiki
```

### 2. Cấu hình API keys
Tạo file `local.properties` ở thư mục gốc và thêm:
```
GEMINI_API_KEY=your_gemini_api_key
```

### 3. Cấu hình Firebase
- Thêm file `google-services.json` vào thư mục `app/`
- Cập nhật Supabase URL và Key trong `SupabaseClient.kt`

### 4. Build & Run
- Mở project bằng Android Studio
- Sync Gradle và chạy trên thiết bị/emulator Android

## 📁 Cấu trúc thư mục

```
tutor-learning-app/
├── src/
│   └── app/src/main/
│       ├── java/.../          # Toàn bộ source code Kotlin
│       ├── assets/            # Dữ liệu JSON (từ vựng, hội thoại, bài nghe)
│       └── res/               # Layout, drawable, resource
└── docs/
    ├── report.pdf
    └── ui-screenshots-guide.pdf
```

## 📊 Tài liệu dự án

- 📜 **[Báo cáo môn học (PDF)](docs/report.pdf)**
- 🖼️ **[Hướng dẫn giao diện UI (PDF)](docs/ui-screenshots-guide.pdf)**

---
