# Level 9 — Hệ Thống Bài Tập (Cơ Bản → Nâng Cao)

> **Quy tắc làm bài:**
> - Làm lần lượt từ **Phần A → Phần B → Phần C**.
> - Yêu cầu tối thiểu để mở khóa cổng kiểm tra Level 9: **100% Phần A (5/5)**, **80% Phần B (tối thiểu 3/4)**, **60% Phần C (tối thiểu 2/3)**.
> - Chỉ tham khảo [code-mau](../../level-09-spring-core-va-boot/code-mau/) sau khi đã tự thiết kế và tự viết.
> - **Bắt buộc:** Mọi Dependency Injection đều dùng **Constructor Injection (`private final`)**, tuyệt đối không dùng Field Injection `@Autowired` và không dùng `javax.*`.

---

## Phần A — Cơ Bản (Bắt buộc 5/5)

### Bài A1: Khởi tạo dự án Spring Boot 3 (Java 21) & chạy `CommandLineRunner`
- **Yêu cầu:** Tạo dự án Maven với Spring Boot 3.x (Java 21) chứa `spring-boot-starter` và lớp chính gắn `@SpringBootApplication`.
  - Tạo một `@Service` đơn giản và tiêm nó vào một Bean `CommandLineRunner` qua Constructor Injection.
  - Ghi log khởi động bằng **SLF4J** (`LoggerFactory.getLogger(...)`) ở các mức `INFO` và `DEBUG` (không dùng `System.out.println`).

### Bài A2: Đa cài đặt Interface với `@Primary` và `@Qualifier`
- **Yêu cầu:** Tạo interface `KenhThongBao` với phương thức `gui(String nguoiNhan, String noiDung)` và 2 Bean cài đặt: `EmailKenhThongBao` (gắn `@Primary`) và `SmsKenhThongBao`.
  - Tạo `ThongBaoService` tiêm cả 2 kênh: 1 tham số nhận kênh mặc định (`@Primary`), 1 tham số chỉ định rõ bằng `@Qualifier("smsKenhThongBao")`.
  - Kiểm chứng khi chạy ứng dụng rằng mỗi hàm gọi đúng kênh mong muốn.

### Bài A3: Quan sát Bean Scope (`singleton` vs `prototype`) và Lifecycle
- **Yêu cầu:** Tạo 2 Bean: `BoDemSingleton` (mặc định `singleton`) và `BoDemPrototype` (`@Scope("prototype")`).
  - Gắn `@PostConstruct` và `@PreDestroy` (từ `jakarta.annotation.*`) lên cả 2 lớp để ghi log thời điểm tạo và hủy.
  - Lấy mỗi Bean 2 lần từ `ApplicationContext`, so sánh tham chiếu (`==`) và quan sát log khi ứng dụng tắt để thấy sự khác biệt giữa `singleton` và `prototype`.

### Bài A4: Cấu hình đa môi trường bằng Profiles trong `application.yml`
- **Yêu cầu:** Viết 1 file `application.yml` dạng multi-document dùng `spring.config.activate.on-profile` cho 2 môi trường `dev` và `prod`:
  - `dev`: `logging.level.<package>: DEBUG`, bật cờ hiển thị thông tin gỡ lỗi.
  - `prod`: `logging.level.<package>: INFO`, tắt cờ gỡ lỗi.
  - Chạy thử ứng dụng lần lượt với `--spring.profiles.active=dev` và `--spring.profiles.active=prod` để kiểm chứng sự thay đổi của log.

### Bài A5: Ánh xạ cấu hình bằng `@ConfigurationProperties` với Java `record`
- **Yêu cầu:** Khai báo nhóm thuộc tính `app.thanh-toan` trong `application.yml` (gồm tên cổng thanh toán, số lần thử lại tối đa, thời gian timeout tính bằng mili-giây).
  - Tạo Java `record ThanhToanProperties(...)` gắn `@ConfigurationProperties(prefix = "app.thanh-toan")`, kích hoạt `@ConfigurationPropertiesScan` và tiêm vào một `@Service` để ghi log toàn bộ cấu hình đã nạp.

---

## Phần B — Trung Bình (Tối thiểu 3/4)

