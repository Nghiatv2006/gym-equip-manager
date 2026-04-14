package com.example.totnghiep.repository;

import com.example.totnghiep.entity.ThongBao;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ThongBaoRepository extends JpaRepository<ThongBao, Integer> {
    List<ThongBao> findByNguoiNhan_MaNguoiDungAndDaDocFalseOrderByTaoLucDesc(Integer maNguoiDung);
    long countByNguoiNhan_MaNguoiDungAndDaDocFalse(Integer maNguoiDung);
}
