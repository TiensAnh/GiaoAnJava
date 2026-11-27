# Level 3 — Cổng Kiểm Tra Qua Cấp (Mastery Gate)

> **Quy tắc mở khóa Level 4:** Hoàn thành đủ bài tập tối thiểu ở `02-bai-tap.md`, đạt **100% Checklist** bên dưới và đạt **>= 80/100 điểm** ở Mini-project cuối cấp.

---

## 1. Checklist Kiến Thức Bắt Buộc (Phải Đạt 100%)

- [ ] Phân biệt được `Error`, `Checked Exception` và `Unchecked Exception (RuntimeException)`.
- [ ] Sử dụng thành thạo `try-catch-finally`, multi-catch và `try-with-resources`.
- [ ] Biết tự viết Custom Exception có ý nghĩa nghiệp vụ và giữ nguyên `cause` khi bọc lỗi.
- [ ] Giải thích được hợp đồng giữa `equals()` và `hashCode()`, biết dùng `Objects.equals`/`Objects.hash`.
- [ ] Biết lý do bắt buộc dùng `BigDecimal` (khởi tạo từ `String`) cho tiền tệ thay vì `double`.
- [ ] Sử dụng thành thạo `LocalDate`, `LocalDateTime`, `Period`, `Duration`, `DateTimeFormatter`.
- [ ] Biết viết và kiểm chứng Regex cơ bản bằng `Pattern` và `Matcher`.
- [ ] Biết tổ chức code theo `package` và biên dịch/chạy bằng CLI với `-d` và `-cp`.

---

## 2. Câu Hỏi Kiểm Tra Bẫy & Hiểu Bản Chất (5 Câu)

1. Tại sao không nên viết `catch (Exception e) {}` (khối catch rỗng)?
2. Kết quả của đoạn code sau là gì? Giải thích:
   ```java
   Integer a = 100, b = 100;
   Integer c = 200, d = 200;
   System.out.println(a == b);
   System.out.println(c == d);
   ```
3. Sự khác nhau giữa `new BigDecimal(0.1)` và `new BigDecimal("0.1")` là gì?
4. Nếu bạn chỉ ghi đè `equals()` mà quên ghi đè `hashCode()`, hậu quả gì sẽ xảy ra ở Level 4?
5. Tại sao khối `try-with-resources` được ưu tiên hơn việc tự gọi `.close()` trong `finally`?

<details>
<summary>Xem đáp án đối chiếu</summary>

1. Vì nó "nuốt" hoàn toàn lỗi, làm chương trình tiếp tục chạy trong trạng thái dữ liệu hỏng và cực kỳ khó tìm nguyên nhân khi debug.
2. `true` và `false`. Do JVM có **Integer Cache** lưu sẵn các đối tượng từ `-128` đến `127`, còn ngoài khoảng đó sẽ cấp phát đối tượng mới. Luôn dùng `.equals()`.
3. `new BigDecimal(0.1)` thừa hưởng sai số nhị phân của `double` (`0.10000000000000000555...`), còn `new BigDecimal("0.1")` giữ đúng giá trị thập phân `0.1`.
4. Hai đối tượng bằng nhau theo `equals()` nhưng có `hashCode()` khác nhau → `HashSet` sẽ lưu trùng, `HashMap.get()` không tìm thấy key dù dữ liệu giống hệt.
5. Gọn hơn, tránh rò rỉ tài nguyên nếu quên đóng, và tự động bảo toàn ngoại lệ chính (suppressed exceptions) nếu cả khối `try` lẫn hàm `close()` cùng ném lỗi.

</details>

---

## 3. Mini-Project Cuối Cấp Level 3: "Sổ Quản Lý Chi Tiêu Cá Nhân (Chuẩn Core API)"

### Đề bài
Xây dựng ứng dụng console tổ chức theo **tối thiểu 3 package** (`model`, `exception`, `service`):
1. **Dữ liệu (`model`):**
   - `enum DanhMucChiTieu { AN_UONG, DI_CHUYEN, HOC_TAP, HOA_DON, KHAC }`
   - `GiaoDich` gồm: `maGiaoDich` (định dạng Regex `GD` + 4 chữ số), `soTien` (**bắt buộc `BigDecimal`**), `thoiGian` (`LocalDateTime`), `danhMuc`, `ghiChu`. Ghi đè đủ `equals`, `hashCode`, `toString`.
2. **Ngoại lệ (`exception`):**
   - Tự tạo ít nhất 2 Custom Exception: `MaGiaoDichKhongHopLeException`, `SoTienKhongHopLeException`.
3. **Chức năng (`service`):**
   - Thêm giao dịch mới (validate mã bằng Regex, số tiền `> 0` bằng `BigDecimal`, ngày giờ theo `dd/MM/yyyy HH:mm`; sai thì ném Custom Exception và bắt ở giao diện để báo rõ cho người dùng).
   - Hiển thị lịch sử giao dịch theo định dạng ngày Việt Nam và tiền tệ chuẩn.
   - Thống kê tổng chi tiêu trong một tháng/năm bất kỳ (dùng `LocalDateTime.getMonthValue()` và `getYear()`, cộng dồn bằng `BigDecimal`).
   - Tìm giao dịch theo mã hoặc theo khoảng ngày (`fromDate` → `toDate`).

---

## 4. Rubric Chấm Điểm Qua Cấp (Thang 100 Điểm)

| Tiêu chí | Điểm tối đa | Yêu cầu đạt điểm tối đa |
| :--- | :---: | :--- |
| **1. Dùng đúng `BigDecimal` & `java.time`** | 25 | Toàn bộ tính tiền dùng `BigDecimal` (khởi tạo từ chuỗi), toàn bộ thời gian dùng `java.time` + `DateTimeFormatter`. |
| **2. Xử lý Exception & Regex chuẩn** | 25 | Có Custom Exception riêng, validate bằng Regex, dùng `try-with-resources`, không nuốt lỗi, không crash khi nhập sai. |
| **3. Hợp đồng `Object` & Tổ chức Package** | 20 | Tách package rõ ràng, ghi đè đúng `equals`/`hashCode`/`toString`. |
| **4. Chức năng & Clean Code** | 15 | Đủ 4 chức năng, code sạch, tách lớp hợp lý, comment đầy đủ. |
| **5. Hoàn thành bài tập & Checklist** | 15 | Đạt tối thiểu 100% Phần A, 80% Phần B, 60% Phần C ở `02-bai-tap.md` và 100% Checklist. |
| **Tổng cộng** | **100** | **Đạt >= 80/100 → MỞ KHÓA LEVEL 4** |

### Tiêu chí loại trực tiếp
- Dùng `double` / `float` để tính tổng tiền thay vì `BigDecimal`.
- Dùng `java.util.Date` thay vì `java.time`.
- Có khối `catch (Exception e) {}` rỗng bỏ qua lỗi.
