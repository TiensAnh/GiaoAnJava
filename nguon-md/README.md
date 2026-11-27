# Giáo Án Học Java Core & Spring Boot 3.x — Từ Con Số 0 Đến Backend Thực Chiến (Java 21 LTS)

Giáo án tự học và giảng dạy **Java Core → Spring Boot 3.x** được thiết kế theo mô hình **Mastery Gate (Qua cấp có điều kiện)**: người học đi từ con số 0 tuyệt đối, rèn bài tập từ **Cơ bản → Trung bình → Nâng cao** trong từng cấp độ, và chỉ mở khóa cấp độ tiếp theo khi đạt đủ **điều kiện qua cấp**.

- **Stack chuẩn:** Java 21 LTS + Spring Boot 3.x (`jakarta.*`) + Maven + PostgreSQL + Spring Data JPA + Flyway + Spring Security 6 (JWT) + JUnit 5/Mockito/Testcontainers + Docker.
- **Nguồn đối chiếu chính thống:** `dev.java`, Oracle JDK 21 Docs, `docs.spring.io`, `postgresql.org`, Flyway, JUnit 5, Testcontainers, Docker Docs, `roadmap.sh/java` & `roadmap.sh/spring-boot`. Xem chi tiết tại `00-Nguon-Tham-Khao.docx`.

---

## 1. Quy Tắc Học & Cơ Chế Qua Cấp (Mastery Gate)

### Cấu trúc thư mục
- **Ngoài cùng (thư mục gốc & từng `level-XX-*`):** Các file Word (`.docx`) để mở học trực tiếp và thư mục `code-mau/` chứa mã nguồn & file cấu hình mẫu độc lập.
- **`nguon-md/`:** Lưu toàn bộ bản gốc Markdown (`.md`) để dễ chỉnh sửa và xuất lại file Word hàng loạt bằng `python scripts/chuyen_md_sang_docx.py`.

```text
level-XX-ten-cap-do/
├── 01-ly-thuyet.docx         # Kiến thức cốt lõi, cú pháp/API chuẩn, trích dẫn nguồn
├── 02-bai-tap.docx           # File bài tập riêng: Cơ bản -> Trung bình -> Nâng cao
├── 03-kiem-tra-qua-cap.docx  # Checklist + Câu hỏi bẫy + Mini-project + Rubric chấm đạt
└── code-mau/                 # Thư mục code/config mẫu minh họa riêng biệt
```

### Phương pháp học hiệu quả (Không đọc lý thuyết 1 lèo)
- **Học cuốn chiếu từng mẩu nhỏ:** Đọc 1 mục lý thuyết (15–20 phút) → dừng lại tự gõ code và làm ngay bài tập tương ứng trong `02-bai-tap.docx`.
- **Tỷ lệ 20/80:** Tối đa 20% đọc lý thuyết, 80% tự tay gõ code và debug. Chỉ xem `code-mau/` sau khi đã tự thử sức.

### Quy định mở khóa cấp độ tiếp theo
Để được phép chuyển từ `Level N` sang `Level N+1`, người học **bắt buộc** đạt đủ 3 điều kiện sau:
1. **Hoàn thành bài tập 3 tầng** trong `02-bai-tap.docx`: **100% Cơ bản**, **>= 80% Trung bình**, **>= 60% Nâng cao**.
2. **Đạt 100% Checklist kiến thức** trong `03-kiem-tra-qua-cap.docx`.
3. **Vượt qua Mini-project / Capstone Project cuối cấp** với tối thiểu **80/100 điểm** theo Rubric và không vi phạm tiêu chí loại trực tiếp.

---

## 2. Bản Đồ Lộ Trình Trọn Bộ 15 Cấp Độ (Level 0 → Level 14)

### Giai Đoạn 1: Java Core Nền Tảng → Thành Thạo (Level 0 → Level 7)

