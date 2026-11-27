# Level 5 — Cổng Kiểm Tra Qua Cấp (Mastery Gate)

> **Quy tắc mở khóa Level 6:** Hoàn thành đủ bài tập tối thiểu ở `02-bai-tap.md`, đạt **100% Checklist** bên dưới và đạt **>= 80/100 điểm** ở Mini-project cuối cấp.

---

## 1. Checklist Kiến Thức Bắt Buộc (Phải Đạt 100%)

- [ ] Giải thích và dùng thành thạo 4 Functional Interface cốt lõi (`Predicate`, `Function`, `Consumer`, `Supplier`).
- [ ] Viết chuẩn Lambda Expressions và rút gọn bằng Method References (`::`).
- [ ] Dùng đúng `Optional<T>` (`orElseGet`, `orElseThrow`, `map`, `flatMap`) và biết phân biệt `orElse` vs `orElseGet`.
- [ ] Phân biệt được Intermediate Operations (lazy) và Terminal Operations (eager) của Stream API.
- [ ] Phân biệt rõ khi nào dùng `map` và khi nào bắt buộc dùng `flatMap`.
- [ ] Sử dụng thành thạo `Collectors.groupingBy`, `partitioningBy`, `joining`, `reducing`/`reduce`.
- [ ] Thiết kế được hệ phân cấp đóng bằng `sealed interface/class` + `record` và xử lý bằng **Pattern Matching for `switch`** (Java 21).

---

## 2. Câu Hỏi Kiểm Tra Bẫy & Hiểu Bản Chất (5 Câu)

1. Đoạn code sau in ra gì? Giải thích vì sao:
   ```java
   List.of(1, 2, 3).stream()
       .filter(n -> { System.out.println("Loc: " + n); return n > 1; });
   ```
2. Tại sao không nên sửa đổi một biến cục bộ bên ngoài bên trong Lambda (hoặc thêm phần tử vào một `List` bên ngoài bên trong `.forEach()` của Stream)?
3. Khi nào `Stream.toList()` (Java 16+) khác với `Collectors.toList()`?
4. Tại sao kết hợp `sealed interface` với `switch` trong Java 21 lại an toàn hơn `if-else instanceof` truyền thống?
5. Điều gì xảy ra nếu bạn gọi 2 Terminal Operations liên tiếp trên cùng một biến `Stream<String> s`?

<details>
<summary>Xem đáp án đối chiếu</summary>

1. **Không in ra gì cả!** Vì `filter` là phép toán **lazy** (Intermediate); không có Terminal Operation ở cuối nên Stream chưa từng chạy.
2. Thứ nhất, biến cục bộ dùng trong Lambda phải là `effectively final`. Thứ hai, gây **side-effect** làm code khó đọc, dễ lỗi và đặc biệt nguy hiểm nếu chuyển sang `parallelStream()`.
3. `Stream.toList()` trả về danh sách **bất biến (unmodifiable)** (gọi `.add()` sẽ ném `UnsupportedOperationException`), còn `Collectors.toList()` trả về `ArrayList` có thể sửa được.
4. Trình biên dịch kiểm tra tính **đầy đủ (exhaustiveness)**: nếu sau này bạn thêm 1 lớp con mới vào `permits` mà quên xử lý trong `switch`, code sẽ **báo lỗi biên dịch ngay lập tức** thay vì âm thầm chạy sai lúc production.
5. Văng **`IllegalStateException: stream has already been operated upon or closed`**.

</details>

---

## 3. Mini-Project Cuối Cấp Level 5: "Bộ Phân Tích Dữ Liệu Đơn Hàng (Stream API & Java 21)"

### Đề bài
Xây dựng ứng dụng phân tích dữ liệu thương mại điện tử với tối thiểu 12 đơn hàng mẫu (khởi tạo sẵn + cho phép thêm mới):
1. **Mô hình Java 21 hiện đại:**
   - `record SanPhamMua(String tenSp, String danhMuc, BigDecimal donGia, int soLuong)`
   - `sealed interface TrangThaiDon permits ChoXacNhan, DangGiao, HoanTat, DaHuy` (mỗi trạng thái là 1 `record` mang dữ liệu riêng, ví dụ `HoanTat(LocalDate ngayHoanTat)`, `DaHuy(String lyDo)`).
   - `record DonHang(String maDon, String khachHang, List<SanPhamMua> chiTiet, TrangThaiDon trangThai)`
2. **Các báo cáo phân tích (100% viết bằng Stream API & `Optional`, không dùng vòng `for` cho phần thống kê):**
   - Tính tổng doanh thu các đơn `HoanTat` (dùng `reduce` trên `BigDecimal`).
   - Dùng `flatMap` + `Collectors.groupingBy` tính doanh thu theo từng `danhMuc` sản phẩm.
   - Tìm Top 3 khách hàng chi tiêu nhiều nhất.
   - Tìm đơn hàng giá trị lớn nhất trả về `Optional<DonHang>`.
   - Viết bộ tóm tắt trạng thái từng đơn hàng bằng **Pattern Matching for `switch` + Record Patterns** trên `TrangThaiDon`.
   - Bộ lọc đơn hàng động ghép nhiều `Predicate<DonHang>`.

---

## 4. Rubric Chấm Điểm Qua Cấp (Thang 100 Điểm)

| Tiêu chí | Điểm tối đa | Yêu cầu đạt điểm tối đa |
| :--- | :---: | :--- |
| **1. Stream API & Collectors chuẩn** | 30 | Dùng thành thạo `filter`, `map`, `flatMap`, `reduce`, `groupingBy`, không gây side-effect trong Stream. |
| **2. `Optional` & `Predicate` động** | 20 | Không gọi `.get()` trần, dùng đúng `orElseGet`/`orElseThrow`, ghép `Predicate` sạch sẽ. |
| **3. Java 21 (`sealed` + Pattern Matching)** | 20 | Thiết kế `sealed interface` + `record` và dùng `switch` exhaustiveness không cần `default` thừa. |
| **4. Clean Code & `BigDecimal`** | 15 | Tính tiền chính xác, pipeline Stream dễ đọc (ngắt dòng hợp lý, không viết 1 dòng quá rối). |
| **5. Hoàn thành bài tập & Checklist** | 15 | Đạt tối thiểu 100% Phần A, 80% Phần B, 60% Phần C ở `02-bai-tap.md` và 100% Checklist. |
| **Tổng cộng** | **100** | **Đạt >= 80/100 → MỞ KHÓA LEVEL 6** |

### Tiêu chí loại trực tiếp
- Dùng vòng `for` thủ công để tính các báo cáo thống kê thay vì Stream API.
- Gây side-effect (cộng dồn vào biến/List bên ngoài) bên trong `.map()` hoặc `.forEach()`.
- Dùng `Optional.get()` mà không kiểm tra hoặc không dùng `orElse`/`orElseThrow`.
