package com.example.totnghiep.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class NhanVienFormDto {
    private Integer maNhanVien;
    
    @NotBlank(message = "Họ tên không được để trống")
    private String hoTen;

    @NotBlank(message = "Email không được để trống")
    @Email(message = "Email không đúng định dạng")
    private String email;

    private String soDienThoai;
    private String diaChi;

    private String maNhanSu;
    private String chucVu;
    private String caLam;
    private String chuyenMon;
    private String ghiChu;
}
