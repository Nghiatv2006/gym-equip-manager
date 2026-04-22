package com.example.totnghiep.dto;

import com.example.totnghiep.entity.HoSoNhanVien;
import lombok.AllArgsConstructor;
import lombok.Data;

/**
 * TB-33: Tóm tắt hoạt động báo hỏng của một nhân viên / hội viên.
 */
@Data
@AllArgsConstructor
public class NhanVienHoatDongDto {

    private HoSoNhanVien hoSo;

    /** Số phiếu người này đã GỬI báo hỏng */
    private long soLanBao;

    /** Số phiếu người này được phân công XỬ LÝ */
    private long soLanPhanCong;

    /** Trong số được phân công, bao nhiêu đã giải quyết xong */
    private long soLanDaXong;

    /** Tỉ lệ hoàn thành (%) */
    public int getTiLeHoanThanh() {
        if (soLanPhanCong == 0) return 0;
        return (int) Math.round(soLanDaXong * 100.0 / soLanPhanCong);
    }
}
