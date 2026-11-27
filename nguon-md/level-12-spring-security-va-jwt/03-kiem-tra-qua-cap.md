# Level 12 — Cổng Kiểm Tra Qua Cấp (Mastery Gate)

> **Điều kiện qua cấp:** Đạt **100% Checklist** + trả lời đúng các câu hỏi bẫy + đạt **>= 80/100 điểm** cho Mini-Project cuối cấp trước khi bước sang **Level 13 (Testing, Testcontainers & Hiệu năng)**.

---

## 1. Checklist Kiến Thức Bắt Buộc (Phải Đạt 100%)

- [ ] Cấu hình thành thạo `SecurityFilterChain` bằng **Spring Security 6 Lambda DSL** (không dùng `WebSecurityConfigurerAdapter`, `.antMatchers()`, `.and()`).
- [ ] Mã hóa mật khẩu bằng `BCryptPasswordEncoder`, triển khai đúng `UserDetails`, `UserDetailsService` và `AuthenticationManager`.
- [ ] Viết được `OncePerRequestFilter` dùng `jakarta.servlet.http.*`, đặt `UsernamePasswordAuthenticationToken` vào `SecurityContextHolder` và đăng ký đúng vị trí bằng `addFilterBefore`.
- [ ] Hiểu rõ cấu trúc JWT, lý do phải tách **Access Token (ngắn hạn)** và **Refresh Token (dài hạn, thu hồi được)**, và tuyệt đối không lưu dữ liệu nhạy cảm vào JWT Payload.
- [ ] Phân biệt rạch ròi `401 Unauthorized` vs `403 Forbidden`, sử dụng thành thạo `@EnableMethodSecurity` và `@PreAuthorize`.
- [ ] Cấu hình **CORS** an toàn qua `CorsConfigurationSource` (`UrlBasedCorsConfigurationSource`) mà không mở toang `"*"` kèm `allowCredentials(true)`.

---

## 2. Câu Hỏi Bẫy Phỏng Vấn Spring Security 6 & JWT (6 Câu)

1. Tại sao trong REST API dùng JWT gửi qua header `Authorization: Bearer ...` ta thường tắt CSRF (`csrf(AbstractHttpConfigurer::disable)`), nhưng nếu lưu JWT trong Cookie thì lại **không nên** tắt CSRF?
2. Chuyện gì xảy ra nếu bạn quên đặt `SessionCreationPolicy.STATELESS` khi làm API với JWT?
3. Tại sao không nên đặt thời hạn Access Token là 30 ngày cho tiện thay vì phải làm thêm Refresh Token?
4. `hasRole("ADMIN")` và `hasAuthority("ADMIN")` trong Spring Security khác nhau ở điểm nào?
5. Tại sao trong `JwtAuthenticationFilter` ta kế thừa `OncePerRequestFilter` thay vì cài đặt trực tiếp `jakarta.servlet.Filter`?
6. Trong cấu hình CORS, tại sao trình duyệt báo lỗi nếu bạn cấu hình đồng thời `setAllowedOrigins(List.of("*"))` và `setAllowCredentials(true)`?

<details>
<summary>Xem đáp án đối chiếu</summary>

1. Tấn công CSRF khai thác việc **trình duyệt tự động đính kèm Cookie** khi gửi request từ trang web độc hại sang domain của bạn. Khi JWT được gửi thủ công qua header `Authorization`, trang web khác không tự đọc/gắn được header này nên không bị CSRF. Ngược lại, nếu lưu JWT trong Cookie, trình duyệt lại tự gửi kèm nên bắt buộc phải có cơ chế chống CSRF (CSRF token / `SameSite`).
2. Mặc định Spring Security dùng `IF_REQUIRED` và tạo `HttpSession` + `JSESSIONID` cookie. Khi đó server vẫn lưu `SecurityContext` trong RAM theo phiên, làm mất bản chất *stateless* (gây lỗi khi scale nhiều instance backend và cho phép request sau không cần JWT vẫn qua được nhờ cookie phiên cũ).
3. Access Token được xác thực *stateless* (không tra DB mỗi request). Nếu thời hạn là 30 ngày và bị lộ (hoặc tài khoản bị khóa/đăng xuất), kẻ tấn công vẫn dùng được suốt 30 ngày mà server không chặn được. Tách Access Token ngắn hạn (15 phút) + Refresh Token lưu DB giúp thu hồi ngay lập tức phiên làm việc.
4. `hasRole("ADMIN")` tự động thêm tiền tố `"ROLE_"` nên nó kiểm tra quyền `"ROLE_ADMIN"` trong `UserDetails.getAuthorities()`. Trong khi đó `hasAuthority("ADMIN")` so khớp nguyên văn chuỗi `"ADMIN"` (không tự thêm tiền tố).
5. Trong một HTTP request có thể xảy ra `RequestDispatcher.forward()` hoặc `error` dispatch nội bộ, khiến một `Filter` thường bị gọi lặp lại nhiều lần. `OncePerRequestFilter` đảm bảo logic xác thực JWT chỉ chạy **đúng 1 lần duy nhất** cho mỗi request.
6. Theo chuẩn đặc tả CORS của trình duyệt, để bảo mật không cho mọi website bất kỳ đọc dữ liệu kèm thông tin xác thực (`Cookie` / `Authorization`), trình duyệt cấm kết hợp wildcard `"*"` với `Access-Control-Allow-Credentials: true`. Phải liệt kê tường minh danh sách domain Frontend được phép (hoặc dùng `allowedOriginPatterns`).

