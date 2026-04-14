package com.example.totnghiep.service;

import com.example.totnghiep.entity.NguoiDung;
import lombok.Getter;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.core.user.OAuth2User;

import java.util.Collection;
import java.util.List;
import java.util.Map;

/**
 * Wrapper OAuth2User: giữ nguyên thuộc tính Google + gắn thêm NguoiDung từ DB.
 */
public class CustomOAuth2User implements OAuth2User {

    private final OAuth2User delegate;
    @Getter
    private final NguoiDung nguoiDung;

    public CustomOAuth2User(OAuth2User delegate, NguoiDung nguoiDung) {
        this.delegate   = delegate;
        this.nguoiDung  = nguoiDung;
    }

    @Override
    public Map<String, Object> getAttributes() {
        return delegate.getAttributes();
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        String role = switch (nguoiDung.getVaiTro() != null ? nguoiDung.getVaiTro() : "") {
            case "CHỦ"       -> "ROLE_CHU";
            case "HỘI VIÊN"  -> "ROLE_HOI_VIEN";
            default          -> "ROLE_NHAN_VIEN";
        };
        return List.of(new SimpleGrantedAuthority(role));
    }

    /** Spring Security dùng getName() làm principal name */
    @Override
    public String getName() {
        return nguoiDung.getEmail();
    }
}
