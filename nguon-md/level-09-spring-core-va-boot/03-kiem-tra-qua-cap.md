# Level 9 — Cổng Kiểm Tra Qua Cấp (Mastery Gate)

> **Điều kiện mở khóa Level 10 (REST API, Validation & ProblemDetail):** Hoàn thành **100% Checklist**, trả lời đúng các câu hỏi bẫy và đạt tối thiểu **80/100 điểm** ở Mini-Project cuối cấp mà không vi phạm tiêu chí loại trực tiếp.

---

## 1. Checklist Kiến Thức Bắt Buộc (Phải Đạt 100%)

- [ ] Giải thích rõ nguyên lý IoC/DI, sự khác nhau giữa `BeanFactory` và `ApplicationContext`, và phân biệt vai trò của `@Component`, `@Service`, `@Repository`, `@Controller`, `@Configuration` + `@Bean`.
- [ ] Áp dụng 100% **Constructor Injection (`private final`)**, biết dùng `@Primary` và `@Qualifier` khi có nhiều Bean cùng Interface.
- [ ] Phân biệt chính xác Bean Scope (`singleton` vs `prototype`) và dùng đúng vòng đời `@PostConstruct`, `@PreDestroy` từ `jakarta.annotation.*`.
- [ ] Cấu hình sạch bằng `application.yml`, dùng đúng `spring.profiles.active` và `spring.config.activate.on-profile`, ánh xạ cấu hình bằng `@ConfigurationProperties` dạng Java `record` + `@ConfigurationPropertiesScan`.
- [ ] Ghi log chuẩn bằng SLF4J (`LoggerFactory`, placeholder `{}`), điều khiển `logging.level.<package>` theo profile.
- [ ] Xây dựng được `@Aspect` với `@Pointcut`, `@Before`, `@Around` (`ProceedingJoinPoint`), hiểu bẫy *self-invocation* của Spring AOP Proxy.
- [ ] Kích hoạt được Virtual Threads bằng `spring.threads.virtual.enabled=true` (và `spring.main.keep-alive=true`) và kiểm chứng bằng `Thread.currentThread().isVirtual()`.

---

## 2. Câu Hỏi Bẫy Phỏng Vấn Spring Core & Spring Boot 3 (6 Câu)

1. Tại sao trong Spring Boot hiện đại không nên dùng Field Injection (`@Autowired` trực tiếp trên field) mà phải dùng Constructor Injection?
2. Chuyện gì xảy ra nếu bạn lưu thông tin người dùng hiện tại (ví dụ `private String currentUser;`) làm biến instance trong một `@Service` có scope mặc định (`singleton`)?
3. Tại sao phương thức gắn `@PreDestroy` trên một Bean `@Scope("prototype")` không được Spring Container tự động gọi khi tắt ứng dụng?
4. Tại sao trong Spring Boot 3 khi cấu hình multi-document YAML phải dùng `spring.config.activate.on-profile` thay vì `spring.profiles`?
5. Tại sao khi phương thức `A()` gọi `this.B()` trong cùng một `@Service`, các Aspect AOP (như đo thời gian hoặc `@Transactional`) gắn trên `B()` lại không có tác dụng?
6. Khi bật `spring.threads.virtual.enabled=true`, tại sao nhiều ứng dụng Spring Boot không có web server lại cần thêm `spring.main.keep-alive=true`?

<details>
<summary>Xem đáp án đối chiếu</summary>

1. Field Injection giấu kín phụ thuộc, không cho khai báo `final` (mất tính bất biến), khó viết Unit Test thuần (phải dùng Reflection hoặc khởi động Spring), và dễ bỏ sót phụ thuộc dẫn đến `NullPointerException`. Constructor Injection khắc phục triệt để cả 4 nhược điểm này.
2. Vì Singleton Bean chỉ có **1 thể hiện duy nhất** dùng chung cho mọi luồng/request. Lưu trạng thái người dùng trong field sẽ gây **Race Condition** và rò rỉ dữ liệu người dùng này sang người dùng khác. Singleton Bean phải giữ trạng thái không đổi (*stateless*).
3. Với `prototype`, Spring chỉ tạo, tiêm phụ thuộc, chạy `@PostConstruct` rồi trao hoàn toàn quyền sở hữu đối tượng cho nơi gọi và không giữ tham chiếu quản lý nữa; do đó container không theo dõi để gọi `@PreDestroy` khi đóng ứng dụng.
4. Từ Spring Boot 2.4 và đặc biệt trên Spring Boot 3.x, thuộc tính cũ `spring.profiles` đã bị loại bỏ hoàn toàn để thống nhất cơ chế kích hoạt tài liệu cấu hình sang `spring.config.activate.on-profile`. Dùng khóa cũ sẽ gây lỗi khởi động `InvalidConfigDataPropertyException`.
5. Spring AOP tạo ra một **Proxy** bao quanh Bean thật. Lời gọi từ bên ngoài đi qua Proxy nên Aspect được kích hoạt; nhưng lời gọi `this.B()` từ bên trong chính đối tượng thật đã bỏ qua Proxy, nên không có Advice nào được chèn vào.
6. Vì Virtual Threads trong Java 21 luôn là **daemon threads** — JVM sẽ tự động thoát ngay khi không còn non-daemon thread nào chạy. Thuộc tính `spring.main.keep-alive=true` giúp Spring Boot giữ một non-daemon thread sống để ứng dụng không tự tắt sớm trong khi Virtual Threads đang xử lý tác vụ.

