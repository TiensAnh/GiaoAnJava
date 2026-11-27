# Level 11 — Hệ Thống Bài Tập (Cơ Bản → Nâng Cao)

> **Quy tắc làm bài:**
> - Làm lần lượt từ **Phần A → Phần B → Phần C**.
> - Yêu cầu tối thiểu để vượt qua Level 11: **100% Phần A (5/5)**, **80% Phần B (tối thiểu 3/4)**, **60% Phần C (tối thiểu 2/3)**.
> - Toàn bộ bài tập sử dụng gói `jakarta.persistence.*`, PostgreSQL (hoặc Docker Postgres) và **Flyway + `ddl-auto=validate`**.
> - Chỉ tham khảo [code-mau](../../level-11-spring-data-jpa-va-flyway/code-mau/) sau khi đã tự giải.

---

## Phần A — Cơ Bản (Bắt buộc 5/5)

### Bài A1: Khởi tạo Schema bằng Flyway và kiểm chứng `ddl-auto=validate`
- **Yêu cầu:** Tạo file `src/main/resources/db/migration/V1__init_schema.sql` định nghĩa 2 bảng `danh_muc` (`id`, `ten`, `mo_ta`) và `san_pham` (`id`, `ma_san_pham` UNIQUE, `ten`, `gia` `NUMERIC(15,2)`, `trang_thai` `VARCHAR(30)`, `danh_muc_id` khóa ngoại tới `danh_muc`).
  - Cấu hình `spring.jpa.hibernate.ddl-auto=validate` và `spring.jpa.open-in-view=false`.
  - Tạo 2 Entity `DanhMuc`, `SanPham` dùng `jakarta.persistence.*` và `@Enumerated(EnumType.STRING)`. Khởi động ứng dụng để kiểm chứng Flyway chạy thành công và Hibernate `validate` pass.

### Bài A2: Thử nghiệm cơ chế Checksum & Migration V2 của Flyway
- **Yêu cầu:**
  1. Tạo file `V2__them_cot_ngay_tao_san_pham.sql` để `ALTER TABLE san_pham ADD COLUMN ngay_tao TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP;` và cập nhật Entity `SanPham` tương ứng.
  2. Khởi động lại ứng dụng và kiểm tra bảng `flyway_schema_history` có đủ 2 dòng `V1` và `V2`.
  3. Ghi chú lại điều gì xảy ra nếu cố tình sửa nội dung file `V1__init_schema.sql` sau khi đã chạy.

### Bài A3: Derived Query Methods trên `JpaRepository`
- **Yêu cầu:** Tạo `SanPhamRepository extends JpaRepository<SanPham, Long>` với các phương thức suy diễn từ tên hàm:
  - Tìm sản phẩm theo `maSanPham` (trả về `Optional<SanPham>`).
  - Kiểm tra tồn tại theo `maSanPham` không phân biệt hoa thường.
  - Tìm danh sách sản phẩm thuộc một `danhMucId` có giá nằm trong khoảng `[giaTu, giaDen]`.

### Bài A4: Phân trang và Sắp xếp với `Pageable`, `Page<T>` và `Slice<T>`
- **Yêu cầu:** Viết 2 endpoint GET:
  - `GET /api/san-pham?page=0&size=5&sort=gia,desc` trả về DTO bọc thông tin phân trang từ `Page<SanPham>` (gồm danh sách item, tổng phần tử, tổng số trang).
  - `GET /api/san-pham/xem-them?page=0&size=5` dùng `Slice<SanPham>` trả về danh sách item và cờ `conTrangTiepTheo` (`hasNext()`).
  - Bật log SQL (`org.hibernate.SQL: DEBUG`) để so sánh số câu SQL phát sinh giữa `Page` và `Slice`.

### Bài A5: Tách DTO và tắt OSIV (`open-in-view=false`)
- **Yêu cầu:** Tạo `record SanPhamResponse(Long id, String maSanPham, String ten, BigDecimal gia, String tenDanhMuc)`.
  - Quan hệ `@ManyToOne(fetch = FetchType.LAZY)` từ `SanPham` sang `DanhMuc`.
  - Đảm bảo ứng dụng chạy với `spring.jpa.open-in-view=false` và không trả Entity trực tiếp từ Controller.

---

## Phần B — Trung Bình (Tối thiểu 3/4)

### Bài B1: Tái hiện và tiêu diệt N+1 Query bằng `JOIN FETCH` & `@EntityGraph`
- **Yêu cầu:** Nạp sẵn 20 `SanPham` thuộc 5 `DanhMuc` khác nhau.
  1. Gọi `findAll()` rồi map từng `SanPham` sang `SanPhamResponse` (có đọc `sanPham.getDanhMuc().getTen()`). Đếm số câu `SELECT` trên log để tận mắt thấy N+1 Query.
  2. Khắc phục bằng 2 cách trên Repository:
     - Cách 1: Viết `@Query` với `JOIN FETCH sp.danhMuc` kèm `countQuery` hỗ trợ `Pageable`.
     - Cách 2: Dùng `@EntityGraph(attributePaths = {"danhMuc"})`.
  3. Kiểm chứng trên log chỉ còn đúng 1 câu `SELECT` dữ liệu (và 1 câu `COUNT` nếu dùng `Page`).

