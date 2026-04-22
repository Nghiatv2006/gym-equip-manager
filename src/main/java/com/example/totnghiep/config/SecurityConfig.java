package com.example.totnghiep.config;

import com.example.totnghiep.service.CustomOAuth2UserService;
import com.example.totnghiep.service.CustomUserDetailsService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.SimpleUrlAuthenticationFailureHandler;

import java.io.IOException;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private final CustomUserDetailsService userDetailsService;
    private final CustomOAuth2UserService  oAuth2UserService;

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        // Wire rõ ràng DaoAuthenticationProvider vào filter chain
        // Tránh Spring Boot dùng auto-generated in-memory user
        http.authenticationProvider(authenticationProvider());

        http
            .authorizeHttpRequests(auth -> auth
                .requestMatchers(
                    "/login",
                    "/login/oauth2/**", "/oauth2/**",
                    "/css/**", "/js/**", "/images/**", "/webjars/**",
                    "/uploads/**"
                ).permitAll()
                .anyRequest().authenticated()
            )
            // ── Form login (email + password) ──────────────────────────
            .formLogin(form -> form
                .loginPage("/login")
                .loginProcessingUrl("/login")
                .usernameParameter("email")
                .passwordParameter("password")
                .defaultSuccessUrl("/dashboard/", true)
                .failureUrl("/login?error=true")
                .permitAll()
            )
            // ── Google OAuth2 ───────────────────────────────────────────
            .oauth2Login(oauth2 -> oauth2
                .loginPage("/login")
                .defaultSuccessUrl("/dashboard/", true)
                .failureHandler(oauth2FailureHandler())
                .userInfoEndpoint(userInfo -> userInfo
                    .userService(oAuth2UserService)
                )
            )
            // ── Logout ─────────────────────────────────────────────────
            .logout(logout -> logout
                .logoutUrl("/logout")
                .logoutSuccessUrl("/login?logout=true")
                .invalidateHttpSession(true)
                .clearAuthentication(true)
                .permitAll()
            );

        return http.build();
    }

    /**
     * OAuth2 failure handler: chuyển hướng về /login với error code rõ ràng.
     * – google_account_not_registered → tài khoản chưa được admin cấp quyền
     * – account_disabled             → tài khoản đã bị khóa
     * – lỗi khác                   → lỗi xác thực chung
     */
    @Bean
    public SimpleUrlAuthenticationFailureHandler oauth2FailureHandler() {
        return new SimpleUrlAuthenticationFailureHandler() {
            @Override
            public void onAuthenticationFailure(HttpServletRequest req,
                                                HttpServletResponse res,
                                                AuthenticationException ex) throws IOException {
                String redirect = "/login?error=true";
                if (ex instanceof OAuth2AuthenticationException oauthEx) {
                    String code = oauthEx.getError() != null
                            ? oauthEx.getError().getErrorCode()
                            : ex.getMessage();
                    if ("google_account_not_registered".equals(code)) {
                        redirect = "/login?oauth2error=not_registered";
                    } else if ("account_disabled".equals(code)) {
                        redirect = "/login?oauth2error=disabled";
                    }
                }
                res.sendRedirect(req.getContextPath() + redirect);
            }
        };
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public DaoAuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider();
        provider.setUserDetailsService(userDetailsService);
        provider.setPasswordEncoder(passwordEncoder());
        return provider;
    }
}
