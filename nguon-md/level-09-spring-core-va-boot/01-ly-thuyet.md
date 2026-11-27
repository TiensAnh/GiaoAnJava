# Level 9 — Spring Core (IoC/DI, AOP) & Spring Boot 3 (Java 21)

> **Mục tiêu cấp độ:** Hiểu thấu đáo cơ chế **IoC Container & Dependency Injection** cốt lõi của Spring Framework, làm chủ **Spring Boot 3** (Auto-configuration, Profiles, `@ConfigurationProperties` dạng Java `record`), ghi log chuẩn bằng **SLF4J**, áp dụng **Spring AOP** tách các mối quan tâm xuyên suốt, và kích hoạt **Virtual Threads** trên Spring Boot 3.2+ / Java 21.

---

## 1. Spring Core: IoC Container, Beans & Dependency Injection (DI)

Thay vì tự `new` từng đối tượng và tự nối phụ thuộc chằng chịt trong code, Spring áp dụng nguyên lý **IoC (Inversion of Control)**: trao quyền khởi tạo, quản lý vòng đời và tiêm phụ thuộc (**Dependency Injection**) cho **IoC Container**.

### `BeanFactory` vs `ApplicationContext`
- **`BeanFactory`**: Giao diện gốc cung cấp cơ chế quản lý Bean cơ bản.
- **`ApplicationContext`**: Giao diện mở rộng từ `BeanFactory` được dùng trong hầu hết ứng dụng thực tế — bổ sung thêm hỗ trợ tự động quét Component, xử lý sự kiện (*ApplicationEvent*), đa ngôn ngữ (*MessageSource*), tích hợp AOP và tải tài nguyên.

### Đăng ký Bean với Spring Container
Có 2 cách chính để một đối tượng trở thành **Spring Bean**:
1. **Stereotype Annotations** (đặt trên class do bạn tự viết, được quét tự động bởi Component Scan):
   - `@Component`: Đánh dấu một Spring Bean tổng quát.
   - `@Service`: Chuyên cho tầng xử lý nghiệp vụ (*business logic*).
   - `@Repository`: Chuyên cho tầng truy cập dữ liệu (tự động chuyển đổi lỗi DB sang `DataAccessException` của Spring).
   - `@Controller` / `@RestController`: Chuyên cho tầng điều phối web/API.
2. **Java Config (`@Configuration` + `@Bean`)**: Dùng khi cần khởi tạo Bean từ thư viện bên ngoài (không thể gắn `@Component` vào class của thư viện) hoặc khi logic khởi tạo phức tạp.

### Constructor Injection — Chuẩn Bắt Buộc Hiện Đại
- **Luôn dùng Constructor Injection với trường `private final`** thay vì Field Injection (`@Autowired` trên field).
- Khi class chỉ có **1 constructor duy nhất**, Spring tự động tiêm phụ thuộc mà **không cần viết `@Autowired`**.
- **Lý do ưu tiên Constructor Injection:**
  1. Đảm bảo tính bất biến (`final`) — phụ thuộc không thể bị thay đổi sau khi tạo.
  2. Không thể tạo đối tượng ở trạng thái thiếu phụ thuộc (tránh `NullPointerException`).
  3. Viết Unit Test thuần cực dễ (chỉ cần `new LopService(mockRepo)` không cần khởi động Spring).
  4. Phát hiện sớm lỗi phụ thuộc vòng (*Circular Dependency*) ngay lúc khởi động.

### Xử lý nhiều Bean cùng Interface: `@Primary` & `@Qualifier`
Khi có từ 2 Bean cùng cài đặt một Interface (ví dụ `EmailThongBao` và `SmsThongBao` cùng cài `DichVuThongBao`), Spring sẽ báo lỗi `NoUniqueBeanDefinitionException` nếu không chỉ rõ:
- **`@Primary`**: Đặt trên 1 Bean làm lựa chọn **mặc định** khi không có chỉ định cụ thể.
- **`@Qualifier("tenBean")`**: Đặt tại tham số constructor để chỉ định **chính xác** tên Bean cần tiêm (độ ưu tiên cao hơn `@Primary`).

### Bean Scope & Lifecycle
- **Bean Scopes:**
  - `singleton` (**mặc định**): Toàn bộ `ApplicationContext` chỉ tạo **1 thể hiện duy nhất** dùng chung → tuyệt đối **không lưu trạng thái riêng của từng request/người dùng** trong field của Singleton Bean!
  - `prototype` (khai báo bằng `@Scope("prototype")`): Mỗi lần yêu cầu từ container sẽ tạo ra **1 thể hiện mới**.
  - Các web scopes (`request`, `session`, `application`): Áp dụng trong ứng dụng web.
