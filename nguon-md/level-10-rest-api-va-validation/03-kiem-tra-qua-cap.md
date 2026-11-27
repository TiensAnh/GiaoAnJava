# Level 10 — Cổng Kiểm Tra Qua Cấp (Mastery Gate)

> **Điều kiện mở khóa Level 11 (Spring Data JPA, PostgreSQL & Flyway):** Hoàn thành **100% Checklist**, trả lời đúng các câu hỏi bẫy và đạt tối thiểu **80/100 điểm** ở Mini-Project cuối cấp mà không vi phạm tiêu chí loại trực tiếp.

---

## 1. Checklist Kiến Thức Bắt Buộc (Phải Đạt 100%)

- [ ] Xây dựng thành thạo `@RestController` với `@RequestMapping`, `@GetMapping`/`@PostMapping`/`@PutMapping`/`@PatchMapping`/`@DeleteMapping`, `@PathVariable`, `@RequestParam`, `@RequestBody`, và trả về đúng Status Code qua `ResponseEntity<T>`.
- [ ] Tách bạch hoàn toàn Request DTO và Response DTO bằng **Java 21 `record`**, không lộ Entity/Model nội bộ ra API.
- [ ] Thành thạo Bean Validation (`jakarta.validation.*`): `@Valid`, `@Validated`, `@NotNull`, `@NotBlank`, `@NotEmpty`, `@Size`, `@Min`, `@Max`, `@Email`, `@Positive`, `@Pattern` cho cả body lồng nhau lẫn tham số đường dẫn/query.
- [ ] Cài đặt được xử lý lỗi tập trung bằng `@RestControllerAdvice`, `@ExceptionHandler`, kế thừa `ResponseEntityExceptionHandler` và trả về chuẩn **RFC 7807/9457 `ProblemDetail`** (`application/problem+json`), bật `spring.mvc.problemdetails.enabled=true`.
- [ ] Xử lý sạch cả `MethodArgumentNotValidException` lẫn `HandlerMethodValidationException` mà không để lộ stack trace ở lỗi `500`.
- [ ] Tích hợp thành công **OpenAPI 3 & Swagger UI** bằng `org.springdoc:springdoc-openapi-starter-webmvc-ui` và kiểm thử trực tiếp được tại `/swagger-ui.html` và `/v3/api-docs`.

---

## 2. Câu Hỏi Bẫy Phỏng Vấn REST API & Validation (6 Câu)

1. Phân biệt chính xác 3 annotation `@NotNull`, `@NotEmpty` và `@NotBlank` khi áp dụng cho kiểu `String`. Chuỗi `"   "` (chỉ có dấu cách) sẽ vượt qua những annotation nào?
2. Tại sao không nên dùng trực tiếp lớp Entity/Domain làm tham số `@RequestBody` và kiểu trả về của `@RestController`?
3. Trong Spring Boot 3.2+, khi nào hệ thống ném `MethodArgumentNotValidException` và khi nào ném `HandlerMethodValidationException`?
4. Định dạng `ProblemDetail` (`application/problem+json`) giải quyết vấn đề gì trong thực tế xây dựng Backend? Tại sao `GlobalExceptionHandler` thường kế thừa `ResponseEntityExceptionHandler`?
5. Tại sao khi bắt `Exception.class` ở tầng `@RestControllerAdvice` (`500 Internal Server Error`), bạn **không được** đưa `ex.getMessage()` thô hoặc stack trace vào phản hồi JSON trả về cho client?
6. Khi dùng `POST` tạo mới tài nguyên thành công, tại sao nên trả về `201 Created` kèm header `Location` thay vì trả `200 OK`?

<details>
<summary>Xem đáp án đối chiếu</summary>

1. `@NotNull` chỉ cấm `null` (`""` và `"   "` đều vượt qua); `@NotEmpty` cấm `null` và độ dài `0` (`"   "` vẫn vượt qua); `@NotBlank` cấm `null`, rỗng và chuỗi chỉ gồm khoảng trắng (`"   "` bị từ chối).
2. Vì trả Entity trực tiếp dễ làm lộ trường nhạy cảm (mật khẩu băm, cờ nội bộ) và gắn chặt cấu trúc API với cấu trúc bảng DB; nhận Entity trực tiếp vào `@RequestBody` gây lỗ hổng *Mass Assignment* (client tự gửi trường `role=ADMIN` hoặc `id`).
3. `MethodArgumentNotValidException` xảy ra khi đối tượng `@RequestBody` gắn `@Valid` bị lỗi ràng buộc; còn `HandlerMethodValidationException` (Spring Framework 6.1+ / Boot 3.2+) xảy ra khi các tham số trực tiếp của phương thức Controller (như `@PathVariable`, `@RequestParam`, `@RequestHeader`) vi phạm ràng buộc validation.
4. `ProblemDetail` thống nhất một định dạng lỗi chuẩn quốc tế (RFC 7807/9457) giữa mọi endpoint và mọi microservice để Frontend/Mobile dễ xử lý nhất quán. Kế thừa `ResponseEntityExceptionHandler` giúp các lỗi có sẵn của Spring MVC (như sai HTTP Method `405`, JSON sai cú pháp `400`, thiếu tham số `400`) cũng tự động được định dạng về cùng chuẩn `ProblemDetail`.
5. Vì `ex.getMessage()` thô hoặc stack trace có thể làm lộ cấu trúc bảng SQL, tên class nội bộ, phiên bản thư viện hoặc đường dẫn máy chủ — đây là thông tin giá trị cho kẻ tấn công. Chi tiết lỗi phải ghi vào log nội bộ phía server kèm `traceId`, còn client chỉ nhận thông điệp chung an toàn.
6. `201 Created` thể hiện đúng ngữ nghĩa HTTP rằng một tài nguyên mới vừa được tạo ra, và header `Location` cho client biết ngay URI chuẩn để truy cập tài nguyên đó mà không phải tự đoán đường dẫn.

