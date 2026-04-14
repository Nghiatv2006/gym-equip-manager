package com.example.totnghiep.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Getter
@Setter
@Table(name = "LichSuThaoTac")
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LichSuThaoTac {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ma_lich_su")
    private Integer maLichSu;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "ma_nguoi_dung")
    private NguoiDung nguoiThaoTac;

    // Ví dụ: THEM, SUA, XOA, DOI_TRANG_THAI
    @Column(name = "hanh_dong", nullable = false)
    private String hanhDong;

    @Column(name = "mo_ta", columnDefinition = "NVARCHAR(MAX)")
    private String moTa;

    @Column(name = "bang_lien_quan")
    private String bangLienQuan;

    @Column(name = "id_lien_quan")
    private Integer idLienQuan;

    @Builder.Default
    @Column(name = "thoi_gian")
    private LocalDateTime thoiGian = LocalDateTime.now();
}
