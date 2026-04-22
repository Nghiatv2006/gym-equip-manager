package com.example.totnghiep.controller;

import com.example.totnghiep.dto.NhanVienFormDto;
import com.example.totnghiep.service.NhanVienService;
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
@RequestMapping("/nhanvien")
@RequiredArgsConstructor
@PreAuthorize("hasRole('CHU')")
public class NhanVienController {

    private final NhanVienService nhanVienService;

    @GetMapping
    public String list(@RequestParam(required = false, defaultValue = "") String keyword,
                       @RequestParam(required = false, defaultValue = "") String caLam,
                       @RequestParam(required = false, defaultValue = "") String chucVu,
                       Model model) {
        
        model.addAttribute("dsNhanVien", nhanVienService.search(keyword, caLam, chucVu));
        model.addAttribute("activePage", "nhanvien");
        model.addAttribute("paramKeyword", keyword);
        model.addAttribute("paramCaLam", caLam);
        model.addAttribute("paramChucVu", chucVu);
        return "nhanvien/list";
    }

    @GetMapping("/them")
    public String themForm(Model model) {
        NhanVienFormDto dto = new NhanVienFormDto();
        dto.setMaNhanSu(nhanVienService.generateMaNhanSu());
        model.addAttribute("dto", dto);
        model.addAttribute("activePage", "nhanvien");
        return "nhanvien/form";
    }

    @PostMapping("/them")
    public String themPost(@Valid @ModelAttribute("dto") NhanVienFormDto dto,
                           BindingResult br,
                           RedirectAttributes ra,
                           Model model) {
        // Kiểm tra vai trò được chọn từ tab
        if (dto.getVaiTro() == null || dto.getVaiTro().isBlank()) {
            model.addAttribute("error", "Vui lòng chọn vai trò cho tài khoản này!");
            model.addAttribute("activePage", "nhanvien");
            return "nhanvien/form";
        }
        if (br.hasErrors()) {
            model.addAttribute("activePage", "nhanvien");
            return "nhanvien/form";
        }
        try {
            nhanVienService.save(dto);
            String vaiTro = dto.getVaiTro();
            String label  = switch (vaiTro) {
                case "HỘI VIÊN" -> "hội viên";
                case "CHỦ"      -> "tài khoản quản lý";
                default         -> "nhân viên";
            };
            ra.addFlashAttribute("success", "Đã thêm " + label + " thành công!");
            return "redirect:/nhanvien";
        } catch (IllegalArgumentException ex) {
            model.addAttribute("error", ex.getMessage());
            model.addAttribute("activePage", "nhanvien");
            return "nhanvien/form";
        }
    }

    @GetMapping("/sua/{id}")
    public String suaForm(@PathVariable Integer id, Model model) {
        model.addAttribute("dto", nhanVienService.findDtoById(id));
        model.addAttribute("activePage", "nhanvien");
        model.addAttribute("isEdit", true);
        return "nhanvien/form";
    }

    @PostMapping("/sua/{id}")
    public String suaPost(@PathVariable Integer id,
                          @Valid @ModelAttribute("dto") NhanVienFormDto dto,
                          BindingResult br,
                          RedirectAttributes ra,
                          Model model) {
        if (br.hasErrors()) {
            model.addAttribute("activePage", "nhanvien");
            model.addAttribute("isEdit", true);
            return "nhanvien/form";
        }
        try {
            dto.setMaNhanVien(id);
            nhanVienService.save(dto);
            ra.addFlashAttribute("success", "Đã cập nhật nhân viên thành công!");
            return "redirect:/nhanvien";
        } catch (IllegalArgumentException ex) {
            model.addAttribute("error", ex.getMessage());
            model.addAttribute("activePage", "nhanvien");
            model.addAttribute("isEdit", true);
            return "nhanvien/form";
        }
    }

    @PostMapping("/xoa/{id}")
    public String xoa(@PathVariable Integer id, RedirectAttributes ra) {
        try {
            nhanVienService.delete(id);
            ra.addFlashAttribute("success", "Đã xóa nhân viên ra khỏi hệ thống.");
        } catch (DataIntegrityViolationException ex) {
            ra.addFlashAttribute("error", "Không thể xóa nhân viên do đang gắn với khu vực, phiếu bảo trì, v.v...");
        }
        return "redirect:/nhanvien";
    }

    // ── TB-33: Theo dõi hoạt động báo hỏng ───────────────────────────
    @GetMapping("/hoatdong")
    public String hoatDong(Model model) {
        model.addAttribute("dsHoatDong", nhanVienService.getHoatDong());
        model.addAttribute("activePage", "nhanvien");
        return "nhanvien/hoatdong";
    }

    // ── Danh sách Hội viên (tách trang riêng) ────────────────────────
    @GetMapping("/hoivien")
    public String hoiVienList(@RequestParam(required = false, defaultValue = "") String keyword,
                              Model model) {
        model.addAttribute("dsHoiVien", nhanVienService.searchHoiVien(keyword));
        model.addAttribute("activePage", "hoivien");
        model.addAttribute("paramKeyword", keyword);
        return "nhanvien/hoivien-list";
    }
}


