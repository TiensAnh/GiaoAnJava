# Level 13 — Hệ Thống Bài Tập (Cơ Bản → Nâng Cao)

> **Quy tắc làm bài:**
> - Làm lần lượt từ **Phần A → Phần B → Phần C**.
> - Yêu cầu tối thiểu để vượt qua Level 13: **100% Phần A (5/5)**, **80% Phần B (tối thiểu 3/4)**, **60% Phần C (tối thiểu 2/3)**.
> - Bắt buộc dùng **JUnit 5**, **Mockito (`@ExtendWith(MockitoExtension.class)`)**, **`@MockitoBean`** (không dùng `@MockBean` cũ hay JUnit 4 `@RunWith`) và **Testcontainers `@ServiceConnection`**.
> - Chỉ tham khảo [code-mau](../../level-13-testing-va-hieu-nang/code-mau/) sau khi đã tự giải.

---

## Phần A — Cơ Bản (Bắt buộc 5/5)

### Bài A1: Unit Test cho tầng Service bằng JUnit 5 + Mockito
- **Yêu cầu:** Viết `SanPhamServiceTest` gắn `@ExtendWith(MockitoExtension.class)`, dùng `@Mock` cho `SanPhamRepository` và `@InjectMocks` cho `SanPhamService`.
  - Viết tối thiểu 4 test case có `@DisplayName` rõ ràng theo mô hình AAA:
    1. Tìm thấy sản phẩm theo ID trả về đúng DTO.
    2. Không tìm thấy sản phẩm ném đúng ngoại lệ bằng `assertThrows`.
    3. Tạo sản phẩm mới thành công và kiểm chứng `verify(repository, times(1)).save(...)`.
    4. Tạo sản phẩm trùng mã ném ngoại lệ và kiểm chứng `verify(repository, never()).save(...)`.

### Bài A2: Slice Test cho Controller bằng `@WebMvcTest`, `MockMvc` & `@MockitoBean`
- **Yêu cầu:** Viết `SanPhamControllerTest` gắn `@WebMvcTest(SanPhamController.class)` và inject `MockMvc`.
  - Dùng `@MockitoBean` (`org.springframework.test.context.bean.override.mockito.MockitoBean`) cho `SanPhamService`.
  - Kiểm tra 3 kịch bản: `GET /api/san-pham/{id}` trả `200 OK` đúng `jsonPath`, `POST /api/san-pham` thiếu trường bắt buộc trả `400 Bad Request` (kiểm tra Bean Validation), và `GET` ID không tồn tại trả `404 Not Found` theo chuẩn `ProblemDetail`.

### Bài A3: Kiểm thử tầng JPA bằng `@DataJpaTest`
- **Yêu cầu:** Viết `SanPhamRepositoryTest` gắn `@DataJpaTest` để kiểm chứng các Derived Query và `@Query` JPQL (ví dụ lọc theo giá, tìm theo mã, sắp xếp và phân trang `Page`).
  - Xác nhận dữ liệu test tự rollback sạch sau mỗi phương thức.

### Bài A4: Tăng tốc đọc dữ liệu với `@EnableCaching` & `@Cacheable`
- **Yêu cầu:** Bật `@EnableCaching` trên ứng dụng.
  - Gắn `@Cacheable(value = "sanPham", key = "#id")` trên hàm đọc chi tiết sản phẩm trong `SanPhamService` (kèm 1 dòng log khi truy vấn DB thật).
  - Gọi API `GET /api/san-pham/1` hai lần liên tiếp và kiểm chứng trên log rằng DB chỉ bị truy vấn đúng **1 lần duy nhất** ở lần đầu.

### Bài A5: Tác vụ định kỳ với `@EnableScheduling` & `@Scheduled`
- **Yêu cầu:** Bật `@EnableScheduling` và tạo lớp `TacVuDinhKyComponent` chứa:
  - 1 hàm gắn `@Scheduled(fixedDelay = 10_000)` in ra thời điểm hiện tại và tổng số bản ghi sản phẩm.
  - 1 hàm gắn `@Scheduled(cron = "0 0 2 * * *", zone = "Asia/Ho_Chi_Minh")` mô phỏng dọn dẹp token hết hạn lúc 2 giờ sáng.

---

## Phần B — Trung Bình (Tối thiểu 3/4)