</details>

---

## 3. Mini-Project Qua Cấp: "Hệ Thống Xác Thực & Phân Quyền Đa Vai Trò (Secure Auth & Task API)"

### Đề bài
Xây dựng REST API hoàn chỉnh tích hợp **Spring Security 6 + JWT + Flyway + PostgreSQL** cho ứng dụng quản lý công việc nội bộ:

1. **Quản lý Tài khoản & Phiên (Auth Endpoints — Công khai `/api/auth/**`):**
   - `POST /api/auth/register`: Đăng ký tài khoản mới (BCrypt, vai trò mặc định `USER`).
   - `POST /api/auth/login`: Đăng nhập trả về cặp `accessToken` (15 phút) + `refreshToken` (7 ngày, lưu hash vào DB).
   - `POST /api/auth/refresh`: Đổi Refresh Token hợp lệ lấy cặp token mới (Refresh Token Rotation).
   - `POST /api/auth/logout`: Thu hồi Refresh Token hiện tại trong DB.
2. **Tài nguyên được bảo vệ & Phân quyền chặt:**
   - `GET /api/me`: Yêu cầu đã đăng nhập, trả về hồ sơ người dùng hiện tại từ `SecurityContextHolder`.
   - `GET /api/cong-viec` & `POST /api/cong-viec`: `USER` chỉ xem và sửa được công việc do chính mình tạo; `ADMIN` xem và quản lý được tất cả (dùng `@PreAuthorize` kết hợp kiểm tra quyền sở hữu).
   - `DELETE /api/admin/nguoi-dung/{id}`: Chỉ `ROLE_ADMIN` được phép thực hiện.
3. **Chuẩn bảo mật & trải nghiệm API:**
   - Trả lỗi `401 Unauthorized` và `403 Forbidden` theo đúng chuẩn `ProblemDetail` (`application/problem+json`).
   - Cấu hình CORS rõ ràng cho origin Frontend (`http://localhost:5173`).
   - Khóa bí mật JWT đọc từ biến môi trường (`${JWT_SECRET}`), không hardcode secret production trong mã nguồn.

---

## 4. Rubric Chấm Điểm Level 12 (Thang 100 Điểm)

| Tiêu chí | Điểm tối đa | Yêu cầu đạt điểm tối đa |
| :--- | :---: | :--- |
| **1. `SecurityFilterChain` Lambda DSL & CORS** | 25 | Đúng chuẩn Spring Security 6, Stateless, `addFilterBefore`, `CorsConfigurationSource` an toàn, không dùng API cũ. |
| **2. Xác thực & Mã hóa (`BCrypt`, `UserDetailsService`)** | 20 | Lưu mật khẩu BCrypt, `UserDetailsService` + `AuthenticationManager` chuẩn, không lộ password hash. |
| **3. JWT Access + Refresh Token & `OncePerRequestFilter`** | 25 | Tạo/kiểm tra JWT chuẩn, lọc 1 lần qua `OncePerRequestFilter`, Refresh Token lưu DB và thu hồi được khi logout. |
| **4. Phân quyền (`@PreAuthorize`) & Xử lý lỗi `401`/`403`** | 15 | Phân quyền URL + Method Security chặt chẽ, `401` và `403` trả về `ProblemDetail` đúng ngữ nghĩa. |
| **5. Hoàn thành bài tập & Checklist** | 15 | Đạt tối thiểu 100% Phần A, 80% Phần B, 60% Phần C ở `02-bai-tap.md` và 100% Checklist. |
| **Tổng cộng** | **100** | **Đạt >= 80/100 → Mở khóa Level 13!** |

### Tiêu chí loại trực tiếp
- Sử dụng `WebSecurityConfigurerAdapter`, `.antMatchers()`, `.and()`, `@EnableGlobalMethodSecurity` hoặc `javax.servlet.*`.
- Lưu mật khẩu dạng plain text hoặc nhét mật khẩu vào JWT Payload.
- Không phân biệt được `401` và `403`, hoặc cho phép `ROLE_USER` truy cập endpoint của `ADMIN`.
