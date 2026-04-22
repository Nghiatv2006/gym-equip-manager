package com.example.totnghiep.service;

import com.example.totnghiep.dto.BaoHongFormDto;
import com.example.totnghiep.dto.ThietBiFormDto;
import com.example.totnghiep.entity.*;
import com.example.totnghiep.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.NoSuchElementException;

@Service
@RequiredArgsConstructor
@Transactional
public class ThietBiService {

    private final ThietBiRepository     thietBiRepository;
    private final DanhMucRepository     danhMucRepository;
    private final KhuVucRepository      khuVucRepository;
    private final NhaCungCapRepository  nhaCungCapRepository;
    private final BaoHongRepository     baoHongRepository;
    private final ThongBaoRepository    thongBaoRepository;
    private final NguoiDungRepository   nguoiDungRepository;
    private final LogService            logService;

    // ... code existing below ...

    @Transactional(readOnly = true)
    public long tongThietBi() { return thietBiRepository.count(); }

    @Transactional(readOnly = true)
    public long thietBiHoatDong() { return thietBiRepository.countByTrangThai("Hoạt động"); }

    @Transactional(readOnly = true)
    public long thietBiCanChuY() {
        return thietBiRepository.countByTrangThaiIn(List.of("Hỏng", "Đang sửa"));
    }

    @Transactional(readOnly = true)
    public long baoHongChuaXuLy() {
        return baoHongRepository.countByTrangThaiNotIn(List.of("Đã giải quyết", "Đã đóng"));
    }

    @Transactional(readOnly = true)
    public List<ThietBi> getThietBiCanChuY() {
        return thietBiRepository.findCanChuY(
                List.of("Hỏng", "Đang sửa"),
                PageRequest.of(0, 10));
    }

    @Transactional(readOnly = true)
    public List<BaoHong> getBaoHongGanDay() {
        return baoHongRepository.findGanDay(PageRequest.of(0, 5));
    }

    /** TB-30: Danh sách báo hỏng mà một người dùng đã gửi */
    @Transactional(readOnly = true)
    public List<BaoHong> getBaoHongCuaNguoi(Integer nguoiBao) {
        return baoHongRepository.findByNguoiBaoOrderByThoiGianBaoDesc(nguoiBao);
    }

    // ── CRUD THIẾT BỊ ─────────────────────────────────────────────────

    @Transactional(readOnly = true)
    public List<ThietBi> findAll(String trangThai, Integer maKhuVuc, String tenThietBi) {
        String tenPattern = (tenThietBi != null && !tenThietBi.isBlank())
                ? "%" + tenThietBi.trim() + "%" : null;
        return thietBiRepository.findWithFilters(trangThai, maKhuVuc, tenPattern);
    }

    @Transactional(readOnly = true)
    public ThietBi findById(Integer id) {
        return thietBiRepository.findByIdFetch(id)
                .orElseThrow(() -> new NoSuchElementException("Không tìm thấy thiết bị ID=" + id));
    }

    public ThietBi save(ThietBiFormDto dto) {
        // Nếu không nhập mã thiết bị thì tự sinh
        if (dto.getMaCode() == null || dto.getMaCode().isBlank()) {
            dto.setMaCode(generateMaCode());
        }
        
        // Tự động gán Mã tài sản từ Mã thiết bị (TB-001 -> TS-001)
        if (dto.getMaTaiSan() == null || dto.getMaTaiSan().isBlank()) {
            dto.setMaTaiSan(dto.getMaCode().replace("TB-", "TS-"));
        }
        
        ThietBi tb = new ThietBi();
        mapDtoToEntity(dto, tb);
        return thietBiRepository.save(tb);
    }

    /** Sinh mã code kiểu TB-001 dựa theo max ID hiện có */
    public String generateMaCode() {
        int nextId = thietBiRepository.findMaxId() + 1;
        return String.format("TB-%03d", nextId);
    }

    public ThietBi update(Integer id, ThietBiFormDto dto) {
        ThietBi tb = findById(id);
        mapDtoToEntity(dto, tb);
        return thietBiRepository.save(tb);
    }

    public void delete(Integer id) {
        thietBiRepository.deleteById(id);
    }

    // ── BÁO HỎNG ──────────────────────────────────────────────────────

