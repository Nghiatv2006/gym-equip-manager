<div align="center">
  <img src="https://via.placeholder.com/150/0984e3/ffffff?text=GymEquip+Log" alt="GymEquip Logo" width="100"/>
  <h1>💪 GymEquip Manager (Hệ Thống Quản Lý Thiết Bị Phòng Gym)</h1>
  <p><i>Một giải pháp toàn diện giúp chủ phòng tập quản lý tài sản, nhân sự, cảnh báo hỏng hóc nhanh chóng và tinh gọn.</i></p>
  <p><b>👨‍💻 Tác giả:</b> Nghĩa Trần | <b>📧 Liên hệ:</b> trannghia2006nd@gmail.com</p>
</div>

---

## 🎯 Giới thiệu
**GymEquip Manager** là đồ án/dự án phần mềm tập trung vào việc số hóa quy trình quản lý của một phòng tập Gym chuyên nghiệp. Thay vì theo dõi qua sổ sách hay Excel tĩnh, hệ thống này giúp theo dõi vòng đời thiết bị (từ lúc mua, bảo trì, đến khi hỏng hóc/thanh lý) theo thời gian thực và tự động phân quyền quản lý chặt chẽ.

## 🚀 Tính năng nổi bật đã hoàn thiện
Hệ thống được phát triển bám sát với thực tế vận hành phòng tập:

*   **🛒 Quản Lý Thiết Bị:**
    *   Thêm mới, sửa đổi thông tin thiết bị (Mã code, Tên máy, Hãng...).
    *   Chuyển đổi trạng thái linh hoạt (*Hoạt động ↔ Đang sửa ↔ Hỏng ↔ Ngừng dùng*).
    *   Tìm kiếm, lọc danh sách thiết bị theo từ khoá, khu vực, trạng thái thông minh bằng kỹ thuật `Debounce Search` tức thời (không cần tải lại form tay).
*   **📍 Phân Khu Vực (Zones):**
    *   Phân chia máy móc theo cụm (Khu Tạ Chết, Khu Cardio, Phòng Yoga...).
    *   Gắn trách nhiệm quản trị (Giao mỗi khu vực cho một Nhân viên / PT phụ trách).
*   **👥 Quản Lý Tổ Chức - Nhân Sự:**
    *   Thêm mới nhân sự, gán ca làm (Sáng/Chiều/Tối), chức vụ.
    *   Quản trị tài khoản hội viên, khóa ngoại gắn kết chặt chẽ với Dữ liệu người dùng chung.
*   **🔔 Hệ thống Thông báo (Notification Engine):**
    *   Tự động bắn Alert (Cảnh báo) trực diện về tay "Chủ phòng" và "Nhân viên khu vực" mỗi khi có một cỗ máy gặp sự cố cần bảo trì.
*   **📜 Nhật Ký Hoạt Động (Audit Log):**
    *   Log Service chạy ngầm. Thu thập mọi hoạt động nhạy cảm (Sửa máy, báo hỏng, cập nhật dữ liệu) kèm theo `Thời gian` + `Tác giả` + `Nội dung`. Hiển thị thành một dòng Timeline chuyên nghiệp.

## 🛠 Nền tảng công nghệ sử dụng
*   **Backend:** Java 17 + Spring Boot 3.x (Spring Web, Spring Security, Spring Data JPA).
*   **Database:** Microsoft SQL Server (Transact-SQL).
*   **View & Giao diện:** Thymeleaf (Server-side rendering), HTML5, CSS Nguyên bản (Custom UI cao cấp), Bootstrap 5, FontAwesome 6.
*   **Build Tool:** Gradle.
*   **Khác:** Tích hợp SSO Login Google OAuth2 (Đã lên base cấu hình).

## 🗄 Hướng dẫn cài đặt và Khởi chạy

1. **Khởi tạo Database:**
   * Mở Microsoft SSMS (SQL Server Management Studio).
   * Mở file `db.txt` nằm ở thư mục gốc của Project.
   * Copy toàn bộ lệnh SQL trong file này và chạy (Execute) để tự động sinh Dataabase `GymEquipmentDB` cùng cấu trúc các bảng.

2. **Cấu hình Connection:**
   * Mở file `src/main/resources/application.properties`.
   * Cập nhật thông tin truy cập Database vào mục JDBC nếu khác mặc định:
     ```properties
     spring.datasource.url=jdbc:sqlserver://localhost:1433;databaseName=GymEquipmentDB;encrypt=false;trustServerCertificate=true
     spring.datasource.username=sa
     spring.datasource.password=123456
     ```

3. **Chạy ứng dụng:**
   * Dùng Intelij / mồi lệnh `./gradlew bootRun` (với terminal).
   * Mở trình duyệt và truy cập: `http://localhost:8080/`

---
> 💡 *Note: Dự án đang tiếp tục được mở rộng với các module "Kiểm kê định kỳ", "Báo cáo doanh thu và Khấu hao thiết bị" (Coming Soon).*
