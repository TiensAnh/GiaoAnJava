# Level 12 — Spring Security 6 (Lambda DSL) & Xác Thực Stateless Với JWT

> **Mục tiêu cấp độ:** Hiểu kiến trúc **Security Filter Chain** của Spring Security 6 trên Spring Boot 3.x, cấu hình bảo mật chuẩn bằng **Lambda DSL** (không dùng các API cũ đã bị loại bỏ), xây dựng luồng xác thực **Stateless JWT** (Access Token + Refresh Token thu hồi được), phân quyền theo vai trò/phương thức (`@PreAuthorize`) và cấu hình **CORS** an toàn cho Frontend.

---

## 1. Kiến Trúc Spring Security 6 & SecurityFilterChain (Lambda DSL)

Mọi HTTP request đi vào ứng dụng Spring Boot đều phải đi qua chuỗi bộ lọc (**`SecurityFilterChain`**) do `DelegatingFilterProxy` và `FilterChainProxy` điều phối **trước khi chạm tới `DispatcherServlet` và Controller**.

### Chuẩn cấu hình mới của Spring Security 6 (Spring Boot 3.x)
| Cũ (Spring Security 5 — **ĐÃ BỎ / CẤM DÙNG**) | Mới (Spring Security 6 — **BẮT BUỘC DÙNG**) |
| :--- | :--- |
| Kế thừa `WebSecurityConfigurerAdapter` | Khai báo `@Bean SecurityFilterChain` trong `@Configuration` gắn `@EnableWebSecurity` |
| `.authorizeRequests()` & `.antMatchers(...)` | `.authorizeHttpRequests(auth -> auth.requestMatchers(...)...)` |
| Nối chuỗi bằng `.and()` | **Lambda DSL** (mỗi khối nhận một lambda cấu hình riêng) |
| `@EnableGlobalMethodSecurity(prePostEnabled = true)` | `@EnableMethodSecurity` |
| `javax.servlet.http.HttpServletRequest` | `jakarta.servlet.http.HttpServletRequest` |

### Các thành phần chính trong `SecurityFilterChain` cho REST API dùng JWT
1. **`csrf(AbstractHttpConfigurer::disable)`:** Tắt bảo vệ CSRF vì REST API dùng JWT gửi qua header `Authorization: Bearer <token>` (không lưu phiên bằng Cookie tự động gửi của trình duyệt).
2. **`cors(Customizer.withDefaults())`** (hoặc truyền `CorsConfigurationSource`): Cho phép Frontend ở domain khác gọi API một cách có kiểm soát.
3. **`sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))`:** Không tạo `HttpSession` trên server — mỗi request phải tự mang theo token xác thực.
4. **`authorizeHttpRequests(...)`:** Khai báo quy tắc phân quyền theo thứ tự **từ cụ thể đến tổng quát** (ví dụ `/api/auth/**` cho `permitAll()`, `/api/admin/**` yêu cầu `hasRole("ADMIN")`, cuối cùng `anyRequest().authenticated()`).
5. **`addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class)`:** Chèn bộ lọc kiểm tra JWT chạy trước bộ lọc đăng nhập mặc định.
6. **`exceptionHandling(ex -> ex.authenticationEntryPoint(...).accessDeniedHandler(...))`:** Tùy biến phản hồi JSON (`401` / `403`) khi người dùng chưa xác thực hoặc không đủ quyền.

---

## 2. Xác Thực Người Dùng: `BCryptPasswordEncoder`, `UserDetailsService` & `AuthenticationManager`

- **Mã hóa mật khẩu với `BCryptPasswordEncoder`:**
  - Tuyệt đối **không lưu mật khẩu dạng plain text** hay băm bằng MD5/SHA-256 thông thường.
  - Khai báo `@Bean PasswordEncoder passwordEncoder() { return new BCryptPasswordEncoder(); }`. BCrypt tự sinh **salt ngẫu nhiên** cho mỗi mật khẩu và có tham số độ khó (*work factor*, mặc định `10`) giúp chống tấn công brute-force.
  - Khi kiểm tra đăng nhập, dùng `passwordEncoder.matches(matKhauTho, matKhauDaBam)`.
