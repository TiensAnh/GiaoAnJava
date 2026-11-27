# Level 12 — Hệ Thống Bài Tập (Cơ Bản → Nâng Cao)

> **Quy tắc làm bài:**
> - Làm lần lượt từ **Phần A → Phần B → Phần C**.
> - Yêu cầu tối thiểu để vượt qua Level 12: **100% Phần A (5/5)**, **80% Phần B (tối thiểu 3/4)**, **60% Phần C (tối thiểu 2/3)**.
> - Bắt buộc dùng **Spring Security 6 Lambda DSL** và `jakarta.servlet.*` (tuyệt đối không dùng `WebSecurityConfigurerAdapter`, `.antMatchers()`, `.and()`, `@EnableGlobalMethodSecurity`).
> - Chỉ tham khảo [code-mau](../../level-12-spring-security-va-jwt/code-mau/) sau khi đã tự giải.

---

## Phần A — Cơ Bản (Bắt buộc 5/5)

### Bài A1: Cấu hình `SecurityFilterChain` Stateless bằng Lambda DSL
- **Yêu cầu:** Tạo lớp `SecurityConfig` gắn `@Configuration` và `@EnableWebSecurity`:
  - Khai báo `@Bean SecurityFilterChain` tắt CSRF, đặt `SessionCreationPolicy.STATELESS`.
  - Cho phép truy cập công khai (`permitAll()`) với `/api/auth/**` và `/api/public/**`; yêu cầu xác thực (`authenticated()`) với mọi đường dẫn còn lại.
  - Khai báo `@Bean PasswordEncoder` trả về `BCryptPasswordEncoder` và `@Bean AuthenticationManager` từ `AuthenticationConfiguration`.

### Bài A2: Thiết kế Entity `NguoiDung` & Cài đặt `UserDetailsService`
- **Yêu cầu:** Tạo bảng `nguoi_dung` qua Flyway (`id`, `email` UNIQUE, `mat_khau_hash`, `vai_tro` kiểu `VARCHAR(30)`, `dang_hoat_dong` BOOLEAN).
  - Cài đặt `CustomUserDetails implements UserDetails` ánh xạ vai trò thành `SimpleGrantedAuthority("ROLE_" + vaiTro)`.
  - Viết `CustomUserDetailsService implements UserDetailsService` nạp người dùng từ `NguoiDungRepository`, ném `UsernameNotFoundException` nếu không tìm thấy.

### Bài A3: API Đăng ký (`POST /api/auth/register`) mã hóa mật khẩu bằng BCrypt
- **Yêu cầu:** Nhận DTO `DangKyRequest(email, matKhau, hoTen)` có Bean Validation (`@Email`, `@Size(min = 8)`).
  - Kiểm tra trùng email (trả `409 Conflict` nếu đã tồn tại).
  - Mã hóa mật khẩu bằng `passwordEncoder.encode(...)` trước khi lưu DB, gán vai trò mặc định `USER`. Không bao giờ trả `matKhauHash` trong JSON phản hồi.

### Bài A4: Dịch vụ tạo và kiểm tra JWT (`JwtService`)
- **Yêu cầu:** Cấu hình khóa bí mật `app.jwt.secret` (tối thiểu 256-bit cho `HS256`) và thời gian sống `app.jwt.access-expiration-ms` (ví dụ 15 phút) trong `application.yml` (đọc qua biến môi trường).
  - Viết `JwtService` với các phương thức: tạo Access Token chứa `sub` và `roles`, trích xuất `username`, và kiểm tra tính hợp lệ + hạn dùng của token.

### Bài A5: API Đăng nhập (`POST /api/auth/login`) trả về Access Token
- **Yêu cầu:** Dùng `authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(email, matKhau))`.
  - Nếu xác thực thành công, sinh Access Token từ `JwtService` và trả về DTO `AuthResponse(accessToken, tokenType = "Bearer", expiresInSeconds)`.

---

## Phần B — Trung Bình (Tối thiểu 3/4)

### Bài B1: Viết `JwtAuthenticationFilter` kế thừa `OncePerRequestFilter`
- **Yêu cầu:** Cài đặt bộ lọc đọc header `Authorization: Bearer <token>`, xác thực token bằng `JwtService`, nạp `UserDetails` và gắn `UsernamePasswordAuthenticationToken` vào `SecurityContextHolder`.
  - Đăng ký bộ lọc vào `SecurityFilterChain` bằng `.addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class)`.
  - Kiểm chứng gọi `GET /api/me` không có token trả về `401`, có token hợp lệ trả về thông tin người dùng hiện tại.

