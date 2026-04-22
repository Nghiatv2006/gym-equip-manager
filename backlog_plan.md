# 🗂️ Kế hoạch triển khai — Backlog còn lại

> Cập nhật lần cuối: 2026-04-22  
> Trạng thái tổng: đang triển khai

---

## Tóm tắt nhanh

| Cụm | Items | Độ khó | Trạng thái |
|-----|-------|--------|-----------|
| [Cụm 1](#cụm-1--hiển-thị--báo-hỏng-nhanh) | TB-45, TB-19, TB-30, TB-33, TB-47 | 🟢 Dễ | ✅ Hoàn thành |
| [Cụm 2](#cụm-2--lịch-bảo-trì--lịch-sử-sửa-chữa) | TB-11, TB-09, TB-10, TB-12 | 🟡 Trung bình | ⬜ Chưa làm |
| [Cụm 3](#cụm-3--tài-chính--kiểm-kê) | TB-14, TB-13 | 🟡 Trung bình | ⬜ Chưa làm |
| [Cụm 4](#cụm-4--kỹ-thuật-cao) | TB-07, TB-05, TB-21, TB-41 | 🔴 Khó | ⬜ Để sau |


---

## Cụm 1 — Hiển thị & Báo hỏng nhanh
> **Ưu tiên cao nhất** — Tận dụng code sẵn có, không cần bảng/entity mới

### ✅ TB-45 | Hiển thị thời gian update gần nhất
- **Mô tả:** Hiển thị `thoi_gian_cap_nhat` trên mỗi thiết bị
- **Ước tính:** ~30 phút
- **Ghi chú kỹ thuật:**
  - Cột `thoi_gian_cap_nhat` đã có trong `ThietBi` entity + DB
  - Chỉ cần thêm vào `thietbi/list.html` (thêm cột hoặc tooltip)
  - Format: `dd/MM/yyyy HH:mm` bằng Thymeleaf `#temporals.format(...)`

---

### ✅ TB-19 | Hội viên báo thiết bị hỏng
- **Mô tả:** Cho phép `HỘI VIÊN` bấm báo hỏng thiết bị
- **Ước tính:** ~1 giờ
- **Ghi chú kỹ thuật:**
  - `BaoHong` entity + `baohong-form.html` đã có sẵn
  - `ThietBiController` hiện chỉ cho `CHỦ` — cần mở thêm `ROLE_HOI_VIEN` trên endpoint `/thietbi/baohong`
  - Set `nguoiBao` = ID người đang đăng nhập (lấy từ `Authentication`)
  - Không cần field mới, không cần migration DB

---

### ✅ TB-30 | Nhân viên báo thiết bị bất thường
- **Mô tả:** Cho phép `NHÂN VIÊN` báo thiết bị bất thường trong khu vực phụ trách
- **Ước tính:** ~30 phút (làm sau TB-19)
- **Ghi chú kỹ thuật:**
  - Cùng form + entity với TB-19
  - Mở thêm `ROLE_NHAN_VIEN` trên endpoint
  - Có thể lọc chỉ hiển thị thiết bị thuộc khu vực phụ trách của nhân viên đó

---

### ✅ TB-33 | Theo dõi hoạt động báo lỗi nhân viên
- **Mô tả:** Quản lý xem nhân viên nào báo nhiêu lỗi, xử lý bao nhiêu
- **Ước tính:** ~2 giờ
- **Ghi chú kỹ thuật:**
  - Chỉ là query trên bảng `BaoHong` + `HoSoNhanVien`, không cần bảng mới
  - Thêm tab/trang trong `/nhanvien` hoặc dashboard
  - Query: GROUP BY `nguoi_phan_cong`, COUNT báo hỏng theo trạng thái

---

## Cụm 2 — Lịch bảo trì & Lịch sử sửa chữa
> Cần tạo entity + CRUD mới, nhưng bảng DB đã có sẵn

### ⬜ TB-11 | Lịch sử sửa chữa
- **Mô tả:** Ghi nhận + xem lại lịch sử sửa chữa thiết bị
- **Ước tính:** ~4 giờ
- **Ghi chú kỹ thuật:**
  - Bảng `LichSuSuaChua` đã có trong DB
  - Cần tạo: `LichSuSuaChua` entity, repository, service, controller
  - UI: tab "Lịch sử" trong trang chi tiết thiết bị

---

### ⬜ TB-09 | Lên lịch bảo dưỡng
- **Mô tả:** Tạo + quản lý lịch bảo dưỡng định kỳ cho thiết bị
- **Ước tính:** ~4 giờ
- **Ghi chú kỹ thuật:**
  - Bảng `LichBaoTri` đã có trong DB
  - Cần tạo: `LichBaoTri` entity, repository, service, controller
  - UI: form thêm lịch, danh sách lịch theo thiết bị

---

### ⬜ TB-10 | Nhắc lịch bảo dưỡng
- **Mô tả:** Cảnh báo khi có lịch bảo dưỡng sắp đến hạn
- **Ước tính:** ~2 giờ (làm sau TB-09)
- **Ghi chú kỹ thuật:**
  - Query `LichBaoTri` có `ngay_du_kien <= GETDATE() + 7` và `trang_thai = 'Chờ thực hiện'`
  - Hiển thị badge cảnh báo trên dashboard hoặc sidebar
  - Có thể dùng `ThongBao` entity để ghi thông báo

---

### ⬜ TB-12 | Phiếu yêu cầu sửa chữa
- **Mô tả:** Tạo phiếu yêu cầu sửa chữa từ báo hỏng, phân công kỹ thuật viên
- **Ước tính:** ~3 giờ
- **Ghi chú kỹ thuật:**
  - Mở rộng từ `BaoHong`: thêm flow phân công (`nguoi_phan_cong`)
  - UI: nút "Phân công" trên danh sách BaoHong (chỉ CHỦ)
  - Cập nhật `trang_thai` BaoHong → `Đã phân công`

---

## Cụm 3 — Tài chính & Kiểm kê

### ⬜ TB-14 | Theo dõi khấu hao
- **Mô tả:** Tính và hiển thị khấu hao thiết bị theo năm
- **Ước tính:** ~5 giờ
- **Ghi chú kỹ thuật:**
  - Bảng `KhauHao` đã có trong DB (entity chưa có)
  - Logic: tính theo phương pháp đường thẳng (`gia_mua / tuoi_tho_nam`)
  - Cần tạo entity + service tính toán + UI hiển thị

---

### ⬜ TB-13 | Kiểm kê thiết bị định kỳ
- **Mô tả:** Tạo và thực hiện đợt kiểm kê, ghi nhận tình trạng thực tế
- **Ước tính:** ~6 giờ
- **Ghi chú kỹ thuật:**
  - Bảng `KiemKe` + `ChiTietKiemKe` đã có trong DB
  - Flow phức tạp: tạo đợt → thêm thiết bị → xác nhận từng cái → đóng đợt
  - Cần tạo 2 entity, 2 repository, service, controller, nhiều template

---

## Cụm 4 — Kỹ thuật cao
> Để làm sau khi các cụm trên đã xong

### ⬜ TB-07 | Xem trạng thái thiết bị realtime
- **Mô tả:** Trạng thái tự cập nhật không cần reload trang
- **Ước tính:** ~1 ngày
- **Ghi chú kỹ thuật:**
  - Cần WebSocket (Spring WebSocket / SockJS + STOMP)  
    hoặc JS polling đơn giản hơn (`setInterval` fetch API)
  - Nếu chỉ cần "đủ dùng": polling mỗi 30s là ổn

---

### ⬜ TB-05 | Upload ảnh thiết bị
- **Mô tả:** Upload và hiển thị ảnh cho từng thiết bị
- **Ước tính:** ~4 giờ
- **Ghi chú kỹ thuật:**
  - Bảng `HinhAnhThietBi` đã có trong DB
  - Spring đã cấu hình `multipart` trong `application.properties`
  - Cần: endpoint upload, lưu file vào `uploads/`, hiển thị trong UI
  - Lưu ý giới hạn size: hiện tại `max-file-size=10MB`

---

### ⬜ TB-21 / TB-41 | Xử lý conflict cập nhật trạng thái
- **Mô tả:** Tránh ghi đè khi nhiều người cùng cập nhật một thiết bị
- **Ước tính:** ~1 ngày
- **Ghi chú kỹ thuật:**
  - Dùng `@Version` (Optimistic Locking) trên `ThietBi` entity
  - Cần thêm cột `version INT` vào bảng `ThietBi` trong DB
  - Bắt `ObjectOptimisticLockingFailureException` và hiển thị lỗi thân thiện
  - Có thể kết hợp với TB-07 (realtime) để UX tốt hơn

---

## Ghi chú chung

- **DB đã có sẵn:** `LichBaoTri`, `LichSuSuaChua`, `KiemKe`, `ChiTietKiemKe`, `KhauHao`, `HinhAnhThietBi` — chỉ cần tạo entity + code Java
- **Không cần migration DB** cho Cụm 1
- Thứ tự làm: **Cụm 1 → Cụm 2 → Cụm 3 → Cụm 4**
