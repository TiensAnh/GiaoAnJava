# Level 10 — Xây Dựng REST API Chuyên Nghiệp, Validation & Xử Lý Lỗi Chuẩn RFC 9457

> **Mục tiêu cấp độ:** Thành thạo **Spring Web MVC** để xây dựng RESTful API chuẩn mực với **Java 21 `record` DTO**, kiểm tra dữ liệu đầu vào tự động bằng **Bean Validation (`jakarta.validation.*`)**, xử lý lỗi tập trung chuẩn **RFC 7807/9457 (`ProblemDetail`)**, và sinh tài liệu tương tác **OpenAPI 3 / Swagger UI** bằng `springdoc-openapi`.

---

## 1. Spring Web MVC & Thiết Kế REST Controller

Thêm dependency `org.springframework.boot:spring-boot-starter-web` vào `pom.xml`. Spring Boot sẽ tự động khởi chạy **Tomcat nhúng** và cấu hình **Jackson** để chuyển đổi qua lại giữa đối tượng Java và JSON.

### Bộ Annotation ánh xạ HTTP Request
- `@RestController`: Kết hợp `@Controller` + `@ResponseBody` — mọi giá trị trả về từ hàm đều được tuần tự hóa trực tiếp thành JSON (hoặc XML) trong HTTP Response Body.
- `@RequestMapping("/api/v1/san-pham")`: Đặt tiền tố đường dẫn chung ở cấp class (nên dùng danh từ số nhiều, chữ thường có dấu gạch ngang và đánh phiên bản `/api/v1/...`).
- Các annotation theo HTTP Method:
  - `@GetMapping` / `@GetMapping("/{id}")` → đọc dữ liệu.
  - `@PostMapping` → tạo mới tài nguyên.
  - `@PutMapping("/{id}")` → cập nhật toàn phần.
  - `@PatchMapping("/{id}")` → cập nhật một phần.
  - `@DeleteMapping("/{id}")` → xóa tài nguyên.

### Đọc tham số từ HTTP Request
| Annotation | Nguồn dữ liệu | Ví dụ |
| :--- | :--- | :--- |
| `@PathVariable` | Đoạn biến trong đường dẫn URI | `/api/v1/san-pham/42` → `@PathVariable Long id` |
| `@RequestParam` | Chuỗi truy vấn (*query string*) sau dấu `?` | `/api/v1/san-pham?tuKhoa=java&trang=0` → `@RequestParam(defaultValue = "0") int trang` |
| `@RequestBody` | JSON nằm trong phần thân HTTP Request | JSON body được Jackson tự ánh xạ vào Java `record` Request DTO |

### Kiểm soát toàn diện phản hồi với `ResponseEntity<T>` & `HttpStatus`
Thay vì chỉ trả về đối tượng thuần (luôn mặc định `200 OK`), dùng `ResponseEntity<T>` để chỉ định chính xác **Status Code**, **HTTP Headers** và **Body**:
- Tạo mới thành công: `ResponseEntity.status(HttpStatus.CREATED).body(dto)` (hoặc `ResponseEntity.created(uri).body(dto)` → trả `201 Created` kèm header `Location`).
- Xóa thành công không có body: `ResponseEntity.noContent().build()` (trả `204 No Content`).
- Đọc/cập nhật thành công: `ResponseEntity.ok(dto)` (trả `200 OK`).

---

## 2. Thiết Kế DTO Bằng Java 21 `record`

**DTO (Data Transfer Object)** là đối tượng chuyên biệt dùng để truyền dữ liệu qua lại giữa Client và Server.
- **Nguyên tắc vàng:** **Không bao giờ** nhận trực tiếp hoặc trả trực tiếp lớp Entity/Model nội bộ ra API, vì dễ làm lộ dữ liệu nhạy cảm (như mật khẩu đã băm, thông tin nội bộ) và cho phép kẻ tấn công ghi đè các trường cấm (*Mass Assignment*).
- **Tách riêng Request DTO và Response DTO bằng Java 21 `record`:**
  - `TaoSanPhamRequest`: chỉ chứa các trường client được phép gửi lên lúc tạo mới (kèm annotation validation).
  - `CapNhatSanPhamRequest`: chứa các trường được phép sửa.
  - `SanPhamResponse`: chỉ chứa các trường an toàn trả về cho client (ví dụ `id`, `ten`, `gia`, `ngayTao`).
