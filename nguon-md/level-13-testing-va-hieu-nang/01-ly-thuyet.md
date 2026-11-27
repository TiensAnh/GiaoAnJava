# Level 13 — Kiểm Thử Tự Động (JUnit 5, Mockito, Testcontainers) & Tối Ưu Hiệu Năng

> **Mục tiêu cấp độ:** Xây dựng bộ kiểm thử tự động đáng tin cậy theo mô hình **Kim tự tháp Kiểm thử** (Unit Test → Slice Test → Integration Test với **Testcontainers** dùng PostgreSQL thật), và tối ưu tốc độ phản hồi cũng như xử lý tác vụ nền bằng **Spring Cache**, **`@Async`** và **`@Scheduled`**.

---

## 1. Kim Tự Tháp Kiểm Thử & Unit Test với JUnit 5 + Mockito

Kiểm thử tốt cần cân bằng giữa **tốc độ chạy** và **độ chân thực**:

| Tầng kiểm thử | Công cụ / Annotation | Tốc độ | Phạm vi kiểm tra |
| :--- | :--- | :--- | :--- |
| **Unit Test** (nhiều nhất) | JUnit 5 + Mockito (`@ExtendWith(MockitoExtension.class)`) | Rất nhanh (vài ms) | 1 lớp độc lập (Service, Domain), không khởi động Spring Context |
| **Slice Test** (trung bình) | `@WebMvcTest` + `MockMvc`, `@DataJpaTest` | Nhanh (1–2s) | Chỉ khởi động 1 tầng (Web MVC hoặc JPA) |
| **Integration Test** (cốt lõi) | `@SpringBootTest` + `@Testcontainers` + `@ServiceConnection` | Vừa phải | Toàn bộ luồng từ Controller → Service → JPA → Flyway → PostgreSQL thật |

### JUnit 5 & Mockito (Không dùng JUnit 4 `@RunWith`)
- **JUnit 5 (`org.junit.jupiter.api.*`):**
  - `@Test`: Đánh dấu hàm kiểm thử.
  - `@BeforeEach`: Chạy trước mỗi test case để chuẩn bị dữ liệu sạch.
  - `@DisplayName("...")`: Đặt tên mô tả dễ đọc cho báo cáo test.
  - `assertEquals`, `assertNotNull`, `assertThrows(LoiException.class, () -> ...)`: Khẳng định kết quả hoặc ngoại lệ kỳ vọng.
- **Mockito (`@ExtendWith(MockitoExtension.class)`):**
  - `@Mock`: Tạo đối tượng giả lập cho dependency (ví dụ `SanPhamRepository`).
  - `@InjectMocks`: Tạo đối tượng thật cần test (ví dụ `SanPhamService`) và tự tiêm các `@Mock` vào constructor.
  - `when(repo.findById(1L)).thenReturn(Optional.of(sp))`: Giả lập hành vi trả về (*stubbing*).
  - `verify(repo, times(1)).save(any())` hoặc `verify(repo, never()).deleteById(any())`: Kiểm chứng tương tác thực sự đã xảy ra.
- **Mô hình AAA (Arrange – Act – Assert):** Mỗi hàm test nên chia rõ 3 bước: Chuẩn bị dữ liệu/mock → Gọi hàm cần test → Kiểm chứng kết quả.

---

## 2. Slice Tests: `@WebMvcTest` + `@MockitoBean` & `@DataJpaTest`

### `@WebMvcTest` (Kiểm thử tầng Web/Controller)
- Chỉ nạp Controller được chỉ định, bộ Validation, Jackson JSON, `ControllerAdvice` và Security Filter — **không nạp Service hay Database**.
- Dùng **`MockMvc`** để gửi request HTTP giả lập (`perform(get(...))`, `perform(post(...).contentType(MediaType.APPLICATION_JSON).content(...))`) và kiểm tra status (`status().isOk()`, `status().isBadRequest()`) cùng cấu trúc JSON (`jsonPath("$.ten").value("...")`).
- **Chuẩn Spring Boot 3.4+:** Dùng **`@MockitoBean`** (`org.springframework.test.context.bean.override.mockito.MockitoBean`) để thay thế bean Service trong ApplicationContext — **không dùng `@MockBean` cũ** (đã bị *deprecated* từ Spring Boot 3.4).
- **Kiểm thử Endpoint có Spring Security:** Khi dùng `@SpringBootTest` muốn inject `MockMvc`, gắn thêm **`@AutoConfigureMockMvc`**. Để giả lập người dùng và vai trò trong bài test, có thể dùng **`@WithMockUser(username = "admin", roles = {"ADMIN"})`** (từ `spring-security-test`) hoặc tự tạo JWT hợp lệ và truyền qua header `.header("Authorization", "Bearer " + token)`.

