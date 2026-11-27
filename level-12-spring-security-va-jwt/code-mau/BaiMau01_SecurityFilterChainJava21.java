// Minh họa cấu hình SecurityFilterChain chuẩn Spring Security 6 (Lambda DSL), CORS và Method Security

package com.hocjava.level12.mau;

import java.util.List;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

// Lớp cấu hình bảo mật chính của ứng dụng
@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class BaiMau01_SecurityFilterChainJava21 {

    private final BaiMau02_JwtAuthenticationFilter jwtAuthenticationFilter;

    // Tiêm bộ lọc JWT qua Constructor Injection
    public BaiMau01_SecurityFilterChainJava21(BaiMau02_JwtAuthenticationFilter jwtAuthenticationFilter) {
        this.jwtAuthenticationFilter = jwtAuthenticationFilter;
    }

    // Khai báo chuỗi bộ lọc bảo mật theo Lambda DSL (Stateless cho REST API)
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                // Tắt CSRF vì API dùng JWT qua header Authorization thay vì Cookie phiên
                .csrf(AbstractHttpConfigurer::disable)
                // Bật CORS theo bean CorsConfigurationSource đã khai báo bên dưới
                .cors(Customizer.withDefaults())
                // Không tạo HttpSession trên server
                .sessionManagement(session -> session
                        .sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                // Phân quyền đường dẫn từ cụ thể đến tổng quát
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/api/auth/**").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/public/**").permitAll()
                        .requestMatchers("/api/admin/**").hasRole("ADMIN")
                        .anyRequest().authenticated())
                // Chèn bộ lọc xác thực JWT chạy trước bộ lọc đăng nhập mặc định
                .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    // Khai báo thuật toán mã hóa mật khẩu BCrypt
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    // Cung cấp AuthenticationManager để Controller/Service đăng nhập sử dụng
    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration configuration) throws Exception {
        return configuration.getAuthenticationManager();
    }

    // Cấu hình CORS chỉ cho phép domain Frontend hợp lệ gọi API
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration cauHinh = new CorsConfiguration();
        cauHinh.setAllowedOrigins(List.of("http://localhost:5173"));
        cauHinh.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));
        cauHinh.setAllowedHeaders(List.of("Authorization", "Content-Type"));
        cauHinh.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource nguonCauHinh = new UrlBasedCorsConfigurationSource();
        nguonCauHinh.registerCorsConfiguration("/**", cauHinh);
        return nguonCauHinh;
    }
}
