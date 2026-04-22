package com.example.totnghiep.controller;

import com.example.totnghiep.dto.BaoHongFormDto;
import com.example.totnghiep.dto.ThietBiFormDto;
import com.example.totnghiep.entity.NguoiDung;
import com.example.totnghiep.entity.ThietBi;
import com.example.totnghiep.repository.*;
import com.example.totnghiep.service.ThietBiService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/thietbi")
@RequiredArgsConstructor
public class ThietBiController {

    private final ThietBiService       thietBiService;
    private final DanhMucRepository    danhMucRepository;
    private final KhuVucRepository     khuVucRepository;
    private final NhaCungCapRepository nhaCungCapRepository;
    private final NguoiDungRepository  nguoiDungRepository;

    // ── DANH SÁCH ─────────────────────────────────────────────────────
    @GetMapping
    public String list(@RequestParam(required = false) String trangThai,
                       @RequestParam(required = false) Integer maKhuVuc,
                       @RequestParam(required = false) String tenThietBi,
                       Model model) {
        if (trangThai   != null && trangThai.isBlank())   trangThai   = null;
        if (tenThietBi  != null && tenThietBi.isBlank())  tenThietBi  = null;

        model.addAttribute("dsThietBi",      thietBiService.findAll(trangThai, maKhuVuc, tenThietBi));
        model.addAttribute("dsKhuVuc",        khuVucRepository.findAll());
        model.addAttribute("filterTrangThai", trangThai);
        model.addAttribute("filterKhuVuc",    maKhuVuc);
        model.addAttribute("filterTen",       tenThietBi);
        return "thietbi/list";
    }

    // ── THÊM ──────────────────────────────────────────────────────────
    @PreAuthorize("hasRole('CHU')")
    @GetMapping("/them")
    public String themForm(Model model) {
        ThietBiFormDto dto = new ThietBiFormDto();
        dto.setMaCode(thietBiService.generateMaCode());   // ← gợi ý mã tự động
        model.addAttribute("dto",        dto);
        model.addAttribute("dsDanhMuc",  danhMucRepository.findAll());
        model.addAttribute("dsKhuVuc",   khuVucRepository.findAll());
        model.addAttribute("dsNcc",      nhaCungCapRepository.findByDangHoatDongTrue());
        model.addAttribute("isEdit",     false);
        return "thietbi/form";
    }

    @PreAuthorize("hasRole('CHU')")
    @PostMapping("/them")
    public String them(@Valid @ModelAttribute("dto") ThietBiFormDto dto,
                       BindingResult br,
                       RedirectAttributes ra,
                       Model model) {
        if (br.hasErrors()) {
            model.addAttribute("dsDanhMuc", danhMucRepository.findAll());
            model.addAttribute("dsKhuVuc",  khuVucRepository.findAll());
            model.addAttribute("dsNcc",     nhaCungCapRepository.findByDangHoatDongTrue());
            model.addAttribute("isEdit",    false);
            return "thietbi/form";
        }
        try {
            ThietBi saved = thietBiService.save(dto);
            ra.addFlashAttribute("success", "Đã thêm thiết bị: " + saved.getTenThietBi());
        } catch (DataIntegrityViolationException e) {
            model.addAttribute("error", "Mã thiết bị đã tồn tại. Vui lòng dùng mã khác.");
            model.addAttribute("dsDanhMuc", danhMucRepository.findAll());
            model.addAttribute("dsKhuVuc",  khuVucRepository.findAll());
            model.addAttribute("dsNcc",     nhaCungCapRepository.findByDangHoatDongTrue());
            model.addAttribute("isEdit",    false);
            return "thietbi/form";
        }
        return "redirect:/thietbi";
    }

