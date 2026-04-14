package com.example.totnghiep.controller;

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

    private final ThietBiService  thietBiService;
    private final KhuVucRepository khuVucRepository;

    @GetMapping({"", "/"})
    public String dashboard(Authentication authentication, Model model) {
        if (authentication == null) return "redirect:/login";

        // Thống kê
        model.addAttribute("tongThietBi",       thietBiService.tongThietBi());
        model.addAttribute("thietBiHoatDong",   thietBiService.thietBiHoatDong());
        model.addAttribute("thietBiCanChuY",     thietBiService.thietBiCanChuY());
        model.addAttribute("baoHongChuaXuLy",   thietBiService.baoHongChuaXuLy());

        // Danh sách cần xử lý
        model.addAttribute("dsCanChuY",   thietBiService.getThietBiCanChuY());
        model.addAttribute("dsBaoHong",   thietBiService.getBaoHongGanDay());

        return "dashboard";
    }
}
