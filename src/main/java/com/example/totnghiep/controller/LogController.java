package com.example.totnghiep.controller;

import com.example.totnghiep.repository.LichSuThaoTacRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/nhatky")
@RequiredArgsConstructor
@PreAuthorize("hasRole('CHU')")
public class LogController {

    private final LichSuThaoTacRepository lichSuThaoTacRepository;

    @GetMapping
    public String list(Model model) {
        model.addAttribute("dsNhatKy", lichSuThaoTacRepository.findAll(Sort.by(Sort.Direction.DESC, "thoiGian")));
        model.addAttribute("activePage", "nhatky");
        return "nhatky/list";
    }
}
