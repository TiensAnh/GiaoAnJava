# Level 13 — Cổng Kiểm Tra Qua Cấp (Mastery Gate)

> **Điều kiện qua cấp:** Đạt **100% Checklist** + trả lời đúng các câu hỏi bẫy + đạt **>= 80/100 điểm** cho Mini-Project cuối cấp trước khi bước sang **Level 14 (Production, Docker & Capstone Cuối Khóa)**.

---

## 1. Checklist Kiến Thức Bắt Buộc (Phải Đạt 100%)

- [ ] Viết thành thạo Unit Test độc lập với **JUnit 5** (`@Test`, `@BeforeEach`, `@DisplayName`, `assertThrows`) và **Mockito** (`@ExtendWith(MockitoExtension.class)`, `@Mock`, `@InjectMocks`, `when`, `verify`).
- [ ] Phân biệt đúng mục đích và viết được Slice Test bằng **`@WebMvcTest` + `MockMvc` + `@MockitoBean`** (chuẩn Boot 3.4+) và **`@DataJpaTest`**.
- [ ] Thiết lập thành công Integration Test chạy trên PostgreSQL thật bằng **Testcontainers** (`@Testcontainers`, `@Container`, **`@ServiceConnection`**, `postgres:16-alpine`).
- [ ] Áp dụng đúng **`@EnableCaching`**, `@Cacheable`, `@CachePut`, `@CacheEvict` và tránh được lỗi dữ liệu cũ (*stale data*) cũng như bẫy Self-Invocation.
- [ ] Biết dùng **`@EnableAsync` / `@Async`** (`CompletableFuture<T>`) để tách tác vụ nền không chặn HTTP thread và **`@EnableScheduling` / `@Scheduled`** (`fixedRate`, `fixedDelay`, `cron`).

---

## 2. Câu Hỏi Bẫy Phỏng Vấn Testing, Caching & Async (6 Câu)

1. Tại sao `@WebMvcTest` chạy nhanh hơn `@SpringBootTest` rất nhiều, và khi nào thì bắt buộc phải dùng `@SpringBootTest`?
2. Trong Spring Boot 3.4+, tại sao ta dùng `@MockitoBean` thay vì `@MockBean` cũ?
3. Tại sao Integration Test dùng **Testcontainers (`postgres:16-alpine`)** đáng tin cậy hơn nhiều so với dùng cơ sở dữ liệu trong RAM **H2**?
4. Sự khác biệt quan trọng giữa `@Cacheable` và `@CachePut` là gì? Nếu dùng nhầm `@Cacheable` cho hàm `updateSanPham(...)` thì chuyện gì xảy ra?
5. Tại sao gọi `this.guiEmailAsync()` bên trong cùng một lớp `@Service` lại khiến phương thức gắn `@Async` chạy **đồng bộ** ngay trên luồng hiện tại?
6. `fixedRate = 5000` và `fixedDelay = 5000` trong `@Scheduled` khác nhau thế nào nếu bản thân tác vụ mất 3 giây để chạy xong?

<details>
<summary>Xem đáp án đối chiếu</summary>

1. `@WebMvcTest` chỉ khởi tạo tầng Web (Controller, Filter, Jackson, Validation), bỏ qua toàn bộ Service, Repository, JPA, Flyway và DB nên chạy trong 1–2 giây. Khi cần kiểm tra tích hợp thật giữa nhiều tầng (Transaction rollback, Flyway migration, SQL trên Postgres thật, luồng đăng nhập JWT đầu–cuối), bắt buộc phải dùng `@SpringBootTest` (thường kèm Testcontainers).
2. Spring Framework 6.2 / Spring Boot 3.4 giới thiệu cơ chế Bean Override chuẩn hóa mới (`org.springframework.test.context.bean.override.mockito.MockitoBean`) và đánh dấu `@MockBean` cũ là *deprecated* để tiến tới loại bỏ ở các bản sau.
3. H2 chỉ mô phỏng một phần cú pháp SQL, không hỗ trợ đầy đủ tính năng đặc thù của PostgreSQL (như `ILIKE`, `JSONB`, kiểu mảng, cơ chế lock, trigger) và nhiều script Flyway chạy được trên Postgres nhưng lỗi trên H2 (hoặc ngược lại). Testcontainers chạy đúng engine PostgreSQL thật trong Docker nên loại bỏ hiện tượng "pass test trên H2 nhưng sập trên Production".
4. `@Cacheable` kiểm tra cache trước; nếu đã có key trong cache thì **không chạy thân hàm**. Nếu gắn nhầm `@Cacheable` lên hàm `updateSanPham`, từ lần sửa thứ 2 cùng `id`, thân hàm cập nhật DB sẽ bị bỏ qua hoàn toàn! Hàm cập nhật phải dùng `@CachePut` (luôn chạy thân hàm rồi ghi đè giá trị mới vào cache).
5. Vì `@Async` (giống `@Transactional` và `@Cacheable`) hoạt động thông qua **Spring AOP Proxy**. Lời gọi nội bộ `this.guiEmailAsync()` đi thẳng trong đối tượng gốc mà không đi qua Proxy, nên Spring không chuyển tác vụ sang thread pool bất đồng bộ. Phải tách hàm `@Async` sang một bean `@Service` riêng.
6. Với `fixedRate = 5000`: lần 1 bắt đầu lúc `00:00` (chạy hết `00:03`), lần 2 bắt đầu lúc `00:05` (tính 5 giây từ lúc **bắt đầu** lần 1). Với `fixedDelay = 5000`: lần 1 chạy xong lúc `00:03`, nghỉ đủ 5 giây rồi lần 2 mới bắt đầu lúc `00:08` (tính 5 giây từ lúc **kết thúc** lần 1).