### Bài B1: Khai báo Bean thư viện ngoài bằng `@Configuration` + `@Bean`
- **Yêu cầu:** Giả lập một lớp thư viện bên thứ ba `BoMaHoaThuVienNgoai` (không gắn `@Component`, chỉ nhận khóa bí mật qua constructor).
  - Tạo lớp cấu hình `@Configuration` định nghĩa phương thức `@Bean` đọc khóa bí mật từ `@ConfigurationProperties` để khởi tạo `BoMaHoaThuVienNgoai`, sau đó tiêm Bean này vào một `@Service` qua Constructor Injection.

### Bài B2: Viết Aspect ghi log trước khi gọi hàm với `@Before` & `@Pointcut`
- **Yêu cầu:** Thêm `spring-boot-starter-aop`.
  - Tạo `@Aspect` + `@Component` định nghĩa `@Pointcut` nhắm vào toàn bộ phương thức trong package `service`.
  - Dùng `@Before` ghi log tên class, tên phương thức và danh sách tham số đầu vào (lưu ý không in dữ liệu nhạy cảm nếu tên tham số/phương thức liên quan mật khẩu).

### Bài B3: Đo thời gian thực thi phương thức bằng `@Around` & Custom Annotation
- **Yêu cầu:** Kết hợp kiến thức Level 7 (Custom Annotation `@DoThoiGian` với `@Retention(RUNTIME)`, `@Target(METHOD)`) với Spring AOP:
  - Viết `@Around("@annotation(vn.hocjava.annotation.DoThoiGian)")` dùng `ProceedingJoinPoint`, đo thời gian chạy bằng `System.nanoTime()` (quy đổi sang ms) trước và sau `joinPoint.proceed()`, rồi ghi log `INFO`.
  - Nếu phương thức chạy lâu hơn 200ms, ghi log mức `WARN` cảnh báo chậm.

### Bài B4: Kích hoạt và kiểm chứng Virtual Threads trên Spring Boot 3.2+
- **Yêu cầu:** Bật `spring.threads.virtual.enabled=true` và `spring.main.keep-alive=true` trong `application.yml`.
  - Tiêm `AsyncTaskExecutor` (hoặc `TaskExecutor` do Spring Boot tự cấu hình) vào một service và chạy song song 50 tác vụ giả lập chờ I/O (`Thread.sleep(Duration.ofMillis(100))`).
  - Trong mỗi tác vụ, ghi log `Thread.currentThread()` và kết quả `Thread.currentThread().isVirtual()` để kiểm chứng chắc chắn Spring Boot đang dùng Virtual Threads.

---

## Phần C — Nâng Cao (Tối thiểu 2/3)

### Bài C1: Tái hiện và khắc phục bẫy AOP Self-Invocation
- **Yêu cầu:** Tạo một `@Service` có 2 phương thức `xuLyChinh()` và `xuLyPhu()` (gắn `@DoThoiGian` từ Bài B3).
  1. Cho `xuLyChinh()` gọi trực tiếp `this.xuLyPhu()` và chứng minh qua log rằng Aspect trên `xuLyPhu()` **không chạy**.
  2. Tái cấu trúc bằng cách tách `xuLyPhu()` sang một `@Service` riêng (khuyến nghị) và chứng minh Aspect đã hoạt động đúng khi đi qua Spring Proxy.

### Bài C2: Hệ thống cấu hình linh hoạt nhiều tầng (Profile + Biến môi trường)
- **Yêu cầu:** Thiết kế `AppConfigProperties` (Java `record` lồng nhau) cho một dịch vụ gửi thông báo gồm 3 nhóm: `email`, `sms`, `retry`.
  - Cấu hình giá trị mặc định trong `application.yml`, ghi đè riêng cho profile `dev` và `prod` bằng `spring.config.activate.on-profile`, và chứng minh có thể ghi đè bất kỳ khóa bí mật nào bằng biến môi trường (ví dụ `APP_EMAIL_API_KEY`) mà không sửa file YAML.

### Bài C3: Aspect tự động thử lại (*Retry Aspect*) khi gặp lỗi tạm thời
- **Yêu cầu:** Tạo Custom Annotation `@TuDongThuLai(soLan = 3, choMs = 100)`.
  - Viết `@Around` Aspect bắt `RuntimeException` tạm thời từ `joinPoint.proceed()`, ghi log `WARN` mỗi lần thất bại, chờ `choMs` rồi thử lại tối đa `soLan` lần; nếu vẫn thất bại thì ném lại ngoại lệ gốc.
  - Viết 1 service giả lập thất bại 2 lần đầu và thành công ở lần thứ 3 để kiểm chứng.
