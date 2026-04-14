package com.example.totnghiep.controller;

import com.example.totnghiep.entity.KhuVuc;
import com.example.totnghiep.repository.KhuVucRepository;
import com.example.totnghiep.repository.ThietBiRepository;
import com.example.totnghiep.repository.NguoiDungRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/khuvuc")
@RequiredArgsConstructor
@PreAuthorize("hasRole('CHU')")
public class KhuVucController {
    
    private final KhuVucRepository khuVucRepository;
    private final ThietBiRepository thietBiRepository;
    private final NguoiDungRepository nguoiDungRepository;

    @GetMapping
    public String list(Model model) {
        List<KhuVuc> dsKhuVuc = khuVucRepository.findAll();
        Map<Integer, Long> countMap = new HashMap<>();
        for (KhuVuc kv : dsKhuVuc) {
            countMap.put(kv.getMaKhuVuc(), thietBiRepository.countByKhuVuc_MaKhuVuc(kv.getMaKhuVuc()));
        }

        model.addAttribute("dsKhuVuc", dsKhuVuc);
        model.addAttribute("countMap", countMap);
        model.addAttribute("activePage", "khuvuc");
        return "khuvuc/list";
    }

    @GetMapping("/them")
    public String themForm(Model model) {
        model.addAttribute("khuVuc", new KhuVuc());
        model.addAttribute("dsNhanVien", nguoiDungRepository.findByVaiTro("NHÂN VIÊN"));
        model.addAttribute("activePage", "khuvuc");
        return "khuvuc/form";
    }

    @PostMapping("/them")
    public String them(KhuVuc khuVuc, RedirectAttributes ra) {
        khuVucRepository.save(khuVuc);
        ra.addFlashAttribute("success", "Đã thêm khu vực: " + khuVuc.getTenKhuVuc());
        return "redirect:/khuvuc";
    }

    @GetMapping("/sua/{id}")
    public String suaForm(@PathVariable Integer id, Model model) {
        model.addAttribute("khuVuc", khuVucRepository.findById(id).orElseThrow());
        model.addAttribute("dsNhanVien", nguoiDungRepository.findByVaiTro("NHÂN VIÊN"));
        model.addAttribute("activePage", "khuvuc");
        return "khuvuc/form";
    }

    @PostMapping("/sua/{id}")
    public String sua(@PathVariable Integer id, KhuVuc khuVuc, RedirectAttributes ra) {
        KhuVuc curr = khuVucRepository.findById(id).orElseThrow();
        curr.setTenKhuVuc(khuVuc.getTenKhuVuc());
        curr.setTang(khuVuc.getTang());
        curr.setDienTichM2(khuVuc.getDienTichM2());
        curr.setSucChua(khuVuc.getSucChua());
        curr.setNguoiPhuTrach(khuVuc.getNguoiPhuTrach()); // Update người phụ trách
        curr.setMoTa(khuVuc.getMoTa());
        khuVucRepository.save(curr);
        ra.addFlashAttribute("success", "Đã cập nhật khu vực thành công!");
        return "redirect:/khuvuc";
    }

    @PostMapping("/xoa/{id}")
    public String xoa(@PathVariable Integer id, RedirectAttributes ra) {
        // Validation: Cấm xoá nếu đang có thiết bị nằm trong khu vực này
        if (thietBiRepository.existsByKhuVuc_MaKhuVuc(id)) {
            ra.addFlashAttribute("error", "Không thể xoá! Đang có máy móc/thiết bị nằm trong khu vực này.");
            return "redirect:/khuvuc";
        }

        try {
            khuVucRepository.deleteById(id);
            ra.addFlashAttribute("success", "Đã xoá khu vực thành công.");
        } catch (Exception e) {
            ra.addFlashAttribute("error", "Không thể xoá do bị ràng buộc dữ liệu khác.");
        }
        return "redirect:/khuvuc";
    }
}
