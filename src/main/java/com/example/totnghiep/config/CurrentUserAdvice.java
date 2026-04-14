package com.example.totnghiep.config;

import com.example.totnghiep.entity.NguoiDung;
import com.example.totnghiep.repository.NguoiDungRepository;
import com.example.totnghiep.repository.ThongBaoRepository;
import com.example.totnghiep.service.CustomOAuth2User;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

@ControllerAdvice
@RequiredArgsConstructor
public class CurrentUserAdvice {

    private final NguoiDungRepository nguoiDungRepository;
    private final ThongBaoRepository thongBaoRepository;

    /** Inject ${currentUser} vào mọi template để hiển thị tên, ảnh, vai trò */
    @ModelAttribute
    public void addGlobalAttributes(Authentication authentication, Model model) {
        if (authentication == null || !authentication.isAuthenticated()) return;

        String email = null;
        if (authentication.getPrincipal() instanceof CustomOAuth2User ou) {
            email = ou.getName();
        } else if (authentication.getPrincipal() instanceof UserDetails ud) {
            email = ud.getUsername();
        }

        if (email != null) {
            NguoiDung user = nguoiDungRepository.findByEmail(email).orElse(null);
            model.addAttribute("currentUser", user);

            if (user != null) {
                // TB-20 / TB-32: Inject thông báo cho chuông
                model.addAttribute("dsThongBaoMoi", thongBaoRepository.findByNguoiNhan_MaNguoiDungAndDaDocFalseOrderByTaoLucDesc(user.getMaNguoiDung()));
                model.addAttribute("soThongBaoMoi", thongBaoRepository.countByNguoiNhan_MaNguoiDungAndDaDocFalse(user.getMaNguoiDung()));
            }
        }
    }
}
