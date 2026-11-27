# Level 5 — Lập Trình Hàm & Java Hiện Đại (Java 8 → Java 21)

> **Mục tiêu cấp độ:** Thành thạo tư duy lập trình hàm (*Functional Programming*) trong Java với **Lambda**, **Method References**, **`Optional`**, **Stream API** (`Collectors.groupingBy`, `flatMap`, `reduce`), đồng thời làm chủ các tính năng hiện đại mạnh nhất của **Java 21**: **Sealed Classes**, **Pattern Matching for `switch`** và **Record Patterns**.

---

## 1. Functional Interface & Lambda Expressions

- **Functional Interface:** Là `interface` có **duy nhất 1 phương thức trừu tượng** (gắn `@FunctionalInterface` để trình biên dịch kiểm tra).
- **4 Functional Interface chuẩn cốt lõi trong `java.util.function`:**

| Interface | Phương thức | Đầu vào → Đầu ra | Mục đích |
| :--- | :--- | :--- | :--- |
| `Predicate<T>` | `test(T)` | `T` → `boolean` | Kiểm tra điều kiện / lọc (`filter`) |
| `Function<T, R>` | `apply(T)` | `T` → `R` | Biến đổi dữ liệu (`map`) |
| `Consumer<T>` | `accept(T)` | `T` → `void` | Tiêu thụ / thực hiện hành động (`forEach`) |
| `Supplier<T>` | `get()` | `()` → `T` | Cung cấp / khởi tạo giá trị (lazy) |

- **Lambda Expression:** Cách viết ngắn gọn cho Functional Interface: `(thamSo) -> bieuThuc`. Biến cục bộ bên ngoài được dùng trong Lambda phải là `final` hoặc **effectively final** (không bị gán lại giá trị).
- **Ghép nhiều `Predicate`:** `Predicate<T>` có sẵn các phương thức mặc định `.and(...)`, `.or(...)`, `.negate()` để kết hợp nhiều điều kiện lọc động thành một điều kiện duy nhất.
- **Method References (`::`):** Rút gọn Lambda khi chỉ gọi lại 1 hàm có sẵn (ví dụ `String::toUpperCase`, `System.out::println`, `SanPham::gia`).

---

## 2. `Optional<T>` — Chống Lỗi `NullPointerException`

`Optional<T>` là hộp chứa có thể có giá trị hoặc rỗng, dùng làm **kiểu trả về** của hàm tìm kiếm để ép người gọi xử lý rõ trường hợp không tìm thấy.

- **Khởi tạo:** `Optional.of(val)` (không nhận null), `Optional.ofNullable(val)` (an toàn với null), `Optional.empty()`.
- **Xử lý an toàn:**
  - `orElse(macDinh)` vs `orElseGet(() -> taoMacDinh())`: **Bẫy quan trọng!** `orElse(...)` luôn thực thi biểu thức bên trong ngay cả khi `Optional` có giá trị; `orElseGet(...)` chỉ chạy khi `Optional` rỗng (lazy).
  - `orElseThrow(() -> new KhongTimThayException(...))`.
  - `map(...)`, `flatMap(...)`, `filter(...)`, `ifPresentOrElse(...)`.
- **Tránh lạm dụng:** Không dùng `Optional` làm thuộc tính của class hay tham số của hàm; không gọi `.get()` khi chưa chắc có giá trị.

---

## 3. Stream API — Xử Lý Dữ Liệu Khai Báo

Stream là đường ống (*pipeline*) xử lý chuỗi dữ liệu mà **không làm thay đổi Collection gốc**.

### 3.1. Phân biệt Intermediate (Lazy) và Terminal (Eager)
- **Intermediate Operations (Lười — không chạy ngay):** `filter()`, `map()`, `flatMap()`, `distinct()`, `sorted()`, `limit()`, `skip()`.
- **Terminal Operations (Kích hoạt chạy & đóng Stream):** `toList()` (Java 16+), `collect(...)`, `forEach()`, `reduce()`, `count()`, `anyMatch()`, `allMatch()`, `findFirst()`, `min()`, `max()`.
- **Lưu ý:** Một Stream chỉ dùng được **1 lần duy nhất**; gọi Terminal thứ hai trên cùng Stream sẽ ném `IllegalStateException`.

### 3.2. `map` vs `flatMap`
- `map`: Biến đổi **1 → 1** (ví dụ `DonHang` → `String maDon`).
- `flatMap`: Biến đổi **1 → nhiều rồi làm phẳng** (ví dụ `List<DonHang>` mà mỗi đơn chứa `List<MatHang>` → làm phẳng thành 1 `Stream<MatHang>` duy nhất).

### 3.3. `reduce()` và các `Collectors` mạnh nhất trong thực tế
- `reduce(giaTriKhoiDau, (tichLuy, phanTu) -> ...)`: Gộp toàn bộ phần tử Stream thành 1 giá trị duy nhất (ví dụ tính tổng `BigDecimal`: `reduce(BigDecimal.ZERO, BigDecimal::add)`).
- `Collectors.groupingBy(...)`: Nhóm dữ liệu giống `GROUP BY` trong SQL (có thể truyền thêm collector cấp 2 như `Collectors.averagingDouble(...)`, `Collectors.counting()`, `Collectors.reducing(...)`).
- `Collectors.partitioningBy(...)`: Chia làm đúng 2 nhóm `true` / `false`.
- `Collectors.joining(", ")`: Nối chuỗi sạch sẽ.
- `Collectors.summarizingDouble(...)`: Lấy cùng lúc `count`, `sum`, `min`, `max`, `average`.

---

## 4. Tính Năng Hiện Đại Chuẩn Java 21 (Sealed + Pattern Matching)

### 4.1. Sealed Classes / Interfaces (Java 17+)
Giới hạn **chính xác** những class nào được phép kế thừa/cài đặt bằng từ khóa `sealed` và `permits` (lớp con phải là `final`, `sealed`, hoặc `non-sealed`):
```java
public sealed interface KetQuaThanhToan permits ThanhCong, ThatBai {}
public record ThanhCong(String maGiaoDich, long soTien) implements KetQuaThanhToan {}
public record ThatBai(String lyDo) implements KetQuaThanhToan {}
```

### 4.2. Pattern Matching for `switch` & Record Patterns (Java 21 — JEP 440 & 441)
Kết hợp `sealed` + `record` + `switch` cho phép kiểm tra kiểu, **tự động bóc tách dữ liệu (deconstruction)**, gắn điều kiện `when`, và trình biên dịch kiểm tra **đầy đủ mọi nhánh** (không cần `default` thừa):

```java
String thongBao = switch (ketQua) {
    case ThanhCong(var ma, var tien) when tien >= 1_000_000 -> "Giao dich VIP " + ma;
    case ThanhCong(var ma, var tien) -> "Thanh cong " + ma + ": " + tien;
    case ThatBai(var lyDo) -> "That bai: " + lyDo;
};
```

---

## 5. Nguồn Tham Khảo Đã Đối Chiếu

- Oracle Dev.java — *Lambda Expressions*: https://dev.java/learn/lambdas/
- Oracle Dev.java — *The Stream API*: https://dev.java/learn/api/streams/
- Oracle Dev.java — *Pattern Matching for switch & Record Patterns (Java 21)*: https://dev.java/learn/pattern-matching-for-switch/
- OpenJDK JEP 440 & JEP 441 (Java 21): https://openjdk.org/jeps/441
