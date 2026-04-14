package com.example.totnghiep.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "DanhMuc")
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor @Builder
public class DanhMuc {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ma_danh_muc")
    private Integer maDanhMuc;

    @Column(name = "ten_danh_muc", nullable = false, length = 100)
    private String tenDanhMuc;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "danh_muc_cha")
    private DanhMuc danhMucCha;

    @Column(name = "mo_ta", length = 300)
    private String moTa;

    @Column(name = "bieu_tuong", length = 100)
    private String bieuTuong;
}
