# Level 14 — Hệ Thống Bài Tập (Cơ Bản → Nâng Cao)

> **Quy tắc làm bài:**
> - Làm lần lượt từ **Phần A → Phần B → Phần C**.
> - Yêu cầu tối thiểu để bước vào Capstone Tốt nghiệp: **100% Phần A (5/5)**, **80% Phần B (tối thiểu 3/4)**, **60% Phần C (tối thiểu 2/3)**.
> - Chỉ tham khảo [code-mau](../../level-14-production-docker-capstone/code-mau/) sau khi đã tự giải.

---

## Phần A — Cơ Bản (Bắt buộc 5/5)

### Bài A1: Tích hợp Spring Boot Actuator & Giới hạn Endpoint an toàn
- **Yêu cầu:** Thêm `spring-boot-starter-actuator` vào `pom.xml`.
  - Cấu hình trong `application.yml` chỉ mở 3 endpoint `health,info,metrics` và đặt `management.endpoint.health.show-details=when-authorized`.
  - Chạy ứng dụng và kiểm tra kết quả JSON trả về khi gọi `GET /actuator/health`.

### Bài A2: Bảo vệ Actuator Endpoints trong `SecurityFilterChain`
- **Yêu cầu:** Cập nhật `SecurityFilterChain` (Lambda DSL) sao cho:
  - `/actuator/health` được `permitAll()` để phục vụ healthcheck.
  - `/actuator/metrics/**` và `/actuator/info` yêu cầu `hasRole("ADMIN")`.
  - Kiểm chứng gọi `/actuator/metrics` không có token trả `401`, dùng token `USER` trả `403`, dùng token `ADMIN` trả `200`.

### Bài A3: Viết Multi-stage `Dockerfile` cho ứng dụng Java 21
- **Yêu cầu:** Tạo `Dockerfile` gồm 2 stage:
  - Stage 1 (`maven:3.9-eclipse-temurin-21`): copy `pom.xml`, chạy `mvn dependency:go-offline -B`, sau đó copy `src/` và chạy `mvn clean package -DskipTests`.
  - Stage 2 (`eclipse-temurin:21-jre-alpine`): copy file JAR sang `app.jar`, mở cổng `8080`, chạy bằng `ENTRYPOINT ["java", "-jar", "app.jar"]`.
  - Tạo thêm `.dockerignore` loại trừ `target/`, `.git/`, `.idea/`. Chạy `docker build -t ung-dung-spring:1.0 .` và kiểm tra kích thước image bằng `docker images`.

### Bài A4: Tách cấu hình `application-prod.yml` theo chuẩn 12-Factor App
- **Yêu cầu:** Tạo `src/main/resources/application-prod.yml`:
  - Đọc `SPRING_DATASOURCE_URL`, `SPRING_DATASOURCE_USERNAME`, `SPRING_DATASOURCE_PASSWORD`, `JWT_SECRET` từ biến môi trường (không hardcode giá trị thật).
  - Bật `spring.threads.virtual.enabled: true`, `spring.jpa.hibernate.ddl-auto: validate`, `spring.jpa.open-in-view: false`, `server.shutdown: graceful`.

### Bài A5: Khởi chạy PostgreSQL & Backend cùng lúc bằng `docker-compose.yml`
- **Yêu cầu:** Viết `docker-compose.yml` gồm 2 service:
  - `postgres` (`postgres:16-alpine`) có `healthcheck` dùng `pg_isready` và named volume lưu dữ liệu.
  - `app` (build từ `Dockerfile` hiện tại) dùng `depends_on` với `condition: service_healthy`, nối tới DB bằng `jdbc:postgresql://postgres:5432/...`.
  - Chạy thành công bằng 1 lệnh `docker compose up --build` và gọi thử `GET http://localhost:8080/actuator/health`.

---

## Phần B — Trung Bình (Tối thiểu 3/4)

### Bài B1: Chạy Container bằng User Non-Root & Thêm `HEALTHCHECK` trong Dockerfile
- **Yêu cầu:** Nâng cấp Stage 2 của `Dockerfile`:
  - Tạo nhóm và user không có quyền root (ví dụ `addgroup -S appgroup && adduser -S appuser -G appgroup`), đổi quyền sở hữu `app.jar` và chuyển sang `USER appuser`.
  - Bổ sung chỉ thị `HEALTHCHECK` gọi `/actuator/health` (bằng `wget` hoặc `curl`) và kiểm tra trạng thái `(healthy)` bằng `docker ps`.

