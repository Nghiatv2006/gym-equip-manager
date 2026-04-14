package com.example.totnghiep.repository;
import com.example.totnghiep.entity.KhuVuc;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
@Repository
public interface KhuVucRepository extends JpaRepository<KhuVuc, Integer> {}
