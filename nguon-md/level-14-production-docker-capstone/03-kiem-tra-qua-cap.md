# Level 14 — Cổng Kiểm Tra Tốt Nghiệp Khóa Spring Boot 3.x (Final Capstone Gate)

> **Cột mốc tốt nghiệp toàn khóa:** Khi vượt qua cổng kiểm tra Level 14 (**100% Checklist** + trả lời đúng các câu hỏi bẫy + **>= 80/100 điểm** cho **Capstone Project cuối khóa**), bạn chính thức hoàn thành trọn vẹn lộ trình **Java 21 + Spring Boot 3.x từ con số 0 đến Production-Ready Backend**!

---

## 1. Checklist Kiến Thức Tốt Nghiệp (Phải Đạt 100%)

- [ ] Cấu hình thành thạo **Spring Boot Actuator** (`health,info,metrics`, `show-details: when-authorized`), bảo vệ endpoint quản trị bằng Spring Security 6.
- [ ] Tự viết được **Multi-stage `Dockerfile`** chuẩn Java 21 (`maven:3.9-eclipse-temurin-21` → `eclipse-temurin:21-jre-alpine`), tối ưu cache với `mvn dependency:go-offline`, chạy bằng user non-root và exec-form `ENTRYPOINT`.
- [ ] Tự viết được **`docker-compose.yml`** kết nối `app` + `postgres:16-alpine` với `healthcheck` (`pg_isready`), `depends_on: condition: service_healthy`, named volume và tách sạch biến môi trường.
- [ ] Hiểu rõ các thiết lập bắt buộc trên Production (`spring.threads.virtual.enabled=true`, `ddl-auto=validate`, `open-in-view=false`, `server.shutdown=graceful`, `MaxRAMPercentage`).
- [ ] Trình bày được vai trò của 5 trụ cột **Spring Cloud** (Spring Cloud BOM, Config, Eureka, Gateway, OpenFeign) và biết khi nào nên giữ Modular Monolith vs tách Microservices.

---

## 2. Câu Hỏi Bẫy Phỏng Vấn Production, Docker & Microservices (6 Câu)

1. Tại sao dùng Multi-stage Dockerfile (`maven` → `jre-alpine`) tốt hơn nhiều so với chỉ dùng 1 stage chứa sẵn JDK + Maven?
2. Trong `Dockerfile`, tại sao ta `COPY pom.xml` và chạy `mvn dependency:go-offline` **trước** khi `COPY src ./src`?
3. Trong `docker-compose.yml`, tại sao đặt `SPRING_DATASOURCE_URL=jdbc:postgresql://localhost:5432/appdb` lại khiến container `app` báo lỗi *Connection refused*?
4. Tại sao chỉ dùng `depends_on: [postgres]` (không có `healthcheck` + `condition: service_healthy`) vẫn có thể làm ứng dụng Spring Boot bị crash lúc khởi động?
5. Vì sao tuyệt đối không được cấu hình `management.endpoints.web.exposure.include=*` mở công khai trên môi trường Production?
6. Trong hệ sinh thái Spring Cloud, **Spring Cloud Gateway** và **Eureka** đảm nhiệm 2 vai trò khác nhau thế nào?

<details>
<summary>Xem đáp án đối chiếu</summary>

