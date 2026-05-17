import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.storage.Storage
import io.github.jan.supabase.storage.storage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

object SupabaseClient {
    // 1. Thông tin cấu hình (Đã điền sẵn của bạn)
    private const val SUPABASE_URL = "https://elphryzslnemvglrpurn.supabase.co"
    private const val SUPABASE_KEY = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJpc3MiOiJzdXBhYmFzZSIsInJlZiI6ImVscGhyeXpzbG5lbXZnbHJwdXJuIiwicm9sZSI6ImFub24iLCJpYXQiOjE3NjY2OTY0MDcsImV4cCI6MjA4MjI3MjQwN30.IYZskLhGtBtgppLV4glkDbsjK_lX2Rc64I8JBGGs3KA"

    // 2. Khởi tạo Client
    val client = createSupabaseClient(
        supabaseUrl = SUPABASE_URL,
        supabaseKey = SUPABASE_KEY
    ) {
        install(Storage) // Kích hoạt tính năng Storage
    }

    // 3. Hàm upload ảnh dùng chung (Cho cả Avatar và Bài đăng)
    // bucketName: tên bucket bạn đã tạo trên web (là "image")
    // path: đường dẫn muốn lưu (ví dụ: "avatars/user_1.png")
    // imageBytes: dữ liệu ảnh
    suspend fun uploadImage(bucketName: String, path: String, imageBytes: ByteArray): String? {
        return withContext(Dispatchers.IO) {
            try {
                val bucket = client.storage.from(bucketName)
                
                // Upload file (ghi đè nếu trùng tên)
                bucket.upload(path, imageBytes, upsert = true)
                
                // Lấy link ảnh công khai
                val url = bucket.publicUrl(path)
                println("Upload thành công: $url")
                return@withContext url
            } catch (e: Exception) {
                e.printStackTrace()
                println("Lỗi upload: ${e.message}")
                return@withContext null
            }
        }
    }
}