</details>

---

## 3. Mini-Project Qua Cấp: "Bộ Kiểm Thử Toàn Diện & Tăng Tốc Hệ Thống Đặt Hàng"

### Đề bài
Nâng cấp dự án REST API từ Level 11–12 thành một hệ thống có **độ tin cậy cao (Automated Testing)** và **hiệu năng tốt (Caching + Async + Scheduled)**:

1. **Bộ kiểm thử 3 tầng (chạy xanh 100% bằng `mvn test`):**
   - **Unit Test (JUnit 5 + Mockito):** Tối thiểu 8 test case bao phủ logic nghiệp vụ cốt lõi của `SanPhamService` và `DonHangService` (cả luồng thành công lẫn ngoại lệ).
   - **Web Slice Test (`@WebMvcTest` + `MockMvc` + `@MockitoBean`):** Kiểm tra validation đầu vào, mã HTTP (`200`, `201`, `400`, `404`), cấu trúc JSON và `ProblemDetail`.
   - **Integration Test (`@SpringBootTest` + `@Testcontainers` + `@ServiceConnection`):** Chạy trên `postgres:16-alpine` thật, kiểm chứng Flyway migration + tạo đơn hàng + rollback khi hết tồn kho.
2. **Tối ưu hiệu năng & Tác vụ nền:**
   - Áp dụng `@Cacheable`, `@CachePut`, `@CacheEvict` cho danh mục/sản phẩm và có test chứng minh cache hoạt động đúng (không trả dữ liệu cũ sau khi cập nhật/xóa).
   - Tách `ThongBaoAsyncService` với `@Async` (`CompletableFuture`) gửi thông báo xác nhận đơn hàng không chặn luồng đặt hàng.
   - Bổ sung 1 tác vụ `@Scheduled` (dùng `fixedDelay` hoặc `cron`) dọn dẹp các Refresh Token đã hết hạn trong DB.

---

## 4. Rubric Chấm Điểm Level 13 (Thang 100 Điểm)

| Tiêu chí | Điểm tối đa | Yêu cầu đạt điểm tối đa |
| :--- | :---: | :--- |
| **1. Unit Test (JUnit 5 + Mockito)** | 20 | Tách biệt hoàn toàn khỏi Spring Context, dùng `@ExtendWith(MockitoExtension.class)`, `when`, `verify`, `assertThrows`, cấu trúc AAA sạch. |
| **2. Slice Test (`@WebMvcTest` + `@MockitoBean` / `@DataJpaTest`)** | 20 | Dùng đúng `@MockitoBean` (Boot 3.4+), kiểm tra status + `jsonPath` + lỗi validation/`ProblemDetail`. |
| **3. Integration Test với Testcontainers (`@ServiceConnection`)** | 25 | Chạy trên `postgres:16-alpine` thật, kiểm chứng được Flyway + Transaction rollback. |
| **4. Caching (`@Cache*`), `@Async` & `@Scheduled`** | 20 | Không dính Self-Invocation, đồng bộ cache sạch (`Put`/`Evict`), `@Async` tách bean riêng, `@Scheduled` cấu hình hợp lý. |
| **5. Hoàn thành bài tập & Checklist** | 15 | Đạt tối thiểu 100% Phần A, 80% Phần B, 60% Phần C ở `02-bai-tap.md` và 100% Checklist. |
| **Tổng cộng** | **100** | **Đạt >= 80/100 → Mở khóa Level 14 (Cấp Độ Cuối Khóa)!** |

### Tiêu chí loại trực tiếp
- Sử dụng JUnit 4 (`@RunWith`) hoặc `@MockBean` cũ thay vì JUnit 5 và `@MockitoBean`.
- Integration Test chỉ dùng H2 thay vì Testcontainers PostgreSQL thật, hoặc `mvn test` có test case thất bại.
- Gọi `@Async` / `@Cacheable` nội bộ trong cùng class (Self-Invocation) khiến annotation vô tác dụng.
