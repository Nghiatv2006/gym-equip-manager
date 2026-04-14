package com.example.totnghiep.repository;

import com.example.totnghiep.entity.BaoHong;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;

@Repository
public interface BaoHongRepository extends JpaRepository<BaoHong, Integer> {

    long countByTrangThaiNotIn(Collection<String> trangThai);

    /** JOIN FETCH ThietBi để tránh LazyInitializationException */
    @Query("SELECT b FROM BaoHong b LEFT JOIN FETCH b.thietBi ORDER BY b.thoiGianBao DESC")
    List<BaoHong> findGanDay(Pageable pageable);

    List<BaoHong> findByThietBi_MaThietBiOrderByThoiGianBaoDesc(Integer maThietBi);
}
