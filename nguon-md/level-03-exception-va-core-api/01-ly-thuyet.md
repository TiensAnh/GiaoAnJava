# Level 3 — Xử Lý Lỗi (Exception), Gói & Core API Thiết Yếu (Java 21)

> **Mục tiêu cấp độ:** Tổ chức dự án bằng `package`, xử lý ngoại lệ chuyên nghiệp (`try-catch-finally`, `try-with-resources`, Custom Exception), hiểu sâu hợp đồng `equals()`/`hashCode()`/`toString()`, tính tiền chính xác bằng `BigDecimal`, làm chủ `java.time` và kiểm tra dữ liệu bằng Regex cơ bản.

---

## 1. Package (Gói) & Tổ Chức Mã Nguồn

- `package` là không gian tên (*namespace*) giúp nhóm các class liên quan và tránh trùng tên class (ví dụ `com.congty.duan.model`, `com.congty.duan.service`).
- Dòng `package ...;` phải đặt ở **dòng đầu tiên** của file `.java`, và cấu trúc thư mục trên ổ đĩa phải khớp chính xác với tên package.
- Tránh `import java.util.*;` bừa bãi trong dự án lớn; nên import rõ từng class cần dùng.

---

## 2. Xử Lý Ngoại Lệ (Exception Handling)

### 2.1. Cây phân cấp `Throwable`
```text
Throwable
├── Error (Lỗi hệ thống nghiêm trọng: OutOfMemoryError, StackOverflowError -> KHÔNG catch)
└── Exception
    ├── Checked Exception (Bắt buộc xử lý lúc biên dịch: IOException, SQLException...)
    └── RuntimeException / Unchecked Exception (Lỗi logic lúc chạy: NullPointerException, IllegalArgumentException...)
```

### 2.2. `try - catch - finally` và `try-with-resources`
- **Cú pháp `try-catch-finally`:** Khối `finally` luôn chạy dù có lỗi hay không (trừ khi JVM tắt đột ngột):
  ```java
  try {
      int so = Integer.parseInt(chuoiNhap);
  } catch (NumberFormatException e) {
      System.out.println("Khong phai so hop le: " + e.getMessage());
  } finally {
      // Dọn dẹp sau khi chạy xong (nếu cần)
  }
  ```
- Bắt các ngoại lệ **cụ thể trước**, ngoại lệ tổng quát sau (hoặc gộp bằng multi-catch `catch (NumberFormatException | IllegalArgumentException e)`).
- **Tuyệt đối không "nuốt lỗi"** (`catch (Exception e) {}` rỗng không xử lý và không ghi log).
- **`try-with-resources` (Java 7+):** Tự động gọi `.close()` cho các tài nguyên cài `AutoCloseable` (`Scanner`, file stream, kết nối DB...) ngay cả khi có lỗi xảy ra:
  ```java
  try (Scanner boDoc = new Scanner(System.in)) {
      // Sử dụng boDoc an toàn, tự động đóng khi thoát khối try
  }
  ```

### 2.3. `throw`, `throws`, Custom Exception & Exception Chaining
- `throw`: Chủ động ném một đối tượng ngoại lệ tại thời điểm phát hiện lỗi nghiệp vụ.
- `throws`: Khai báo ở chữ ký hàm rằng hàm này có thể đẩy Checked Exception ra cho nơi gọi tự xử lý.
- **Custom Exception:** Tự định nghĩa ngoại lệ nghiệp vụ rõ nghĩa (ví dụ `SoDuKhongDuException extends RuntimeException` hoặc `extends Exception`).
- **Exception Chaining (Nối chuỗi nguyên nhân lỗi):** Khi bắt một ngoại lệ kỹ thuật thấp (như `DateTimeParseException`) rồi bọc thành Custom Exception nghiệp vụ, truyền thêm `Throwable cause` vào `super(message, cause)` để không mất dấu nguyên nhân gốc (truy xuất lại bằng `e.getCause()`).

---

## 3. Wrapper Classes & Bẫy Autoboxing

Mỗi kiểu nguyên thủy đều có lớp bao (*Wrapper*) tương ứng (`int` → `Integer`, `double` → `Double`, `boolean` → `Boolean`...).
- **Autoboxing / Unboxing:** Java tự chuyển đổi qua lại giữa `int` và `Integer`.
- **2 Bẫy cần nhớ:**
  1. `Integer x = null; int y = x;` → văng `NullPointerException` lúc unboxing.
  2. **Integer Cache (`-128` đến `127`):** `Integer.valueOf(100) == Integer.valueOf(100)` là `true`, nhưng `Integer.valueOf(200) == Integer.valueOf(200)` là **`false`**! Luôn so sánh Wrapper bằng `.equals()`.

---

## 4. Lớp `Object`: `toString()`, `equals()` và `hashCode()`

