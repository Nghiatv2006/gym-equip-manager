package com.example.totnghiep.service;

import com.example.totnghiep.entity.LichSuThaoTac;
import com.example.totnghiep.entity.NguoiDung;
import com.example.totnghiep.repository.LichSuThaoTacRepository;
import com.example.totnghiep.repository.NguoiDungRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class LogService {

    private final LichSuThaoTacRepository lichSuThaoTacRepository;
    private final NguoiDungRepository nguoiDungRepository;

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void ghiLog(String hanhDong, String moTa, String bangLienQuan, Integer idLienQuan) {
        try {
            String email = SecurityContextHolder.getContext().getAuthentication().getName();
            NguoiDung user = nguoiDungRepository.findByEmail(email).orElse(null);

            LichSuThaoTac log = new LichSuThaoTac();
            log.setNguoiThaoTac(user);
            log.setHanhDong(hanhDong);
            log.setMoTa(moTa);
            log.setBangLienQuan(bangLienQuan);
            log.setIdLienQuan(idLienQuan);
            log.setThoiGian(LocalDateTime.now());

            lichSuThaoTacRepository.save(log);
        } catch (Exception ex) {
            // Log nội bộ để hệ thống tự biết
            System.err.println("Lỗi khi ghi thẻ hoạt động: " + ex.getMessage());
        }
    }
}
