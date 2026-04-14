package com.example.totnghiep.service;

import com.example.totnghiep.entity.NguoiDung;
import com.example.totnghiep.repository.NguoiDungRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.*;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {

    private final NguoiDungRepository nguoiDungRepository;

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        NguoiDung nd = nguoiDungRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("Không tìm thấy tài khoản: " + email));

        if (Boolean.FALSE.equals(nd.getDangHoatDong())) {
            throw new DisabledException("Tài khoản đã bị vô hiệu hoá");
        }

        String role = switch (nd.getVaiTro() != null ? nd.getVaiTro() : "") {
            case "CHỦ"       -> "ROLE_CHU";
            case "HỘI VIÊN"  -> "ROLE_HOI_VIEN";
            default          -> "ROLE_NHAN_VIEN";
        };

        // Nếu matKhauHash null (tài khoản Google), trả về hash không thể match được
        // → ngăn đăng nhập bằng mật khẩu, vẫn đăng nhập được qua OAuth2
        String password = (nd.getMatKhauHash() != null)
                ? nd.getMatKhauHash()
                : "$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy"; // dummy BCrypt

        return User.builder()
                .username(nd.getEmail())
                .password(password)
                .authorities(List.of(new SimpleGrantedAuthority(role)))
                .build();
    }
}