- **`UserDetails` & `UserDetailsService`:**
  - `UserDetails` biểu diễn thông tin tài khoản cho Spring Security (`getUsername()`, `getPassword()`, `getAuthorities()`, trạng thái khóa/kích hoạt). Quyền/vai trò thường được biểu diễn bằng `SimpleGrantedAuthority` (ví dụ `new SimpleGrantedAuthority("ROLE_" + vaiTro)`).
  - `UserDetailsService` có 1 phương thức duy nhất `loadUserByUsername(String username)` dùng để tải người dùng từ cơ sở dữ liệu (qua `JpaRepository`); nếu không tìm thấy tài khoản, ném **`UsernameNotFoundException`**.
- **`AuthenticationManager`:**
  - Trong Spring Security 6, lấy bean `AuthenticationManager` thông qua `AuthenticationConfiguration`:
    ```java
    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }
    ```
  - Khi đăng nhập (`POST /api/auth/login`), gọi `authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(email, matKhau))`. Nếu sai mật khẩu hoặc tài khoản không tồn tại, Spring Security tự ném `AuthenticationException` (trả về `401 Unauthorized`).

---

## 3. JWT (JSON Web Token): Access Token & Refresh Token

Một chuỗi **JWT** gồm 3 phần nối bằng dấu chấm: `Header.Payload.Signature` (mã hóa Base64URL).
- **Header:** Thuật toán ký (ví dụ `HS256` với khóa bí mật đối xứng hoặc `RS256` với cặp khóa bất đối xứng).
- **Payload (Claims):** Chứa thông tin như `sub` (username/userId), `roles`, `iat` (thời điểm phát hành), `exp` (thời điểm hết hạn). **Lưu ý:** Payload chỉ là Base64URL (ai cũng đọc được), **tuyệt đối không nhét mật khẩu hay dữ liệu nhạy cảm vào JWT**!
- **Signature:** Chữ ký số xác minh token không bị giả mạo trên đường truyền.

### Mô hình 2 Token chuẩn Production: Access Token + Refresh Token
| Loại Token | Thời hạn khuyến nghị | Lưu ở đâu & Đặc điểm |
| :--- | :--- | :--- |
| **Access Token** | Ngắn (**15 phút**) | Gửi trong header `Authorization: Bearer <token>`. Xác thực hoàn toàn *stateless* (không cần query DB mỗi request), nên không thu hồi tức thời nếu không dùng blacklist. |
| **Refresh Token** | Dài (**7 – 30 ngày**) | Lưu bản ghi (hoặc bản băm) trong **Database/Redis** gắn với `userId`, `expiresAt`, `revoked`. Dùng để xin cấp Access Token mới qua `POST /api/auth/refresh`, và **thu hồi được ngay lập tức** khi người dùng đăng xuất (`POST /api/auth/logout`) hoặc đổi mật khẩu. |

> **Refresh Token Rotation (Xoay vòng Refresh Token):** Mỗi lần Client dùng Refresh Token cũ để xin Access Token mới, server sẽ **thu hồi ngay Refresh Token cũ** và cấp trả một **cặp Access Token + Refresh Token mới**. Nếu kẻ tấn công đánh cắp và dùng lại Refresh Token đã bị thu hồi, hệ thống phát hiện được bất thường ngay lập tức.

---

## 4. Bộ Lọc `OncePerRequestFilter` & `SecurityContextHolder`