### Bài B2: Truy vấn JPQL & Native Query thống kê theo danh mục
- **Yêu cầu:** Viết 2 truy vấn trên `SanPhamRepository`:
  - JPQL: Trả về danh sách thống kê `(tenDanhMuc, soLuongSanPham, giaTrungBinh)` bằng constructor expression (`SELECT new ...`) hoặc Interface Projection.
  - Native Query (`nativeQuery = true`): Lấy Top 5 sản phẩm giá cao nhất theo từng danh mục hoặc lọc theo từ khóa không phân biệt dấu/hoa thường (`ILIKE` của PostgreSQL).

### Bài B3: Quan hệ Cha–Con `@OneToMany` với `cascade` & `orphanRemoval`
- **Yêu cầu:** Thiết kế `DonHang` (`1`) — `ChiTietDonHang` (`N`) bằng Flyway `V3__tao_bang_don_hang.sql`.
  - Cài đặt helper method `themChiTiet(...)` và `xoaChiTiet(...)` trên `DonHang` để đồng bộ quan hệ hai chiều.
  - Cấu hình `cascade = CascadeType.ALL, orphanRemoval = true`. Kiểm chứng khi xóa 1 phần tử khỏi danh sách `chiTietList` của `DonHang` rồi lưu, Hibernate tự động phát sinh câu `DELETE` cho bản ghi mồ côi đó.

### Bài B4: Kiểm soát giao dịch với `@Transactional` & `rollbackFor`
- **Yêu cầu:** Viết `DonHangService.taoDonHang(...)` thực hiện 2 bước trong 1 transaction:
  1. Trừ tồn kho trên bảng `san_pham`.
  2. Lưu `don_hang` và `chi_tiet_don_hang`.
  - Giả lập ném ra một **Checked Exception** (ví dụ `LoiThanhToanException extends Exception`) sau bước 1.
  - Quan sát trường hợp thiếu `rollbackFor` (tồn kho vẫn bị trừ dù đơn hàng lỗi!) và sửa lại bằng `@Transactional(rollbackFor = Exception.class)` để hoàn tác trọn vẹn.

---

## Phần C — Nâng Cao (Tối thiểu 2/3)

### Bài C1: Phân trang `@OneToMany` chuẩn không dính cảnh báo `HHH90003004`
- **Yêu cầu:** Cần API `GET /api/don-hang?page=0&size=10` trả về mỗi `DonHang` kèm đầy đủ danh sách `chiTietList` (tránh N+1) **nhưng không được dính in-memory pagination (`HHH90003004`)**.
  - Triển khai chiến lược **2 bước (Two-Step Query)**:
    1. Truy vấn phân trang lấy danh sách `Page<Long>` chứa `id` của các `DonHang`.
    2. Truy vấn `SELECT DISTINCT dh FROM DonHang dh LEFT JOIN FETCH dh.chiTietList WHERE dh.id IN :ids` rồi giữ đúng thứ tự trang ban đầu.
  - Kiểm chứng log không xuất hiện cảnh báo `HHH90003004` và tổng số câu SQL cố định (không tăng theo `size`).

### Bài C2: Kết hợp `Propagation.REQUIRES_NEW` để ghi Audit Log độc lập
- **Yêu cầu:** Tạo bảng `nhat_ky_giao_dich` qua Flyway và `NhatKyService` có hàm `ghiNhatKy(...)` gắn `@Transactional(propagation = Propagation.REQUIRES_NEW)`.
  - Trong `ChuyenTienService.chuyenTien(...)` (gắn `@Transactional`), gọi `nhatKyService.ghiNhatKy("BAT_DAU_CHUYEN")` rồi cố tình ném `RuntimeException` khi số dư không đủ.
  - Kiểm chứng: số dư 2 tài khoản được rollback nguyên vẹn, nhưng bản ghi trong `nhat_ky_giao_dich` vẫn được commit thành công!

### Bài C3: Chống mất cập nhật đồng thời bằng Optimistic Locking (`@Version`)
- **Yêu cầu:** Thêm cột `version BIGINT NOT NULL DEFAULT 0` vào bảng `san_pham` bằng Flyway và gắn `@Version` lên trường `version` của Entity `SanPham`.
  - Mô phỏng 2 giao dịch cùng đọc 1 sản phẩm có tồn kho = `1` rồi cùng trừ đi `1`.
  - Bắt `ObjectOptimisticLockingFailureException` (hoặc `OptimisticLockException`) và trả về HTTP `409 Conflict` theo chuẩn `ProblemDetail` (RFC 9457).