### `@DataJpaTest` (Kiểm thử tầng JPA/Repository)
- Chỉ nạp các `@Entity`, `JpaRepository` và cấu hình JPA để test Derived Query, `@Query` JPQL/Native và quan hệ Entity.
- Mỗi hàm test mặc định chạy trong 1 transaction và tự rollback sau khi kết thúc. Khi muốn test trực tiếp với PostgreSQL thật qua Testcontainers, thêm `@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)`.

---

## 3. Integration Test Với Testcontainers & `@ServiceConnection`

Kiểm thử bằng H2 in-memory thường gây sai lệch vì cú pháp SQL, Flyway migration, kiểu dữ liệu (`JSONB`, `ILIKE`) và hành vi khóa của H2 khác xa PostgreSQL thật. **Testcontainers** giải quyết triệt để bằng cách tự bật 1 container Docker `postgres:16-alpine` sạch sẽ khi chạy test và tự dọn dẹp khi xong.

### Chuẩn cấu hình gọn nhất trên Spring Boot 3.1+
```java
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Testcontainers
class DonHangIntegrationTest {

    @Container
    @ServiceConnection
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16-alpine");
}
```
- **`@Testcontainers`** + **`@Container`**: Quản lý vòng đời container tự động. Đặt `static` để dùng chung 1 container cho tất cả các hàm test trong cùng class (nhanh hơn nhiều so với khởi động lại mỗi hàm).
- **`@ServiceConnection`** (`org.springframework.boot.testcontainers.service.connection.ServiceConnection`): Spring Boot **tự động đọc JDBC URL, username, password** từ container đang chạy và nạp vào `DataSource` (không cần viết `@DynamicPropertySource` thủ công nữa!).
- Nhờ đó, cả **Flyway migration (`V1__...`)** và **`ddl-auto=validate`** đều được kiểm chứng trên đúng PostgreSQL thật.

---

## 4. Tối Ưu Hiệu Năng Với Spring Cache Abstraction

Khi dữ liệu ít thay đổi nhưng bị đọc liên tục (danh mục sản phẩm, cấu hình hệ thống), lưu vào bộ nhớ đệm (*Cache*) giúp giảm mạnh tải lên Database.

- **Bật tính năng:** Gắn `@EnableCaching` trên lớp cấu hình hoặc lớp ứng dụng chính. Mặc định Spring Boot dùng `ConcurrentMapCacheManager` (trong RAM); khi cần mở rộng hoặc TTL có thể chuyển sang Caffeine hoặc Redis mà **không phải sửa code nghiệp vụ**.
- **3 Annotation cốt lõi:**
  - `@Cacheable(value = "sanPham", key = "#id")`: Kiểm tra cache trước; nếu có (*cache hit*) thì trả ngay không chạy thân hàm; nếu chưa có (*cache miss*) thì chạy hàm, lưu kết quả vào cache rồi trả về.
  - `@CachePut(value = "sanPham", key = "#result.id()")`: Luôn chạy thân hàm (thường dùng khi `update`) và cập nhật lại giá trị mới vào cache.
  - `@CacheEvict(value = "sanPham", key = "#id")` (hoặc `allEntries = true`): Xóa bản ghi cũ khỏi cache khi dữ liệu bị xóa hoặc thay đổi hàng loạt để tránh trả dữ liệu cũ (*stale data*).
