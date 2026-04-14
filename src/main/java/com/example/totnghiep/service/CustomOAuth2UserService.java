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
        String hoTen   = oAuth2User.getAttribute("name");
        String picture = oAuth2User.getAttribute("picture");

        log.info("[OAuth2] Đang xử lý login Google: email={}", email);

        NguoiDung nguoiDung = nguoiDungRepository.findByEmail(email)
                .orElseGet(() -> {
                    log.info("[OAuth2] Tài khoản mới – tiến hành tạo: email={}", email);
                    return NguoiDung.builder()
                            .hoTen(hoTen)
                            .email(email)
                            .anhDaiDien(picture)
                            .vaiTro("NHÂN VIÊN")
                            .matKhauHash(null)
                            .dangHoatDong(true)
                            .build();
                });

        if (picture != null && !picture.equals(nguoiDung.getAnhDaiDien())) {
            nguoiDung.setAnhDaiDien(picture);
        }
        nguoiDung.setLanDangNhap(LocalDateTime.now());

        try {
            NguoiDung saved = nguoiDungRepository.save(nguoiDung);
            log.info("[OAuth2] Đã lưu NguoiDung thành công: id={}, email={}", saved.getMaNguoiDung(), saved.getEmail());
        } catch (Exception e) {
            log.error("[OAuth2] Lỗi khi lưu NguoiDung: {}", e.getMessage(), e);
            throw new OAuth2AuthenticationException("Không thể lưu thông tin người dùng: " + e.getMessage());
        }

        return new CustomOAuth2User(oAuth2User, nguoiDung);
    }
}
