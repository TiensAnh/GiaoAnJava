# Level 8 — Cổng Kiểm Tra Qua Cấp (Mastery Gate)

> **Điều kiện mở khóa Level 9 (Spring Core & Spring Boot 3):** Hoàn thành **100% Checklist**, trả lời đúng các câu hỏi bẫy và đạt tối thiểu **80/100 điểm** ở Mini-Project cuối cấp mà không vi phạm tiêu chí loại trực tiếp.

---

## 1. Checklist Kiến Thức Bắt Buộc (Phải Đạt 100%)

- [ ] Tự tạo được dự án Maven chuẩn (`src/main/java`, `src/main/resources`, `src/test/java`, `pom.xml`), phân biệt rõ 4 scope (`compile`, `runtime`, `test`, `provided`) và các phase (`validate` → `compile` → `test` → `package` → `install`).
- [ ] Thành thạo luồng làm việc Git cơ bản (`init`, `status`, `add`, `commit`, `branch`, `switch`, `merge`, `rebase`, `pull`, `push`) và viết đúng `.gitignore` cho dự án Java/Maven.
- [ ] Viết thành thạo các câu lệnh PostgreSQL dùng `INNER/LEFT/RIGHT/FULL OUTER JOIN`, `GROUP BY`, các hàm tổng hợp và phân biệt đúng `WHERE` với `HAVING`.
- [ ] Tạo được B-Tree Index, đọc hiểu kết quả `EXPLAIN ANALYZE` (`Seq Scan` vs `Index Scan`) và giải thích được 4 tính chất ACID, WAL cùng các mức cô lập Transaction trong PostgreSQL.
- [ ] Viết được code JDBC sạch dùng `PreparedStatement`, `ResultSet`, `try-with-resources`, xử lý `SQLException` và quản lý transaction thủ công (`setAutoCommit(false)`, `commit()`, `rollback()`).
- [ ] Phân biệt đúng các HTTP Method (`GET`, `POST`, `PUT`, `PATCH`, `DELETE`), tính Idempotent, các Status Code cốt lõi (`200`, `201`, `204`, `400`, `401`, `403`, `404`, `409`, `500`) và các Header (`Content-Type`, `Accept`, `Authorization`).

---

## 2. Câu Hỏi Bẫy Phỏng Vấn Backend Nền Tảng (6 Câu)

1. Tại sao driver `org.postgresql:postgresql` trong Maven thường được khai báo `<scope>runtime</scope>` thay vì mặc định `compile`?
2. Tại sao không được chạy `git rebase` trên các commit đã `push` lên nhánh chung như `main`?
3. Sự khác nhau cốt lõi giữa `WHERE` và `HAVING` trong SQL là gì? Tại sao không thể viết `WHERE COUNT(*) > 5`?
4. Có phải cứ tạo thật nhiều Index trên mọi cột của bảng là cơ sở dữ liệu sẽ nhanh nhất không? Vì sao?
5. Tại sao dùng `PreparedStatement` lại chống được SQL Injection, còn nối chuỗi bằng `Statement` thì không?
6. Trong REST API, phân biệt `401 Unauthorized` và `403 Forbidden`; và giải thích tại sao `PUT` là Idempotent còn `POST` thì không.

<details>
<summary>Xem đáp án đối chiếu</summary>

1. Vì mã nguồn Java của bạn chỉ nên phụ thuộc vào giao diện chuẩn `java.sql.*` của JDK lúc biên dịch (`compile`), không gọi trực tiếp các lớp nội bộ của PostgreSQL Driver. Driver chỉ cần có mặt lúc chạy test và chạy ứng dụng (`runtime`) để `DriverManager` tự nạp.
2. Vì `git rebase` tạo ra các commit mới với mã hash hoàn toàn khác (viết lại lịch sử). Nếu nhánh đó đã được chia sẻ trên remote, lịch sử cục bộ của đồng đội sẽ bị lệch hoàn toàn và gây xung đột nghiêm trọng khi `pull`/`push`.
3. `WHERE` lọc từng dòng dữ liệu **trước** khi thực hiện `GROUP BY`, còn `HAVING` lọc trên các nhóm **sau** khi đã gom nhóm và tính hàm tổng hợp. Ở bước `WHERE`, các nhóm và giá trị `COUNT(*)` chưa hề tồn tại nên SQL không cho phép.
4. Không. Index tăng tốc truy vấn đọc (`SELECT`), nhưng mỗi lệnh `INSERT`/`UPDATE`/`DELETE` đều phải cập nhật lại toàn bộ các cây Index liên quan và tốn thêm dung lượng lưu trữ. Tạo index tràn lan sẽ làm chậm nghiêm trọng các thao tác ghi.
5. Với `Statement` nối chuỗi, dữ liệu người dùng được ghép thẳng vào mã SQL trước khi gửi tới DB nên ký tự đặc biệt (như `' OR '1'='1`) có thể thay đổi cấu trúc câu lệnh. Với `PreparedStatement`, cấu trúc câu SQL có dấu `?` được phân tích/biên dịch trước, còn tham số được gửi tách biệt như dữ liệu thuần nên không bao giờ bị thực thi như mã SQL.
6. `401 Unauthorized` nghĩa là server **chưa biết bạn là ai** (chưa đăng nhập hoặc token sai/hết hạn); `403 Forbidden` nghĩa là server **đã biết bạn là ai**, nhưng tài khoản của bạn không có quyền thực hiện hành động đó. `PUT` thay thế tài nguyên tại một URI cố định nên gọi 1 lần hay 5 lần đều để lại cùng 1 trạng thái; còn `POST` tạo mới tài nguyên nên gọi 5 lần sẽ sinh ra 5 bản ghi khác nhau.

