package com.example.totnghiep.repository;

import com.example.totnghiep.entity.ThietBi;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

@Repository
public interface ThietBiRepository extends JpaRepository<ThietBi, Integer> {

    /** JOIN FETCH tất cả FK – dùng cho detail/edit/baohong form */
    @Query("SELECT t FROM ThietBi t " +
           "LEFT JOIN FETCH t.khuVuc " +
           "LEFT JOIN FETCH t.danhMuc " +
           "LEFT JOIN FETCH t.nhaCungCap " +
           "WHERE t.maThietBi = :id")
    Optional<ThietBi> findByIdFetch(@Param("id") Integer id);

    long countByTrangThai(String trangThai);

    long countByTrangThaiIn(Collection<String> trangThai);

    /** Dùng cho dashboard – JOIN FETCH để tránh LazyInitializationException */
    @Query("SELECT t FROM ThietBi t " +
           "LEFT JOIN FETCH t.khuVuc " +
           "LEFT JOIN FETCH t.danhMuc " +
           "WHERE t.trangThai IN :trangThais " +
           "ORDER BY t.thoiGianCapNhat DESC")
    List<ThietBi> findCanChuY(@Param("trangThais") Collection<String> trangThais, Pageable pageable);

    /** Dùng cho list page – đã có JOIN FETCH */
    @Query("SELECT t FROM ThietBi t " +
           "LEFT JOIN FETCH t.danhMuc " +
           "LEFT JOIN FETCH t.khuVuc " +
           "LEFT JOIN FETCH t.nhaCungCap " +
           "WHERE (:trangThai IS NULL OR t.trangThai = :trangThai) " +
           "AND (:maKhuVuc IS NULL OR t.khuVuc.maKhuVuc = :maKhuVuc) " +
           "AND (:tenPattern IS NULL OR t.tenThietBi LIKE :tenPattern) " +
           "ORDER BY t.thoiGianCapNhat DESC")
    List<ThietBi> findWithFilters(@Param("trangThai") String trangThai,
                                  @Param("maKhuVuc") Integer maKhuVuc,
                                  @Param("tenPattern") String tenPattern);

    /** Lấy ID lớn nhất để sinh mã code tự động */
    @Query("SELECT COALESCE(MAX(t.maThietBi), 0) FROM ThietBi t")
    int findMaxId();

    /** Kiểm tra xem có thiết bị nào đang nằm trong khu vực này không */
    boolean existsByKhuVuc_MaKhuVuc(Integer maKhuVuc);

    /** Đếm số lượng thiết bị trong một khu vực */
    long countByKhuVuc_MaKhuVuc(Integer maKhuVuc);
}
