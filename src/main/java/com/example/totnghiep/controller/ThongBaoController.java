package com.example.totnghiep.controller;

import com.example.totnghiep.entity.ThongBao;
import com.example.totnghiep.repository.ThongBaoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/thongbao")
@RequiredArgsConstructor
public class ThongBaoController {

    private final ThongBaoRepository thongBaoRepository;

    @GetMapping("/doc/{id}")
    public String markAsRead(@PathVariable Integer id) {
        ThongBao tb = thongBaoRepository.findById(id).orElse(null);
        if (tb != null) {
            tb.setDaDoc(true);
            thongBaoRepository.save(tb);
            if (tb.getDuongDan() != null && !tb.getDuongDan().isBlank()) {
                return "redirect:" + tb.getDuongDan();
            }
        }
        return "redirect:/"; // Fallback URL
    }
}