| Cấp độ | Thư mục & Tên chặng | Trọng tâm kiến thức | Cổng qua cấp (Mini-project) | Trạng thái |
| :--- | :--- | :--- | :--- | :---: |
| **Level 0** | `level-00-nhap-mon` — Nhập môn & Môi trường | JDK/JRE/JVM, JDK 21, CLI (`javac`/`java`/`javap`), `JShell`, `Scanner`, `args`, UTF-8 Windows | Thẻ giới thiệu CLI biên dịch tách `src/` & `out/` | Hoàn thiện |
| **Level 1** | `level-01-cu-phap-nen-tang` — Cú pháp nền tảng | Biến, Primitive vs Reference, ép kiểu, toán tử, `if/else`, Switch Expressions, vòng lặp, `Method`, `Array`, `String` & `StringBuilder` | **Quản lý điểm sinh viên** (mảng song song + hàm tách module) | Hoàn thiện |
| **Level 2** | `level-02-oop-cot-loi` — OOP Cốt lõi | Class, Object, Constructor, Encapsulation, Inheritance, Polymorphism, Abstract Class vs Interface, SOLID (SRP/OCP), `static`, `final`, `Enum`, `Record` | **Quản lý Thư viện** chuẩn OOP đa hình | Hoàn thiện |
| **Level 3** | `level-03-exception-va-core-api` — Exceptions & Core API | `package`, Exception Handling, `try-with-resources`, Custom Exception, `equals`/`hashCode`, `BigDecimal`, `java.time`, Regex | **Sổ quản lý chi tiêu cá nhân** (`BigDecimal`, `LocalDateTime`, Regex) | Hoàn thiện |
| **Level 4** | `level-04-generics-va-collections` — Generics & Collections | Generics, PECS, `List`, `Set`, `Queue/Deque`, `Map` (`HashMap`), `Comparable`/`Comparator`, `Iterator`, Sequenced Collections | **Quản lý kho hàng** (Generic Repository + Collections tối ưu) | Hoàn thiện |
| **Level 5** | `level-05-functional-va-java-hien-dai` — Functional & Java 21 | Functional Interface, Lambda, Method Ref, `Optional`, `Stream API`, Collectors, `Sealed Classes`, Pattern Matching for `switch` | **Bộ phân tích dữ liệu đơn hàng** (Stream API + Pattern Matching Java 21) | Hoàn thiện |
| **Level 6** | `level-06-file-io-va-nio2` — File I/O, NIO.2 & Serialization | Byte/Char Streams, Buffered I/O, NIO.2 (`Path`, `Files`, `Files.lines`, `Files.walk`), CSV, Atomic Save, Zip, Serialization | **Quản lý danh bạ bền vững** (CSV + Atomic Save + Backup tự động) | Hoàn thiện |
| **Level 7** | `level-07-da-luong-va-jvm` — Đa luồng, Virtual Threads & JVM | Race Condition, Deadlock, `Atomic*`, `ConcurrentHashMap`, `BlockingQueue`, `ExecutorService`, `CompletableFuture`, **Virtual Threads**, JVM & GC, Annotation/Reflection, JAR | **Capstone Java Core: Batch Processor đa luồng** dùng Virtual Threads + JAR | Hoàn thiện |

### Giai Đoạn 2: Cầu Nối Backend & Spring Boot 3.x Chuyên Sâu (Level 8 → Level 14)