</details>

---

## 3. Mini-Project Cuối Cấp: "Hệ Thống Điều Phối Thông Báo Đa Kênh (Spring Boot 3 + AOP + Virtual Threads)"

### Đề bài
Xây dựng một ứng dụng **Spring Boot 3 (Java 21)** chạy qua `CommandLineRunner` (chưa cần REST Controller — sẽ mở rộng ở Level 10) mô phỏng hệ thống gửi thông báo đa kênh:

1. **Kiến trúc IoC/DI chuẩn:**
   - Interface `KenhGuiThongBao` có 2 cài đặt: `EmailKenhGui` (`@Primary`) và `SmsKenhGui` (`@Qualifier("smsKenhGui")`).
   - `DieuPhoiThongBaoService` tiêm cả 2 kênh cùng `ThongBaoConfigProperties` (Java `record` gắn `@ConfigurationProperties`) bằng **Constructor Injection (`private final`)**.
   - Có 1 lớp `@Configuration` đăng ký `@Bean` cho thành phần định dạng nội dung, và sử dụng `@PostConstruct`/`@PreDestroy` (`jakarta.annotation.*`) để ghi log vòng đời khởi tạo/đóng hệ thống.
2. **Cấu hình Profiles & Logging chuẩn:**
   - File `application.yml` multi-document dùng `spring.config.activate.on-profile` cho `dev` (mô phỏng nhanh, log `DEBUG`) và `prod` (cấu hình chặt hơn, log `INFO`).
   - 100% ghi log bằng SLF4J, không dùng `System.out.println`.
3. **Spring AOP thực chiến:**
   - Tạo 1 `@Aspect` có `@Pointcut` cho tầng `service`, dùng `@Around` đo thời gian chạy của từng lần gửi thông báo và ghi log tên phương thức + thời gian (ms), đồng thời cảnh báo `WARN` nếu vượt ngưỡng cấu hình.
4. **Chạy song song với Virtual Threads:**
   - Bật `spring.threads.virtual.enabled=true` và `spring.main.keep-alive=true`.
   - Gửi đồng thời 20 thông báo giả lập độ trễ mạng qua `TaskExecutor` của Spring Boot, ghi log xác nhận `Thread.currentThread().isVirtual() == true`.

---

## 4. Rubric Chấm Điểm (Thang 100 Điểm)

| Tiêu chí | Điểm tối đa | Yêu cầu đạt điểm tối đa |
| :--- | :---: | :--- |
| **1. IoC/DI, Scope & Lifecycle chuẩn** | 25 | 100% Constructor Injection (`private final`), dùng đúng `@Primary`/`@Qualifier`, `@Configuration`/`@Bean`, `jakarta.annotation.PostConstruct`/`PreDestroy`. |
| **2. Spring Boot 3 Config, Profiles & SLF4J** | 25 | `application.yml` chuẩn `spring.config.activate.on-profile`, `@ConfigurationProperties` bằng Java `record` + `@ConfigurationPropertiesScan`, log 100% SLF4J. |
| **3. Spring AOP (`@Aspect`, `@Pointcut`, `@Around`)** | 20 | Aspect tách gọn, gọi `joinPoint.proceed()` đúng cách, không dính lỗi self-invocation, đo và ghi log thời gian chính xác. |
| **4. Virtual Threads trên Spring Boot 3.2+** | 15 | Bật đúng thuộc tính, kiểm chứng được `isVirtual() == true` trong log thực tế khi chạy đồng thời. |
| **5. Hoàn thành bài tập & Checklist** | 15 | Đạt tối thiểu 100% Phần A, 80% Phần B, 60% Phần C ở `02-bai-tap.md` và 100% Checklist. |
| **Tổng cộng** | **100** | **Đạt >= 80/100 → Mở khóa Level 10!** |

### Tiêu chí loại trực tiếp
- Sử dụng Field Injection (`@Autowired` trên biến thành viên) hoặc import gói cũ `javax.annotation.*`.
- Sử dụng khóa cấu hình cũ `spring.profiles: ...` thay vì `spring.config.activate.on-profile`.
- Dùng `System.out.println` thay cho SLF4J trong các lớp Service/Aspect.