Để xác thực mọi request mang JWT, ta tạo lớp kế thừa **`OncePerRequestFilter`** (đảm bảo mỗi HTTP request chỉ chạy qua bộ lọc đúng 1 lần) dùng gói `jakarta.servlet.http.*`:
1. Đọc header `Authorization`. Nếu không có hoặc không bắt đầu bằng `"Bearer "` → bỏ qua, gọi `filterChain.doFilter(request, response)`.
2. Cắt lấy chuỗi token, xác minh chữ ký và hạn dùng (`exp`), trích xuất `username`.
3. Nếu hợp lệ và `SecurityContextHolder.getContext().getAuthentication() == null`:
   - Tải `UserDetails` (hoặc tạo danh sách `GrantedAuthority` từ claims).
   - Tạo `UsernamePasswordAuthenticationToken authToken = new UsernamePasswordAuthenticationToken(userDetails, null, userDetails.getAuthorities())`.
   - Gắn thêm chi tiết request bằng `authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request))`.
   - Đặt vào ngữ cảnh bảo mật của luồng hiện tại: `SecurityContextHolder.getContext().setAuthentication(authToken)`.
4. Luôn gọi `filterChain.doFilter(request, response)` để đi tiếp trong chuỗi lọc.

### Phân biệt `401 Unauthorized` vs `403 Forbidden`
- **`401 Unauthorized` (Chưa xác thực):** Request không có token, token hết hạn hoặc chữ ký sai → xử lý bằng `AuthenticationEntryPoint`.
- **`403 Forbidden` (Không đủ quyền):** Đã xác thực thành công (biết bạn là ai), nhưng vai trò của bạn không được phép truy cập tài nguyên này (ví dụ `ROLE_USER` gọi `/api/admin/**`) → xử lý bằng `AccessDeniedHandler`.

---

## 5. Phân Quyền Tầng Phương Thức (`@PreAuthorize`) & Cấu Hình CORS

### Method Security với `@EnableMethodSecurity`
- Bật `@EnableMethodSecurity` trên lớp cấu hình Security.
- Gắn `@PreAuthorize` trực tiếp lên phương thức ở Controller hoặc Service bằng biểu thức SpEL:
  - `@PreAuthorize("hasRole('ADMIN')")` *(lưu ý: `hasRole('ADMIN')` tự hiểu tiền tố `ROLE_ADMIN` trong `GrantedAuthority`, còn `hasAuthority('ROLE_ADMIN')` so khớp chính xác chuỗi)*.
  - `@PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")`
  - `@PreAuthorize("#id == authentication.principal.id or hasRole('ADMIN')")` *(kiểm tra quyền sở hữu tài nguyên)*.

### Cấu hình CORS chuẩn với `CorsConfigurationSource`
Khi Frontend (ví dụ `http://localhost:5173`) gọi Backend (`http://localhost:8080`), trình duyệt sẽ chặn nếu thiếu cấu hình **CORS** (*Cross-Origin Resource Sharing*).
- Khai báo `@Bean CorsConfigurationSource` sử dụng `UrlBasedCorsConfigurationSource`:
  - `setAllowedOrigins(List.of("http://localhost:5173"))` *(không dùng `"*"` kết hợp `allowCredentials(true)`)*.
  - `setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"))`.
  - `setAllowedHeaders(List.of("Authorization", "Content-Type"))`.
  - `setAllowCredentials(true)`.
  - Đăng ký cho đường dẫn `"/**"`.

---

## 6. Nguồn Tham Khảo Đã Đối Chiếu

- Spring Security 6 Reference — *Servlet Security Architecture*: https://docs.spring.io/spring-security/reference/servlet/architecture.html
- Spring Security 6 Reference — *Authorizing HttpServletRequests (Lambda DSL)*: https://docs.spring.io/spring-security/reference/servlet/authorization/authorize-http-requests.html
- Spring Security 6 Reference — *Method Security (`@EnableMethodSecurity`, `@PreAuthorize`)*: https://docs.spring.io/spring-security/reference/servlet/authorization/method-security.html
- Spring Security 6 Reference — *CORS Integration*: https://docs.spring.io/spring-security/reference/servlet/integrations/cors.html