</details>

---

## 3. Mini-Project Cuối Cấp: "Hệ Thống Chuyển Khoản & Sao Kê Giao Dịch (Maven + PostgreSQL + JDBC)"

### Đề bài
Xây dựng một ứng dụng dòng lệnh (CLI) quản lý bằng **Maven** và lưu trữ lịch sử mã nguồn trên **Git**, kết nối **PostgreSQL** qua **JDBC**:

1. **Thiết kế CSDL (`src/main/resources/schema.sql`):**
   - Bảng `tai_khoan(id, so_tai_khoan UNIQUE, chu_tai_khoan, so_du CHECK (so_du >= 0), ngay_tao)`.
   - Bảng `giao_dich(id, tai_khoan_nguon_id, tai_khoan_dich_id, so_tien CHECK (so_tien > 0), noi_dung, thoi_gian)` có khóa ngoại tham chiếu `tai_khoan(id)`.
   - Tạo B-Tree Index phù hợp cho truy vấn lịch sử giao dịch theo tài khoản và thời gian.
2. **Chức năng JDBC an toàn:**
   - Tạo tài khoản mới và tra cứu tài khoản theo `so_tai_khoan` bằng `PreparedStatement`.
   - **Chuyển khoản nguyên tử (Transaction ACID):** Trong một transaction duy nhất (`setAutoCommit(false)`), thực hiện đồng thời 3 bước: trừ tiền tài khoản nguồn, cộng tiền tài khoản đích, và ghi 1 dòng vào bảng `giao_dich`. Nếu bất kỳ bước nào thất bại (không đủ số dư, sai số tài khoản), phải `rollback()` toàn bộ.
   - **Báo cáo tổng hợp bằng SQL:** Viết truy vấn dùng `LEFT JOIN`, `GROUP BY`, `SUM`/`COUNT`, `HAVING` để thống kê tổng tiền đã chuyển và số lượng giao dịch của từng tài khoản.
3. **Quy trình Maven & Git:**
   - Đóng gói thành công bằng `mvn clean package`.
   - Có file `.gitignore` chuẩn, tối thiểu 3 commit rõ ràng và có ít nhất 1 nhánh `feature/...` đã merge vào `main`.
   - Kèm 1 file `docs/api-design.md` thiết kế đặc tả REST API (Method, URI, Status Code, Header, JSON mẫu) cho chính hệ thống chuyển khoản này để làm bước đệm sang Level 9–10.

---

## 4. Rubric Chấm Điểm (Thang 100 Điểm)

| Tiêu chí | Điểm tối đa | Yêu cầu đạt điểm tối đa |
| :--- | :---: | :--- |
| **1. Cấu trúc Maven & Git chuẩn** | 20 | `pom.xml` đúng chuẩn Java 21, `postgresql` scope `runtime`, `.gitignore` sạch, `mvn clean package` thành công, lịch sử Git có nhánh feature và merge rõ ràng. |
| **2. Thiết kế SQL, JOIN, Aggregation & Index** | 25 | Schema có đủ khóa chính/ngoại/ràng buộc `CHECK`, có Index hợp lý, truy vấn báo cáo dùng đúng `LEFT JOIN` + `GROUP BY` + `HAVING`. |
| **3. JDBC an toàn & Transaction ACID** | 30 | 100% dùng `PreparedStatement` và `try-with-resources`; chuyển khoản có `setAutoCommit(false)`, `commit()` và `rollback()` chuẩn xác khi lỗi. |
| **4. Đặc tả REST API (`docs/api-design.md`)** | 10 | Đúng HTTP Method, Status Code (`200`/`201`/`400`/`404`/`409`), Header và JSON nhất quán. |
| **5. Hoàn thành bài tập & Checklist** | 15 | Đạt tối thiểu 100% Phần A, 80% Phần B, 60% Phần C ở `02-bai-tap.md` và 100% Checklist. |
| **Tổng cộng** | **100** | **Đạt >= 80/100 → Mở khóa Level 9!** |

### Tiêu chí loại trực tiếp
- Có bất kỳ câu lệnh JDBC nào nối chuỗi tham số người dùng vào SQL (lỗ hổng SQL Injection).
- Chuyển khoản không bọc trong Transaction hoặc không `rollback()` khi xảy ra lỗi giữa chừng (gây mất/lệch tiền).
- Commit thư mục `target/` hoặc mật khẩu cơ sở dữ liệu thật lên Git.
