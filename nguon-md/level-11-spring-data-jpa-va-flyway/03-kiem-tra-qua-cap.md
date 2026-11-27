# Level 11 — Cổng Kiểm Tra Qua Cấp (Mastery Gate)

> **Điều kiện qua cấp:** Đạt **100% Checklist** + trả lời đúng các câu hỏi bẫy + đạt **>= 80/100 điểm** cho Mini-Project cuối cấp trước khi bước sang **Level 12 (Spring Security & JWT)**.

---

## 1. Checklist Kiến Thức Bắt Buộc (Phải Đạt 100%)

- [ ] Sử dụng thuần `jakarta.persistence.*` (không dùng `javax.persistence.*`) để định nghĩa Entity, `@Enumerated(EnumType.STRING)` và các quan hệ `@ManyToOne(fetch = FetchType.LAZY)`, `@OneToMany`, `@ManyToMany`.
- [ ] Thành thạo `JpaRepository`, Derived Query, `@Query` (JPQL & Native Query), `@Param`, phân biệt rõ khi nào dùng `Page<T>` vs `Slice<T>`.
- [ ] Nhận diện được **N+1 Query Problem** trên log SQL và xử lý triệt để bằng `JOIN FETCH` (kèm `countQuery`) hoặc `@EntityGraph`; biết tránh bẫy `HHH90003004` khi phân trang `@OneToMany`.
- [ ] Hiểu sâu `@Transactional`: `readOnly = true`, `rollbackFor`, `Propagation.REQUIRED` vs `Propagation.REQUIRES_NEW`, và bẫy Self-Invocation của Spring AOP Proxy.
- [ ] Tắt `spring.jpa.open-in-view=false` và chuyển đổi Entity → DTO ngay trong tầng Service.
- [ ] Quản lý schema hoàn toàn bằng **Flyway** (`flyway-core` + `flyway-database-postgresql`, quy ước `V1__...sql`) kết hợp `spring.jpa.hibernate.ddl-auto=validate`.

---

## 2. Câu Hỏi Bẫy Phỏng Vấn Spring Data JPA & Flyway (6 Câu)

1. Tại sao `@ManyToOne` mặc định là `FetchType.EAGER` lại là một "cái bẫy hiệu năng" trong ứng dụng thực tế?
2. Chuyện gì xảy ra nếu bạn dùng `JOIN FETCH` trên quan hệ `@OneToMany` kết hợp với tham số `Pageable`?
3. Tại sao một hàm `@Transactional` gọi một hàm khác có `@Transactional(propagation = Propagation.REQUIRES_NEW)` **trong cùng một class** lại không tạo ra transaction mới?
4. Mặc định `@Transactional` có tự động rollback khi hàm ném ra một `IOException` (Checked Exception) không? Cách xử lý là gì?
5. Tại sao trên Production phải đặt `spring.jpa.open-in-view=false` và `spring.jpa.hibernate.ddl-auto=validate`?
6. Sau khi file `V1__init_schema.sql` đã chạy trên database, đồng nghiệp sửa trực tiếp file đó để thêm 1 cột mới. Khi ứng dụng khởi động lại, Flyway sẽ phản ứng thế nào?

<details>
<summary>Xem đáp án đối chiếu</summary>

1. Vì mỗi khi bạn truy vấn danh sách Entity con, Hibernate luôn tự động tải theo toàn bộ Entity cha dù bạn không hề dùng đến, dễ phát sinh hàng loạt câu truy vấn dư thừa (N+1) và kéo dữ liệu lớn không cần thiết. Do đó luôn nên đặt `fetch = FetchType.LAZY` và chỉ `JOIN FETCH` khi thực sự cần.
2. Hibernate sẽ phát ra cảnh báo **`HHH90003004: firstResult/maxResults specified with collection fetch; applying in memory`**, bỏ qua `LIMIT/OFFSET` ở tầng SQL, kéo toàn bộ bản ghi lên RAM rồi mới cắt trang → nguy cơ `OutOfMemoryError`. Phải dùng chiến lược 2 bước (phân trang lấy `id` trước, rồi `JOIN FETCH` theo `WHERE id IN (:ids)`).
3. Do **Self-Invocation (tự gọi nội bộ)**: `@Transactional` hoạt động qua Spring AOP Proxy bọc bên ngoài bean. Khi gọi `this.hamKhac()` bên trong cùng class, lời gọi bỏ qua Proxy nên Spring không kích hoạt transaction mới. Phải tách hàm đó sang một `@Service` bean riêng.
4. **Không.** Mặc định Spring chỉ rollback với `RuntimeException` và `Error`. Muốn rollback cả Checked Exception, phải khai báo rõ `@Transactional(rollbackFor = Exception.class)` (hoặc lớp exception cụ thể).
5. `open-in-view=false` ngăn việc giữ kết nối DB mở suốt quá trình serialize JSON ở Controller (tránh cạn kiệt Connection Pool và buộc lập trình viên chủ động xử lý nạp dữ liệu rõ ràng trong Service). `ddl-auto=validate` đảm bảo Hibernate không tự ý sửa bảng mà chỉ kiểm tra Entity khớp với schema do Flyway tạo ra.
6. Flyway sẽ **báo lỗi Checksum Mismatch và chặn ứng dụng khởi động**, vì mã băm của file `V1__init_schema.sql` không còn khớp với mã băm đã lưu trong bảng `flyway_schema_history`. Cách đúng là giữ nguyên `V1` và tạo file mới `V2__them_cot_...sql`.