- Java `record` tự sinh constructor, getter, `equals`, `hashCode`, `toString`, bất biến hoàn toàn và được **Jackson** trong Spring Boot 3 hỗ trợ tự nhiên không cần cấu hình thêm.

---

## 3. Bean Validation (`jakarta.validation.*`)

Thêm dependency `org.springframework.boot:spring-boot-starter-validation` vào `pom.xml`. (Lưu ý: trên Spring Boot 3, toàn bộ package đã chuyển sang **`jakarta.validation.*`**, tuyệt đối không dùng `javax.validation.*` cũ).

### Các ràng buộc phổ biến nhất (`jakarta.validation.constraints.*`)
| Annotation | Ý nghĩa | Dùng cho kiểu |
| :--- | :--- | :--- |
| `@NotNull` | Không được `null` (nhưng chuỗi rỗng `""` vẫn qua) | Mọi kiểu đối tượng |
| `@NotEmpty` | Không `null` và kích thước/độ dài `> 0` (chuỗi toàn dấu cách `"   "` vẫn qua) | `String`, `Collection`, `Map`, mảng |
| `@NotBlank` | Không `null`, không rỗng và có ít nhất 1 ký tự khác khoảng trắng | `String` (ưu tiên nhất cho text!) |
| `@Size(min = ..., max = ...)` | Giới hạn độ dài chuỗi hoặc số phần tử danh sách | `String`, `Collection`, mảng |
| `@Min(value)` / `@Max(value)` | Giá trị số nguyên tối thiểu / tối đa | Số nguyên |
| `@Positive` | Giá trị số phải lớn hơn `0` (dùng tốt cho giá tiền, số lượng) | `BigDecimal`, `Integer`, `Long`, `Double` |
| `@Email` | Kiểm tra định dạng email hợp lệ | `String` |
| `@Pattern(regexp = "...")` | Kiểm tra khớp biểu thức chính quy (Regex) | `String` |

### Kích hoạt kiểm tra bằng `@Valid` và `@Validated`
- Đặt **`@Valid`** trước `@RequestBody`: `public ResponseEntity<...> taoMoi(@Valid @RequestBody TaoSanPhamRequest request)`. Nếu vi phạm, Spring ném `MethodArgumentNotValidException` trước khi chạy vào thân hàm.
- Đặt ràng buộc trực tiếp lên `@PathVariable` hoặc `@RequestParam` (ví dụ `@Positive @PathVariable Long id`, `@Min(0) @RequestParam int page`): từ **Spring Framework 6.1 / Spring Boot 3.2+**, cơ chế method validation mới của Spring MVC sẽ tự động kiểm tra và ném **`HandlerMethodValidationException`** (nếu cần kích hoạt validation theo nhóm *Validation Groups* hoặc ở tầng Service, gắn thêm `@Validated` lên class).
- **Cascaded Validation (Kiểm tra đệ quy):** Khi Request DTO chứa đối tượng lồng nhau hoặc danh sách đối tượng con, cần gắn `@Valid` lên trường lồng nhau (ví dụ `@NotNull @Valid DiaChiRequest diaChi`) và lên kiểu phần tử trong danh sách (`@NotEmpty List<@Valid ChiTietRequest> danhSach`) để Bean Validation tự động kiểm tra sâu vào bên trong.

---

## 4. Xử Lý Lỗi Tập Trung & Chuẩn `ProblemDetail` (RFC 7807 / RFC 9457)

Thay vì viết `try/catch` lặp đi lặp lại trong từng Controller và trả về các định dạng JSON lỗi lộn xộn, Spring Boot 3 cung cấp hỗ trợ tích hợp sẵn cho chuẩn **RFC 7807 / RFC 9457 (`ProblemDetail`)** với `Content-Type: application/problem+json`.

