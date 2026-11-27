# Level 8 — Cầu Nối Backend: Maven, Git, PostgreSQL, JDBC & HTTP/REST

> **Mục tiêu cấp độ:** Chuẩn bị đầy đủ 5 công cụ nền tảng bắt buộc trước khi bước vào Spring Boot: quản lý dự án & thư viện bằng **Apache Maven**, quản lý mã nguồn chuyên nghiệp với **Git**, thiết kế và truy vấn **PostgreSQL** chuẩn ACID, kết nối cơ sở dữ liệu an toàn từ Java bằng **JDBC**, và nắm vững giao thức **HTTP/REST/JSON**.

---

## 1. Apache Maven — Quản Lý Dự Án & Dependency

Khi dự án Java cần dùng thêm thư viện ngoài (ví dụ PostgreSQL Driver, Spring Boot, JUnit), ta không tải file `.jar` thủ công mà dùng **Maven** để tự động quản lý thư viện, biên dịch, chạy test và đóng gói.

### Cấu trúc thư mục chuẩn của Maven
```text
ten-du-an/
├── pom.xml                  # File cấu hình trung tâm (Project Object Model)
└── src/
    ├── main/
    │   ├── java/            # Mã nguồn chính của ứng dụng
    │   └── resources/       # File cấu hình (application.yml, schema.sql...)
    └── test/
        ├── java/            # Mã nguồn kiểm thử (Unit/Integration Test)
        └── resources/       # Dữ liệu cấu hình riêng cho môi trường test
```

### Tọa độ dự án & Dependency trong `pom.xml`
Mọi dự án hoặc thư viện Maven được định danh duy nhất bằng bộ tọa độ GAV:
- `groupId`: tên tổ chức/nhóm đảo ngược (ví dụ `vn.hocjava`).
- `artifactId`: tên dự án/module (ví dụ `quan-ly-thu-vien`).
- `version`: phiên bản (ví dụ `1.0.0-SNAPSHOT`).
- `packaging`: định dạng đóng gói (`jar` mặc định, hoặc `war`, `pom`).

### Dependency Scopes (Phạm vi thư viện)
| Scope | Có lúc biên dịch (`compile`)? | Có lúc chạy test (`test`)? | Có đóng gói / lúc chạy (`runtime`)? | Ví dụ điển hình |
| :--- | :---: | :---: | :---: | :--- |
| `compile` (mặc định) | Có | Có | Có | Thư viện lõi ứng dụng |
| `runtime` | Không | Có | Có | Driver JDBC (`org.postgresql:postgresql`) |
| `test` | Không | Có | Không | JUnit, Mockito |
| `provided` | Có | Có | Không (môi trường chạy đã cung cấp) | Servlet API trên container ngoài |

### 3 Lifecycles & Các Phase cốt lõi
Maven có 3 vòng đời (*lifecycles*) độc lập:
1. **`clean`**: Dọn sạch thư mục build (`target/`).
2. **`default`**: Xây dựng, kiểm thử và đóng gói dự án theo chuỗi tuần tự:
   - `validate` → kiểm tra cấu trúc và `pom.xml` hợp lệ.
   - `compile` → biên dịch mã nguồn trong `src/main/java`.
   - `test` → chạy unit test trong `src/test/java`.
   - `package` → đóng gói mã đã biên dịch thành file `.jar`/`.war` trong `target/`.
   - `verify` → chạy các kiểm tra tích hợp/chất lượng.
   - `install` → cài đặt file gói vào kho cục bộ (`.m2/repository`).
   - `deploy` → đẩy file gói lên kho từ xa (*remote repository*).
3. **`site`**: Sinh tài liệu website cho dự án.

> **Nguyên tắc chạy phase:** Khi chạy một phase (ví dụ `mvn clean package`), Maven sẽ tự động chạy toàn bộ các phase đứng trước nó trong cùng lifecycle (`validate` → `compile` → `test` → `package`).

---

## 2. Git — Quản Lý Phiên Bản Chuyên Nghiệp

Git lưu lịch sử thay đổi mã nguồn theo 3 vùng làm việc: **Working Directory** (thư mục đang sửa) → **Staging Area** (khu vực chuẩn bị commit) → **Repository** (lịch sử commit).

