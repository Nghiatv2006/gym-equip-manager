package com.example.totnghiep.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.time.LocalDateTime;

@Entity
@Getter
@Setter
@Table(name = "ThongBao")
public class ThongBao {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ma_thong_bao")
    private Integer maThongBao;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ma_nguoi_nhan")
    private NguoiDung nguoiNhan;

    @Column(name = "loai_thong_bao")
    private String loaiThongBao = "Chung";

    @Column(name = "bang_lien_quan")
    private String bangLienQuan;

    @Column(name = "id_lien_quan")
    private Integer idLienQuan;

    @Column(name = "kenh")
    private String kenh = "Trong ứng dụng";

    @Column(name = "noi_dung", nullable = false)
    private String noiDung;

    @Column(name = "duong_dan")
    private String duongDan;

    @Column(name = "da_doc")
    private Boolean daDoc = false;

    @Column(name = "tao_luc")
    private LocalDateTime taoLuc = LocalDateTime.now();
}