1. Multi-stage giúp loại bỏ hoàn toàn Maven, JDK, mã nguồn và cache build ra khỏi image cuối cùng → image nhẹ hơn gấp 3–4 lần (tải và triển khai nhanh hơn), đồng thời giảm mạnh bề mặt tấn công bảo mật vì container production chỉ có JRE tối giản để chạy file `.jar`.
2. Nhờ cơ chế **Docker Layer Caching**: `pom.xml` ít khi thay đổi, còn mã nguồn trong `src/` thay đổi liên tục. Tách riêng bước tải dependency giúp Docker tái sử dụng lại layer thư viện đã tải ở các lần build sau, rút ngắn thời gian build từ vài phút xuống vài giây.
3. Bên trong container `app`, `localhost` trỏ về **chính container `app`** chứ không phải máy host hay container `postgres`. Để gọi sang container PostgreSQL trong cùng mạng nội bộ Docker Compose, phải dùng tên service là **`postgres`** (`jdbc:postgresql://postgres:5432/appdb`).
4. `depends_on` mặc định chỉ đảm bảo container `postgres` đã ở trạng thái *started* (tiến trình vừa bật), chưa chắc PostgreSQL đã hoàn tất khởi tạo DB và sẵn sàng nhận kết nối TCP. Phải kết hợp `healthcheck` (`pg_isready`) và `condition: service_healthy` để Docker đợi đến khi Postgres thực sự sẵn sàng rồi mới bật `app`.
5. Mở `*` công khai sẽ phơi bày các endpoint cực kỳ nhạy cảm như `/actuator/env` (biến môi trường/cấu hình), `/actuator/heapdump` (toàn bộ bộ nhớ RAM của ứng dụng, có thể rút trích mật khẩu/token), `/actuator/mappings`, `/actuator/shutdown` → rủi ro rò rỉ dữ liệu và chiếm quyền nghiêm trọng.
6. **Eureka** là *Service Registry / Discovery* — nơi các microservice đăng ký địa chỉ IP/Port của mình và tra cứu địa chỉ của nhau theo tên dịch vụ. **Spring Cloud Gateway** là *API Gateway* đứng ở rìa ngoài cùng tiếp nhận mọi request từ Client/Frontend, thực hiện định tuyến, xác thực JWT, Rate Limiting rồi chuyển tiếp vào các microservice bên trong (thường tra cứu địa chỉ thông qua Eureka).

</details>

---

## 3. Capstone Project Cuối Khóa: "Production-Ready Backend Chạy Bằng 1 Lệnh Docker Compose"

### Đề bài
Xây dựng hoàn chỉnh một hệ thống Backend thực chiến (ví dụ: **Hệ thống Thương mại điện tử Mini** hoặc **Hệ thống Quản lý Dự án & Đặt chỗ**), hội tụ **trọn bộ kiến thức từ Level 8 → Level 14** và có thể khởi chạy ngay trên bất kỳ máy nào có Docker bằng duy nhất 1 lệnh:

```powershell
docker compose up --build
```

### Yêu cầu kỹ thuật bắt buộc
1. **Kiến trúc & REST API chuẩn (Level 8 – 10):**
   - Java 21 + Spring Boot 3.x, cấu trúc sạch `Controller → Service → Repository`, DTO bằng `record`, Bean Validation (`jakarta.validation.*`), xử lý lỗi tập trung trả chuẩn **`ProblemDetail` (RFC 9457)**, bật **Virtual Threads** (`spring.threads.virtual.enabled=true`).
2. **Cơ sở dữ liệu & Toàn vẹn giao dịch (Level 11):**
   - PostgreSQL 16 + **Flyway** (`flyway-core` + `flyway-database-postgresql`, tối thiểu `V1__init_schema.sql`), `ddl-auto=validate`, `open-in-view=false`.
   - Quan hệ Entity chuẩn (`jakarta.persistence.*`, `FetchType.LAZY`), chống N+1 Query (`JOIN FETCH` / `@EntityGraph`), phân trang chuẩn (`Page`/`Slice`), `@Transactional` (`readOnly`, `rollbackFor`, tách bean khi cần `REQUIRES_NEW`).
3. **Bảo mật & Phân quyền (Level 12):**
   - **Spring Security 6 Lambda DSL** (`SecurityFilterChain`, Stateless, CORS an toàn), `BCryptPasswordEncoder`, `OncePerRequestFilter`, `@EnableMethodSecurity` + `@PreAuthorize`.
   - Đầy đủ luồng **JWT Access Token (ngắn hạn) + Refresh Token (lưu DB, thu hồi được khi logout)**; phân biệt chuẩn `401` và `403` bằng `ProblemDetail`.
