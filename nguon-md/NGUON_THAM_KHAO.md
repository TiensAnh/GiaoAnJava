# Danh Mục Nguồn Tham Khảo Java Core (Java 21 LTS)

Tài liệu này tổng hợp toàn bộ nguồn chính thống và uy tín dùng để biên soạn giáo án Java Core từ con số 0 đến thành thạo. Mọi kiến thức trong các file `01-ly-thuyet.md` đều được đối chiếu từ các nguồn dưới đây.

---

## 1. Nguồn Cốt Lõi (Chính Thống Từ Oracle & OpenJDK)

| Tên nguồn | Đường dẫn | Vai trò trong giáo án |
| :--- | :--- | :--- |
| **Dev.java — Learn Java** | https://dev.java/learn/ | Nguồn lộ trình hiện đại chính thức từ Oracle, cập nhật theo các bản Java LTS mới nhất (từ Getting Started, Language Basics đến OOP, Streams, Virtual Threads). |
| **Oracle JDK 21 Documentation** | https://docs.oracle.com/en/java/javase/21/ | Tài liệu chính thức toàn diện của JDK 21 LTS (công cụ CLI, JVM, Language Updates). |
| **Java Language Specification (JLS 21)** | https://docs.oracle.com/en/java/javase/21/specs/jls/html/index.html | Chuẩn đặc tả ngôn ngữ Java 21 (kiểu dữ liệu, ép kiểu, toán tử, quy tắc cú pháp chính xác tuyệt đối). |
| **Java SE 21 API Specification** | https://docs.oracle.com/en/java/javase/21/docs/api/index.html | Tra cứu class/method chuẩn (`java.lang.String`, `StringBuilder`, `Math`, `Arrays`, `java.util`, `java.time`, `java.nio.file`, `java.util.concurrent`). |
| **Java Language Updates (JDK 21)** | https://docs.oracle.com/en/java/javase/21/language/index.html | Tổng hợp các tính năng ngôn ngữ mới từ Java 8 đến Java 21 (`var`, Switch Expressions, Text Blocks, Records, Sealed Classes, Pattern Matching). |
| **The Java Tutorials (Classic)** | https://docs.oracle.com/javase/tutorial/ | Bộ giáo trình kinh điển của Oracle cho nền tảng Java Core (Numbers & Strings, OOP, Exceptions, Collections, I/O, Concurrency). |

---

## 2. Nguồn Lộ Trình & Thực Chiến Uy Tín

| Tên nguồn | Đường dẫn | Vai trò trong giáo án |
| :--- | :--- | :--- |
| **Java Developer Roadmap** | https://roadmap.sh/java | Khung chuẩn quốc tế giúp kiểm tra không bỏ sót chủ đề cốt lõi nào khi đi từ Beginner → Advanced. |
| **Baeldung — Java Back to Basics** | https://www.baeldung.com/java-back-to-basics | Giải thích sâu, nhiều ví dụ thực tế và các bẫy hay gặp trong Java Core. |
| **Baeldung — JVM, JRE, JDK** | https://www.baeldung.com/jvm-jre-jdk | Đối chiếu kiến trúc JDK / JRE / JVM cho Level 0 và Level 7. |
| **Baeldung — String vs StringBuilder** | https://www.baeldung.com/java-string-builder-string-buffer | Minh họa tính bất biến (Immutability), String Pool và hiệu năng nối chuỗi cho Level 1. |
| **Baeldung — Java Arrays** | https://www.baeldung.com/java-arrays | Thao tác mảng 1D/2D và lớp tiện ích `java.util.Arrays` cho Level 1. |
| **Baeldung — Switch Expressions** | https://www.baeldung.com/java-switch-expressions | So sánh `switch` cổ điển và Switch Expressions (`->`, `yield`) chuẩn Java 14–21 cho Level 1. |

---

## 3. Phân Bổ Nguồn Chi Tiết Theo Từng Cấp Độ

### Level 0 — Nhập môn & Môi trường
- Getting Started with Java & Installing JDK (`dev.java/learn/getting-started/`)
- JShell User's Guide (`docs.oracle.com/en/java/javase/21/jshell/`)
- Launching Single-File Source-Code Programs — JEP 330 (`dev.java/learn/launching-single-file-source-code-programs/`)
- Difference Between JVM, JRE, and JDK (`baeldung.com/jvm-jre-jdk`)

### Level 1 — Cú pháp nền tảng & Tư duy lập trình
- Getting to Know the Language: Variables, Primitive Types, Arrays, Operators, Control Flow (`dev.java/learn/language-basics/`)
- Numbers and Strings (`dev.java/learn/numbers-strings/`, `docs.oracle.com/javase/tutorial/java/data/`)
- Switch Expressions (`dev.java/learn/language-basics/switch-statement/`, `baeldung.com/java-switch-expressions`)
- Local Variable Type Inference `var` (`dev.java/learn/language-basics/using-var/`)
- Java SE 21 API: `java.lang.String`, `java.lang.StringBuilder`, `java.lang.Math`, `java.util.Arrays`, `java.util.Scanner`

