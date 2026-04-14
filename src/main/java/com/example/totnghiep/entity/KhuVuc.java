package com.example.totnghiep.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;

@Entity
@Table(name = "KhuVuc")
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor @Builder
public class KhuVuc {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ma_khu_vuc")
    private Integer maKhuVuc;

    @Column(name = "ten_khu_vuc", nullable = false, length = 100)
    private String tenKhuVuc;

    @Column(name = "tang", length = 50)
    private String tang;

    @Column(name = "dien_tich_m2", precision = 8, scale = 2)
    private BigDecimal dienTichM2;

    @Column(name = "suc_chua")
    private Integer sucChua;

    @Column(name = "nguoi_phu_trach")
    private Integer nguoiPhuTrach;

    @Column(name = "mo_ta", length = 300)
    private String moTa;
}
