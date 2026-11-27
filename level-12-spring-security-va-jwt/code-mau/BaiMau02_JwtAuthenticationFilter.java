// Minh họa bộ lọc xác thực JWT kế thừa OncePerRequestFilter dùng jakarta.servlet.*

package com.hocjava.level12.mau;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

// Hợp đồng dịch vụ xử lý JWT (người học tự cài đặt bằng thư viện JWT trong bài tập)
interface JwtTokenVerifier {

    // Trích xuất username (subject) từ chuỗi JWT
    String trichXuatUsername(String token);

    // Kiểm tra chữ ký và hạn dùng của JWT so với UserDetails
    boolean kiemTraHopLe(String token, UserDetails userDetails);
}

// Bộ lọc kiểm tra JWT đúng 1 lần cho mỗi HTTP request
@Component
public class BaiMau02_JwtAuthenticationFilter extends OncePerRequestFilter {

    private static final Logger LOGGER = LoggerFactory.getLogger(BaiMau02_JwtAuthenticationFilter.class);
    private static final String TIEN_TO_BEARER = "Bearer ";

    private final JwtTokenVerifier jwtTokenVerifier;
    private final UserDetailsService userDetailsService;

    // Tiêm bộ kiểm tra JWT và dịch vụ tải thông tin người dùng
    public BaiMau02_JwtAuthenticationFilter(
            JwtTokenVerifier jwtTokenVerifier,
            UserDetailsService userDetailsService) {
        this.jwtTokenVerifier = jwtTokenVerifier;
        this.userDetailsService = userDetailsService;
    }

    // Xử lý xác thực token và nạp SecurityContext cho request hiện tại
    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain) throws ServletException, IOException {

        // Đọc header Authorization từ HTTP request
        String authHeader = request.getHeader("Authorization");

        // Nếu không có header Bearer thì cho đi tiếp để Spring Security tự xử lý quyền
        if (authHeader == null || !authHeader.startsWith(TIEN_TO_BEARER)) {
            filterChain.doFilter(request, response);
            return;
        }

        // Tách chuỗi JWT thuần sau tiền tố "Bearer " và xác thực an toàn
        String jwtToken = authHeader.substring(TIEN_TO_BEARER.length());
        try {
            String username = jwtTokenVerifier.trichXuatUsername(jwtToken);

            // Chỉ xác thực khi có username và ngữ cảnh hiện tại chưa được xác thực
            if (username != null && SecurityContextHolder.getContext().getAuthentication() == null) {
                UserDetails userDetails = userDetailsService.loadUserByUsername(username);

                // Nếu token hợp lệ thì nạp đối tượng xác thực vào SecurityContextHolder
                if (jwtTokenVerifier.kiemTraHopLe(jwtToken, userDetails)) {
                    UsernamePasswordAuthenticationToken authToken = new UsernamePasswordAuthenticationToken(
                            userDetails,
                            null,
                            userDetails.getAuthorities()
                    );
                    authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                    SecurityContextHolder.getContext().setAuthentication(authToken);
                }
            }
        } catch (RuntimeException ex) {
            // Xóa ngữ cảnh bảo mật khi token sai định dạng/hết hạn để AuthenticationEntryPoint trả về 401
            SecurityContextHolder.clearContext();
            LOGGER.warn("Xac thuc JWT that bai: {}", ex.getMessage());
        }

        // Chuyển tiếp request sang bộ lọc kế tiếp trong chuỗi
        filterChain.doFilter(request, response);
    }
}