Mọi class trong Java đều ngầm kế thừa `java.lang.Object`:
- **`toString()`:** Trả về chuỗi mô tả dễ đọc thay vì chuỗi địa chỉ mặc định kiểu `SinhVien@6d06d69c`.
- **Hợp đồng vàng `equals()` & `hashCode()`:**
  1. Nếu `a.equals(b)` là `true` → **BẮT BUỘC** `a.hashCode() == b.hashCode()`.
  2. Nếu ghi đè `equals()` mà quên ghi đè `hashCode()`, đối tượng đó sẽ hoạt động sai hoàn toàn khi đưa vào `HashMap` / `HashSet` ở Level 4.
  3. Dùng `Objects.equals(...)` và `Objects.hash(...)` để viết ngắn gọn và an toàn với `null`.

---

## 5. `BigDecimal` — Tính Toán Tiền Tệ Chính Xác

- **KHÔNG BAO GIỜ** dùng `float` hay `double` để tính tiền! Vì hệ nhị phân không biểu diễn chính xác số thập phân (trong Java, `0.1 + 0.2` ra `0.30000000000000004`).
- Luôn khởi tạo `BigDecimal` từ **`String`** (ví dụ `new BigDecimal("0.1")`), **không** dùng `new BigDecimal(0.1)`.
- `BigDecimal` là **bất biến (immutable)** nên mọi phép tính đều trả về đối tượng mới: `add(...)`, `subtract(...)`, `multiply(...)`, `divide(soChia, soChuSoThapPhan, RoundingMode.HALF_UP)`.
- **So sánh giá trị:** Dùng `a.compareTo(b) == 0` (vì `new BigDecimal("2.0").equals(new BigDecimal("2.00"))` trả về `false` do khác số chữ số thập phân).

---

## 6. Date-Time API Hiện Đại (`java.time`)

Thay thế hoàn toàn `java.util.Date` và `Calendar` cũ (khó dùng và không an toàn đa luồng). Các lớp trong `java.time` đều **bất biến (immutable)**:
- `LocalDate`: Chỉ ngày (`2026-11-27`) — `LocalDate.now()`, `LocalDate.parse(chuoi, fmt)`, `isBefore(...)`, `isAfter(...)`.
- `LocalTime`: Chỉ giờ (`21:30:00`).
- `LocalDateTime`: Ngày + giờ (không múi giờ) — `getYear()`, `getMonthValue()`, `getDayOfMonth()`.
- `ZonedDateTime` / `Instant`: Có múi giờ / mốc thời gian UTC chuẩn toàn cầu.
- `Period.between(ngayBatDau, ngayKetThuc)` (khoảng cách ngày/tháng/năm) và `Duration.between(gioBatDau, gioKetThuc)` (khoảng cách giờ/phút/giây — `toMinutes()`, `toHours()`).
- `DateTimeFormatter`: Định dạng & phân tích chuỗi ngày giờ (ví dụ `DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")`).

---

## 7. Biểu Thức Chính Quy (Regex Cơ Bản)

Dùng `java.util.regex.Pattern` và `Matcher` (hoặc `String.matches(...)`) để kiểm tra định dạng hoặc trích xuất chuỗi:
- `\d` (chữ số), `\w` (chữ cái/số/`_`), `\s` (khoảng trắng), `\b` (ranh giới từ).
- `+` (1 hoặc nhiều), `*` (0 hoặc nhiều), `?` (0 hoặc 1), `{n,m}` (từ `n` đến `m` lần).
- `^` (bắt đầu chuỗi), `$` (kết thúc chuỗi).
- **2 Cách dùng `Pattern` & `Matcher`:**
  ```java
  Pattern mau = Pattern.compile("^0\\d{9}$");
  boolean khopToanBo = mau.matcher("0912345678").matches(); // Kiểm tra khớp cả chuỗi

  // Hoặc tìm tất cả đoạn khớp bên trong một văn bản dài:
  Matcher boKhop = Pattern.compile("\\b0\\d{9}\\b").matcher(vanBan);
  while (boKhop.find()) {
      String ketQua = boKhop.group(); // Lấy chuỗi vừa tìm thấy
  }
  ```

---

## 8. Nguồn Tham Khảo Đã Đối Chiếu

- Oracle Dev.java — *Exceptions*: https://dev.java/learn/exceptions/
- Oracle Dev.java — *Date Time API*: https://dev.java/learn/date-time/
- Oracle Dev.java — *Regular Expressions*: https://dev.java/learn/regex/
- Oracle JDK 21 API — `BigDecimal`, `Objects`, `java.time`: https://docs.oracle.com/en/java/javase/21/docs/api/index.html
- Baeldung — *BigDecimal vs Double*, *Equals and HashCode*: https://www.baeldung.com/java-equals-hashcode-contracts
