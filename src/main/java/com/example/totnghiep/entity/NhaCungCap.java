package com.example.totnghiep.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "NhaCungCap")
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor @Builder
public class NhaCungCap {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ma_ncc")
    private Integer maNcc;

    @Column(name = "ten_ncc", nullable = false, length = 200)
    private String tenNcc;

    @Column(name = "nguoi_lien_he", length = 100)
    private String nguoiLienHe;

    @Column(name = "so_dien_thoai", length = 20)
    private String soDienThoai;

    @Column(name = "email", length = 100)
    private String email;

    @Column(name = "dia_chi", length = 300)
    private String diaChi;

    @Column(name = "loai_ncc", length = 50)
    private String loaiNcc;

    @Column(name = "xep_hang")
    private Integer xepHang;

    @Column(name = "dang_hoat_dong")
    @Builder.Default
    private Boolean dangHoatDong = true;
}
