package com.example.totnghiep.controller;

import com.example.totnghiep.entity.NguoiDung;
import com.example.totnghiep.repository.NguoiDungRepository;
import com.example.totnghiep.repository.KhuVucRepository;
import com.example.totnghiep.service.ThietBiService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/dashboard")
@RequiredArgsConstructor
public class DashboardController {

    private final ThietBiService    thietBiService;
    private final KhuVucRepository  khuVucRepository;
    private final NguoiDungRepository nguoiDungRepository;

    @GetMapping({"", "/"})
    public String dashboard(Authentication authentication, Model model) {
        if (authentication == null) return "redirect:/login";

        // Hội viên → trang riêng, không dùng admin dashboard
        boolean isHoiVien = authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_HOI_VIEN"));
        if (isHoiVien) {
            return "redirect:/dashboard/hoivien";
        }

        // CHỦ & NHÂN VIÊN → admin dashboard như cũ
        model.addAttribute("tongThietBi",     thietBiService.tongThietBi());
        model.addAttribute("thietBiHoatDong", thietBiService.thietBiHoatDong());
        model.addAttribute("thietBiCanChuY",  thietBiService.thietBiCanChuY());
        model.addAttribute("baoHongChuaXuLy", thietBiService.baoHongChuaXuLy());
        model.addAttribute("dsCanChuY",        thietBiService.getThietBiCanChuY());
        model.addAttribute("dsBaoHong",        thietBiService.getBaoHongGanDay());
        return "dashboard";
    }

    /** Trang chủ dành riêng cho Hội viên */
    @GetMapping("/hoivien")
    public String hoiVienHome(Authentication authentication, Model model) {
        if (authentication == null) return "redirect:/login";

        // Lấy thông tin người dùng hiện tại để hiển thị greeting
        String email = null;
        if (authentication.getPrincipal() instanceof com.example.totnghiep.service.CustomOAuth2User ou) {
            email = ou.getName();
        } else if (authentication.getPrincipal() instanceof org.springframework.security.core.userdetails.UserDetails ud) {
            email = ud.getUsername();
        }
        if (email != null) {
            nguoiDungRepository.findByEmail(email).ifPresent(nd ->
                model.addAttribute("currentUserInfo", nd)
            );
        }

        // Dữ liệu cho trang hội viên
        model.addAttribute("dsThietBi", thietBiService.findAll(null, null, null));
        model.addAttribute("tongThietBi",     thietBiService.tongThietBi());
        model.addAttribute("thietBiHoatDong", thietBiService.thietBiHoatDong());
        model.addAttribute("thietBiCanChuY",  thietBiService.thietBiCanChuY());
        return "hoivien/home";
    }
}