### Các lệnh Git cốt lõi
| Lệnh | Mục đích |
| :--- | :--- |
| `git init` | Khởi tạo repository Git mới tại thư mục hiện tại |
| `git clone <url>` | Sao chép một repository từ xa về máy |
| `git status` | Xem trạng thái file đã sửa, đã stage hoặc chưa theo dõi |
| `git add <file>` / `git add .` | Đưa thay đổi vào Staging Area |
| `git commit -m "<thông điệp>"` | Ghi nhận một mốc lịch sử (snapshot) mới vào nhánh hiện tại |
| `git branch` / `git branch <tên>` | Liệt kê hoặc tạo nhánh mới |
| `git switch -c <tên>` (hoặc `git checkout -b <tên>`) | Tạo và chuyển ngay sang nhánh mới |
| `git switch <tên>` | Chuyển sang nhánh đã tồn tại |
| `git merge <nhánh>` | Gộp lịch sử từ `<nhánh>` vào nhánh hiện tại (tạo merge commit nếu phân nhánh) |
| `git rebase <nhánh>` | Tái áp dụng các commit của nhánh hiện tại lên đỉnh `<nhánh>` giúp lịch sử thẳng hàng |
| `git pull` / `git push` | Kéo thay đổi từ remote về / Đẩy commit cục bộ lên remote |

### Nguyên tắc an toàn với `merge`, `rebase` và `.gitignore`
- **Merge vs Rebase:** `merge` bảo toàn nguyên vẹn lịch sử phân nhánh; `rebase` viết lại mã hash commit để lịch sử gọn gàng — **không bao giờ `rebase` các commit đã `push` lên nhánh chung (`main`, `develop`)** vì sẽ gây xung đột lịch sử cho đồng đội.
- **File `.gitignore`:** Khai báo các thư mục/file **không được đưa vào Git**, tối thiểu với dự án Java/Maven phải có:
  ```gitignore
  target/
  .idea/
  *.iml
  .vscode/
  *.class
  .env
  ```

---

## 3. PostgreSQL SQL Chuyên Sâu: JOIN, Aggregation, Index & Transaction ACID

### Các phép nối bảng (`JOIN`)
- `INNER JOIN`: Chỉ lấy các dòng khớp khóa ở **cả hai bảng**.
- `LEFT JOIN` (`LEFT OUTER JOIN`): Lấy **toàn bộ** dòng bên trái, bên phải không khớp sẽ là `NULL`.
- `RIGHT JOIN` (`RIGHT OUTER JOIN`): Lấy **toàn bộ** dòng bên phải, bên trái không khớp sẽ là `NULL`.
- `FULL OUTER JOIN`: Lấy toàn bộ dòng của cả hai bảng, phía không khớp điền `NULL`.

### Nhóm dữ liệu (`GROUP BY`), hàm tổng hợp & `WHERE` vs `HAVING`
- Các hàm tổng hợp (*aggregate functions*): `COUNT(*)`, `SUM(cot)`, `AVG(cot)`, `MIN(cot)`, `MAX(cot)`.
- **Thứ tự thực thi logic rất quan trọng:**
  1. `FROM` / `JOIN` → ghép tập dữ liệu nguồn.
  2. `WHERE` → lọc **từng dòng riêng lẻ TRƯỚC khi nhóm** (không dùng hàm tổng hợp trong `WHERE`).
  3. `GROUP BY` → gom các dòng theo cột nhóm.
  4. `HAVING` → lọc **các nhóm SAU khi đã tính hàm tổng hợp** (ví dụ `HAVING COUNT(*) >= 3`).
  5. `SELECT` → chọn cột hiển thị.
  6. `ORDER BY` / `LIMIT` → sắp xếp và giới hạn kết quả.

### Chỉ mục (`INDEX`) & Phân tích kế hoạch truy vấn (`EXPLAIN ANALYZE`)
- Lệnh tạo chỉ mục: `CREATE INDEX idx_ten ON ten_bang (ten_cot);`
- Mặc định trong PostgreSQL, `CREATE INDEX` tạo chỉ mục kiểu **B-Tree** — tối ưu cho phép so sánh `=`, `<`, `<=`, `>`, `>=`, `BETWEEN`, `ORDER BY` và `LIKE 'tien_to%'`. (Trong PostgreSQL, toán tử `ILIKE` được dùng để tìm kiếm chuỗi **không phân biệt chữ hoa/thường**).
- **Chi phí của Index:** Tăng tốc đọc (`SELECT`), nhưng làm chậm thao tác ghi (`INSERT`/`UPDATE`/`DELETE`) và tốn thêm dung lượng đĩa vì PostgreSQL phải cập nhật cả bảng lẫn cây B-Tree.
- **Đo kiểm thực tế bằng `EXPLAIN ANALYZE <câu SQL>`:** PostgreSQL thực thi thật câu truy vấn và in ra kế hoạch thực thi (`Seq Scan` — quét toàn bảng, hay `Index Scan` — dùng chỉ mục) kèm thời gian thực tế (*Execution Time*).

