package com.example.totnghiep.service;

import com.example.totnghiep.dto.NhanVienFormDto;
import com.example.totnghiep.dto.NhanVienHoatDongDto;
import com.example.totnghiep.entity.HoSoNhanVien;
import com.example.totnghiep.entity.NguoiDung;
import com.example.totnghiep.repository.BaoHongRepository;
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

    private final NguoiDungRepository     nguoiDungRepository;
    private final HoSoNhanVienRepository  hoSoNhanVienRepository;
    private final BaoHongRepository       baoHongRepository;
    private final PasswordEncoder         passwordEncoder;

    private static final List<String> TRANG_THAI_XONG =
            List.of("\u0110ã giải quyết", "\u0110ã đóng");

    // ── Tìm kiếm nhân sự ───────────────────────────────────────────────────
    @Transactional(readOnly = true)
    public List<HoSoNhanVien> search(String keyword, String caLam, String chucVu) {
        return hoSoNhanVienRepository.searchNhanVien(keyword, caLam, chucVu);
    }

    /** Tìm kiếm Hội viên (lọc vai trò HỘI VIÊN, filter tên/mã nếu có keyword) */
    @Transactional(readOnly = true)
    public List<HoSoNhanVien> searchHoiVien(String keyword) {
        return hoSoNhanVienRepository
                .findByNguoiDung_VaiTroOrderByMaNhanVienDesc("HỘI VIÊN")
                .stream()
                .filter(hs -> keyword.isBlank()
                        || hs.getNguoiDung().getHoTen().toLowerCase().contains(keyword.toLowerCase())
                        || hs.getMaNhanSu().toLowerCase().contains(keyword.toLowerCase()))
                .toList();
    }

    // ── TB-33: Hoạt động báo hỏng theo nhân viên ──────────────────────────
    @Transactional(readOnly = true)
    public List<NhanVienHoatDongDto> getHoatDong() {
        return hoSoNhanVienRepository.findAll().stream()
                .map(hs -> {
                    Integer id = hs.getMaNhanVien();
                    long bao       = baoHongRepository.countByNguoiBao(id);
                    long phanCong  = baoHongRepository.countByNguoiPhanCong(id);
                    long daXong    = baoHongRepository
                            .countByNguoiPhanCongAndTrangThaiIn(id, TRANG_THAI_XONG);
                    return new NhanVienHoatDongDto(hs, bao, phanCong, daXong);
                })
                .toList();
    }

    // ── Load DTO để sửa ────────────────────────────────────────────────────
    @Transactional(readOnly = true)
    public NhanVienFormDto findDtoById(Integer id) {
        HoSoNhanVien hs = hoSoNhanVienRepository.findById(id).orElseThrow();
        NguoiDung    nd = hs.getNguoiDung();

        NhanVienFormDto dto = new NhanVienFormDto();
        dto.setMaNhanVien(hs.getMaNhanVien());
        dto.setHoTen(nd.getHoTen());
        dto.setEmail(nd.getEmail());
        dto.setSoDienThoai(nd.getSoDienThoai());
        dto.setDiaChi(nd.getDiaChi());
        dto.setVaiTro(nd.getVaiTro());
        dto.setMaNhanSu(hs.getMaNhanSu());
        dto.setChucVu(hs.getChucVu());
        dto.setCaLam(hs.getCaLam());
        dto.setChuyenMon(hs.getChuyenMon());
        dto.setGhiChu(hs.getGhiChu());
        // Nếu matKhauHash null → đây là tài khoản Google
        dto.setDungTaiKhoanGoogle(nd.getMatKhauHash() == null);
        return dto;
    }

    // ── Tự sinh mã nhân sự ────────────────────────────────────────────────
    public String generateMaNhanSu() {
        Integer maxId = hoSoNhanVienRepository.findMaxMaNhanSuId();
        int nextId = (maxId != null ? maxId : 0) + 1;
        return String.format("NV-%03d", nextId);
    }

    // ── Lưu (tạo mới + cập nhật) ──────────────────────────────────────────
    public void save(NhanVienFormDto dto) {
        NguoiDung    nd;
        HoSoNhanVien hs;

        if (dto.getMaNhanVien() == null) {
            // ── TẠO MỚI ──────────────────────────────────────────────────
            java.util.Optional<NguoiDung> existing = nguoiDungRepository.findByEmail(dto.getEmail());

            if (existing.isPresent()) {
                NguoiDung existingNd = existing.get();
                // Nếu NguoiDung đã có HoSoNhanVien → thực sự bị trùng, báo lỗi
                if (hoSoNhanVienRepository.existsById(existingNd.getMaNguoiDung())) {
                    throw new IllegalArgumentException("Email đã được sử dụng trong hệ thống!");
                }
                // NguoiDung có nhưng chưa có HoSo → tái sử dụng, chỉ tạo thêm HoSo
                nd = existingNd;
            } else {
                nd = new NguoiDung();
            }

            // Mật khẩu: Google account → null, còn lại → mặc định "123456"
            if (dto.isDungTaiKhoanGoogle()) {
                nd.setMatKhauHash(null);
            } else if (nd.getMatKhauHash() == null) {
                // Chỉ set mật khẩu nếu chưa có (không ghi đè Google account)
                nd.setMatKhauHash(passwordEncoder.encode("123456"));
            }

            hs = new HoSoNhanVien();
            hs.setMaNhanSu(generateMaNhanSu());

        } else {
            // ── CẬP NHẬT ─────────────────────────────────────────────────
            hs = hoSoNhanVienRepository.findById(dto.getMaNhanVien()).orElseThrow();
            nd = hs.getNguoiDung();

            // Kiểm tra trùng email với user khác
            nguoiDungRepository.findByEmail(dto.getEmail()).ifPresent(existing -> {
                if (!existing.getMaNguoiDung().equals(nd.getMaNguoiDung())) {
                    throw new IllegalArgumentException("Email đã thuộc về hồ sơ khác!");
                }
            });

            // Cập nhật loại đăng nhập nếu thay đổi
            if (dto.isDungTaiKhoanGoogle()) {
                nd.setMatKhauHash(null);
            } else if (nd.getMatKhauHash() == null) {
                // Chuyển từ Google → password: đặt mật khẩu mặc định
                nd.setMatKhauHash(passwordEncoder.encode("123456"));
            }
        }

        // ── Lưu NguoiDung ────────────────────────────────────────────────
        nd.setHoTen(dto.getHoTen());
        nd.setEmail(dto.getEmail());
        nd.setSoDienThoai(dto.getSoDienThoai());
        nd.setDiaChi(dto.getDiaChi());
        nd.setVaiTro(dto.getVaiTro() != null ? dto.getVaiTro() : "NHÂN VIÊN");
        nguoiDungRepository.save(nd);

        // ── Lưu HoSoNhanVien ─────────────────────────────────────────────
        // DB CHECK constraint: ca_lam chỉ chấp nhận NULL hoặc giá trị cụ thể,
        // KHÔNG chấp nhận chuỗi rỗng "" → phải convert "" → null
        hs.setNguoiDung(nd);
        hs.setChucVu(blankToNull(dto.getChucVu()));
        hs.setCaLam(blankToNull(dto.getCaLam()));
        hs.setChuyenMon(blankToNull(dto.getChuyenMon()));
        hs.setGhiChu(blankToNull(dto.getGhiChu()));
        hoSoNhanVienRepository.save(hs);
    }

    // ── Xóa ──────────────────────────────────────────────────────────────
    public void delete(Integer id) {
        hoSoNhanVienRepository.deleteById(id);
        nguoiDungRepository.deleteById(id);
    }

    // ── Utility: convert chuỗi rỗng thành null để tránh CHECK constraint ─
    private String blankToNull(String value) {
        return (value == null || value.isBlank()) ? null : value;
    }
}
