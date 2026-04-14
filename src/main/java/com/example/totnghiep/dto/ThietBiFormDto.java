package com.example.totnghiep.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class ThietBiFormDto {

    @NotBlank(message = "Vui lòng nhập mã thiết bị")
    private String maCode;

    private String maTaiSan;

    @NotBlank(message = "Vui lòng nhập tên thiết bị")
    private String tenThietBi;

    private Integer maDanhMuc;
    private Integer maKhuVuc;
    private Integer maNcc;

    private String thuongHieu;
    private String soModel;
    private String soSerie;

    private Integer soLuong = 1;

    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private LocalDate ngayMua;

    private BigDecimal giaMua;
    private Integer tuoiThoNam = 5;
    private BigDecimal giaTriConLai;

    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private LocalDate ngayBatDauBh;

    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private LocalDate ngayHetHanBh;

    private String nhaCungCapBh;

    @NotBlank(message = "Vui lòng chọn trạng thái")
    private String trangThai = "Hoạt động";

    private Integer capDoUuTien = 2;
    private String ghiChu;
}