4. **Kiểm thử & Tối ưu hiệu năng (Level 13):**
   - Bộ test chạy xanh 100% qua `mvn test`: Unit Test (JUnit 5 + Mockito), Slice Test (`@WebMvcTest` + `@MockitoBean`), và Integration Test với **Testcontainers (`postgres:16-alpine`, `@ServiceConnection`)**.
   - Áp dụng **Spring Cache** (`@Cacheable` / `@CachePut` / `@CacheEvict`), **`@Async`** cho tác vụ nền và **`@Scheduled`** dọn dẹp dữ liệu hết hạn.
5. **Đóng gói, Giám sát & Triển khai Production (Level 14):**
   - **Actuator** mở đúng `health,info,metrics` (`show-details: when-authorized`), bảo vệ hợp lý.
   - **Multi-stage `Dockerfile`** (`maven:3.9-eclipse-temurin-21` → `eclipse-temurin:21-jre-alpine`, user non-root) + `.dockerignore`.
   - **`docker-compose.yml`** (`postgres:16-alpine` có `healthcheck` + `app` có `depends_on: condition: service_healthy`, named volume, `.env.example`) và `README.md` hướng dẫn chạy + danh sách API mẫu.

---

## 4. Rubric Chấm Điểm Tốt Nghiệp Toàn Khóa (Thang 100 Điểm)

| Tiêu chí | Điểm tối đa | Yêu cầu đạt điểm tối đa |
| :--- | :---: | :--- |
| **1. Kiến trúc REST, Validation & `ProblemDetail` (L8–L10)** | 15 | Code sạch, phân tầng rõ, DTO `record`, lỗi chuẩn `ProblemDetail`, bật Virtual Threads Java 21. |
| **2. JPA, Flyway & Transaction chống N+1 (L11)** | 20 | Flyway chuẩn, `ddl-auto=validate`, `open-in-view=false`, không N+1, `@Transactional` chặt chẽ. |
| **3. Spring Security 6 & JWT Access/Refresh (L12)** | 20 | Lambda DSL chuẩn, BCrypt, Refresh Token thu hồi được, phân quyền `@PreAuthorize`, CORS an toàn. |
| **4. Testing 3 tầng & Cache / Async / Scheduled (L13)** | 20 | `mvn test` xanh 100% gồm Unit + `@WebMvcTest` (`@MockitoBean`) + Testcontainers; Cache & Async không dính Self-Invocation. |
| **5. Actuator, Multi-stage Docker & Docker Compose (L14)** | 15 | Chạy trọn vẹn bằng 1 lệnh `docker compose up --build`, healthcheck chuẩn, không lộ secret, Actuator an toàn. |
| **6. Hoàn thành bài tập & Checklist Level 14** | 10 | Đạt tối thiểu 100% Phần A, 80% Phần B, 60% Phần C ở `02-bai-tap.md` và 100% Checklist. |
| **Tổng cộng** | **100** | **Đạt >= 80/100 → CHÍNH THỨC TỐT NGHIỆP JAVA 21 + SPRING BOOT 3.x!** |

### Tiêu chí loại trực tiếp
- Không khởi chạy được hệ thống bằng `docker compose up --build` hoặc `mvn test` bị lỗi.
- Còn sử dụng bất kỳ API cũ nào đã cấm (`javax.*`, `WebSecurityConfigurerAdapter`, `.antMatchers()`, `.and()`, `@MockBean`, `ddl-auto=update` trên prod).
- Lộ mật khẩu DB hoặc `JWT_SECRET` thật trực tiếp trong `Dockerfile`, `docker-compose.yml` hay `application.yml`, hoặc mở công khai `management.endpoints.web.exposure.include=*`.