### Bài B2: Khảo sát chỉ số vận hành thực tế qua `/actuator/metrics`
- **Yêu cầu:** Dùng token `ADMIN` gọi các endpoint:
  - `GET /actuator/metrics/jvm.memory.used`
  - `GET /actuator/metrics/http.server.requests`
  - `GET /actuator/metrics/hikaricp.connections.active`
  - Gửi khoảng 20 request vào API nghiệp vụ rồi gọi lại `/actuator/metrics/http.server.requests` và ghi nhận sự thay đổi của `COUNT` và `TOTAL_TIME`.

### Bài B3: Quản lý bí mật sạch bằng file `.env` & `.env.example`
- **Yêu cầu:** Tách toàn bộ thông tin nhạy cảm (`POSTGRES_DB`, `POSTGRES_USER`, `POSTGRES_PASSWORD`, `JWT_SECRET`) trong `docker-compose.yml` sang biến tham chiếu `${...}`.
  - Tạo file `.env.example` (mẫu không chứa mật khẩu thật để commit lên Git) và thêm `.env` vào `.gitignore`.
  - Kiểm chứng `docker compose config` đọc đúng giá trị từ `.env` mà không lộ secret trong `docker-compose.yml`.

### Bài B4: Kiểm chứng Graceful Shutdown & Dữ liệu bền vững trên Docker
- **Yêu cầu:**
  1. Tạo một vài bản ghi qua REST API trên hệ thống đang chạy bằng `docker compose up`.
  2. Chạy `docker compose down` (không thêm `-v`), rồi bật lại `docker compose up` và kiểm chứng toàn bộ dữ liệu cũ trong PostgreSQL vẫn còn nguyên vẹn nhờ named volume.
  3. Quan sát log khi dừng container để thấy thông điệp *Graceful shutdown* của Spring Boot.

---

## Phần C — Nâng Cao (Tối thiểu 2/3)

### Bài C1: Tự viết `HealthIndicator` tùy biến cho Spring Boot Actuator
- **Yêu cầu:** Tạo một `@Component` cài đặt `HealthIndicator` (ví dụ kiểm tra trạng thái dịch vụ kho/tỷ giá bên ngoài hoặc kiểm tra bảng cấu hình bắt buộc đã có dữ liệu hay chưa).
  - Trả về `Health.up().withDetail(...)` khi hợp lệ và `Health.down().withDetail(...)` khi có sự cố, rồi kiểm chứng kết quả hiển thị trong `/actuator/health` (với tài khoản `ADMIN`).

### Bài C2: Tinh chỉnh bộ nhớ JVM cho Container (`-XX:MaxRAMPercentage`)
- **Yêu cầu:** Trong `docker-compose.yml`, giới hạn RAM cho container `app` (ví dụ `mem_limit: 512m`) và truyền biến môi trường `JAVA_TOOL_OPTIONS=-XX:MaxRAMPercentage=75.0`.
  - Khởi động lại container, gọi `/actuator/metrics/jvm.memory.max` và xác minh JVM tự động giới hạn Heap theo đúng tỷ lệ RAM cấp cho container thay vì lấy theo RAM máy chủ vật lý.

### Bài C3: Thiết kế sơ đồ phân tách Microservices với Spring Cloud
- **Yêu cầu:** Dựa trên hệ thống Thương mại điện tử / Quản lý đơn hàng của bạn, vẽ sơ đồ kiến trúc (Mermaid hoặc văn bản có cấu trúc) đề xuất tách thành 3 microservice (`auth-service`, `catalog-service`, `order-service`) kết hợp **Spring Cloud Gateway**, **Eureka**, **Spring Cloud Config** và **OpenFeign**:
  - Ghi rõ mỗi service sở hữu bảng DB nào (*Database per Service*).
  - Mô tả luồng xác thực JWT đi qua Gateway và luồng `order-service` gọi `catalog-service` qua OpenFeign để kiểm tra tồn kho.