</details>

---

## 3. Mini-Project Cuối Cấp: "REST API Quản Lý Khóa Học & Học Viên (Spring Boot 3 + Validation + ProblemDetail + Swagger UI)"

### Đề bài
Xây dựng một dịch vụ **REST API** hoàn chỉnh bằng **Spring Boot 3 (Java 21)** (dữ liệu lưu tạm trong bộ nhớ bằng `ConcurrentHashMap` + `AtomicLong` — sẽ chuyển sang PostgreSQL/JPA ở Level 11):

1. **Hệ thống Endpoint đầy đủ (`/api/v1/khoa-hoc`):**
   - `GET /api/v1/khoa-hoc`: hỗ trợ lọc theo `tuKhoa`, `capDo`, phân trang `trang` (`@Min(0)`), `kichThuoc` (`@Min(1) @Max(50)`), trả về `PageResponse<KhoaHocResponse>`.
   - `GET /api/v1/khoa-hoc/{id}`: `@Positive` cho `id`; trả `200 OK` hoặc `404 Not Found` (`ProblemDetail`).
   - `POST /api/v1/khoa-hoc`: nhận `@Valid @RequestBody TaoKhoaHocRequest` (`record`), kiểm tra trùng `maKhoaHoc` (nếu trùng ném `TrungMaKhoaHocException` → `409 Conflict`), trả `201 Created` kèm header `Location`.
   - `PUT /api/v1/khoa-hoc/{id}` và `PATCH /api/v1/khoa-hoc/{id}`: cập nhật toàn phần và cập nhật một phần, đều có validation chuẩn.
   - `DELETE /api/v1/khoa-hoc/{id}`: trả `204 No Content` nếu xóa thành công, `404 Not Found` nếu không tồn tại.
2. **Bean Validation & DTO chặt chẽ:**
   - 100% Request/Response DTO viết bằng Java 21 `record`.
   - Kiểm tra đầy đủ `maKhoaHoc` (`@NotBlank`, `@Pattern`), `tenKhoaHoc` (`@NotBlank`, `@Size`), `hocPhi` (`@NotNull`, `@Positive`), `emailGiangVien` (`@NotBlank`, `@Email`), và danh sách `mucTieu` (`@NotEmpty`).
3. **Global Exception Handling chuẩn RFC 9457:**
   - Bật `spring.mvc.problemdetails.enabled=true`.
   - Cài đặt `@RestControllerAdvice` kế thừa `ResponseEntityExceptionHandler`, xử lý đầy đủ: `KhongTimThayException` (`404`), `TrungDuLieuException` (`409`), `MethodArgumentNotValidException` (`400` kèm `errors` chi tiết từng trường), `HandlerMethodValidationException` (`400`), và `Exception` (`500` kèm `traceId`, ghi log SLF4J).
4. **OpenAPI 3 & Swagger UI:**
   - Tích hợp `springdoc-openapi-starter-webmvc-ui`, kiểm chứng chạy mượt toàn bộ luồng CRUD và các kịch bản lỗi trực tiếp trên `/swagger-ui.html`.

---

## 4. Rubric Chấm Điểm (Thang 100 Điểm)

| Tiêu chí | Điểm tối đa | Yêu cầu đạt điểm tối đa |
| :--- | :---: | :--- |
| **1. Thiết kế REST API & `ResponseEntity`** | 25 | Đủ 5 nhóm thao tác (`GET`/`POST`/`PUT`/`PATCH`/`DELETE`), URI chuẩn REST, Status Code (`200`/`201`/`204`/`400`/`404`/`409`) và header `Location` chính xác. |
| **2. DTO bằng Java 21 `record` & Validation** | 25 | Tách Request/Response `record`, dùng chuẩn `jakarta.validation.*`, kiểm tra cả body (`@Valid`) lẫn `@PathVariable`/`@RequestParam`. |
| **3. Global Exception Handling & `ProblemDetail`** | 25 | Kế thừa `ResponseEntityExceptionHandler`, trả đúng `application/problem+json` cho mọi loại lỗi, có danh sách lỗi từng trường và `traceId` ở lỗi `500`. |
| **4. OpenAPI 3 / Swagger UI & Code sạch** | 10 | `/swagger-ui.html` và `/v3/api-docs` hoạt động tốt; 100% Constructor Injection (`private final`), ghi log SLF4J. |
| **5. Hoàn thành bài tập & Checklist** | 15 | Đạt tối thiểu 100% Phần A, 80% Phần B, 60% Phần C ở `02-bai-tap.md` và 100% Checklist. |
| **Tổng cộng** | **100** | **Đạt >= 80/100 → Mở khóa Level 11!** |

### Tiêu chí loại trực tiếp
- Import gói cũ `javax.validation.*` hoặc dùng thư viện cũ `springfox` thay vì `springdoc-openapi-starter-webmvc-ui`.
- Dùng Field Injection (`@Autowired` trên field) hoặc trả trực tiếp stack trace/lỗi hệ thống thô ra JSON cho client.
- Không xử lý lỗi tập trung bằng `@RestControllerAdvice` mà lặp `try/catch` rải rác trong Controller.
