# 📋 Hướng dẫn Cài đặt & Sử dụng — GymEquip Manager

> **GymEquip Manager** — Hệ thống quản lý trang thiết bị phòng gym  
> Công nghệ: Java 17 · Spring Boot · SQL Server · Thymeleaf · Google OAuth2

---

## Mục lục

1. [Yêu cầu hệ thống](#1-yêu-cầu-hệ-thống)
2. [Cài đặt Database](#2-cài-đặt-database)
3. [Cấu hình ứng dụng](#3-cấu-hình-ứng-dụng)
4. [Chạy ứng dụng](#4-chạy-ứng-dụng)
5. [Tạo tài khoản đầu tiên (Chủ)](#5-tạo-tài-khoản-đầu-tiên-chủ)
6. [Quản lý người dùng](#6-quản-lý-người-dùng)
7. [Vai trò & Quyền hạn](#7-vai-trò--quyền-hạn)
8. [Đăng nhập](#8-đăng-nhập)
9. [Cập nhật DB (nếu upgrade từ phiên bản cũ)](#9-cập-nhật-db-nếu-upgrade-từ-phiên-bản-cũ)

---

## 1. Yêu cầu hệ thống

| Thành phần | Phiên bản tối thiểu |
|---|---|
| Java JDK | 17+ |
| SQL Server | 2016+ (hoặc Express) |
| Gradle | 8+ (có thể dùng `./gradlew`) |
| Trình duyệt | Chrome / Edge / Firefox |

---

## 2. Cài đặt Database

### Lần đầu cài đặt

Mở **SQL Server Management Studio (SSMS)**, kết nối vào SQL Server, mở file `db.txt` và chạy toàn bộ nội dung.

### Nếu đã có DB cũ (upgrade)

Chạy file `update_db.sql` trong SSMS. Script an toàn — chạy nhiều lần không lỗi.

---

## 3. Cấu hình ứng dụng

Mở `src/main/resources/application.properties`:

```properties
# Kết nối SQL Server
spring.datasource.url=jdbc:sqlserver://localhost:1433;databaseName=GymEquipmentDB;encrypt=false
spring.datasource.username=sa
spring.datasource.password=MẬT_KHẨU_CỦA_BẠN

# Google OAuth2
spring.security.oauth2.client.registration.google.client-id=YOUR_CLIENT_ID
spring.security.oauth2.client.registration.google.client-secret=YOUR_CLIENT_SECRET
```

### Cấu hình Google OAuth2

1. Vào [Google Cloud Console](https://console.cloud.google.com)
2. **APIs & Services** → **Credentials** → Tạo **OAuth 2.0 Client ID** (Web Application)
3. Thêm Authorized Redirect URI: `http://localhost:8080/login/oauth2/code/google`
4. Copy Client ID và Secret vào `application.properties`

---

## 4. Chạy ứng dụng

```bash
gradlew.bat bootRun        # Windows
./gradlew bootRun          # Linux / macOS
```

Truy cập: **http://localhost:8080**

---

## 5. Tạo tài khoản đầu tiên (Chủ)

> ⚠️ **Bắt buộc** trước khi dùng hệ thống. Không có tài khoản `CHỦ` thì không vào được dashboard.

### Cách A — Đăng nhập bằng mật khẩu

Chạy trong **SSMS**:

```sql
USE GymEquipmentDB;

-- 1. Tạo tài khoản (mat_khau_hash bên dưới = BCrypt của chuỗi "password")
INSERT INTO dbo.NguoiDung (ho_ten, email, mat_khau_hash, vai_tro, dang_hoat_dong)
VALUES (
    N'Tên Quản Trị Viên',
    'admin@email.com',
    '$2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2uheWG/igi.',
    N'CHỦ',
    1
);

-- 2. Tạo hồ sơ nhân sự
DECLARE @id INT = SCOPE_IDENTITY();
INSERT INTO dbo.HoSoNhanVien (ma_nhan_vien, ma_nhan_su, chuc_vu, ca_lam)
VALUES (@id, 'NV-001', N'Quản trị viên', N'Toàn ngày');
```

Đăng nhập: `admin@email.com` / `password`

---

### Cách B — Đăng nhập bằng Google

```sql
USE GymEquipmentDB;

-- mat_khau_hash = NULL → chỉ đăng nhập bằng Google
INSERT INTO dbo.NguoiDung (ho_ten, email, mat_khau_hash, vai_tro, dang_hoat_dong)
VALUES (
    N'Tên Quản Trị Viên',
    'youremail@gmail.com',   -- phải khớp chính xác với tài khoản Google
    NULL,
    N'CHỦ',
    1
);

DECLARE @id INT = SCOPE_IDENTITY();
INSERT INTO dbo.HoSoNhanVien (ma_nhan_vien, ma_nhan_su, chuc_vu, ca_lam)
VALUES (@id, 'NV-001', N'Quản trị viên', N'Toàn ngày');
```

Đăng nhập: nhấn nút **"Đăng nhập với Google"**.

---

### Tham khảo: BCrypt hash sẵn cho mật khẩu thông dụng

| Mật khẩu | BCrypt hash |
|---|---|
| `password` | `$2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2uheWG/igi.` |
| `123456` | `$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy` |
| `admin123` | `$2a$10$trHNnQjLkrJGqFi1gBQsle4GZ8JKatHzMjbrH2Riy8nHXD7eoaUFm` |

> Mật khẩu mặc định khi thêm qua giao diện web là **`123456`**.

---

## 6. Quản lý người dùng

Sau khi có tài khoản `CHỦ`, thêm người dùng qua giao diện tại:
**http://localhost:8080/nhanvien** → **Thêm thành viên mới**

### Quy trình thêm thành viên

1. **Chọn vai trò** (tab):
   - 👷 **Nhân Viên** — kỹ thuật viên, lễ tân, PT...
   - 🏋️ **Hội Viên** — khách tập gym
   - 👑 **Chủ / Quản lý** — toàn quyền

2. **Chọn kiểu đăng nhập**:
   - **Mật khẩu** → mật khẩu mặc định `123456`
   - **Google** → nhập Gmail chính xác, người dùng đăng nhập bằng nút Google

3. Điền thông tin → **Lưu**

---

## 7. Vai trò & Quyền hạn

| Vai trò | Giá trị DB | Mô tả |
|---|---|---|
| **CHỦ** | `CHỦ` | Toàn quyền hệ thống |
| **NHÂN VIÊN** | `NHÂN VIÊN` | Quản lý thiết bị khu vực phụ trách |
| **HỘI VIÊN** | `HỘI VIÊN` | Xem trạng thái, báo hỏng |

> ⚠️ Giá trị trong DB phải viết **đúng dấu tiếng Việt** như trên.

---

## 8. Đăng nhập

- **Mật khẩu**: Nhập Email + Mật khẩu trên trang `/login`
- **Google**: Nhấn nút "Đăng nhập với Google" — chỉ cho phép tài khoản đã được admin thêm trước
- **Không có trang đăng ký tự do** — mọi tài khoản đều do admin tạo

---

## 9. Cập nhật DB (nếu upgrade từ phiên bản cũ)

Chạy `update_db.sql` trong SSMS. Script sẽ tự động:

- ✅ Xoá constraint cũ (`QUẢN TRỊ/QUẢN LÝ/NHÂN VIÊN`), tạo constraint mới (`CHỦ/NHÂN VIÊN/HỘI VIÊN`)
- ✅ Cập nhật dữ liệu cũ → role mới
- ✅ Sửa khoá ngoại `KhuVuc.nguoi_phu_trach` → trỏ vào `NguoiDung`
- ✅ Tạo bảng `LichSuThaoTac` nếu chưa có
- ✅ Xoá constraint `muc_do` trên `BaoHong` nếu còn sót

---

## Cấu trúc thư mục

```
src/
├── main/
│   ├── java/com/example/totnghiep/
│   │   ├── config/       # Spring Security, OAuth2
│   │   ├── controller/   # Web controllers
│   │   ├── dto/          # Form DTOs
│   │   ├── entity/       # JPA entities
│   │   ├── repository/   # Spring Data JPA
│   │   └── service/      # Business logic
│   └── resources/
│       ├── templates/    # Thymeleaf HTML
│       ├── static/       # CSS, JS, images
│       └── application.properties
├── db.txt                # Script SQL tạo DB từ đầu
├── update_db.sql         # Script SQL cập nhật DB hiện tại
└── SETUP.md              # File này
```
