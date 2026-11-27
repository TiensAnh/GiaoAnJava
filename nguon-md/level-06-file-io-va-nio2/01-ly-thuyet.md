# Level 6 — Làm Việc Với File (I/O, NIO.2) & Serialization (Java 21)

> **Mục tiêu cấp độ:** Làm chủ đọc/ghi dữ liệu bền vững xuống ổ đĩa bằng **NIO.2 (`java.nio.file`)**, phân biệt Byte Stream vs Character Stream, đọc file dung lượng lớn không tràn RAM bằng `Files.lines()` / `BufferedReader`, xử lý chuẩn `UTF-8` & định dạng CSV, và hiểu cơ chế cùng giới hạn của Java Serialization.

---

## 1. Byte Streams vs Character Streams & Buffered I/O

Java chia luồng I/O cổ điển (`java.io`) làm 2 nhóm chính:
- **Byte Streams (`InputStream`, `OutputStream`):** Đọc/ghi từng byte thô — dùng cho dữ liệu nhị phân (ảnh `.png`, âm thanh, PDF, file nén `.zip`).
- **Character Streams (`Reader`, `Writer`):** Đọc/ghi ký tự văn bản kèm bảng mã (*Charset*) — dùng cho file chữ (`.txt`, `.csv`, `.json`, `.log`).
- **Buffered Streams (`BufferedReader`, `BufferedWriter`, `BufferedInputStream`):** Đọc/ghi theo khối đệm (*buffer*) trong RAM thay vì gọi hệ điều hành từng byte một → tăng tốc độ gấp hàng chục đến hàng trăm lần.
- **Quy tắc bắt buộc:** Luôn dùng `try-with-resources` để tự động đóng luồng file và luôn chỉ định rõ `StandardCharsets.UTF_8` để tránh lỗi font tiếng Việt giữa Windows và Linux.

---

## 2. Java NIO.2 (`java.nio.file`) — Chuẩn Hiện Đại Thay Thế `java.io.File`

Từ Java 7 đến Java 21, luôn ưu tiên `Path` và lớp tiện ích `Files` thay cho lớp `java.io.File` cũ:

- **Tạo đường dẫn độc lập hệ điều hành:**
  ```java
  Path duongDan = Path.of("du-lieu", "danh-ba.csv"); // Tự xử lý \ trên Windows và / trên Linux
  ```
- **Các hàm `Files` hay dùng nhất (Java 11–21):**
  - `Files.createDirectories(duongDan.getParent())`: Tạo thư mục cha nếu chưa tồn tại.
  - `Files.writeString(path, noiDung, StandardCharsets.UTF_8, ...)`: Ghi chuỗi vào file (truyền thêm `StandardOpenOption.CREATE, StandardOpenOption.APPEND` nếu muốn ghi nối tiếp không ghi đè).
  - `Files.readString(path, StandardCharsets.UTF_8)`: Đọc nhanh toàn bộ file nhỏ thành `String`.
  - `Files.readAllLines(path, StandardCharsets.UTF_8)`: Đọc file nhỏ thành `List<String>`.
  - `Files.lines(path, StandardCharsets.UTF_8)`: **Đọc dạng `Stream<String>` lười (lazy)** từng dòng một — xử lý được file log hàng GB mà không tràn bộ nhớ (bắt buộc bọc trong `try-with-resources`!).
  - `Files.copy(..., StandardCopyOption.REPLACE_EXISTING)`, `Files.move(...)`, `Files.deleteIfExists(...)`, `Files.exists(...)`, `Files.size(path)`, `Files.isRegularFile(path)`.
  - `Files.list(thuMuc)` (liệt kê 1 cấp) và `Files.walk(thuMuc)` (duyệt đệ quy toàn bộ cây thư mục — đều phải bọc trong `try-with-resources`).
- **Nén file chuẩn Java (`java.util.zip`):** Dùng `ZipOutputStream` bọc quanh `Files.newOutputStream(fileZip)`, với mỗi file cần nén thì gọi `putNextEntry(new ZipEntry(tenTuongDoi))`, ghi dữ liệu byte vào rồi `closeEntry()`.

---

## 3. Đọc / Ghi Dữ Liệu Có Cấu Trúc (CSV)

- **CSV (Comma-Separated Values)** là định dạng văn bản bảng phổ biến nhất không cần thư viện ngoài:
  - Dòng đầu là tiêu đề cột (`ma,hoTen,soDienThoai`).
  - Mỗi dòng sau là một bản ghi.
- **Lưu ý thực chiến:** Khi ghi mới/cập nhật file quan trọng, tránh ghi đè trực tiếp ngay lập tức (nếu mất điện giữa chừng sẽ mất sạch file). Kỹ thuật an toàn là **Atomic Save**: ghi sang file tạm `.tmp` trước, thành công rồi mới `Files.move(..., StandardCopyOption.REPLACE_EXISTING)` thay thế file gốc.

---

## 4. Serialization (Tuần Tự Hóa Đối Tượng) & Lưu Ý Bảo Mật

- **Serialization** là quá trình biến đối tượng Java trong RAM thành chuỗi byte (`ObjectOutputStream`) để lưu file hoặc gửi qua mạng, và phục hồi lại thành đối tượng (`ObjectInputStream`).
- **Yêu cầu kỹ thuật:**
  - Class phải cài `implements Serializable`.
  - Luôn khai báo `private static final long serialVersionUID = 1L;` để kiểm soát phiên bản khi cấu trúc class thay đổi.
  - Dùng từ khóa **`transient`** cho các trường nhạy cảm (như `matKhau`) hoặc không thể tuần tự hóa để bỏ qua khi ghi.
- **Cảnh báo thực chiến:** Trong hệ thống doanh nghiệp hiện đại, Java Native Serialization có nhiều rủi ro bảo mật (*deserialization vulnerabilities*) và khó đọc giữa các ngôn ngữ khác nhau — vì vậy hãy dùng **JSON / CSV / Protobuf** để trao đổi dữ liệu thực tế; học Serialization chủ yếu để hiểu bản chất và bảo trì hệ thống cũ.

---

## 5. Nguồn Tham Khảo Đã Đối Chiếu

- Oracle Dev.java — *Java I/O & NIO.2*: https://dev.java/learn/java-io/
- Oracle JDK 21 API — `java.nio.file.Files`, `java.nio.file.Path`: https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/nio/file/Files.html
- Baeldung — *Guide to Java NIO2 File API*: https://www.baeldung.com/java-nio-2-file-api
- Baeldung — *Introduction to Java Serialization*: https://www.baeldung.com/java-serialization
