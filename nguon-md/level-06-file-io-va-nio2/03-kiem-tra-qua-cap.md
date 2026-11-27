# Level 6 — Cổng Kiểm Tra Qua Cấp (Mastery Gate)

> **Quy tắc mở khóa Level 7:** Hoàn thành đủ bài tập tối thiểu ở `02-bai-tap.md`, đạt **100% Checklist** bên dưới và đạt **>= 80/100 điểm** ở Mini-project cuối cấp.

---

## 1. Checklist Kiến Thức Bắt Buộc (Phải Đạt 100%)

- [ ] Phân biệt được Byte Streams (`InputStream`/`OutputStream`) và Character Streams (`Reader`/`Writer`), hiểu vai trò của Buffered I/O.
- [ ] Sử dụng thành thạo `java.nio.file.Path` và `Files` (`readString`, `writeString`, `readAllLines`, `lines`, `walk`, `copy`, `move`).
- [ ] Luôn đóng luồng tài nguyên bằng `try-with-resources` (kể cả `Stream<String>` trả về từ `Files.lines` và `Files.walk`).
- [ ] Biết tại sao phải dùng `Files.lines()` thay vì `Files.readAllLines()` cho file dung lượng lớn.
- [ ] Luôn chỉ định rõ `StandardCharsets.UTF_8` khi đọc/ghi văn bản.
- [ ] Biết đọc/ghi dữ liệu CSV bền vững và áp dụng kỹ thuật ghi an toàn qua file tạm.
- [ ] Hiểu `Serializable`, `serialVersionUID`, `transient` và biết vì sao thực tế ưu tiên JSON/CSV.

---

## 2. Câu Hỏi Kiểm Tra Bẫy & Hiểu Bản Chất (5 Câu)

1. Nếu mở một file log nặng **5 GB** bằng `Files.readAllLines()`, điều gì sẽ xảy ra? Nên thay bằng gì?
2. Tại sao `Stream<String>` trả về từ `Files.lines(path)` **bắt buộc** phải bọc trong `try-with-resources`, khác với `list.stream()` thông thường?
3. Sự khác nhau giữa `Path.of("a", "b.txt")` và chuỗi `"a\\b.txt"` là gì?
4. Từ khóa `transient` dùng để làm gì trong Java Serialization?
5. Vì sao việc ghi thẳng đè lên file dữ liệu chính mà không qua file tạm `.tmp` lại tiềm ẩn rủi ro mất dữ liệu?

<details>
<summary>Xem đáp án đối chiếu</summary>

1. Sẽ gây tràn bộ nhớ Heap (`OutOfMemoryError`) vì `readAllLines()` nạp toàn bộ 5 GB vào một `List<String>` trong RAM. Phải thay bằng `Files.lines()` hoặc `BufferedReader` đọc từng dòng.
2. Vì `Files.lines()` nắm giữ một **file handle (tài nguyên hệ điều hành)** bên dưới; nếu không đóng sẽ gây rò rỉ file descriptor (OS khóa file hoặc từ chối mở thêm file mới).
3. `Path.of("a", "b.txt")` tự động dùng đúng dấu phân cách thư mục của hệ điều hành (`\` trên Windows, `/` trên Linux/macOS), còn `"a\\b.txt"` bị cứng theo Windows.
4. Đánh dấu trường không được tuần tự hóa khi ghi đối tượng (ví dụ mật khẩu, dữ liệu tạm tính toán được). Khi đọc lại, trường đó nhận giá trị mặc định (`null`, `0`, `false`).
5. Nếu chương trình crash hoặc mất điện giữa chừng khi đang ghi đè, file gốc đã bị xóa trắng mà dữ liệu mới chưa ghi xong → mất toàn bộ dữ liệu cũ lẫn mới.

</details>

---

## 3. Mini-Project Cuối Cấp Level 6: "Quản Lý Danh Bạ Bền Vững (CSV + Backup Tự Động)"

### Đề bài
Xây dựng ứng dụng quản lý danh bạ có khả năng **lưu trữ bền vững trên ổ đĩa** (tắt chương trình mở lại vẫn còn nguyên dữ liệu):
1. **Khởi động tự nạp dữ liệu:** Khi chạy chương trình, tự kiểm tra file `data/danh-ba.csv` (nếu chưa có thì tự tạo thư mục & file rỗng có header). Đọc toàn bộ liên hệ hợp lệ vào `Map<String, LienHe>`; nếu có dòng CSV lỗi thì ghi vào `logs/import-errors.log` thay vì làm crash chương trình.
2. **Các chức năng CRUD + Tìm kiếm:**
   - Thêm / Sửa / Xóa liên hệ (`ma`, `hoTen`, `soDienThoai`, `email`, `nhom`) có validate Regex.
   - Tìm kiếm theo tên hoặc số điện thoại bằng Stream API.
3. **Lưu trữ an toàn (Atomic Save) & Sao lưu tự động (Backup):**
   - Mỗi khi lưu thay đổi xuống `data/danh-ba.csv`, dùng kỹ thuật ghi qua file `.tmp` rồi `Files.move`.
   - Chức năng **Backup**: sao chép `danh-ba.csv` sang `backups/danh-ba-yyyyMMdd-HHmmss.csv` bằng `Files.copy` và chỉ giữ lại tối đa 5 bản backup gần nhất (tự xóa các bản cũ hơn bằng `Files.list` + sắp xếp).
4. **Xuất báo cáo thống kê:** Ghi file `reports/thong-ke-danh-ba.txt` (UTF-8) thống kê số liên hệ theo từng nhóm.

---

## 4. Rubric Chấm Điểm Qua Cấp (Thang 100 Điểm)

| Tiêu chí | Điểm tối đa | Yêu cầu đạt điểm tối đa |
| :--- | :---: | :--- |
| **1. Đọc/Ghi NIO.2 & UTF-8 chuẩn** | 25 | Dùng `Path.of`, `Files`, `StandardCharsets.UTF_8`, mọi tài nguyên & Stream file đều bọc `try-with-resources`. |
| **2. Xử lý CSV bền vững & Ghi log lỗi** | 25 | Tắt/mở lại giữ nguyên dữ liệu, không crash khi file chưa tồn tại hoặc có dòng CSV hỏng, ghi log lỗi rõ ràng. |
| **3. Atomic Save & Backup tự động** | 20 | Lưu qua file tạm `.tmp`, tạo bản backup theo mốc thời gian và tự dọn giữ tối đa 5 bản gần nhất. |
| **4. Clean Code & Tích hợp kiến thức cũ** | 15 | Kết hợp mượt OOP, Collections, Stream API, Regex, Custom Exception; comment đầy đủ. |
| **5. Hoàn thành bài tập & Checklist** | 15 | Đạt tối thiểu 100% Phần A, 80% Phần B, 60% Phần C ở `02-bai-tap.md` và 100% Checklist. |
| **Tổng cộng** | **100** | **Đạt >= 80/100 → MỞ KHÓA LEVEL 7 (CẤP CUỐI)** |

### Tiêu chí loại trực tiếp
- Mở `Files.lines()` hoặc `BufferedReader` mà không đóng (`try-with-resources`).
- Chương trình crash ngay lần chạy đầu tiên khi file CSV chưa tồn tại.
- Không chỉ định `UTF-8` gây lỗi font tiếng Việt khi đọc lại file.