| Cấp độ | Thư mục & Tên chặng | Trọng tâm kiến thức | Cổng qua cấp (Mini-project / Capstone) | Trạng thái |
| :--- | :--- | :--- | :--- | :---: |
| **Level 8** | `level-08-cau-noi-backend` — Cầu nối Backend | Maven (`pom.xml`, lifecycle), Git, SQL/PostgreSQL (`JOIN`, `GROUP BY`, Index, ACID), JDBC (`PreparedStatement`, Transaction), HTTP/REST/JSON | **CLI Expense & Wallet Tracker** (Maven + PostgreSQL + JDBC Transaction) | Hoàn thiện |
| **Level 9** | `level-09-spring-core-va-boot` — Spring Core & Boot 3 | IoC/DI (Constructor Injection), Bean Scope/Lifecycle, Auto-configuration, `application.yml` & Profiles, `@ConfigurationProperties`, SLF4J, Spring AOP, Virtual Threads (`spring.threads.virtual.enabled`) | **Spring Boot Task Runner & Audit Engine** (Profiles + AOP + Virtual Threads) | Hoàn thiện |
| **Level 10** | `level-10-rest-api-va-validation` — REST API & Validation | `@RestController`, DTO `record`, `jakarta.validation` (Cascaded Validation), `@RestControllerAdvice` + `ProblemDetail` (RFC 7807), OpenAPI / Swagger UI (`springdoc`) | **Product Catalog REST API** chuẩn RESTful + `ProblemDetail` + Swagger UI | Hoàn thiện |
| **Level 11** | `level-11-spring-data-jpa-va-flyway` — Spring Data JPA & Flyway | `jakarta.persistence.*`, quan hệ Entity, chống **N+1 Query** (`JOIN FETCH`, `@EntityGraph`), `Pageable`, Projection, `@Version`, `@Transactional`, **Flyway** + `ddl-auto=validate` | **Order Management Backend** (JPA + PostgreSQL + Flyway + không N+1) | Hoàn thiện |
| **Level 12** | `level-12-spring-security-va-jwt` — Spring Security 6 & JWT | Security 6 Lambda DSL (`SecurityFilterChain`), `BCrypt`, Stateless REST, `OncePerRequestFilter`, **JWT (Access + Refresh Token Rotation)**, RBAC (`@PreAuthorize`), CORS | **Secure Auth & Role-Based API** (JWT + RBAC `USER`/`ADMIN` + CORS) | Hoàn thiện |
| **Level 13** | `level-13-testing-va-hieu-nang` — Testing & Hiệu năng | JUnit 5 + Mockito, Slice Test (`@WebMvcTest` + `@MockitoBean`, `@DataJpaTest`), Integration Test (**Testcontainers `@ServiceConnection`**), Spring Cache, `@Async`, `@Scheduled` | **High-Confidence Backend Suite** (Test 3 tầng + Cache + Async + Scheduler) | Hoàn thiện |
| **Level 14** | `level-14-production-docker-capstone` — Production, Docker & Capstone | Spring Boot Actuator (`health`, `metrics`, `HealthIndicator`), Multi-stage **Dockerfile**, **Docker Compose** (App + PostgreSQL `healthcheck`), JVM RAM trong container, định hướng Microservices (Spring Cloud) | **Capstone Tốt Nghiệp Backend:** Hệ thống Spring Boot 3.x hoàn chỉnh chạy bằng `docker compose up --build` | Hoàn thiện |

---

## 3. Bảng Theo Dõi Tiến Độ Cá Nhân

**Giai đoạn 1 — Java Core:**
- [ ] **Level 0** — Nhập môn & Môi trường (`>= 80/100`)
- [ ] **Level 1** — Cú pháp nền tảng & Tư duy lập trình (`>= 80/100`)
- [ ] **Level 2** — Lập trình hướng đối tượng (OOP) Cốt lõi (`>= 80/100`)
- [ ] **Level 3** — Xử lý lỗi, Gói & Core API thiết yếu (`>= 80/100`)
- [ ] **Level 4** — Generics & Collections Framework (`>= 80/100`)
- [ ] **Level 5** — Lập trình hàm & Java Hiện đại (`>= 80/100`)
- [ ] **Level 6** — Làm việc với File (I/O, NIO.2) & Serialization (`>= 80/100`)
- [ ] **Level 7** — Đa luồng, Virtual Threads & JVM (`>= 80/100`)

**Giai đoạn 2 — Backend & Spring Boot 3.x:**
- [ ] **Level 8** — Cầu nối Backend: Maven, Git, PostgreSQL, JDBC & HTTP (`>= 80/100`)
- [ ] **Level 9** — Spring Core & Spring Boot 3.x (`>= 80/100`)
- [ ] **Level 10** — RESTful API, Validation & ProblemDetail (`>= 80/100`)
- [ ] **Level 11** — Spring Data JPA, Transaction & Flyway (`>= 80/100`)
- [ ] **Level 12** — Spring Security 6 & JWT (`>= 80/100`)
- [ ] **Level 13** — Testing (JUnit 5, Mockito, Testcontainers) & Hiệu năng (`>= 80/100`)
- [ ] **Level 14** — Production, Docker & Capstone Backend (`>= 80/100`)

---

## 4. Lệnh Chạy Code Mẫu & Cập Nhật File Word

```powershell
# Chạy trực tiếp file code mẫu Java Core (Level 0 - Level 7) trên Java 21
java level-00-nhap-mon/code-mau/BaiMau01_XinChao.java

# Xuất lại toàn bộ file Word (.docx) sau khi chỉnh sửa bản gốc trong nguon-md/
python scripts/chuyen_md_sang_docx.py
```
