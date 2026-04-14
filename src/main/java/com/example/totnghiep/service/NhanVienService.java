package com.example.totnghiep.service;

import com.example.totnghiep.dto.NhanVienFormDto;
import com.example.totnghiep.entity.HoSoNhanVien;
import com.example.totnghiep.entity.NguoiDung;
import com.example.totnghiep.repository.HoSoNhanVienRepository;
import com.example.totnghiep.repository.NguoiDungRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class NhanVienService {

    private final NguoiDungRepository nguoiDungRepository;
    private final HoSoNhanVienRepository hoSoNhanVienRepository;
    private final PasswordEncoder passwordEncoder;

    @Transactional(readOnly = true)
    public List<HoSoNhanVien> search(String keyword, String caLam, String chucVu) {
        return hoSoNhanVienRepository.searchNhanVien(keyword, caLam, chucVu);
    }

    @Transactional(readOnly = true)
    public NhanVienFormDto findDtoById(Integer id) {
        HoSoNhanVien hs = hoSoNhanVienRepository.findById(id).orElseThrow();
        NguoiDung nd = hs.getNguoiDung();

        NhanVienFormDto dto = new NhanVienFormDto();
        dto.setMaNhanVien(hs.getMaNhanVien());
        dto.setHoTen(nd.getHoTen());
        dto.setEmail(nd.getEmail());
        dto.setSoDienThoai(nd.getSoDienThoai());
        dto.setDiaChi(nd.getDiaChi());
        dto.setMaNhanSu(hs.getMaNhanSu());
        dto.setChucVu(hs.getChucVu());
        dto.setCaLam(hs.getCaLam());
        dto.setChuyenMon(hs.getChuyenMon());
        dto.setGhiChu(hs.getGhiChu());
        return dto;
    }

    public String generateMaNhanSu() {
        Integer maxId = hoSoNhanVienRepository.findMaxMaNhanSuId();
        int nextId = (maxId != null ? maxId : 0) + 1;
        return String.format("NV-%03d", nextId);
    }

    public void save(NhanVienFormDto dto) {
        NguoiDung nd;
        HoSoNhanVien hs;

        if (dto.getMaNhanVien() == null) {
            // Kiểm tra trùng email
            if (nguoiDungRepository.existsByEmail(dto.getEmail())) {
                throw new IllegalArgumentException("Email đã được sử dụng!");
            }
            nd = new NguoiDung();
            nd.setVaiTro("NHÂN VIÊN");
            nd.setMatKhauHash(passwordEncoder.encode("123456")); 
            hs = new HoSoNhanVien();
            hs.setMaNhanSu(generateMaNhanSu());
        } else {
            hs = hoSoNhanVienRepository.findById(dto.getMaNhanVien()).orElseThrow();
            nd = hs.getNguoiDung();
            // Kiểm tra trùng email nhưng email thuộc user khác
            nguoiDungRepository.findByEmail(dto.getEmail()).ifPresent(existingUser -> {
                if (!existingUser.getMaNguoiDung().equals(nd.getMaNguoiDung())) {
                    throw new IllegalArgumentException("Email đã thuộc về hồ sơ khác!");
                }
            });
        }

        // 1. Lưu gốc NguoiDung
        nd.setHoTen(dto.getHoTen());
        nd.setEmail(dto.getEmail());
        nd.setSoDienThoai(dto.getSoDienThoai());
        nd.setDiaChi(dto.getDiaChi());
        nguoiDungRepository.save(nd);

        // 2. Lưu mở rộng HoSoNhanVien
        hs.setNguoiDung(nd);
        hs.setChucVu(dto.getChucVu());
        hs.setCaLam(dto.getCaLam());
        hs.setChuyenMon(dto.getChuyenMon());
        hs.setGhiChu(dto.getGhiChu());
        hoSoNhanVienRepository.save(hs);
    }
    
    public void delete(Integer id) {
        hoSoNhanVienRepository.deleteById(id);
        nguoiDungRepository.deleteById(id);
    }
}
