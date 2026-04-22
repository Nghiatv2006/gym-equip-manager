package com.example.totnghiep.service;

import com.example.totnghiep.entity.NguoiDung;
import com.example.totnghiep.repository.NguoiDungRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.oauth2.client.userinfo.DefaultOAuth2UserService;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserRequest;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Slf4j
@Service
@RequiredArgsConstructor
public class CustomOAuth2UserService extends DefaultOAuth2UserService {

    private final NguoiDungRepository nguoiDungRepository;

    @Override
    @Transactional
    public OAuth2User loadUser(OAuth2UserRequest request) throws OAuth2AuthenticationException {
        OAuth2User oAuth2User = super.loadUser(request);

        String email   = oAuth2User.getAttribute("email");
        String picture = oAuth2User.getAttribute("picture");

        log.info("[OAuth2] Đang xử lý login Google: email={}", email);

        // Chỉ cho phép những tài khoản đã được admin tạo sẵn trong hệ thống
        NguoiDung nguoiDung = nguoiDungRepository.findByEmail(email)
                .orElseThrow(() -> {
                    log.warn("[OAuth2] Từ chối truy cập – email chưa được cấp quyền: {}", email);
                    return new OAuth2AuthenticationException("google_account_not_registered");
                });

        if (Boolean.FALSE.equals(nguoiDung.getDangHoatDong())) {
            log.warn("[OAuth2] Tài khoản bị vô hiệu hoá: email={}", email);
            throw new OAuth2AuthenticationException("account_disabled");
        }

        // Cập nhật ảnh đại diện nếu Google trả về ảnh mới
        if (picture != null && !picture.equals(nguoiDung.getAnhDaiDien())) {
            nguoiDung.setAnhDaiDien(picture);
        }
        nguoiDung.setLanDangNhap(LocalDateTime.now());

        try {
            NguoiDung saved = nguoiDungRepository.save(nguoiDung);
            log.info("[OAuth2] Đăng nhập thành công: id={}, email={}", saved.getMaNguoiDung(), saved.getEmail());
        } catch (Exception e) {
            log.error("[OAuth2] Lỗi khi cập nhật NguoiDung: {}", e.getMessage(), e);
            throw new OAuth2AuthenticationException("Không thể cập nhật thông tin: " + e.getMessage());
        }

        return new CustomOAuth2User(oAuth2User, nguoiDung);
    }
}