### Bật hỗ trợ mặc định trong `application.yml`
```yaml
spring:
  mvc:
    problemdetails:
      enabled: true
```

### Cấu trúc chuẩn của `ProblemDetail`
Một đối tượng `ProblemDetail` chứa các trường chuẩn quốc tế:
- `type`: URI định danh loại lỗi (gán qua `setType(URI.create(...))`).
- `title`: Tiêu đề ngắn gọn của loại lỗi (`setTitle(...)`).
- `status`: Mã trạng thái HTTP (`400`, `404`, `409`, `500`...).
- `detail`: Mô tả cụ thể sự cố cho lần gọi hiện tại.
- `instance`: Đường dẫn URI phát sinh lỗi (Spring tự điền).
- Thuộc tính mở rộng tùy chỉnh bằng `setProperty("key", value)` (ví dụ `setProperty("errors", danhSachLoiTungTruong)`, `setProperty("timestamp", Instant.now())`).

### Xây dựng Global Exception Handler
- Tạo một lớp gắn **`@RestControllerAdvice`** và kế thừa **`ResponseEntityExceptionHandler`** (để tận dụng sẵn cách Spring chuyển các lỗi MVC mặc định sang `ProblemDetail`).
- Dùng **`@ExceptionHandler(TenNgoaiLe.class)`** để xử lý các ngoại lệ nghiệp vụ tự định nghĩa (ví dụ `KhongTimThayTaiNguyenException` → `404 Not Found`, `TrungDuLieuException` → `409 Conflict`).
- Ghi đè (override) các hàm của `ResponseEntityExceptionHandler` như:
  - `handleMethodArgumentNotValid(MethodArgumentNotValidException ex, ...)` để gom danh sách lỗi từng trường (`FieldError`) vào `ProblemDetail.setProperty("errors", ...)` và trả về `400 Bad Request`.
  - `handleHandlerMethodValidationException(HandlerMethodValidationException ex, ...)` để trả về `400 Bad Request` gọn gàng khi `@PathVariable`/`@RequestParam` vi phạm ràng buộc.
- Có thêm 1 `@ExceptionHandler(Exception.class)` dự phòng cuối cùng: ghi log `ERROR` đầy đủ stack trace ở phía server, nhưng chỉ trả `500 Internal Server Error` với thông điệp chung an toàn (không để lộ stack trace hay câu SQL ra ngoài cho client).

---

## 5. Tài Liệu Hóa API Tự Động Với OpenAPI 3 & Swagger UI (`springdoc`)

Trên Spring Boot 3, **tuyệt đối không dùng `springfox`** (đã ngừng phát triển và không tương thích `jakarta.*`). Hãy dùng **`springdoc-openapi`** phiên bản 2.x:
```xml
<dependency>
    <groupId>org.springdoc</groupId>
    <artifactId>springdoc-openapi-starter-webmvc-ui</artifactId>
    <version>2.6.0</version>
</dependency>
```
Sau khi chạy ứng dụng Spring Boot, `springdoc` tự động quét toàn bộ `@RestController`, DTO `record` và annotation `jakarta.validation.*` để sinh:
- Đặc tả OpenAPI 3 dạng JSON tại: `http://localhost:8080/v3/api-docs`
- Giao diện tương tác **Swagger UI** để kiểm thử trực tiếp mọi endpoint tại: `http://localhost:8080/swagger-ui.html`

---

## 6. Nguồn Tham Khảo Đã Đối Chiếu

- Spring Framework Reference — *Annotated Controllers (`@RestController`, `@RequestMapping`, `ResponseEntity`)*: https://docs.spring.io/spring-framework/reference/web/webmvc/mvc-controller.html
- Spring Framework Reference — *Error Responses & `ProblemDetail` (`@RestControllerAdvice`, `ResponseEntityExceptionHandler`)*: https://docs.spring.io/spring-framework/reference/web/webmvc/mvc-ann-rest-exceptions.html
- Springdoc OpenAPI — *Official Documentation (`springdoc-openapi-starter-webmvc-ui`)*: https://springdoc.org/
