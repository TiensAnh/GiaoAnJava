# Level 8 — Hệ Thống Bài Tập (Cơ Bản → Nâng Cao)

> **Quy tắc làm bài:**
> - Làm lần lượt từ **Phần A → Phần B → Phần C**.
> - Yêu cầu tối thiểu để mở khóa cổng kiểm tra Level 8: **100% Phần A (5/5)**, **80% Phần B (tối thiểu 3/4)**, **60% Phần C (tối thiểu 2/3)**.
> - Chỉ tham khảo [code-mau](../../level-08-cau-noi-backend/code-mau/) sau khi đã tự thiết kế và tự viết.

---

## Phần A — Cơ Bản (Bắt buộc 5/5)

### Bài A1: Khởi tạo cấu trúc dự án Maven chuẩn bằng tay
- **Yêu cầu:** Tạo một thư mục dự án mới tên `quan-ly-san-pham-jdbc` với đầy đủ cấu trúc chuẩn Maven (`src/main/java`, `src/main/resources`, `src/test/java`) và viết file `pom.xml`:
  - Khai báo `groupId`, `artifactId`, `version`, `packaging` (`jar`), cấu hình Java 21.
  - Thêm dependency `org.postgresql:postgresql` với `<scope>runtime</scope>`.
  - Chạy lần lượt các lệnh `mvn validate`, `mvn compile`, `mvn package`, `mvn clean` và quan sát thư mục `target/` sau mỗi lệnh.

### Bài A2: Thực hành luồng làm việc Git & `.gitignore`
- **Yêu cầu:** Trong thư mục dự án ở Bài A1:
  1. Chạy `git init` và tạo file `.gitignore` loại trừ `target/`, `.idea/`, `*.iml`, `.vscode/`, `.env`.
  2. Thực hiện commit đầu tiên trên nhánh chính (`main`).
  3. Tạo nhánh mới `feature/them-schema-sql` bằng `git switch -c`, thêm file `src/main/resources/schema.sql`, commit, rồi quay về `main` và gộp bằng `git merge`.
  4. Dùng `git status` kiểm chứng rằng thư mục `target/` sau khi chạy `mvn compile` không xuất hiện trong danh sách file cần commit.

### Bài A3: Thiết kế bảng & truy vấn `JOIN`, `GROUP BY`, `HAVING` trên PostgreSQL
- **Yêu cầu:** Tạo 2 bảng `phong_ban(id, ten_phong)` và `nhan_vien(id, ho_ten, luong, phong_ban_id)` có khóa chính, khóa ngoại và chèn dữ liệu mẫu (gồm cả 1 phòng ban chưa có nhân viên nào).
  - Viết câu lệnh `INNER JOIN` liệt kê nhân viên kèm tên phòng ban.
  - Viết câu lệnh `LEFT JOIN` liệt kê **tất cả** phòng ban kèm số lượng nhân viên (`COUNT`) và mức lương trung bình (`AVG`).
  - Lọc bằng `HAVING` để chỉ lấy các phòng ban có từ 2 nhân viên trở lên và tổng lương (`SUM`) vượt một ngưỡng cho trước.

### Bài A4: CRUD cơ bản với JDBC và `PreparedStatement`
- **Yêu cầu:** Viết một lớp Java kết nối tới PostgreSQL bằng `DriverManager.getConnection(...)` kết hợp `try-with-resources`:
  - Viết hàm thêm 1 sản phẩm (`INSERT`) bằng `PreparedStatement`.
  - Viết hàm tìm sản phẩm theo từ khóa tên (`SELECT ... WHERE ten ILIKE ?`) dùng `PreparedStatement` và đọc dữ liệu qua `ResultSet`.
  - Không được nối chuỗi trực tiếp tham số đầu vào vào câu SQL.

### Bài A5: Thiết kế đặc tả REST API trên giấy/Markdown
- **Yêu cầu:** Thiết kế bảng đặc tả REST API cho tài nguyên **Sách (`books`)** gồm 5 thao tác: lấy danh sách, lấy chi tiết theo ID, thêm mới, cập nhật toàn phần, xóa.
  - Với mỗi thao tác, ghi rõ: **HTTP Method**, **URI**, **Header chính (`Content-Type`/`Accept`)**, **Status Code thành công** (`200`/`201`/`204`), **Status Code lỗi phổ biến** (`400`/`404`/`409`) và cho biết thao tác đó có **Idempotent** hay không.

---

## Phần B — Trung Bình (Tối thiểu 3/4)

### Bài B1: Phân tích hiệu năng bằng `CREATE INDEX` và `EXPLAIN ANALYZE`
- **Yêu cầu:** Tạo bảng `don_hang(id, ma_khach_hang, trang_thai, tong_tien, ngay_tao)` và sinh tối thiểu 50.000 dòng dữ liệu giả lập (có thể dùng hàm `generate_series` của PostgreSQL hoặc viết vòng lặp JDBC).
  1. Chạy `EXPLAIN ANALYZE SELECT * FROM don_hang WHERE ma_khach_hang = 12345;` khi **chưa có index** và ghi nhận loại scan (`Seq Scan`) cùng thời gian chạy.
  2. Tạo B-Tree index trên cột `ma_khach_hang`, chạy lại `EXPLAIN ANALYZE` và so sánh sự thay đổi.