### Bài B2: Phân quyền URL & Method Security với `@EnableMethodSecurity`
- **Yêu cầu:** Bật `@EnableMethodSecurity` trên `SecurityConfig`.
  - Tạo 3 endpoint:
    - `GET /api/admin/bao-cao`: chỉ `ROLE_ADMIN` được truy cập (`@PreAuthorize("hasRole('ADMIN')")`).
    - `POST /api/san-pham`: cho phép `ROLE_ADMIN` hoặc `ROLE_MANAGER` (`hasAnyRole`).
    - `GET /api/nguoi-dung/{id}`: chỉ cho phép chính chủ tài khoản đó hoặc `ROLE_ADMIN`.
  - Kiểm chứng tài khoản `ROLE_USER` gọi `/api/admin/bao-cao` nhận mã lỗi `403 Forbidden`.

### Bài B3: Chuẩn hóa lỗi `401 Unauthorized` & `403 Forbidden` theo `ProblemDetail`
- **Yêu cầu:** Cài đặt `AuthenticationEntryPoint` (xử lý `401` khi thiếu/sai/hết hạn token) và `AccessDeniedHandler` (xử lý `403` khi thiếu quyền) trả về JSON chuẩn `application/problem+json` (`ProblemDetail` RFC 9457) rõ ràng thay vì trang lỗi mặc định.
  - Gắn vào `SecurityFilterChain` qua `.exceptionHandling(...)`.

### Bài B4: Cấu hình CORS an toàn bằng `CorsConfigurationSource`
- **Yêu cầu:** Khai báo `@Bean CorsConfigurationSource` dùng `UrlBasedCorsConfigurationSource` chỉ cho phép origin `http://localhost:5173`, các method `GET, POST, PUT, PATCH, DELETE, OPTIONS`, các header `Authorization, Content-Type` và bật `allowCredentials(true)`.
  - Kiểm chứng bằng lệnh `curl -i -X OPTIONS` có header `Origin: http://localhost:5173` thấy trả về đúng `Access-Control-Allow-Origin`.

---

## Phần C — Nâng Cao (Tối thiểu 2/3)

### Bài C1: Hệ thống Refresh Token lưu DB & Thu hồi khi Đăng xuất
- **Yêu cầu:** Tạo bảng `refresh_token` bằng Flyway (`id`, `token_hash` UNIQUE, `nguoi_dung_id`, `het_han_luc`, `da_thu_hoi` BOOLEAN).
  - `POST /api/auth/login` trả về cả `accessToken` (15 phút) và `refreshToken` (7 ngày, chỉ lưu bản băm trong DB).
  - `POST /api/auth/refresh`: kiểm tra Refresh Token còn hạn và chưa bị thu hồi → cấp Access Token mới (khuyến khích áp dụng *Refresh Token Rotation*: thu hồi token cũ và cấp Refresh Token mới).
  - `POST /api/auth/logout`: đánh dấu `da_thu_hoi = true` trong DB để token cũ không thể dùng xin Access Token mới được nữa.

### Bài C2: Thu hồi toàn bộ phiên đăng nhập khi đổi mật khẩu
- **Yêu cầu:** Xây dựng `POST /api/auth/doi-mat-khau` yêu cầu xác thực:
  - Xác minh mật khẩu cũ bằng `passwordEncoder.matches(...)`.
  - Cập nhật mật khẩu mới đã mã hóa BCrypt, đồng thời thu hồi toàn bộ Refresh Token đang hoạt động của người dùng đó trong cùng 1 `@Transactional`.

### Bài C3: Chống lộ thông tin khi đăng nhập sai & Giới hạn thử lại cơ bản
- **Yêu cầu:**
  - Khi đăng nhập sai email hoặc sai mật khẩu, luôn trả về cùng một thông điệp chung (`"Email hoac mat khau khong chinh xac"`) để chống tấn công dò tìm tài khoản (*Account Enumeration*).
  - Bổ sung đếm số lần đăng nhập thất bại liên tiếp cho mỗi tài khoản: nếu sai quá 5 lần trong 15 phút thì tạm khóa đăng nhập tài khoản đó trong 15 phút và trả về HTTP `423 Locked` (hoặc `429 Too Many Requests`).
