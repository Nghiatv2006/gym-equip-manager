package com.example.totnghiep.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "ThietBi")
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor @Builder
public class ThietBi {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ma_thiet_bi")
    private Integer maThietBi;

    @Column(name = "ma_code", unique = true, length = 50)
    private String maCode;

    @Column(name = "ma_qr", unique = true, length = 200)
    private String maQr;

    @Column(name = "ma_tai_san", unique = true, length = 100)
    private String maTaiSan;

    @Column(name = "ten_thiet_bi", nullable = false, length = 200)
    private String tenThietBi;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ma_danh_muc")
    private DanhMuc danhMuc;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ma_khu_vuc")
    private KhuVuc khuVuc;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ma_ncc")
    private NhaCungCap nhaCungCap;

    @Column(name = "ma_hop_dong")
    private Integer maHopDong;

    @Column(name = "thuong_hieu", length = 100)
    private String thuongHieu;

    @Column(name = "so_model", length = 100)
    private String soModel;

    @Column(name = "so_serie", unique = true, length = 100)
    private String soSerie;

    @Column(name = "so_luong")
    @Builder.Default
    private Integer soLuong = 1;

    @Column(name = "ngay_mua")
    private LocalDate ngayMua;

    @Column(name = "gia_mua", precision = 18, scale = 2)
    private BigDecimal giaMua;

    @Column(name = "tuoi_tho_nam")
    @Builder.Default
    private Integer tuoiThoNam = 5;

    @Column(name = "gia_tri_con_lai", precision = 18, scale = 2)
    @Builder.Default
    private BigDecimal giaTriConLai = BigDecimal.ZERO;

    @Column(name = "ngay_bat_dau_bh")
    private LocalDate ngayBatDauBh;

    @Column(name = "ngay_het_han_bh")
    private LocalDate ngayHetHanBh;

    @Column(name = "nha_cung_cap_bh", length = 200)
    private String nhaCungCapBh;

    @Column(name = "anh_chinh", length = 500)
    private String anhChinh;

    @Column(name = "trang_thai", length = 50)
    @Builder.Default
    private String trangThai = "Hoạt động";

    @Column(name = "cap_do_uu_tien")
    @Builder.Default
    private Integer capDoUuTien = 2;

    @Column(name = "thoi_gian_cap_nhat")
    private LocalDateTime thoiGianCapNhat;

    @Column(name = "ghi_chu")
    private String ghiChu;

    @PrePersist
    @PreUpdate
    protected void onUpdate() {
        thoiGianCapNhat = LocalDateTime.now();
    }
}
