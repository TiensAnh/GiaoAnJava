# Level 10 — Hệ Thống Bài Tập (Cơ Bản → Nâng Cao)

> **Quy tắc làm bài:**
> - Làm lần lượt từ **Phần A → Phần B → Phần C**.
> - Yêu cầu tối thiểu để mở khóa cổng kiểm tra Level 10: **100% Phần A (5/5)**, **80% Phần B (tối thiểu 3/4)**, **60% Phần C (tối thiểu 2/3)**.
> - Chỉ tham khảo [code-mau](../../level-10-rest-api-va-validation/code-mau/) sau khi đã tự thiết kế và tự viết.
> - **Bắt buộc:** Dùng `jakarta.validation.*`, `record` DTO, Constructor Injection (`private final`), `ProblemDetail` và `springdoc-openapi-starter-webmvc-ui`.

---

## Phần A — Cơ Bản (Bắt buộc 5/5)

### Bài A1: Xây dựng REST Controller CRUD đầu tiên lưu dữ liệu trong bộ nhớ
- **Yêu cầu:** Tạo dự án Spring Boot 3 với `spring-boot-starter-web`, xây dựng `SachController` tại `/api/v1/sach` với 5 endpoint (`GET` danh sách, `GET /{id}`, `POST`, `PUT /{id}`, `DELETE /{id}`) kết hợp một `SachService` lưu tạm dữ liệu trong `ConcurrentHashMap<Long, ...>` (chưa cần DB).
  - Trả về đúng mã trạng thái bằng `ResponseEntity<T>`: `200 OK`, `201 Created`, `204 No Content`.

### Bài A2: Tách Request DTO & Response DTO bằng Java 21 `record`
- **Yêu cầu:** Cho bài toán quản lý **Người dùng (`NguoiDung`)** có các trường nội bộ: `id`, `hoTen`, `email`, `matKhauHash`, `vaiTro`, `ngayTao`.
  - Tạo `TaoNguoiDungRequest` (`record`), `CapNhatNguoiDungRequest` (`record`) và `NguoiDungResponse` (`record`).
  - Chứng minh qua phản hồi JSON thực tế rằng trường `matKhauHash` không bao giờ xuất hiện trong Response và client không thể tự truyền `id` hay `vaiTro` trong Request tạo mới.

### Bài A3: Áp dụng Bean Validation cơ bản với `@Valid`
- **Yêu cầu:** Thêm `spring-boot-starter-validation` và gắn các ràng buộc từ `jakarta.validation.constraints.*` lên `TaoSanPhamRequest`:
  - `maSanPham`: `@NotBlank`, `@Pattern(regexp = "^SP-[0-9]{4}$")`
  - `tenSanPham`: `@NotBlank`, `@Size(min = 3, max = 120)`
  - `giaBan`: `@NotNull`, `@Positive`
  - `soLuongTon`: `@Min(0)`, `@Max(10000)`
  - `emailLienHe`: `@NotBlank`, `@Email`
  - Gắn `@Valid` trên `@RequestBody` và gửi thử JSON sai định dạng bằng Postman/curl để quan sát phản hồi `400 Bad Request`.

### Bài A4: Lọc & Phân trang cơ bản bằng `@RequestParam`
- **Yêu cầu:** Mở rộng endpoint `GET /api/v1/san-pham` nhận các `@RequestParam`:
  - `tuKhoa` (`required = false`), `giaToiThieu` (`required = false`), `trang` (`defaultValue = "0"`), `kichThuoc` (`defaultValue = "10"`).
  - Dùng Stream API lọc danh sách theo điều kiện có mặt và cắt đúng trang dữ liệu, trả về `ResponseEntity<List<SanPhamResponse>>`.

### Bài A5: Tích hợp OpenAPI 3 & Swagger UI bằng `springdoc`
- **Yêu cầu:** Thêm `org.springdoc:springdoc-openapi-starter-webmvc-ui` vào `pom.xml`.
  - Chạy ứng dụng, mở trình duyệt kiểm tra `/v3/api-docs` và `/swagger-ui.html`.
  - Thực hiện gọi thử thành công trọn bộ `POST` → `GET` → `PUT` → `DELETE` trực tiếp từ giao diện Swagger UI.

---

## Phần B — Trung Bình (Tối thiểu 3/4)

### Bài B1: Xây dựng `@RestControllerAdvice` trả lỗi chuẩn `ProblemDetail` (RFC 9457)
- **Yêu cầu:** Bật `spring.mvc.problemdetails.enabled=true` trong `application.yml`.
  - Tạo 2 ngoại lệ nghiệp vụ: `KhongTimThayException` (`404 Not Found`) và `TrungDuLieuException` (`409 Conflict`).
  - Tạo lớp `GlobalExceptionHandler` gắn `@RestControllerAdvice` kế thừa `ResponseEntityExceptionHandler`, viết `@ExceptionHandler` cho 2 ngoại lệ trên trả về `ProblemDetail` có đủ `setTitle`, `setType`, `setProperty("timestamp", ...)` và kiểm tra header response là `application/problem+json`.

