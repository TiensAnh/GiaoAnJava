# Level 6 — Hệ Thống Bài Tập (Cơ Bản → Nâng Cao)

> **Quy tắc làm bài:**
> - Làm lần lượt từ **Phần A → Phần B → Phần C**.
> - Yêu cầu tối thiểu để mở cổng qua cấp: **100% Phần A (5/5)**, **80% Phần B (tối thiểu 3/4)**, **60% Phần C (tối thiểu 2/3)**.
> - Mọi file thử nghiệm phải tạo trong thư mục bài làm trên ổ dự án, luôn dùng `StandardCharsets.UTF_8` và `try-with-resources`. Chỉ tham khảo [code-mau](../../level-06-file-io-va-nio2/code-mau/) sau khi đã tự làm.

---

## Phần A — Cơ Bản (Bắt buộc 5/5)

### Bài A1: Ghi và Đọc file văn bản tiếng Việt bằng NIO.2
- **Yêu cầu:** Dùng `Path.of(...)`, `Files.createDirectories(...)`, `Files.writeString(...)` và `Files.readString(...)` với `StandardCharsets.UTF_8` để ghi một đoạn nhật ký tiếng Việt có dấu rồi đọc lại in ra console.

### Bài A2: Ghi nối tiếp (Append) nhật ký hoạt động
- **Yêu cầu:** Dùng `Files.writeString(..., StandardOpenOption.CREATE, StandardOpenOption.APPEND)` để mỗi lần chạy chương trình sẽ nối thêm 1 dòng log kèm dấu thời gian `LocalDateTime.now()` mà không làm mất nội dung cũ.

### Bài A3: Đếm số dòng, số từ và số ký tự của một file văn bản
- **Yêu cầu:** Đọc một file `.txt` bất kỳ bằng `Files.readAllLines(...)` và in ra tổng số dòng, tổng số từ, tổng số ký tự và dòng dài nhất.

### Bài A4: Sao chép & Di chuyển file an toàn bằng `Files.copy` / `Files.move`
- **Yêu cầu:** Tạo file gốc `goc.txt`, sao chép sang thư mục `backup/goc_backup.txt` (dùng `StandardCopyOption.REPLACE_EXISTING`), kiểm tra kích thước file bằng `Files.size(...)` để xác nhận giống nhau.

### Bài A5: Serialization cơ bản với `transient`
- **Yêu cầu:** Tạo class `TaiKhoan implements Serializable` (`serialVersionUID = 1L`) có `tenDangNhap`, `email` và `transient String matKhau`.
  - Ghi đối tượng xuống luồng byte rồi đọc ngược lại, kiểm chứng rằng `matKhau` sau khi đọc lại là `null` còn các trường khác giữ nguyên.

---

## Phần B — Trung Bình (Tối thiểu 3/4)

### Bài B1: Đọc & Ghi danh sách đối tượng ra file CSV
- **Yêu cầu:** Cho danh sách `SinhVien(maSv, hoTen, diem)`.
  - Viết hàm `xuatCsv(List<SinhVien>, Path)` ghi kèm dòng tiêu đề `maSv,hoTen,diem`.
  - Viết hàm `docCsv(Path)` trả về `List<SinhVien>`, bỏ qua dòng tiêu đề và dòng trống, xử lý an toàn nếu có dòng lỗi định dạng (ghi cảnh báo và tiếp tục đọc các dòng hợp lệ).

### Bài B2: Xử lý file log lớn bằng `Files.lines()` (Streaming không tràn RAM)
- **Yêu cầu:** Tạo 1 file log giả lập khoảng 10.000 dòng có các mức `[INFO]`, `[WARN]`, `[ERROR]`.
  - Dùng `try (Stream<String> dong = Files.lines(duongDan, StandardCharsets.UTF_8))` kết hợp Stream API để đếm số lượng từng mức log và xuất riêng tất cả dòng `[ERROR]` sang một file `errors-only.log`.

### Bài B3: Duyệt cây thư mục bằng `Files.walk()`
- **Yêu cầu:** Cho đường dẫn một thư mục dự án, dùng `try (Stream<Path> cay = Files.walk(thuMuc))` để:
  1. Thống kê có bao nhiêu file theo từng phần mở rộng (`.java`, `.md`, `.docx`...).
  2. Tính tổng dung lượng (tính theo KB) và tìm file có kích thước lớn nhất.

### Bài B4: Ghi file an toàn theo kỹ thuật Atomic Save
- **Yêu cầu:** Viết hàm `ghiFileAnToan(Path fileDich, String noiDung)`: ghi nội dung vào file tạm `fileDich.tmp` cùng thư mục trước, sau đó dùng `Files.move(..., StandardCopyOption.REPLACE_EXISTING)` thay thế file đích.

---

## Phần C — Nâng Cao (Tối thiểu 2/3)

### Bài C1: Bộ tìm kiếm văn bản (Mini `grep`) trên toàn thư mục
- **Yêu cầu:** Nhập đường dẫn thư mục và 1 từ khóa. Dùng `Files.walk()` + `Files.lines()` quét tất cả các file `.txt`/`.java`/`.md` trong thư mục đó và in ra `TenFile : SoDong : NoiDungDong` cho mọi dòng chứa từ khóa (không phân biệt hoa/thường).

### Bài C2: Xử lý CSV có dấu phẩy bên trong ngoặc kép
- **Yêu cầu:** Một dòng CSV thực tế có thể chứa dấu phẩy bên trong dữ liệu, ví dụ: `SP01,"Bàn phím cơ, Switch Red",1200000`.
  - Nếu dùng `.split(",")` đơn giản sẽ bị vỡ cột! Hãy viết hàm tách cột CSV tôn trọng cặp dấu ngoặc kép `"..."` và hàm thoát chuỗi khi ghi ra CSV.

### Bài C3: Nén nhiều file vào một gói `.zip` bằng `ZipOutputStream`
- **Yêu cầu:** Dùng `java.util.zip.ZipOutputStream` kết hợp `Files.walk()` để nén toàn bộ file trong một thư mục con thành 1 file `backup-yyyyMMdd.zip`.
