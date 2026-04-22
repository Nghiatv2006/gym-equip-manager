package com.example.totnghiep.repository;

import com.example.totnghiep.entity.HoSoNhanVien;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface HoSoNhanVienRepository extends JpaRepository<HoSoNhanVien, Integer> {
    
    // Lấy số đuôi to nhất để sinh mã. VD: NV-005 -> lấy số 5
    @Query("SELECT MAX(CAST(SUBSTRING(h.maNhanSu, 4, LEN(h.maNhanSu) - 3) AS int)) FROM HoSoNhanVien h WHERE h.maNhanSu LIKE 'NV-%'")
    Integer findMaxMaNhanSuId();

    @Query("SELECT h FROM HoSoNhanVien h " +
           "WHERE (LOWER(h.maNhanSu) LIKE LOWER(CONCAT('%', :keyword, '%')) " +
           "OR LOWER(h.nguoiDung.hoTen) LIKE LOWER(CONCAT('%', :keyword, '%')) " +
           "OR COALESCE(h.nguoiDung.soDienThoai, '') LIKE CONCAT('%', :keyword, '%')) " +
           "AND (h.caLam = :caLam OR :caLam = '') " +
           "AND LOWER(COALESCE(h.chucVu, '')) LIKE LOWER(CONCAT('%', :chucVu, '%')) " +
           "ORDER BY h.maNhanVien DESC")
    List<HoSoNhanVien> searchNhanVien(@Param("keyword") String keyword, 
                                      @Param("caLam") String caLam, 
                                      @Param("chucVu") String chucVu);

    /** Lọc nhân sự theo vai trò — dùng cho trang quản lý Hội viên */
    List<HoSoNhanVien> findByNguoiDung_VaiTroOrderByMaNhanVienDesc(String vaiTro);
}

