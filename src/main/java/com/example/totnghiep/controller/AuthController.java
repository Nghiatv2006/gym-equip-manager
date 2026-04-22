package com.example.totnghiep.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequiredArgsConstructor
public class AuthController {

    // ── Trang đăng nhập ─────────────────────────────────────────────────────
    @GetMapping("/login")
    public String loginPage(@RequestParam(required = false) String error,
                            @RequestParam(required = false) String logout,
                            @RequestParam(required = false) String oauth2error,
                            Model model) {

        if (error != null) {
            model.addAttribute("error", "Email hoặc mật khẩu không chính xác!");
        }
        if ("not_registered".equals(oauth2error)) {
            model.addAttribute("error",
                "Tài khoản Google của bạn chưa được cấp quyền truy cập. " +
                "Vui lòng liên hệ quản trị viên để được thêm vào hệ thống.");
        }
        if ("disabled".equals(oauth2error)) {
            model.addAttribute("error",
                "Tài khoản của bạn đã bị vô hiệu hoá. Vui lòng liên hệ quản trị viên.");
        }
        if (logout != null) {
            model.addAttribute("success", "Bạn đã đăng xuất thành công.");
        }
        return "auth/login";
    }
}