</details>

---

## 3. Mini-Project Qua Cấp: "Hệ Thống Quản Lý Kho & Đặt Hàng (Inventory & Order API)"

### Đề bài
Xây dựng REST API quản lý danh mục, sản phẩm và đơn hàng trên **Spring Boot 3.x + PostgreSQL + Flyway**:

1. **Lược đồ DB bằng Flyway (`db/migration/`):**
   - `V1__init_schema.sql`: Tạo các bảng `danh_muc`, `san_pham` (có `ton_kho`, `gia`, `trang_thai`, `version`), `don_hang`, `chi_tiet_don_hang`, `nhat_ky_dat_hang` với đầy đủ khóa chính, khóa ngoại, ràng buộc `CHECK (ton_kho >= 0)` và index cho cột khóa ngoại.
   - Cấu hình `spring.jpa.hibernate.ddl-auto=validate`, `spring.jpa.open-in-view=false`.
2. **Nghiệp vụ cốt lõi (chống N+1 & Transaction chuẩn):**
   - `GET /api/san-pham`: Tìm kiếm theo từ khóa, khoảng giá, danh mục + phân trang (`Page`), không bị N+1 khi trả kèm `tenDanhMuc`.
   - `GET /api/don-hang`: Phân trang danh sách đơn hàng kèm chi tiết sản phẩm bằng chiến lược 2 bước (không dính `HHH90003004`, không N+1).
   - `POST /api/don-hang`: Đặt hàng gồm nhiều dòng sản phẩm trong `@Transactional(rollbackFor = Exception.class)`:
     - Kiểm tra và trừ tồn kho từng sản phẩm (nếu bất kỳ sản phẩm nào hết hàng → rollback toàn bộ).
     - Ghi nhận nhật ký đặt hàng (thành công hay thất bại) bằng một Service tách riêng dùng `Propagation.REQUIRES_NEW`.
   - `GET /api/thong-ke/danh-muc`: Thống kê số lượng sản phẩm & tổng giá trị tồn kho theo từng danh mục bằng `@Query` (JPQL Projection).
3. **Chuẩn hóa phản hồi:** Trả toàn bộ qua DTO (`record`), không lộ Entity; xử lý lỗi tập trung trả về `ProblemDetail`.

---

## 4. Rubric Chấm Điểm Level 11 (Thang 100 Điểm)

| Tiêu chí | Điểm tối đa | Yêu cầu đạt điểm tối đa |
| :--- | :---: | :--- |
| **1. Flyway & Cấu hình JPA chuẩn Production** | 20 | Dùng `flyway-core` + `flyway-database-postgresql`, `V1__...sql` chuẩn, `ddl-auto=validate`, `open-in-view=false`. |
| **2. Thiết kế Entity & Chống N+1 Query** | 25 | Dùng `jakarta.persistence.*`, `LAZY` đúng chỗ, `JOIN FETCH`/`@EntityGraph`, phân trang `@OneToMany` không dính `HHH90003004`. |
| **3. Quản lý Transaction (`@Transactional`)** | 25 | `readOnly = true` cho hàm đọc, `rollbackFor` đúng, `REQUIRES_NEW` tách bean riêng (không dính Self-Invocation). |
| **4. Truy vấn `Page`/`Slice`, `@Query` & DTO** | 15 | Phân trang, sắp xếp, thống kê JPQL sạch, tuyệt đối không trả Entity ra Controller. |
| **5. Hoàn thành bài tập & Checklist** | 15 | Đạt tối thiểu 100% Phần A, 80% Phần B, 60% Phần C ở `02-bai-tap.md` và 100% Checklist. |
| **Tổng cộng** | **100** | **Đạt >= 80/100 → Mở khóa Level 12!** |

### Tiêu chí loại trực tiếp
- Sử dụng `javax.persistence.*` hoặc cấu hình `spring.jpa.hibernate.ddl-auto=update`/`create-drop`.
- Còn lỗi N+1 Query trên API danh sách hoặc dính cảnh báo in-memory pagination `HHH90003004`.
- Trả trực tiếp `@Entity` từ `@RestController`.