    // ── SỬA ───────────────────────────────────────────────────────────
    @PreAuthorize("hasRole('CHU')")
    @GetMapping("/sua/{id}")
    public String suaForm(@PathVariable Integer id, Model model) {
        ThietBi tb  = thietBiService.findById(id);
        ThietBiFormDto dto = new ThietBiFormDto();
        // Map entity → DTO
        dto.setMaCode(tb.getMaCode());
        dto.setMaTaiSan(tb.getMaTaiSan());
        dto.setTenThietBi(tb.getTenThietBi());
        dto.setMaDanhMuc(tb.getDanhMuc() != null ? tb.getDanhMuc().getMaDanhMuc() : null);
        dto.setMaKhuVuc(tb.getKhuVuc()   != null ? tb.getKhuVuc().getMaKhuVuc()   : null);
        dto.setMaNcc(tb.getNhaCungCap()  != null ? tb.getNhaCungCap().getMaNcc()  : null);
        dto.setThuongHieu(tb.getThuongHieu());
        dto.setSoModel(tb.getSoModel());
        dto.setSoSerie(tb.getSoSerie());
        dto.setSoLuong(tb.getSoLuong());
        dto.setNgayMua(tb.getNgayMua());
        dto.setGiaMua(tb.getGiaMua());
        dto.setTuoiThoNam(tb.getTuoiThoNam());
        dto.setGiaTriConLai(tb.getGiaTriConLai());
        dto.setNgayBatDauBh(tb.getNgayBatDauBh());
        dto.setNgayHetHanBh(tb.getNgayHetHanBh());
        dto.setNhaCungCapBh(tb.getNhaCungCapBh());
        dto.setTrangThai(tb.getTrangThai());
        dto.setCapDoUuTien(tb.getCapDoUuTien());
        dto.setGhiChu(tb.getGhiChu());

        model.addAttribute("dto",       dto);
        model.addAttribute("maThietBi", id);
        model.addAttribute("dsDanhMuc", danhMucRepository.findAll());
        model.addAttribute("dsKhuVuc",  khuVucRepository.findAll());
        model.addAttribute("dsNcc",     nhaCungCapRepository.findByDangHoatDongTrue());
        model.addAttribute("isEdit",    true);
        return "thietbi/form";
    }

    @PreAuthorize("hasRole('CHU')")
    @PostMapping("/sua/{id}")
    public String sua(@PathVariable Integer id,
                      @Valid @ModelAttribute("dto") ThietBiFormDto dto,
                      BindingResult br,
                      RedirectAttributes ra,
                      Model model) {
        if (br.hasErrors()) {
            model.addAttribute("maThietBi", id);
            model.addAttribute("dsDanhMuc", danhMucRepository.findAll());
            model.addAttribute("dsKhuVuc",  khuVucRepository.findAll());
            model.addAttribute("dsNcc",     nhaCungCapRepository.findByDangHoatDongTrue());
            model.addAttribute("isEdit",    true);
            return "thietbi/form";
        }
        thietBiService.update(id, dto);
        ra.addFlashAttribute("success", "Đã cập nhật thiết bị thành công!");
        return "redirect:/thietbi";
    }

    // ── XÓA ───────────────────────────────────────────────────────────
    @PreAuthorize("hasRole('CHU')")
    @PostMapping("/xoa/{id}")
    public String xoa(@PathVariable Integer id, RedirectAttributes ra) {
        try {
            thietBiService.delete(id);
            ra.addFlashAttribute("success", "Đã xoá thiết bị thành công!");
        } catch (DataIntegrityViolationException e) {
            ra.addFlashAttribute("error", "Không thể xoá vì thiết bị đang có dữ liệu liên quan (báo hỏng, lịch sử...).");
        }
        return "redirect:/thietbi";
    }

    // ── HELPER LẤY CURRENT USER ─────────────────────────────────────
    private NguoiDung getCurrentUser(org.springframework.security.core.Authentication auth) {
        if (auth == null) return null;
        String email = null;
        if (auth.getPrincipal() instanceof com.example.totnghiep.service.CustomOAuth2User ou) {
            email = ou.getName();
        } else if (auth.getPrincipal() instanceof org.springframework.security.core.userdetails.UserDetails ud) {
            email = ud.getUsername();
        }
        if (email != null) {
            return nguoiDungRepository.findByEmail(email).orElse(null);
        }
        return null;
    }

