package com.example.totnghiep.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "BaoHong")
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor @Builder
public class BaoHong {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ma_bao_hong")
    private Integer maBaoHong;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ma_thiet_bi")
    private ThietBi thietBi;

    @Column(name = "nguoi_bao")
    private Integer nguoiBao;

    @Column(name = "muc_do", length = 20)
    @Builder.Default
    private String mucDo = "Trung bình";

    @Column(name = "mo_ta")
    private String moTa;

    @Column(name = "thoi_gian_bao")
    private LocalDateTime thoiGianBao;

    @Column(name = "trang_thai", length = 50)
    @Builder.Default
    private String trangThai = "Chờ xử lý";

    @Column(name = "nguoi_phan_cong")
    private Integer nguoiPhanCong;

    @Column(name = "giao_luc")
    private LocalDateTime giaoLuc;

    @Column(name = "giai_quyet_luc")
    private LocalDateTime giaiQuyetLuc;

    @Column(name = "ghi_chu_xu_ly")
    private String ghiChuXuLy;

    @Column(name = "so_tien_du_kien", precision = 18, scale = 2)
    private BigDecimal soTienDuKien;

    @PrePersist
    protected void onCreate() {
        if (thoiGianBao == null) thoiGianBao = LocalDateTime.now();
    }
}