### Bài B2: Chuẩn hóa chi tiết lỗi Validation từng trường trong `ProblemDetail`
- **Yêu cầu:** Trong `GlobalExceptionHandler`, ghi đè `handleMethodArgumentNotValid(MethodArgumentNotValidException ex, ...)`:
  - Trích xuất toàn bộ `FieldError` thành `Map<String, String>` (tên trường → thông điệp lỗi) hoặc danh sách các lỗi chi tiết.
  - Đưa vào `ProblemDetail` qua `setProperty("errors", ...)` và trả về `400 Bad Request`.
  - Gửi 1 request sai cùng lúc 3 trường và kiểm chứng JSON trả về liệt kê rõ ràng cả 3 trường lỗi.

### Bài B3: Validate trực tiếp `@PathVariable` và `@RequestParam` (`HandlerMethodValidationException`)
- **Yêu cầu:** Trên endpoint `GET /api/v1/san-pham/{id}` và `GET /api/v1/san-pham?trang=...&kichThuoc=...`:
  - Gắn `@Positive` cho `@PathVariable Long id`, `@Min(0)` cho `trang`, `@Min(1)` và `@Max(100)` cho `kichThuoc`.
  - Ghi đè `handleHandlerMethodValidationException` trong `GlobalExceptionHandler` để trả về `ProblemDetail` (`400 Bad Request`) sạch sẽ khi client gọi `GET /api/v1/san-pham/-5` hoặc `kichThuoc=500`.

### Bài B4: Hỗ trợ cập nhật một phần với `@PatchMapping`
- **Yêu cầu:** Thêm endpoint `PATCH /api/v1/san-pham/{id}` nhận `CapNhatMotPhanSanPhamRequest` (các trường có thể `null`, chỉ những trường khác `null` mới được cập nhật, nhưng nếu có gửi giá trị thì vẫn phải thỏa ràng buộc như `@Size`, `@Positive`).
  - Trả về `200 OK` kèm trạng thái mới nhất sau khi cập nhật một phần, hoặc `404 Not Found` (`ProblemDetail`) nếu `id` không tồn tại.

---

## Phần C — Nâng Cao (Tối thiểu 2/3)

### Bài C1: Validate đối tượng lồng nhau & danh sách trong Request DTO
- **Yêu cầu:** Thiết kế API tạo **Đơn hàng (`POST /api/v1/don-hang`)** với `TaoDonHangRequest` chứa:
  - `thongTinGiaoHang` (`@NotNull @Valid DiaChiGiaoHangRequest` — có tên người nhận, số điện thoại `@Pattern`, địa chỉ `@NotBlank`).
  - `danhSachMon` (`@NotEmpty List<@Valid ChiTietDonHangRequest>` — mỗi dòng có `maSanPham` `@NotBlank`, `soLuong` `@Positive`).
  - Kiểm chứng khi 1 phần tử bên trong danh sách bị lỗi, `GlobalExceptionHandler` vẫn báo chính xác đường dẫn trường lỗi (ví dụ `danhSachMon[0].soLuong`).

### Bài C2: Xử lý ngoại lệ dự phòng an toàn (`500 Internal Server Error`) & Mã tra cứu lỗi (`traceId`)
- **Yêu cầu:** Bổ sung `@ExceptionHandler(Exception.class)` trong `GlobalExceptionHandler`:
  - Sinh một `traceId = UUID.randomUUID().toString()` duy nhất cho mỗi lỗi bất ngờ.
  - Ghi log mức `ERROR` kèm `traceId` và đầy đủ stack trace bằng SLF4J ở phía server.
  - Trả về `ProblemDetail` với mã `500`, `detail` an toàn không lộ chi tiết nội bộ, kèm `setProperty("traceId", traceId)` để người dùng gửi cho đội kỹ thuật đối chiếu log.

### Bài C3: Chuẩn hóa phản hồi phân trang (`PageResponse<T>`) & Header `Location` khi tạo mới
- **Yêu cầu:**
  1. Tạo Generic `record PageResponse<T>(List<T> items, int page, int size, long totalItems, int totalPages)` cho endpoint danh sách có hỗ trợ lọc + sắp xếp (`sortBy`, `direction`).
  2. Trên endpoint `POST`, xây dựng URI tài nguyên vừa tạo bằng `ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}").buildAndExpand(id).toUri()` và trả về `ResponseEntity.created(location).body(response)` kèm header `Location`.