- **Thuộc tính nâng cao của `@Cacheable`:**
  - `unless = "#result == null"`: Không lưu kết quả vào cache nếu thỏa điều kiện (ví dụ tránh cache giá trị `null`).
  - `sync = true`: Đồng bộ hóa khi *cache miss* — nếu nhiều luồng cùng hỏi 1 khóa chưa có trong cache, chỉ **1 luồng duy nhất** truy vấn DB, các luồng còn lại chờ nhận chung kết quả (chống hiện tượng *Cache Stampede*).
  - **CẢNH BÁO KỸ THUẬT:** Trong Spring Cache, **KHÔNG ĐƯỢC dùng chung `sync = true` với `unless`** trên cùng một annotation `@Cacheable` (Spring sẽ ném `IllegalStateException: A sync=true operation does not support the unless attribute`). Hãy chọn 1 trong 2 tùy theo bài toán của phương thức đó.

---

## 5. Xử Lý Bất Đồng Bộ (`@Async`) & Tác Vụ Định Kỳ (`@Scheduled`)

### Xử lý nền không chặn luồng chính với `@Async`
- Dùng cho tác vụ tốn thời gian không cần khách hàng chờ ngay (gửi email xác nhận, xuất báo cáo PDF, đẩy webhook).
- **Bật tính năng:** Gắn `@EnableAsync` trên lớp `@Configuration`.
- Gắn `@Async` lên phương thức ở `@Service` trả về `void` hoặc `CompletableFuture<T>` (trả về `CompletableFuture.completedFuture(ketQua)`).
- **Cấu hình luồng chạy & Xử lý lỗi nền:** Nên khai báo custom **`ThreadPoolTaskExecutor`** (đặt `corePoolSize`, `maxPoolSize`, `queueCapacity`, `threadNamePrefix`) hoặc bật `spring.threads.virtual.enabled=true` trên Java 21 + Spring Boot 3.2+ để `@Async` chạy trên Virtual Threads siêu nhẹ cho tác vụ I/O. Với các hàm `@Async` trả về `void` (không có `CompletableFuture` để bắt lỗi), cài đặt interface **`AsyncConfigurer`** và override `getAsyncUncaughtExceptionHandler()` trả về một **`AsyncUncaughtExceptionHandler`** để bắt và ghi log ngoại lệ tập trung.
- **Lưu ý bẫy AOP Proxy:** Giống `@Transactional`, cả **`@Cacheable`** và **`@Async`** đều hoạt động qua Spring AOP Proxy — **gọi nội bộ `this.hamAsync()` trong cùng class sẽ KHÔNG chạy bất đồng bộ / KHÔNG dùng cache**!

### Lập lịch tác vụ định kỳ với `@Scheduled`
- **Bật tính năng:** Gắn `@EnableScheduling` trên lớp `@Configuration`.
- **3 chế độ lịch chạy phổ biến:**
  - `@Scheduled(fixedRate = 60_000)`: Chạy đều đặn mỗi 60 giây tính từ **thời điểm bắt đầu** lần chạy trước.
  - `@Scheduled(fixedDelay = 60_000)`: Đợi lần chạy trước **kết thúc hoàn toàn**, nghỉ 60 giây rồi mới chạy lần tiếp theo (an toàn khi thời gian xử lý không đều).
  - `@Scheduled(cron = "0 0 2 * * *", zone = "Asia/Ho_Chi_Minh")`: Chạy theo biểu thức Cron 6 trường của Spring (`giây phút giờ ngày tháng thứ` — ví dụ 02:00 sáng mỗi ngày).
- Phương thức gắn `@Scheduled` phải trả về `void` và **không nhận tham số**.

---

## 6. Nguồn Tham Khảo Đã Đối Chiếu

- JUnit 5 Official User Guide: https://junit.org/junit5/docs/current/user-guide/
- Spring Boot Reference — *Testing Spring Boot Applications (`@WebMvcTest`, `@MockitoBean`, `@DataJpaTest`)*: https://docs.spring.io/spring-boot/reference/testing/spring-boot-applications.html
- Spring Boot Reference — *Testcontainers & `@ServiceConnection`*: https://docs.spring.io/spring-boot/reference/testing/testcontainers.html
- Spring Framework Reference — *Cache Abstraction (`@EnableCaching`, `@Cacheable`, `@CachePut`, `@CacheEvict`)*: https://docs.spring.io/spring-framework/reference/integration/cache/annotations.html
- Spring Framework Reference — *Task Execution and Scheduling (`@Async`, `@Scheduled`)*: https://docs.spring.io/spring-framework/reference/integration/scheduling.html
