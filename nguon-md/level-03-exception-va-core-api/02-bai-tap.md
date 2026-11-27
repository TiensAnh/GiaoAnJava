# Level 3 — Hệ Thống Bài Tập (Cơ Bản → Nâng Cao)

> **Quy tắc làm bài:**
> - Làm lần lượt từ **Phần A → Phần B → Phần C**.
> - Yêu cầu tối thiểu để mở cổng qua cấp: **100% Phần A (5/5)**, **80% Phần B (tối thiểu 3/4)**, **60% Phần C (tối thiểu 2/3)**.
> - Chỉ tham khảo [code-mau](../../level-03-exception-va-core-api/code-mau/) sau khi đã tự làm.

---

## Phần A — Cơ Bản (Bắt buộc 5/5)

### Bài A1: Nhập số an toàn không crash bằng `try-catch`
- **Yêu cầu:** Viết hàm `nhapSoNguyenAnToan(Scanner sc, String loiNhac)` dùng vòng lặp + `try-catch (NumberFormatException e)` ép người dùng nhập đến khi đúng số nguyên mới trả về, tuyệt đối không văng lỗi thoát chương trình.

### Bài A2: Kiểm chứng bẫy `double` vs `BigDecimal`
- **Yêu cầu:** Viết chương trình tính `0.1 + 0.2` và `1.0 - 0.9` bằng cả `double` và `BigDecimal` (khởi tạo bằng chuỗi). In kết quả so sánh hai cách và giải thích ngắn bằng comment.

### Bài A3: Ghi đè `toString()`, `equals()` và `hashCode()`
- **Yêu cầu:** Tạo class `KhachHang(String maKh, String hoTen, String email)`.
  - Hai khách hàng được xem là trùng nhau nếu cùng `maKh`.
  - Ghi đè đầy đủ `toString()`, `equals()` và `hashCode()` dùng `Objects.equals` / `Objects.hash`. Kiểm chứng bằng 2 đối tượng cùng mã và khác mã.

### Bài A4: Thao tác ngày giờ cơ bản với `java.time`
- **Yêu cầu:** Nhập ngày sinh theo định dạng `dd/MM/yyyy` bằng `DateTimeFormatter`.
  - Tính chính xác số tuổi hiện tại bằng `Period.between(...)`.
  - Cho biết còn bao nhiêu ngày nữa tới sinh nhật tiếp theo.

### Bài A5: Kiểm tra định dạng cơ bản với Regex
- **Yêu cầu:** Viết 3 hàm kiểm tra bằng `Pattern`:
  1. `hopLeSoDienThoai(String sdt)`: bắt đầu bằng `0`, tổng 10 chữ số.
  2. `hopLeMaSinhVien(String ma)`: định dạng `SV` + 4 chữ số (ví dụ `SV2026`).
  3. `hopLeEmail(String email)`: kiểm tra cấu trúc email cơ bản (`ten@mien.duoi`).

---

## Phần B — Trung Bình (Tối thiểu 3/4)

### Bài B1: Tự định nghĩa Custom Exception nghiệp vụ
- **Yêu cầu:** Nâng cấp class `TaiKhoanNganHang` từ Level 2:
  - Tạo 2 Custom Exception: `SoTienKhongHopLeException` và `SoDuKhongDuException` (kèm thuộc tính `soTienThieu`).
  - Khi nạp/rút tiền sai quy tắc, `throw` đúng ngoại lệ tương ứng thay vì chỉ trả `false`.
  - Ở `main`, bắt riêng từng loại ngoại lệ và in thông báo thân thiện cho người dùng.

### Bài B2: Tính hóa đơn VAT & Chiết khấu bằng `BigDecimal`
- **Yêu cầu:** Nhập đơn giá, số lượng, phần trăm giảm giá và thuế VAT (10%).
  - Tính tiền hàng, tiền giảm, tiền thuế và tổng thanh toán bằng `BigDecimal` với `RoundingMode.HALF_UP` (làm tròn 0 chữ số cho VND hoặc 2 chữ số cho USD).
  - Xử lý chia tổng tiền cho `n` người dùng `divide(..., 2, RoundingMode.HALF_UP)`.

### Bài B3: Tính thời lượng làm việc & Phí đỗ xe bằng `LocalDateTime` & `Duration`
- **Yêu cầu:** Nhập giờ xe vào và giờ xe ra (`dd/MM/yyyy HH:mm`).
  - Kiểm tra giờ ra phải sau giờ vào (nếu không thì ném `IllegalArgumentException`).
  - Dùng `Duration.between(...)` tính tổng số phút gửi xe, làm tròn lên theo block 1 giờ để tính tiền.

### Bài B4: Tạo tài nguyên `AutoCloseable` với `try-with-resources`
- **Yêu cầu:** Tạo một lớp giả lập `KetNoiDuLieu implements AutoCloseable` có phương thức `docDuLieu()` (cố tình ném lỗi ở 1 trường hợp) và `close()` in ra `"Da dong ket noi an toan"`.
  - Dùng `try-with-resources` để chứng minh `close()` luôn tự động chạy kể cả khi `docDuLieu()` gặp lỗi.

---

## Phần C — Nâng Cao (Tối thiểu 2/3)

### Bài C1: Tổ chức dự án đa Package đúng chuẩn
- **Yêu cầu:** Tách một ứng dụng nhỏ thành 3 package rõ ràng:
  - `edu.javacore.model` (các class dữ liệu)
  - `edu.javacore.exception` (các Custom Exception)
  - `edu.javacore.service` (xử lý nghiệp vụ & validate)
  - Biên dịch và chạy thành công từ terminal bằng `javac -d out ...` và `java -cp out ...`.

### Bài C2: Bộ trích xuất thông tin từ văn bản bằng `Pattern` & `Matcher`
- **Yêu cầu:** Cho một đoạn văn bản nhật ký dài chứa lẫn lộn nhiều email, số điện thoại và ngày dạng `dd/MM/yyyy`.
  - Dùng `Matcher.find()` và `Matcher.group()` để trích xuất và in ra toàn bộ danh sách email, số điện thoại và mốc ngày tìm thấy trong đoạn văn đó.

### Bài C3: Xử lý Exception Chaining (Nối chuỗi nguyên nhân lỗi)
- **Yêu cầu:** Viết một lớp `TrinhPhanTichGiaoDich` nhận chuỗi thô `"27/11/2026;150000;An trua"`.
  - Nếu parse ngày (`DateTimeParseException`) hoặc parse tiền (`NumberFormatException`) bị lỗi, bọc lại thành Custom Exception `DuLieuGiaoDichLoiException(String message, Throwable cause)` để giữ nguyên nguyên nhân gốc (`getCause()`).
