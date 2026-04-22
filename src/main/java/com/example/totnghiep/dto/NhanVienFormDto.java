package com.example.totnghiep.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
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

    // Vai trò: CHỦ | HỘI VIÊN | NHÂN VIÊN
    @NotNull(message = "Vui lòng chọn vai trò")
    private String vaiTro;

    private String chucVu;
    private String caLam;
    private String chuyenMon;
    private String ghiChu;

    /**
     * true  → tài khoản đăng nhập bằng Google (matKhauHash = null)
     * false → tài khoản có mật khẩu (mặc định "123456")
     */
    private boolean dungTaiKhoanGoogle = false;
}
