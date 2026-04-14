package com.example.totnghiep.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class BaoHongFormDto {

    @NotNull(message = "Vui lòng chọn thiết bị")
    private Integer maThietBi;

    private String mucDo = "Trung bình";

    @NotBlank(message = "Vui lòng mô tả sự cố")
    private String moTa;

    private BigDecimal soTienDuKien;
}
