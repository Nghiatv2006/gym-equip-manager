package com.example.totnghiep.controller;

import com.example.totnghiep.dto.RegisterRequest;
import com.example.totnghiep.entity.NguoiDung;
import com.example.totnghiep.repository.NguoiDungRepository;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequiredArgsConstructor
public class AuthController {

    private final NguoiDungRepository nguoiDungRepository;
    private final PasswordEncoder      passwordEncoder;

    // ── Trang đăng nhập ─────────────────────────────────────────────────────
    @GetMapping("/login")
    public String loginPage(@RequestParam(required = false) String error,
                            @RequestParam(required = false) String logout,
                            Model model) {
        if (error != null) {
            model.addAttribute("error", "Email hoặc mật khẩu không chính xác!");
        }
        if (logout != null) {
            model.addAttribute("success", "Bạn đã đăng xuất thành công.");
        }
        return "auth/login";
    }

    // ── Trang đăng ký ───────────────────────────────────────────────────────
    @GetMapping("/register")
    public String registerPage(Model model) {
        model.addAttribute("registerRequest", new RegisterRequest());
        return "auth/register";
    }

    @PostMapping("/register")
    public String register(@Valid @ModelAttribute("registerRequest") RegisterRequest req,
                           BindingResult bindingResult,
                           RedirectAttributes redirectAttributes,
                           Model model) {

        // Lỗi validation (blank, size, v.v.)
        if (bindingResult.hasErrors()) {
            return "auth/register";
        }

        // Email đã tồn tại
        if (nguoiDungRepository.existsByEmail(req.getEmail())) {
            model.addAttribute("error", "Email này đã được sử dụng!");
            return "auth/register";
        }

        // Mật khẩu xác nhận không khớp
        if (!req.getMatKhau().equals(req.getXacNhanMatKhau())) {
            model.addAttribute("error", "Mật khẩu xác nhận không khớp!");
            return "auth/register";
        }

        // Tạo tài khoản mới — mặc định vai trò NHÂN VIÊN
        NguoiDung nguoiDung = NguoiDung.builder()
                .hoTen(req.getHoTen())
                .email(req.getEmail())
                .matKhauHash(passwordEncoder.encode(req.getMatKhau()))
                .soDienThoai(req.getSoDienThoai())
                .vaiTro("NHÂN VIÊN")
                .dangHoatDong(true)
                .build();

        nguoiDungRepository.save(nguoiDung);

        redirectAttributes.addFlashAttribute("success", "Đăng ký thành công! Vui lòng đăng nhập.");
        return "redirect:/login";
    }
}
