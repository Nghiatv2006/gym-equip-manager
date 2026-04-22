-- ================================================================
--  GymEquipmentDB — CẬP NHẬT CẤU TRÚC (Chạy trên DB hiện tại)
--  Chạy file này 1 lần trên SSMS sau khi đã có GymEquipmentDB
--  Script được viết an toàn (idempotent) — chạy lại không bị lỗi
-- ================================================================

USE GymEquipmentDB;
GO

PRINT N'=== BẮT ĐẦU CẬP NHẬT GymEquipmentDB ===';
GO

-- ----------------------------------------------------------------
-- BƯỚC 1: Sửa CHECK constraint vai_tro trên bảng NguoiDung
--         (cũ: QUẢN TRỊ/QUẢN LÝ/NHÂN VIÊN → mới: CHỦ/NHÂN VIÊN/HỘI VIÊN)
-- ----------------------------------------------------------------

-- 1a. Xoá constraint cũ nếu còn tồn tại theo tên hệ thống tự sinh
DECLARE @oldConstraint NVARCHAR(200);
SELECT @oldConstraint = name
FROM sys.check_constraints
WHERE parent_object_id = OBJECT_ID('dbo.NguoiDung')
  AND definition LIKE N'%QUẢN TRỊ%';

IF @oldConstraint IS NOT NULL
BEGIN
    EXEC('ALTER TABLE dbo.NguoiDung DROP CONSTRAINT [' + @oldConstraint + ']');
    PRINT N'[OK] Đã xoá constraint vai_tro cũ: ' + @oldConstraint;
END
ELSE
    PRINT N'[SKIP] Constraint vai_tro cũ không còn tồn tại';
GO

-- 1b. Cập nhật dữ liệu cũ nếu còn sót
UPDATE dbo.NguoiDung
SET vai_tro = N'CHỦ'
WHERE vai_tro IN (N'QUẢN TRỊ', N'QUẢN LÝ');

PRINT N'[OK] Đã cập nhật vai trò cũ → CHỦ (nếu có)';
GO

-- 1c. Tạo constraint mới nếu chưa có
IF NOT EXISTS (
    SELECT 1 FROM sys.check_constraints
    WHERE parent_object_id = OBJECT_ID('dbo.NguoiDung')
      AND definition LIKE N'%CHỦ%'
)
BEGIN
    ALTER TABLE dbo.NguoiDung ADD CONSTRAINT CK_NguoiDung_VaiTro
    CHECK (vai_tro IN (N'CHỦ', N'NHÂN VIÊN', N'HỘI VIÊN'));
    PRINT N'[OK] Đã tạo constraint vai_tro mới (CHỦ | NHÂN VIÊN | HỘI VIÊN)';
END
ELSE
    PRINT N'[SKIP] Constraint vai_tro mới đã tồn tại';
GO

-- ----------------------------------------------------------------
-- BƯỚC 2: Sửa khoá ngoại KhuVuc.nguoi_phu_trach
--         (cũ: trỏ vào HoSoNhanVien → mới: trỏ vào NguoiDung)
-- ----------------------------------------------------------------

DECLARE @oldFK NVARCHAR(200);
SELECT @oldFK = name
FROM sys.foreign_keys
WHERE parent_object_id  = OBJECT_ID('dbo.KhuVuc')
  AND referenced_object_id = OBJECT_ID('dbo.HoSoNhanVien');

IF @oldFK IS NOT NULL
BEGIN
    EXEC('ALTER TABLE dbo.KhuVuc DROP CONSTRAINT [' + @oldFK + ']');
    PRINT N'[OK] Đã xoá FK cũ KhuVuc → HoSoNhanVien: ' + @oldFK;
END
ELSE
    PRINT N'[SKIP] FK cũ KhuVuc → HoSoNhanVien không còn';
GO

IF NOT EXISTS (
    SELECT 1 FROM sys.foreign_keys
    WHERE parent_object_id    = OBJECT_ID('dbo.KhuVuc')
      AND referenced_object_id = OBJECT_ID('dbo.NguoiDung')
)
BEGIN
    ALTER TABLE dbo.KhuVuc ADD CONSTRAINT FK_KhuVuc_NguoiPhuTrach
    FOREIGN KEY (nguoi_phu_trach) REFERENCES dbo.NguoiDung(ma_nguoi_dung);
    PRINT N'[OK] Đã tạo FK mới KhuVuc → NguoiDung';
END
ELSE
    PRINT N'[SKIP] FK mới KhuVuc → NguoiDung đã tồn tại';
GO

-- ----------------------------------------------------------------
-- BƯỚC 3: Tạo bảng LichSuThaoTac (log hệ thống TB-22)
-- ----------------------------------------------------------------

IF OBJECT_ID(N'dbo.LichSuThaoTac', N'U') IS NULL
BEGIN
    CREATE TABLE dbo.LichSuThaoTac (
        ma_lich_su      INT IDENTITY(1,1) PRIMARY KEY,
        ma_nguoi_dung   INT NULL,
        hanh_dong       NVARCHAR(100) NOT NULL,
        mo_ta           NVARCHAR(MAX) NULL,
        bang_lien_quan  VARCHAR(100) NULL,
        id_lien_quan    INT NULL,
        thoi_gian       DATETIME DEFAULT GETDATE(),
        FOREIGN KEY (ma_nguoi_dung) REFERENCES dbo.NguoiDung(ma_nguoi_dung)
    );
    PRINT N'[OK] Đã tạo bảng LichSuThaoTac';
END
ELSE
    PRINT N'[SKIP] Bảng LichSuThaoTac đã tồn tại';
GO

-- ----------------------------------------------------------------
-- BƯỚC 4: Xoá CHECK constraint muc_do trên BaoHong (nếu còn)
-- ----------------------------------------------------------------

DECLARE @mucDoConstraint NVARCHAR(200);
SELECT @mucDoConstraint = name
FROM sys.check_constraints
WHERE parent_object_id = OBJECT_ID('dbo.BaoHong')
  AND definition LIKE N'%Thấp%';

IF @mucDoConstraint IS NOT NULL
BEGIN
    EXEC('ALTER TABLE dbo.BaoHong DROP CONSTRAINT [' + @mucDoConstraint + ']');
    PRINT N'[OK] Đã xoá constraint muc_do trên BaoHong: ' + @mucDoConstraint;
END
ELSE
    PRINT N'[SKIP] Constraint muc_do trên BaoHong không còn';
GO

-- ----------------------------------------------------------------
-- KIỂM TRA KẾT QUẢ
-- ----------------------------------------------------------------

PRINT N'';
PRINT N'=== KIỂM TRA SAU CẬP NHẬT ===';

-- Hiển thị danh sách người dùng hiện có
SELECT
    ma_nguoi_dung   AS [ID],
    ho_ten          AS [Họ tên],
    email           AS [Email],
    vai_tro         AS [Vai trò],
    CASE WHEN mat_khau_hash IS NULL THEN N'Google' ELSE N'Mật khẩu' END AS [Kiểu đăng nhập],
    dang_hoat_dong  AS [Đang hoạt động]
FROM dbo.NguoiDung
ORDER BY ma_nguoi_dung;
GO

PRINT N'=== HOÀN THÀNH CẬP NHẬT ===';
GO
