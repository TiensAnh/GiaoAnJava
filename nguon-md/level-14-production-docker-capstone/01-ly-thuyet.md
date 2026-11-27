# Level 14 — Production-Ready Backend: Actuator, Docker Multi-stage, Docker Compose & Định Hướng Microservices

> **Mục tiêu cấp độ:** Đưa ứng dụng Spring Boot 3.x lên chuẩn **Production-Ready** với **Spring Boot Actuator** (giám sát sức khỏe và chỉ số vận hành), đóng gói nhẹ và tối ưu cache bằng **Multi-stage Dockerfile (Java 21)**, triển khai toàn bộ hệ thống (Backend + PostgreSQL) chỉ với 1 lệnh **`docker compose up --build`**, và nắm vững bản đồ kiến trúc **Microservices với Spring Cloud** cho chặng đường tiếp theo.

---

## 1. Giám Sát Hệ Thống Với Spring Boot Actuator

Khi ứng dụng chạy trên máy chủ thực tế, đội vận hành (DevOps) và hệ thống điều phối container (Docker/Kubernetes) cần biết ứng dụng còn sống hay không, kết nối DB có ổn không, RAM/CPU đang dùng bao nhiêu. **`spring-boot-starter-actuator`** cung cấp sẵn các endpoint quản trị chuẩn hóa cho việc đó.

### Cấu hình an toàn cho Production (`application-prod.yml`)
```yaml
management:
  endpoints:
    web:
      exposure:
        include: health,info,metrics
  endpoint:
    health:
      show-details: when-authorized
```
- **Nguyên tắc tối thiểu hóa bề mặt tấn công:** Tuyệt đối **không đặt `include: "*"`** trên Production (vì sẽ làm lộ `/actuator/env`, `/actuator/beans`, `/actuator/heapdump` chứa thông tin nhạy cảm). Chỉ mở đúng các endpoint cần thiết như `health`, `info`, `metrics`.
- **`/actuator/health`:** Kiểm tra trạng thái tổng thể (`UP` / `DOWN`), bao gồm cả tình trạng kết nối PostgreSQL, dung lượng ổ đĩa. Khi đặt `show-details: when-authorized`, người dùng chưa đăng nhập chỉ thấy `{"status": "UP"}`, còn tài khoản được cấp quyền mới thấy chi tiết từng thành phần.
- **`/actuator/metrics`:** Cung cấp chỉ số JVM (`jvm.memory.used`), số request HTTP (`http.server.requests`), trạng thái kết nối HikariCP (`hikaricp.connections.active`) — dễ dàng tích hợp với Prometheus & Grafana.
- Kết hợp với **Spring Security 6**: cho phép `permitAll()` với `/actuator/health` (để Docker/Load Balancer gọi *healthcheck*), còn `/actuator/metrics` và `/actuator/info` chỉ cho `hasRole("ADMIN")`.
- **Tùy biến `HealthIndicator`:** Bạn có thể tạo một `@Component` cài đặt `org.springframework.boot.actuate.health.HealthIndicator` và override `health()` để tự kiểm tra phụ thuộc nghiệp vụ (trả về `Health.up().withDetail("trangThai", "OK").build()` hoặc `Health.down().withDetail("lyDo", "...").build()`); Spring Boot sẽ tự gộp kết quả đó vào `/actuator/health`.

---

## 2. Đóng Gói Tối Ưu Với Multi-Stage Dockerfile (Java 21)

Nếu đóng gói cả Maven + JDK + mã nguồn vào một Docker image duy nhất, kích thước image sẽ lên tới **600–800 MB** và chứa nhiều công cụ thừa gây rủi ro bảo mật. **Multi-stage Build** tách quá trình đóng gói thành 2 giai đoạn:

1. **Stage 1 (`builder`) — Dùng `maven:3.9-eclipse-temurin-21`:**
   - Copy riêng file `pom.xml` trước, rồi chạy `mvn dependency:go-offline -B` để Docker **lưu cache tầng thư viện** (lần build sau chỉ sửa code Java sẽ không phải tải lại hàng trăm file `.jar`!).
   - Sau đó mới copy thư mục `src/` và chạy `mvn clean package -DskipTests`.
2. **Stage 2 (`runtime`) — Dùng `eclipse-temurin:21-jre-alpine`:**
   - Chỉ chứa **JRE 21 tối giản** (không có Maven, không có trình biên dịch `javac`, không có mã nguồn), kích thước image giảm xuống còn khoảng **~150–200 MB**.
   - Chỉ copy duy nhất file `target/*.jar` từ stage `builder` sang thành `app.jar`.
   - Nên tạo user thường (non-root) để chạy container và dùng `ENTRYPOINT ["java", "-jar", "app.jar"]` dạng *exec form* (giúp JVM nhận trực tiếp tín hiệu `SIGTERM` để *graceful shutdown* khi Docker dừng container).
   - Tạo file `.dockerignore` (loại trừ `target/`, `.git/`, `.idea/`, `*.md`) để tăng tốc build và tránh rò rỉ file thừa vào build context.

---

## 3. Điều Phối Toàn Hệ Thống Với Docker Compose & Healthcheck

**Docker Compose** cho phép mô tả toàn bộ dịch vụ (Backend + PostgreSQL) trong 1 file `docker-compose.yml` và khởi chạy đồng bộ bằng `docker compose up --build`.

