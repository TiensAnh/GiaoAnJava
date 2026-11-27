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
- Bắt các ngoại lệ **cụ thể trước**, ngoại lệ tổng quát sau (hoặc gộp bằng multi-catch `catch (NumberFormatException | IllegalArgumentException e)`).
- **Tuyệt đối không "nuốt lỗi"** (`catch (Exception e) {}` rỗng không xử lý và không ghi log).
- **`try-with-resources` (Java 7+):** Tự động gọi `.close()` cho các tài nguyên cài `AutoCloseable` (`Scanner`, file stream, kết nối DB...) ngay cả khi có lỗi xảy ra:
  ```java
  try (Scanner boDoc = new Scanner(System.in)) {
      // Sử dụng boDoc an toàn, tự động đóng khi thoát khối try
  }
  ```

### 2.3. `throw`, `throws` và Custom Exception
- `throw`: Chủ động ném một đối tượng ngoại lệ tại thời điểm phát hiện lỗi nghiệp vụ.
- `throws`: Khai báo ở chữ ký hàm rằng hàm này có thể đẩy Checked Exception ra cho nơi gọi tự xử lý.
- **Custom Exception:** Tự định nghĩa ngoại lệ nghiệp vụ rõ nghĩa (ví dụ `SoDuKhongDuException extends RuntimeException` hoặc `extends Exception`).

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
- Khi chia (`divide`), luôn chỉ định số chữ số làm tròn và chế độ làm tròn (`RoundingMode.HALF_UP`) để tránh lỗi số thập phân vô hạn tuần hoàn.

---

## 6. Date-Time API Hiện Đại (`java.time`)

Thay thế hoàn toàn `java.util.Date` và `Calendar` cũ (khó dùng và không an toàn đa luồng). Các lớp trong `java.time` đều **bất biến (immutable)**:
- `LocalDate`: Chỉ ngày (`2026-11-27`).
- `LocalTime`: Chỉ giờ (`21:30:00`).
- `LocalDateTime`: Ngày + giờ (không múi giờ).
- `ZonedDateTime` / `Instant`: Có múi giờ / mốc thời gian UTC chuẩn toàn cầu.
- `Period` (khoảng cách ngày/tháng/năm) và `Duration` (khoảng cách giờ/phút/giây).
- `DateTimeFormatter`: Định dạng & phân tích chuỗi ngày giờ (ví dụ `DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")`).

---

## 7. Biểu Thức Chính Quy (Regex Cơ Bản)

Dùng `java.util.regex.Pattern` và `Matcher` (hoặc `String.matches(...)`) để kiểm tra định dạng email, số điện thoại, mã sản phẩm:
- `\d` (chữ số), `\w` (chữ cái/số/`_`), `\s` (khoảng trắng).
- `+` (1 hoặc nhiều), `*` (0 hoặc nhiều), `?` (0 hoặc 1), `{n,m}` (từ `n` đến `m` lần).
- `^` (bắt đầu chuỗi), `$` (kết thúc chuỗi).
- Ví dụ kiểm tra số điện thoại Việt Nam 10 chữ số bắt đầu bằng `0`: `^0\d{9}$`.

---

## 8. Nguồn Tham Khảo Đã Đối Chiếu

- Oracle Dev.java — *Exceptions*: https://dev.java/learn/exceptions/
- Oracle Dev.java — *Date Time API*: https://dev.java/learn/date-time/
- Oracle Dev.java — *Regular Expressions*: https://dev.java/learn/regex/
- Oracle JDK 21 API — `BigDecimal`, `Objects`, `java.time`: https://docs.oracle.com/en/java/javase/21/docs/api/index.html
- Baeldung — *BigDecimal vs Double*, *Equals and HashCode*: https://www.baeldung.com/java-equals-hashcode-contracts