    // ── BÁO HỎNG ──────────────────────────────────────────────────────
    @GetMapping("/baohong/{id}")
    public String baohongForm(@PathVariable Integer id, Model model, org.springframework.security.core.Authentication auth) {
        ThietBi th = thietBiService.findById(id);

        // TB-31: Kiểm tra quyền cập nhật theo phân công khu vực
        if (auth != null && auth.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_NHAN_VIEN"))) {
            NguoiDung nd = getCurrentUser(auth);
            if (nd != null) {
                if (th.getKhuVuc() == null || !nd.getMaNguoiDung().equals(th.getKhuVuc().getNguoiPhuTrach())) {
                    throw new org.springframework.security.access.AccessDeniedException("Bạn không phụ trách khu vực của thiết bị này!");
                }
            }
        }

        BaoHongFormDto dto = new BaoHongFormDto();
        dto.setMaThietBi(id);                          // ← phải set, nếu không hidden input gửi null
        model.addAttribute("thietBi", th);
        model.addAttribute("dto", dto);
        return "thietbi/baohong-form";
    }

    @PostMapping("/baohong")
    public String baohong(@Valid @ModelAttribute("dto") BaoHongFormDto dto,
                          BindingResult br,
                          org.springframework.security.core.Authentication auth,
                          RedirectAttributes ra,
                          Model model) {
        ThietBi th = thietBiService.findById(dto.getMaThietBi());

        if (br.hasErrors()) {
            model.addAttribute("thietBi", th);
            return "thietbi/baohong-form";
        }

        // TB-31: Kiểm tra quyền chặn Post bừa bãi
        NguoiDung currentUser = getCurrentUser(auth);
        if (auth != null && auth.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_NHAN_VIEN"))) {
            if (currentUser != null && (th.getKhuVuc() == null || !currentUser.getMaNguoiDung().equals(th.getKhuVuc().getNguoiPhuTrach()))) {
                throw new org.springframework.security.access.AccessDeniedException("Bạn không phụ trách khu vực của thiết bị này!");
            }
        }

        Integer nguoiBao = (currentUser != null) ? currentUser.getMaNguoiDung() : null;
        thietBiService.baohong(dto, nguoiBao);
        ra.addFlashAttribute("success", "Đã gửi báo hỏng / cập nhật trạng thái thành công!");
        return "redirect:/thietbi";
    }

    // ── TB-19: Hội viên báo hỏng (form đơn giản) ─────────────────────
    @GetMapping("/baohong-hoivien/{id}")

    public String baohongHoiVienForm(@PathVariable Integer id, Model model) {
        ThietBi th = thietBiService.findById(id);
        BaoHongFormDto dto = new BaoHongFormDto();
        dto.setMaThietBi(id);
        model.addAttribute("thietBi", th);
        model.addAttribute("dto", dto);
        return "thietbi/baohong-hoivien-form";
    }

    @PostMapping("/baohong-hoivien")
    public String baohongHoiVien(@Valid @ModelAttribute("dto") BaoHongFormDto dto,
                                 BindingResult br,
                                 org.springframework.security.core.Authentication auth,
                                 RedirectAttributes ra,
                                 Model model) {
        ThietBi th = thietBiService.findById(dto.getMaThietBi());
        if (br.hasErrors()) {
            model.addAttribute("thietBi", th);
            return "thietbi/baohong-hoivien-form";
        }
        // Hội viên chỉ có thể báo "Hỏng" — không tự chọn trạng thái
        dto.setMucDo("Hỏng");
        NguoiDung currentUser = getCurrentUser(auth);
        Integer nguoiBao = (currentUser != null) ? currentUser.getMaNguoiDung() : null;
        thietBiService.baohong(dto, nguoiBao);
        ra.addFlashAttribute("success", "Đã gửi báo hỏng! Ban quản lý sẽ xử lý sớm nhất có thể.");
        return "redirect:/thietbi";
    }

    // ── TB-30: Xem báo hỏng do mình gửi ──────────────────────────────
    @GetMapping("/bao-cua-toi")
    public String baoCuaToi(org.springframework.security.core.Authentication auth, Model model) {
        NguoiDung currentUser = getCurrentUser(auth);
        if (currentUser == null) return "redirect:/login";

        model.addAttribute("dsBaoHong",
            thietBiService.getBaoHongCuaNguoi(currentUser.getMaNguoiDung()));
        return "thietbi/baohong-cua-toi";
    }
}

