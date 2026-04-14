package com.example.totnghiep.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "NguoiDung")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class NguoiDung {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ma_nguoi_dung")
    private Integer maNguoiDung;

    @Column(name = "ho_ten", nullable = false, length = 100)
    private String hoTen;

    @Column(name = "so_dien_thoai", length = 20)
    private String soDienThoai;

    @Column(name = "email", unique = true, length = 100)
    private String email;

    @Column(name = "mat_khau_hash", length = 255)
    private String matKhauHash;

    @Column(name = "vai_tro", nullable = false, length = 30)
    private String vaiTro;

    @Column(name = "anh_dai_dien", length = 500)
    private String anhDaiDien;

    @Column(name = "ngay_sinh")
    private LocalDate ngaySinh;

    @Column(name = "gioi_tinh", length = 10)
    private String gioiTinh;

    @Column(name = "dia_chi", length = 300)
    private String diaChi;

    @Column(name = "dang_hoat_dong")
    @Builder.Default
    private Boolean dangHoatDong = true;

    @Column(name = "lan_dang_nhap")
    private LocalDateTime lanDangNhap;

    @Column(name = "tao_luc", updatable = false)
    private LocalDateTime taoLuc;

    @PrePersist
    protected void onCreate() {
        if (taoLuc == null) taoLuc = LocalDateTime.now();
        if (dangHoatDong == null) dangHoatDong = true;
        if (vaiTro == null) vaiTro = "NHÂN VIÊN";
    }
}