### Transaction, ACID, Isolation Levels & WAL
Một **Transaction** gom nhiều câu SQL thành một đơn vị công việc duy nhất: hoặc thành công toàn bộ (`COMMIT`), hoặc hủy sạch về trạng thái cũ (`ROLLBACK`).
```sql
BEGIN;
UPDATE tai_khoan SET so_du = so_du - 500000 WHERE id = 1;
UPDATE tai_khoan SET so_du = so_du + 500000 WHERE id = 2;
COMMIT; -- Nếu có lỗi ở giữa thì gọi ROLLBACK;
```
- **4 tính chất ACID:**
  - **Atomicity (Nguyên tử):** Tất cả cùng thành công hoặc tất cả cùng hủy.
  - **Consistency (Nhất quán):** Dữ liệu luôn thỏa mọi ràng buộc (`PRIMARY KEY`, `FOREIGN KEY`, `CHECK`, `NOT NULL`) trước và sau transaction.
  - **Isolation (Cô lập):** Các transaction chạy đồng thời không làm nhiễu dữ liệu của nhau.
  - **Durability (Bền vững):** Sau khi `COMMIT`, dữ liệu vẫn an toàn dù máy chủ mất điện đột ngột — PostgreSQL đảm bảo điều này nhờ cơ chế **WAL (Write-Ahead Logging)**: mọi thay đổi được ghi tuần tự vào nhật ký WAL trên đĩa trước khi ghi vào các trang dữ liệu chính.
- **Mức cô lập (*Isolation Levels*) trong PostgreSQL (dựa trên MVCC):**
  - `READ COMMITTED` (**mặc định** trong PostgreSQL): Chỉ đọc dữ liệu đã `COMMIT`, tránh *Dirty Read*, nhưng có thể gặp *Non-Repeatable Read* nếu transaction khác vừa cập nhật và commit giữa chừng.
  - `REPEATABLE READ`: Ảnh chụp dữ liệu (*snapshot*) cố định từ đầu transaction; tránh *Non-Repeatable Read* (và trong PostgreSQL tránh luôn cả *Phantom Read*).
  - `SERIALIZABLE`: Mức cô lập chặt nhất, đảm bảo kết quả tương đương chạy tuần tự từng transaction; nếu phát hiện xung đột tuần tự hóa sẽ báo lỗi để ứng dụng thử lại (*retry*).

---

## 4. JDBC (`java.sql.*`) — Kết Nối Cơ Sở Dữ Liệu An Toàn Từ Java

**JDBC (Java Database Connectivity)** là API chuẩn của JDK nằm trong module `java.sql`, đóng vai trò nền tảng bên dưới mọi framework truy cập dữ liệu như Spring Data JPA hay Hibernate.

### Khai báo PostgreSQL JDBC Driver trong Maven
```xml
<dependency>
    <groupId>org.postgresql</groupId>
    <artifactId>postgresql</artifactId>
    <version>42.7.4</version>
    <scope>runtime</scope>
</dependency>
```

### 4 thành phần cốt lõi của JDBC
1. **`DriverManager.getConnection(url, user, password)`**: Mở đối tượng `Connection` tới PostgreSQL (URL dạng `jdbc:postgresql://localhost:5432/ten_db`).
2. **`PreparedStatement`**: Câu lệnh SQL biên dịch trước có tham số `?` (gán bằng `setString`, `setInt`, `setBigDecimal`...).
   - **Bắt buộc dùng `PreparedStatement`** thay vì nối chuỗi với `Statement` để **chống tuyệt đối lỗi bảo mật SQL Injection** (dữ liệu người dùng chỉ được truyền như giá trị thuần, không bao giờ bị hiểu nhầm thành lệnh SQL).
   - Dùng `executeQuery()` cho `SELECT` (trả về `ResultSet`), dùng `executeUpdate()` cho `INSERT`/`UPDATE`/`DELETE` (trả về số dòng bị ảnh hưởng). Khi cần chèn/cập nhật hàng loạt số lượng lớn, có thể gom nhiều lệnh bằng `addBatch()` rồi gửi một lần qua `executeBatch()` kết hợp Transaction để tối ưu hiệu năng.
3. **`ResultSet`**: Con trỏ duyệt từng dòng kết quả bằng vòng lặp `while (rs.next())`, lấy giá trị theo tên cột (`rs.getLong("id")`, `rs.getBigDecimal("so_du")`).
4. **`SQLException`**: Checked Exception chuẩn của JDBC chứa thông điệp lỗi và mã lỗi chuẩn SQL (`getSQLState()`).