### Level 2 → Level 7 (Đã đối chiếu đầy đủ cho toàn bộ lộ trình)
- **Level 2 (OOP):** `dev.java/learn/classes-objects/`, `dev.java/learn/inheritance/`, `dev.java/learn/records/`, `baeldung.com/java-oop`
- **Level 3 (Exceptions & Core API):** `dev.java/learn/exceptions/`, `dev.java/learn/date-time/`, `dev.java/learn/regex/`, `baeldung.com/java-equals-hashcode-contracts`
- **Level 4 (Generics & Collections):** `dev.java/learn/generics/`, `dev.java/learn/api/collections-framework/`, OpenJDK JEP 431 (Sequenced Collections), `baeldung.com/java-hashmap`
- **Level 5 (Functional & Modern Java 21):** `dev.java/learn/lambdas/`, `dev.java/learn/api/streams/`, `dev.java/learn/pattern-matching-for-switch/`, OpenJDK JEP 440 & 441
- **Level 6 (I/O & NIO.2):** `dev.java/learn/java-io/`, `baeldung.com/java-nio-2-file-api`, `baeldung.com/java-serialization`
- **Level 7 (Concurrency, Virtual Threads & JVM):** `dev.java/learn/new-features/virtual-threads/`, OpenJDK JEP 444, `docs.oracle.com/en/java/javase/21/gctuning/`, `baeldung.com/java-completablefuture`

---

## 4. Nguồn Chính Thống Cho Giai Đoạn Spring Boot 3.x (Level 8 → Level 14)

- **Lộ trình tổng thể Spring Boot:** https://roadmap.sh/spring-boot
- **Level 8 (Maven, Git, PostgreSQL, JDBC, HTTP):**
  - Apache Maven Guides: https://maven.apache.org/guides/introduction/introduction-to-the-lifecycle.html
  - Git Documentation: https://git-scm.com/doc
  - PostgreSQL Official Docs (Queries, Indexes, MVCC/Transactions): https://www.postgresql.org/docs/current/
  - Java SE 21 JDBC (`java.sql`): https://docs.oracle.com/en/java/javase/21/docs/api/java.sql/module-summary.html
  - MDN Web Docs — HTTP: https://developer.mozilla.org/en-US/docs/Web/HTTP
- **Level 9 (Spring Core, Boot 3, Profiles, AOP, Virtual Threads):**
  - Spring Framework Core (IoC & AOP): https://docs.spring.io/spring-framework/reference/core/beans.html
  - Spring Boot Externalized Config, Profiles & Logging: https://docs.spring.io/spring-boot/reference/features/external-config.html
- **Level 10 (REST API, Validation, ProblemDetail, OpenAPI):**
  - Spring Web MVC & Error Responses (RFC 7807): https://docs.spring.io/spring-framework/reference/web/webmvc/mvc-ann-rest-exceptions.html
  - Springdoc OpenAPI 3 (Swagger UI cho Boot 3): https://springdoc.org/
- **Level 11 (Spring Data JPA, Transaction & Flyway):**
  - Spring Data JPA Reference: https://docs.spring.io/spring-data/jpa/reference/
  - Spring Declarative Transaction (`@Transactional`): https://docs.spring.io/spring-framework/reference/data-access/transaction/declarative/annotations.html
  - Flyway Migrations & Spring Boot Flyway: https://documentation.red-gate.com/fd/migrations-184127470.html
- **Level 12 (Spring Security 6 & JWT):**
  - Spring Security Servlet Architecture, Authorization, Method Security & CORS: https://docs.spring.io/spring-security/reference/servlet/architecture.html
- **Level 13 (Testing, Testcontainers, Caching, Async & Scheduling):**
  - JUnit 5 User Guide: https://junit.org/junit5/docs/current/user-guide/
  - Spring Boot Testing & Testcontainers (`@ServiceConnection`): https://docs.spring.io/spring-boot/reference/testing/testcontainers.html
  - Spring Cache & Scheduling: https://docs.spring.io/spring-framework/reference/integration/cache/annotations.html
- **Level 14 (Actuator, Docker, Docker Compose & Spring Cloud):**
  - Spring Boot Actuator Endpoints: https://docs.spring.io/spring-boot/reference/actuator/endpoints.html
  - Docker Multi-stage Builds & Compose Startup Order: https://docs.docker.com/build/building/multi-stage/
  - Spring Cloud (Gateway, Config, Eureka, OpenFeign): https://spring.io/projects/spring-cloud