- **Bean Lifecycle (dùng package `jakarta.annotation.*` trên Spring Boot 3):**
  - `@PostConstruct` (`jakarta.annotation.PostConstruct`): Chạy **ngay sau** khi Bean được tạo và tiêm xong toàn bộ phụ thuộc.
  - `@PreDestroy` (`jakarta.annotation.PreDestroy`): Chạy **ngay trước** khi container đóng lại để giải phóng tài nguyên (lưu ý: chỉ gọi tự động cho `singleton`, không gọi cho `prototype`).

---

## 2. Spring Boot 3: Starters, Auto-Configuration & Cấu Hình Ngoài

### `@SpringBootApplication` & Auto-Configuration
Annotation `@SpringBootApplication` gộp 3 cơ chế cốt lõi:
1. `@SpringBootConfiguration`: Đánh dấu lớp cấu hình gốc của ứng dụng.
2. `@EnableAutoConfiguration`: Tự động cấu hình hàng loạt Bean mặc định dựa trên các thư viện hiện có trên classpath (ví dụ có `spring-boot-starter-web` sẽ tự cấu hình Tomcat nhúng và Jackson).
3. `@ComponentScan`: Tự động quét các `@Component`, `@Service`, `@Repository`, `@Controller` trong package hiện tại và mọi sub-package con.
- **Spring Boot Starters** (ví dụ `spring-boot-starter`, `spring-boot-starter-web`, `spring-boot-starter-aop`, `spring-boot-starter-test`): Là các gói dependency đã chọn sẵn bộ phiên bản tương thích, giúp tránh xung đột thư viện.

### Cấu hình bằng `application.yml` & Profiles (Chuẩn Spring Boot 3)
File `src/main/resources/application.yml` hỗ trợ cấu trúc phân cấp rõ ràng và **multi-document** (ngăn cách bằng dòng `---`).
- Kích hoạt profile bằng `spring.profiles.active` (trong YAML, biến môi trường `SPRING_PROFILES_ACTIVE`, hoặc tham số CLI `--spring.profiles.active=prod`).
- Khai báo đoạn cấu hình riêng cho từng profile trong cùng file `application.yml` **bắt buộc dùng** `spring.config.activate.on-profile` (từ Spring Boot 2.4+/3.x, thuộc tính cũ `spring.profiles` đã bị loại bỏ):
  ```yaml
  spring:
    application:
      name: ung-dung-hoc-spring
    profiles:
      active: dev
  ---
  spring:
    config:
      activate:
        on-profile: dev
  logging:
    level:
      vn.hocjava: DEBUG
  ---
  spring:
    config:
      activate:
        on-profile: prod
  logging:
    level:
      vn.hocjava: INFO
  ```
- Ngoài ra có thể tách file riêng theo quy ước `application-dev.yml`, `application-prod.yml`.

### `@ConfigurationProperties` kết hợp Java `record`
Thay vì rải `@Value("${...}")` khắp nơi (dễ gõ sai tên key, không kiểm tra kiểu tập trung), Spring Boot 3 khuyến khích gom cấu hình theo nhóm bằng Java `record`:
```java
@ConfigurationProperties(prefix = "app.thong-bao")
public record ThongBaoProperties(
        String kenhMacDinh,
        int soLanThuLaiToiDa,
        boolean batGuiThat
) {}
```
- Gắn `@ConfigurationPropertiesScan` trên lớp `@SpringBootApplication` để Spring Boot tự động quét và đăng ký các `record` có `@ConfigurationProperties` thành Bean bất biến, sẵn sàng tiêm qua Constructor Injection.

---

## 3. Ghi Log Chuẩn Với SLF4J

Trong ứng dụng Backend thực tế, **không dùng `System.out.println`** để ghi nhật ký vận hành mà dùng **SLF4J (Simple Logging Facade for Java)** kết hợp Logback (được Spring Boot cấu hình sẵn):
```java
private static final Logger log = LoggerFactory.getLogger(TenLop.class);
```
- **5 mức log theo thứ tự tăng dần:** `TRACE` → `DEBUG` → `INFO` → `WARN` → `ERROR`.
- **Dùng placeholder `{}`** thay vì nối chuỗi `+`: `log.debug("Dang xu ly don hang id={}", donHangId);` — chỉ định dạng chuỗi khi mức `DEBUG` thực sự đang bật, tối ưu hiệu năng.
- Điều chỉnh mức log theo từng package trong `application.yml`:
  ```yaml
  logging:
    level:
      root: INFO
      vn.hocjava.service: DEBUG
  ```