### Quản lý tài nguyên & Transaction bằng JDBC
- Luôn mở `Connection`, `PreparedStatement`, `ResultSet` bên trong **`try-with-resources`** để tự động đóng kết nối, tránh rò rỉ tài nguyên (*connection leak*).
- Mặc định JDBC bật `autoCommit = true` (mỗi câu SQL tự commit ngay). Khi cần gom nhiều lệnh vào cùng 1 Transaction:
  1. Gọi `conn.setAutoCommit(false);`
  2. Thực thi các lệnh `PreparedStatement`.
  3. Nếu mọi bước hợp lệ → gọi `conn.commit();`
  4. Nếu có lỗi trong `catch` → gọi `conn.rollback();`

---

## 5. HTTP, REST & JSON — Ngôn Ngữ Giao Tiếp Của Backend

### Các HTTP Method & Tính Idempotent (Lũy đẳng)
Một thao tác được gọi là **Idempotent** nếu gửi lặp lại cùng một request nhiều lần cho ra **trạng thái tài nguyên trên server giống hệt** như gửi 1 lần.

| Method | Ý nghĩa chuẩn REST | An toàn (không sửa dữ liệu)? | Idempotent? |
| :--- | :--- | :---: | :---: |
| `GET` | Đọc tài nguyên | Có | Có |
| `POST` | Tạo mới tài nguyên hoặc kích hoạt hành động | Không | **Không** (gửi 2 lần tạo 2 bản ghi) |
| `PUT` | Thay thế toàn bộ tài nguyên tại URI xác định | Không | Có |
| `PATCH` | Cập nhật một phần tài nguyên | Không | Không bắt buộc (tùy cách cài đặt) |
| `DELETE` | Xóa tài nguyên | Không | Có |

### Các mã trạng thái HTTP (Status Codes) bắt buộc thuộc lòng
- **2xx (Thành công):**
  - `200 OK`: Request thành công và có trả dữ liệu (thường dùng cho `GET`, `PUT`, `PATCH`).
  - `201 Created`: Tạo mới tài nguyên thành công (thường dùng cho `POST`, kèm header `Location` nếu có).
  - `204 No Content`: Thành công nhưng không có body trả về (thường dùng cho `DELETE`).
- **4xx (Lỗi phía Client):**
  - `400 Bad Request`: Dữ liệu gửi lên sai định dạng hoặc vi phạm validation.
  - `401 Unauthorized`: Chưa xác thực (thiếu hoặc sai token/thông tin đăng nhập).
  - `403 Forbidden`: Đã xác thực nhưng không đủ quyền truy cập tài nguyên này.
  - `404 Not Found`: Không tìm thấy tài nguyên theo đường dẫn/ID yêu cầu.
  - `409 Conflict`: Xung đột trạng thái dữ liệu (ví dụ trùng email, trùng mã đơn).
- **5xx (Lỗi phía Server):**
  - `500 Internal Server Error`: Lỗi bất ngờ trong quá trình xử lý ở phía server.

### Các HTTP Header quan trọng & JSON
- `Content-Type: application/json`: Báo cho bên nhận biết định dạng dữ liệu nằm trong **body** của request/response.
- `Accept: application/json`: Client khai báo định dạng dữ liệu mà nó muốn server trả về.
- `Authorization: Bearer <token>`: Mang thông tin xác thực (như JWT) trong mỗi request cần bảo vệ.
- **JSON (JavaScript Object Notation):** Định dạng trao đổi dữ liệu dạng cặp `"key": value` (hỗ trợ object `{}`, mảng `[]`, chuỗi `""`, số, boolean `true`/`false`, `null`), chuẩn mặc định của REST API hiện đại.

---

## 6. Nguồn Tham Khảo Đã Đối Chiếu

- Apache Maven — *Introduction to the Build Lifecycle*: https://maven.apache.org/guides/introduction/introduction-to-the-lifecycle.html
- Git — *Official Documentation*: https://git-scm.com/doc
- PostgreSQL — *Table Expressions (JOIN, GROUP BY, HAVING)*: https://www.postgresql.org/docs/current/queries-table-expressions.html
- PostgreSQL — *Indexes*: https://www.postgresql.org/docs/current/indexes.html
- PostgreSQL — *Concurrency Control (MVCC & Transaction Isolation)*: https://www.postgresql.org/docs/current/mvcc.html
- Oracle JDK 21 — *Module `java.sql` (JDBC API)*: https://docs.oracle.com/en/java/javase/21/docs/api/java.sql/module-summary.html
- MDN Web Docs — *HTTP Overview, Methods & Status Codes*: https://developer.mozilla.org/en-US/docs/Web/HTTP
