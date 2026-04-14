package com.example.totnghiep.repository;

import com.example.totnghiep.entity.LichSuThaoTac;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface LichSuThaoTacRepository extends JpaRepository<LichSuThaoTac, Integer> {
}