---

## 4. Spring AOP (Aspect-Oriented Programming)

Nhiều yêu cầu kỹ thuật như **đo thời gian thực thi**, **ghi log đầu vào/đầu ra**, **kiểm tra quyền**, **quản lý transaction** lặp lại ở rất nhiều hàm nghiệp vụ (*cross-cutting concerns*). **Spring AOP** cho phép tách các logic đó vào một lớp riêng gọi là **Aspect**, hoạt động thông qua cơ chế **Proxy** bọc quanh Spring Bean.

### Các khái niệm và Annotation chính
- Dependency: `org.springframework.boot:spring-boot-starter-aop`.
- `@Aspect` + `@Component`: Đánh dấu lớp định nghĩa các quy tắc AOP và đăng ký thành Spring Bean.
- `@Pointcut("execution(* vn.hocjava.service..*(..))")`: Định nghĩa biểu thức chọn các phương thức mục tiêu (*Join Points*) sẽ bị chặn. Ngoài `execution(...)`, có thể chọn theo Custom Annotation bằng biểu thức `@annotation(ten.day.du.CustomAnnotation)`.
- **Advice (Hành động chèn vào):**
  - `@Before("tenPointcut()")`: Chạy **trước** khi phương thức mục tiêu thực thi; có thể nhận tham số `JoinPoint` để đọc tên phương thức (`getSignature()`) và danh sách tham số đầu vào (`getArgs()`).
  - `@Around("tenPointcut()")`: Bọc **cả trước và sau** phương thức mục tiêu thông qua `ProceedingJoinPoint`; bắt buộc gọi `joinPoint.proceed()` để thực thi hàm thật và trả về kết quả của nó.

> **Lưu ý bẫy Proxy (*Self-Invocation*):** Vì Spring AOP hoạt động qua Proxy đứng bên ngoài Bean, nếu một hàm `A()` bên trong cùng 1 class gọi trực tiếp `this.B()`, lời gọi đó đi thẳng nội bộ chứ **không đi qua Proxy** nên Aspect gắn trên `B()` sẽ không được kích hoạt.

---

## 5. Kích Hoạt Virtual Threads Trong Spring Boot 3.2+ (Java 21)

Từ **Spring Boot 3.2** trở lên kết hợp **Java 21**, bạn có thể bật Virtual Threads cho toàn bộ Tomcat/Jetty, `@Async`, và các tác vụ lập lịch chỉ bằng **1 dòng cấu hình** trong `application.yml`:
```yaml
spring:
  threads:
    virtual:
      enabled: true
  main:
    # Giữ ứng dụng không thoát sớm khi chỉ còn Virtual Threads (vốn là daemon threads) đang chạy
    keep-alive: true
```
- Để kiểm chứng trực tiếp mã đang chạy trên Virtual Thread hay Platform Thread, gọi `Thread.currentThread().isVirtual()` (trả về `true` nếu là Virtual Thread).
- Lưu ý: Khi dùng `CommandLineRunner` trong ứng dụng CLI không có web server, hàm `run` mặc định chạy trên luồng `main` (Platform Thread), còn các tác vụ gửi vào `TaskExecutor` của Spring Boot (khi đã bật `spring.threads.virtual.enabled=true`) hoặc request HTTP trên Tomcat sẽ chạy trên Virtual Thread.

---

## 6. Nguồn Tham Khảo Đã Đối Chiếu

- Spring Framework Reference — *The IoC Container (Beans, DI, Scopes, Lifecycle)*: https://docs.spring.io/spring-framework/reference/core/beans.html
- Spring Framework Reference — *Aspect Oriented Programming with Spring (AOP)*: https://docs.spring.io/spring-framework/reference/core/aop.html
- Spring Boot Reference — *Externalized Configuration (`application.yml`, `@ConfigurationProperties`)*: https://docs.spring.io/spring-boot/reference/features/external-config.html
- Spring Boot Reference — *Profiles (`spring.config.activate.on-profile`)*: https://docs.spring.io/spring-boot/reference/features/profiles.html
- Spring Boot Reference — *Logging (SLF4J & Logback)*: https://docs.spring.io/spring-boot/reference/features/logging.html