### Bài B2: Xử lý Transaction chuyển khoản bằng JDBC (`setAutoCommit(false)`)
- **Yêu cầu:** Tạo bảng `tai_khoan(id, chu_tai_khoan, so_du CHECK (so_du >= 0))`.
  - Viết hàm `chuyenTien(Connection conn, long tuId, long denId, BigDecimal soTien)` đặt `conn.setAutoCommit(false)`.
  - Trừ tiền tài khoản nguồn, cộng tiền tài khoản đích; nếu tài khoản đích không tồn tại hoặc tài khoản nguồn không đủ tiền, bắt `SQLException` (hoặc điều kiện số dòng cập nhật `== 0`) rồi gọi `conn.rollback()` và khôi phục trạng thái ban đầu.
  - Nếu cả 2 bước thành công thì gọi `conn.commit()`.

### Bài B3: Mô phỏng giải quyết xung đột Git (`merge conflict`) và thực hành `git rebase`
- **Yêu cầu:** Trên repository cục bộ:
  1. Tạo 2 nhánh `feature/a` và `feature/b` từ cùng 1 commit, sửa **cùng một dòng** trong file `README.md` theo 2 nội dung khác nhau và commit trên cả 2 nhánh.
  2. Merge `feature/a` vào `main`, sau đó merge `feature/b` vào `main` để chủ động gặp conflict, xử lý thủ công sạch sẽ và hoàn tất commit merge.
  3. Tạo nhánh `feature/c` từ 1 commit cũ, thêm 2 commit nhỏ rồi dùng `git rebase main` để đưa lịch sử về thẳng hàng (chỉ thực hiện trên nhánh cục bộ chưa push).

### Bài B4: Kiểm chứng cơ chế phòng chống SQL Injection
- **Yêu cầu:** Tạo bảng `nguoi_dung(id, ten_dang_nhap, mat_khau)`.
  - Thử nhập chuỗi đầu vào độc hại dạng `' OR '1'='1` vào một hàm truy vấn dùng `PreparedStatement`.
  - Chứng minh qua kết quả thực tế (in số dòng trả về = 0) rằng `PreparedStatement` coi toàn bộ chuỗi độc hại đó là một giá trị văn bản bình thường chứ không thay đổi cấu trúc câu lệnh SQL.

---

## Phần C — Nâng Cao (Tối thiểu 2/3)

### Bài C1: Quan sát Transaction Isolation Levels trong PostgreSQL
- **Yêu cầu:** Mở **2 cửa sổ terminal `psql`** kết nối đồng thời tới cùng một cơ sở dữ liệu PostgreSQL:
  1. Thử nghiệm ở mức mặc định `READ COMMITTED`: Transaction 1 `BEGIN` và đọc số dư; Transaction 2 cập nhật số dư và `COMMIT`; Transaction 1 đọc lại trong cùng transaction và quan sát hiện tượng *Non-Repeatable Read*.
  2. Lặp lại kịch bản trên nhưng đặt `BEGIN TRANSACTION ISOLATION LEVEL REPEATABLE READ;` cho Transaction 1 và ghi chép sự khác biệt.

### Bài C2: Xây dựng lớp DAO (Data Access Object) tách biệt với JDBC
- **Yêu cầu:** Thiết kế mô hình 2 tầng sạch cho bài toán quản lý **Khóa học (`khoa_hoc`)**:
  - `DbConnectionFactory`: đọc thông số URL/user/password từ biến môi trường (hoặc file `.properties`, **không hardcode mật khẩu thật** khi đưa lên Git).
  - `KhoaHocDao`: cung cấp đủ 5 phương thức `findAll()`, `findById(long id)`, `insert(KhoaHoc kh)`, `update(KhoaHoc kh)`, `deleteById(long id)` dùng `PreparedStatement` và `try-with-resources`.
  - Viết hàm báo cáo thống kê bằng SQL `GROUP BY` + `HAVING` trả về danh sách DTO thống kê.

### Bài C3: Batch Insert hiệu năng cao bằng JDBC Transaction
- **Yêu cầu:** So sánh thời gian chèn 5.000 bản ghi sản phẩm vào PostgreSQL bằng 2 cách:
  1. Chèn từng dòng với `autoCommit = true` mặc định.
  2. Gom vào 1 Transaction (`setAutoCommit(false)`), dùng `PreparedStatement` kết hợp `addBatch()` / `executeBatch()` theo từng lô 500 dòng rồi `commit()`.
  - In bảng so sánh thời gian (ms) và giải thích lý do dựa trên cơ chế WAL và round-trip mạng của PostgreSQL.