### Xử lý thứ tự khởi động chuẩn (`healthcheck` + `condition: service_healthy`)
- Một lỗi rất hay gặp là container `app` khởi động nhanh hơn `postgres`, cố kết nối DB khi Postgres chưa sẵn sàng rồi văng lỗi sập ngay.
- Chỉ khai báo `depends_on: [postgres]` là **chưa đủ** vì Docker chỉ đợi container `postgres` vừa bật tiến trình chứ chưa đợi Postgres sẵn sàng nhận kết nối SQL.
- **Cách đúng chuẩn:**
  1. Khai báo `healthcheck` trên service `postgres` (`postgres:16-alpine`) bằng lệnh `pg_isready -U ${POSTGRES_USER} -d ${POSTGRES_DB}`.
  2. Trên service `app`, khai báo:
     ```yaml
     depends_on:
       postgres:
         condition: service_healthy
     ```
- **Tách biến môi trường chuẩn 12-Factor App:** Không hardcode mật khẩu DB hay JWT Secret trong `application.yml`. Truyền qua biến môi trường trong `docker-compose.yml` (hoặc file `.env` không commit lên Git):
  - `SPRING_PROFILES_ACTIVE=prod`
  - `SPRING_DATASOURCE_URL=jdbc:postgresql://postgres:5432/ten_db` *(lưu ý hostname là tên service `postgres` trong mạng nội bộ Docker, **không phải `localhost`**!)*
  - `SPRING_DATASOURCE_USERNAME`, `SPRING_DATASOURCE_PASSWORD`
  - `JWT_SECRET`
- **Lưu dữ liệu bền vững:** Gắn named volume (ví dụ `postgres_data:/var/lib/postgresql/data`) để dữ liệu PostgreSQL không bị mất khi chạy `docker compose down`.

---

## 4. Checklist Cấu Hình Production Cho Spring Boot 3.x (Java 21)

Trước khi triển khai thực tế, rà soát các cấu hình cốt lõi trong `application-prod.yml`:
- `spring.threads.virtual.enabled: true`: Bật **Virtual Threads của Java 21** giúp Tomcat và `@Async` xử lý đồng thời hàng chục nghìn kết nối I/O với mức tốn RAM thấp.
- `spring.jpa.hibernate.ddl-auto: validate` và `spring.jpa.open-in-view: false`: Bắt buộc dùng **Flyway** quản lý schema và không giữ kết nối DB mở ở tầng Web.
- `server.shutdown: graceful` và `spring.lifecycle.timeout-per-shutdown-phase: 30s`: Khi dừng container, chờ các request đang chạy hoàn tất tối đa 30 giây thay vì cắt ngang giữa chừng.
- **Giới hạn bộ nhớ JVM trong Container:** Khi chạy trong Docker có giới hạn RAM (ví dụ `mem_limit: 512m`), truyền biến môi trường **`JAVA_TOOL_OPTIONS=-XX:MaxRAMPercentage=75.0`** để JVM tự tính Heap tối đa theo đúng 75% lượng RAM cấp cho container (chừa phần còn lại cho Metaspace, Stack và OS tránh bị OOM-Killed).
- Không bật `spring.jpa.show-sql: true` và không trả `stacktrace` ra JSON lỗi (`server.error.include-stacktrace: never`).

---

## 5. Định Hướng Kiến Trúc Microservices Với Spring Cloud

Khi hệ thống phát triển lớn (nhiều team cùng phát triển, nhu cầu scale độc lập từng nghiệp vụ như Đơn hàng, Thanh toán, Thông báo), kiến trúc **Modular Monolith** có thể tiến hóa sang **Microservices**. Hệ sinh thái **Spring Cloud** cung cấp các mảnh ghép chuẩn hóa:

| Thành phần Spring Cloud | Vai trò chính trong hệ thống Microservices |
| :--- | :--- |
| **Spring Cloud BOM** | Quản lý đồng bộ phiên bản tương thích giữa các module Spring Cloud với phiên bản Spring Boot hiện tại (tránh xung đột dependency). |
| **Spring Cloud Config** | Tập trung hóa toàn bộ file cấu hình của hàng chục microservice tại một kho lưu trữ (Git) và cho phép cập nhật cấu hình mà không cần build lại từng service. |
| **Eureka (Service Discovery)** | Sổ danh bạ dịch vụ: các service tự đăng ký địa chỉ IP/Port khi khởi động và tự tra cứu nhau theo tên logic (ví dụ `ORDER-SERVICE`) thay vì hardcode IP. |
| **Spring Cloud Gateway** | Cổng vào duy nhất (*API Gateway*) đứng trước mọi microservice: định tuyến request, xác thực JWT tập trung, giới hạn lưu lượng (*Rate Limiting*) và xử lý CORS. |
| **OpenFeign** | Khai báo gọi HTTP giữa các microservice bằng Java Interface gọn gàng (`@FeignClient`), tích hợp cân bằng tải (*Load Balancing*) và mạch ngắt (*Circuit Breaker* với Resilience4j). |

> **Lời khuyên kiến trúc thực tế:** Đừng vội chia Microservices khi hệ thống còn nhỏ. Hãy làm thật tốt một **Modular Monolith sạch sẽ** (đúng kiến trúc 3 tầng, Flyway, Security, Testcontainers, Docker) trước — đó chính là nền tảng vững chắc nhất để tách Microservices khi thực sự cần.

---

## 6. Nguồn Tham Khảo Đã Đối Chiếu

- Spring Boot Reference — *Spring Boot Actuator Endpoints*: https://docs.spring.io/spring-boot/reference/actuator/endpoints.html
- Docker Official Docs — *Multi-stage Builds*: https://docs.docker.com/build/building/multi-stage/
- Docker Compose Official Docs — *Control Startup and Shutdown Order (`healthcheck` & `service_healthy`)*: https://docs.docker.com/compose/how-tos/startup-order/
- Spring Cloud Official Project Portal: https://spring.io/projects/spring-cloud
