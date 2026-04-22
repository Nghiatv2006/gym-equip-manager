-- ================================================================
-- Fix user tồn tại trong NguoiDung nhưng THIẾU HoSoNhanVien
-- Chạy script này để tạo hồ sơ cho các user bị thiếu
-- ================================================================

USE GymEquipmentDB;
GO

-- Bước 1: Xem danh sách user BỊ THIẾU hồ sơ (chạy để kiểm tra trước)
SELECT
    nd.ma_nguoi_dung AS [ID],
    nd.ho_ten        AS [Họ tên],
    nd.email         AS [Email],
    nd.vai_tro       AS [Vai trò]
FROM dbo.NguoiDung nd
WHERE NOT EXISTS (
    SELECT 1 FROM dbo.HoSoNhanVien hs WHERE hs.ma_nhan_vien = nd.ma_nguoi_dung
);
GO

-- Bước 2: Tự động tạo HoSoNhanVien cho TẤT CẢ user đang bị thiếu
DECLARE @maxId INT;
SELECT @maxId = ISNULL(MAX(CAST(SUBSTRING(ma_nhan_su, 4, 10) AS INT)), 0)
FROM dbo.HoSoNhanVien WHERE ma_nhan_su LIKE 'NV-%';

-- Dùng CURSOR để insert từng người, tự sinh mã NV
DECLARE @id INT, @hoTen NVARCHAR(200), @vaiTro NVARCHAR(50);

DECLARE cur CURSOR FOR
    SELECT nd.ma_nguoi_dung, nd.ho_ten, nd.vai_tro
    FROM dbo.NguoiDung nd
    WHERE NOT EXISTS (
        SELECT 1 FROM dbo.HoSoNhanVien hs WHERE hs.ma_nhan_vien = nd.ma_nguoi_dung
    );

OPEN cur;
FETCH NEXT FROM cur INTO @id, @hoTen, @vaiTro;

WHILE @@FETCH_STATUS = 0
BEGIN
    SET @maxId = @maxId + 1;

    DECLARE @maNS NVARCHAR(20) = 'NV-' + RIGHT('000' + CAST(@maxId AS VARCHAR), 3);
    DECLARE @chucVu NVARCHAR(100) = CASE @vaiTro
        WHEN N'CHỦ'      THEN N'Quản trị viên'
        WHEN N'HỘI VIÊN' THEN N'Hội viên'
        ELSE                   N'Nhân viên'
    END;

    INSERT INTO dbo.HoSoNhanVien (ma_nhan_vien, ma_nhan_su, chuc_vu, ca_lam)
    VALUES (@id, @maNS, @chucVu, N'Toàn ngày');

    PRINT CONCAT(N'[OK] Tạo hồ sơ ', @maNS, N' cho: ', @hoTen, ' (', @vaiTro, ')');

    FETCH NEXT FROM cur INTO @id, @hoTen, @vaiTro;
END;

CLOSE cur;
DEALLOCATE cur;
GO

-- Bước 3: Xác nhận kết quả
PRINT N'=== KẾT QUẢ SAU FIX ===';
SELECT
    hs.ma_nhan_su   AS [Mã NV],
    nd.ho_ten       AS [Họ tên],
    nd.email        AS [Email],
    nd.vai_tro      AS [Vai trò],
    hs.chuc_vu      AS [Chức vụ]
FROM dbo.HoSoNhanVien hs
JOIN dbo.NguoiDung nd ON nd.ma_nguoi_dung = hs.ma_nhan_vien
ORDER BY hs.ma_nhan_vien;
GO