    public BaoHong baohong(BaoHongFormDto dto, Integer nguoiBao) {
        ThietBi thietBi = findById(dto.getMaThietBi());

        BaoHong bh = BaoHong.builder()
                .thietBi(thietBi)
                .nguoiBao(nguoiBao)
                .mucDo(dto.getMucDo()) // Đã xoá Constraint trong DB, có thể lưu thẳng Hoạt động/Hỏng...
                .moTa(dto.getMoTa())
                .soTienDuKien(dto.getSoTienDuKien())
                .build();

        // Tự cập nhật trạng thái thiết bị sang trạng thái mới chọn (storing new status in mucDo from UI)
        if (dto.getMucDo() != null && !dto.getMucDo().isBlank()) {
            thietBi.setTrangThai(dto.getMucDo());
            thietBiRepository.save(thietBi);
        }

        BaoHong savedBh = baoHongRepository.save(bh);

        // TB-08, TB-20, TB-32: Gửi thông báo tự động
        boolean isSuaXong = "Hoạt động".equals(dto.getMucDo());
        String loaiTb = isSuaXong ? "Chung" : "Báo hỏng";
        
        String msgChu = isSuaXong 
                ? String.format("✅ Máy %s (%s) ĐÃ SỬA XONG và trở lại Hoạt động. (Ghi chú: %s)", thietBi.getTenThietBi(), thietBi.getMaCode(), dto.getMoTa())
                : String.format("⚠️ CẢNH BÁO: Máy %s (%s) bị chuyển sang mức: %s. Lý do: %s", thietBi.getTenThietBi(), thietBi.getMaCode(), dto.getMucDo(), dto.getMoTa());
                
        // 1. Gửi cho Chủ phòng (Luôn gửi để báo cáo, trừ khi chính Chủ report)
        nguoiDungRepository.findByVaiTro("CHỦ").forEach(chu -> {
            if (!chu.getMaNguoiDung().equals(nguoiBao)) {
                ThongBao tbChu = new ThongBao();
                tbChu.setNguoiNhan(chu);
                tbChu.setLoaiThongBao(loaiTb);
                tbChu.setNoiDung(msgChu);
                tbChu.setDuongDan("/thietbi");
                thongBaoRepository.save(tbChu);
            }
        });

        // 2. Gửi cho Nhân viên phụ trách (nếu có và không tự report)
        if (thietBi.getKhuVuc() != null && thietBi.getKhuVuc().getNguoiPhuTrach() != null) {
            Integer nguoiPhuTrachId = thietBi.getKhuVuc().getNguoiPhuTrach();
            if (!nguoiPhuTrachId.equals(nguoiBao)) {
                nguoiDungRepository.findById(nguoiPhuTrachId).ifPresent(nv -> {
                    String msgNv = isSuaXong
                            ? String.format("✅ KHU %s: Máy %s (%s) đã được bảo trì xong và trở lại Hoạt động.", thietBi.getKhuVuc().getTenKhuVuc(), thietBi.getTenThietBi(), thietBi.getMaCode())
                            : String.format("⚠️ KHU %s: Máy %s (%s) vừa bị chuyển trạng thái thành: %s.", thietBi.getKhuVuc().getTenKhuVuc(), thietBi.getTenThietBi(), thietBi.getMaCode(), dto.getMucDo());
                            
                    ThongBao tbNv = new ThongBao();
                    tbNv.setNguoiNhan(nv);
                    tbNv.setLoaiThongBao(loaiTb);
                    tbNv.setNoiDung(msgNv);
                    tbNv.setDuongDan("/thietbi");
                    thongBaoRepository.save(tbNv);
                });
            }
        }

        // GHI LOG THAO TÁC (TB-22)
        logService.ghiLog(
                isSuaXong ? "BẢO TRÌ" : "BÁO HỎNG",
                String.format("Thay đổi thiết bị '%s' (%s) thành trạng thái '%s'. Ghi chú: %s",
                        thietBi.getTenThietBi(), thietBi.getMaCode(), dto.getMucDo(), dto.getMoTa()),
                "ThietBi",
                thietBi.getMaThietBi()
        );

        return savedBh;
    }

    // ── HELPER ────────────────────────────────────────────────────────

    private void mapDtoToEntity(ThietBiFormDto dto, ThietBi tb) {
        tb.setMaCode(dto.getMaCode());
        tb.setMaTaiSan(dto.getMaTaiSan());
        tb.setTenThietBi(dto.getTenThietBi());
        tb.setThuongHieu(dto.getThuongHieu());
        tb.setSoModel(dto.getSoModel());
        tb.setSoSerie(dto.getSoSerie());
        tb.setSoLuong(dto.getSoLuong() != null ? dto.getSoLuong() : 1);
        tb.setNgayMua(dto.getNgayMua());
        tb.setGiaMua(dto.getGiaMua());
        tb.setTuoiThoNam(dto.getTuoiThoNam() != null ? dto.getTuoiThoNam() : 5);
        tb.setGiaTriConLai(dto.getGiaTriConLai());
        tb.setNgayBatDauBh(dto.getNgayBatDauBh());
        tb.setNgayHetHanBh(dto.getNgayHetHanBh());
        tb.setNhaCungCapBh(dto.getNhaCungCapBh());
        tb.setTrangThai(dto.getTrangThai() != null ? dto.getTrangThai() : "Hoạt động");
        tb.setCapDoUuTien(dto.getCapDoUuTien() != null ? dto.getCapDoUuTien() : 2);
        tb.setGhiChu(dto.getGhiChu());

        if (dto.getMaDanhMuc() != null) {
            danhMucRepository.findById(dto.getMaDanhMuc()).ifPresent(tb::setDanhMuc);
        } else {
            tb.setDanhMuc(null);
        }
        if (dto.getMaKhuVuc() != null) {
            khuVucRepository.findById(dto.getMaKhuVuc()).ifPresent(tb::setKhuVuc);
        } else {
            tb.setKhuVuc(null);
        }
        if (dto.getMaNcc() != null) {
            nhaCungCapRepository.findById(dto.getMaNcc()).ifPresent(tb::setNhaCungCap);
        } else {
            tb.setNhaCungCap(null);
        }
    }
}
