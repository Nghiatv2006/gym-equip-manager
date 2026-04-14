package com.example.totnghiep.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "HoSoNhanVien")
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
public class HoSoNhanVien {

    @Id
    @Column(name = "ma_nhan_vien")
    private Integer maNhanVien;

    @OneToOne(fetch = FetchType.EAGER)
    @MapsId
    @JoinColumn(name = "ma_nhan_vien")
    private NguoiDung nguoiDung;

    @Column(name = "ma_nhan_su", unique = true, nullable = false, length = 50)
    private String maNhanSu;

    @Column(name = "chuc_vu")
    private String chucVu;

    @Column(name = "ca_lam")
    private String caLam;

    @Column(name = "chuyen_mon")
    private String chuyenMon;

    @Column(name = "ghi_chu")
    private String ghiChu;
}