### Bài B1: Đồng bộ Cache hoàn chỉnh với `@CachePut` và `@CacheEvict`
- **Yêu cầu:** Mở rộng Bài A4 để xử lý triệt để vấn đề dữ liệu cũ (*stale data*):
  - Khi cập nhật giá sản phẩm (`PUT /api/san-pham/{id}`), gắn `@CachePut(value = "sanPham", key = "#result.id()")` để cập nhật ngay giá trị mới vào cache.
  - Khi xóa sản phẩm (`DELETE /api/san-pham/{id}`), gắn `@CacheEvict(value = "sanPham", key = "#id")` để xóa khỏi cache.
  - Viết test kiểm chứng: đọc lần 1 (cache) → cập nhật giá mới → đọc lần 2 phải nhận ngay giá mới mà không trả giá cũ.

### Bài B2: Integration Test với Testcontainers (`postgres:16-alpine`) & `@ServiceConnection`
- **Yêu cầu:** Viết `DonHangIntegrationTest` gắn `@SpringBootTest(webEnvironment = RANDOM_PORT)` và `@Testcontainers`:
  - Khai báo `static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16-alpine")` gắn `@Container` và `@ServiceConnection`.
  - Kiểm chứng toàn bộ chuỗi: Flyway tự chạy `V1__init_schema.sql` trên Postgres thật → gọi API `POST` tạo dữ liệu → gọi `GET` đọc lại đúng dữ liệu đã lưu.

### Bài B3: Gửi thông báo bất đồng bộ bằng `@EnableAsync` & `@Async`
- **Yêu cầu:** Bật `@EnableAsync` và tạo `ThongBaoAsyncService` với hàm `guiEmailXacNhanDonHang(String email, String maDon)` gắn `@Async`, trả về `CompletableFuture<String>`, bên trong giả lập trễ 1 giây (`Thread.sleep(1000)`).
  - Khi `DonHangService.taoDonHang(...)` gọi `thongBaoAsyncService.guiEmailXacNhanDonHang(...)`, kiểm chứng API tạo đơn hàng phản hồi ngay (< 100ms) và tên luồng chạy `guiEmailXacNhanDonHang` khác với luồng HTTP request.

### Bài B4: Kiểm thử Endpoint có bảo mật Spring Security bằng `MockMvc`
- **Yêu cầu:** Trong `@WebMvcTest` (hoặc `@SpringBootTest` + `@AutoConfigureMockMvc`), viết test kiểm chứng:
  - Gọi endpoint bảo vệ không có xác thực → nhận `401 Unauthorized`.
  - Gọi endpoint `ADMIN` với người dùng vai trò `USER` → nhận `403 Forbidden`.
  - Gọi endpoint `ADMIN` với người dùng vai trò `ADMIN` → nhận `200 OK`.

---

## Phần C — Nâng Cao (Tối thiểu 2/3)

### Bài C1: Test xác minh chống N+1 Query & Rollback Transaction trên PostgreSQL thật
- **Yêu cầu:** Dùng Testcontainers (`@ServiceConnection`) viết 2 bài integration test tự động:
  1. Kiểm chứng khi `DonHangService.taoDonHang(...)` gặp lỗi ở bước cuối, toàn bộ thay đổi tồn kho trước đó đều bị rollback (số lượng tồn kho trong DB giữ nguyên).
  2. Kiểm chứng bảng `nhat_ky_giao_dich` (ghi qua `REQUIRES_NEW`) vẫn có bản ghi mới dù giao dịch chính đã rollback.

### Bài C2: Xử lý lỗi trong `@Async` & Tùy biến `TaskExecutor`
- **Yêu cầu:**
  - Khai báo `AsyncConfigurer` với `AsyncUncaughtExceptionHandler` để bắt và ghi log mọi ngoại lệ chưa được xử lý trong các hàm `@Async` trả về `void`.
  - Tạo custom `ThreadPoolTaskExecutor` (hoặc bật `spring.threads.virtual.enabled=true` trên Java 21) có tiền tố tên luồng rõ ràng (ví dụ `"async-worker-"`), và viết test xác minh lỗi trong hàm `@Async` không làm sập luồng chính.

### Bài C3: Chống Cache Stampede (`sync = true`) & Lọc Cache có điều kiện (`unless`)
- **Yêu cầu:**
  1. Trên phương thức đọc chi tiết sản phẩm chống Cache Stampede, gắn `@Cacheable(value = "sanPhamSync", key = "#id", sync = true)` (**lưu ý:** không dùng kèm `unless` vì Spring không hỗ trợ `sync = true` cùng `unless`). Viết test chạy đồng thời 10 luồng cùng gọi `layChiTiet(1L)` lần đầu tiên và xác minh nhờ `sync = true`, Repository chỉ bị gọi đúng **1 lần duy nhất** thay vì 10 lần cùng lúc.
  2. Trên một phương thức `@Cacheable` riêng khác (không bật `sync`), sử dụng `unless = "#result == null"` và viết test xác minh giá trị `null` không bị lưu vào cache.
