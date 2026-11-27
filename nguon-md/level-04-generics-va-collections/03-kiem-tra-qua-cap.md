# Level 4 — Cổng Kiểm Tra Qua Cấp (Mastery Gate)

> **Quy tắc mở khóa Level 5:** Hoàn thành đủ bài tập tối thiểu ở `02-bai-tap.md`, đạt **100% Checklist** bên dưới và đạt **>= 80/100 điểm** ở Mini-project cuối cấp.

---

## 1. Checklist Kiến Thức Bắt Buộc (Phải Đạt 100%)

- [ ] Tự viết được Generic Class, Generic Interface, Generic Method và Bounded Types.
- [ ] Giải thích được quy tắc **PECS** (`? extends T` để đọc, `? super T` để ghi) và khái niệm Type Erasure.
- [ ] Chọn đúng cấu trúc dữ liệu giữa `ArrayList`, `LinkedList`, `HashSet`, `LinkedHashSet`, `TreeSet`, `ArrayDeque`, `PriorityQueue`, `HashMap`, `LinkedHashMap`, `TreeMap`.
- [ ] Giải thích được cơ chế hoạt động bên trong của `HashMap` (bucket, `hashCode`, `equals`, collision, Red-Black Tree từ Java 8+).
- [ ] Phân biệt được `Comparable` và `Comparator`, biết sắp xếp đa tiêu chí.
- [ ] Biết cách xóa phần tử an toàn khi duyệt Collection (`Iterator.remove()` hoặc `removeIf`) để tránh `ConcurrentModificationException`.
- [ ] Biết dùng các hàm mới của Sequenced Collections trên Java 21 (`getFirst`, `getLast`, `reversed`).

---

## 2. Câu Hỏi Kiểm Tra Bẫy & Hiểu Bản Chất (5 Câu)

1. Tại sao trong Java không viết được `List<int>` mà phải viết `List<Integer>`?
2. Khi nào nên chọn `HashSet` thay vì `ArrayList`? So sánh độ phức tạp của `contains()`.
3. Nếu bạn dùng một đối tượng **có thể thay đổi trạng thái (mutable)** làm Key trong `HashMap`, rồi sau khi `put` bạn sửa thuộc tính dùng để tính `hashCode()`, điều gì xảy ra khi gọi `map.get(key)`?
4. Tại sao `ArrayDeque` được khuyên dùng thay cho class `Stack` cũ trong Java?
5. Đoạn code sau có biên dịch được không? Vì sao?
   ```java
   List<Integer> dsSoNguyen = new ArrayList<>();
   List<Number> dsSo = dsSoNguyen; // Dòng này đúng hay lỗi?
   ```

<details>
<summary>Xem đáp án đối chiếu</summary>

1. Vì Generics trong Java chỉ làm việc với kiểu tham chiếu (Reference Types) do cơ chế **Type Erasure** (biến đổi thành `Object` ở bytecode).
2. Khi cần đảm bảo **không trùng lặp** và kiểm tra tồn tại nhanh: `HashSet.contains()` là **O(1)** trung bình, còn `ArrayList.contains()` phải duyệt tuyến tính **O(n)**.
3. `map.get(key)` nhiều khả năng trả về **`null`** (dữ liệu bị "thất lạc" trong Map), vì `hashCode()` mới trỏ sang bucket khác với bucket lúc `put`.
4. `Stack` kế thừa `Vector` nên mọi hàm đều bị `synchronized` (chậm hơn ở đơn luồng) và thiết kế cũ kỹ; `ArrayDeque` nhanh hơn, gọn hơn và chuẩn Java Collections.
5. **Lỗi biên dịch!** Generics trong Java là **invariant** (bất biến): `List<Integer>` KHÔNG phải lớp con của `List<Number>` (nếu cho phép thì có thể `dsSo.add(3.14)` làm hỏng danh sách số nguyên). Muốn đọc chung phải dùng `List<? extends Number>`.

</details>

---

## 3. Mini-Project Cuối Cấp Level 4: "Hệ Thống Quản Lý Kho Hàng Tối Ưu Collections"

### Đề bài
Xây dựng ứng dụng quản lý kho hàng kết hợp **Generics + Collections Framework + BigDecimal**:
1. **Generic Repository:**
   - Xây dựng `interface KhoLuuTru<ID, T>` và `KhoLuuTruBoNho<ID, T>` dùng `LinkedHashMap<ID, T>` để đảm bảo tra cứu theo mã **O(1)** và giữ đúng thứ tự thêm.
2. **Mô hình dữ liệu:**
   - `SanPham(String maSp, String tenSp, String danhMuc, BigDecimal giaBan, int tonKho)` — ghi đè chuẩn `equals`/`hashCode` theo `maSp`.
3. **Các chức năng cốt lõi:**
   - Thêm / Cập nhật / Xóa sản phẩm theo `maSp` (tra cứu O(1), không cho trùng mã khi thêm mới).
   - **Quản lý danh mục duy nhất:** Dùng `TreeSet<String>` để tự động lưu và hiển thị danh sách tất cả các danh mục hiện có theo thứ tự A → Z.
   - **Thống kê theo danh mục:** Dùng `Map<String, List<SanPham>>` để gom nhóm và tính tổng giá trị tồn kho (`giaBan * tonKho`) của từng danh mục.
   - **Sắp xếp linh hoạt bằng `Comparator`:** Cho người dùng chọn sắp xếp theo giá tăng dần, giá giảm dần, hoặc tồn kho tăng dần (cùng tồn kho xếp theo tên).
   - **Cảnh báo sắp hết hàng:** Dùng `PriorityQueue<SanPham>` để lấy ra Top 3 sản phẩm có `tonKho` thấp nhất cần nhập gấp.
   - **Lịch sử thao tác gần nhất:** Dùng `ArrayDeque<String>` lưu 5 thao tác gần nhất (vào trước ra trước khi đầy).

---

## 4. Rubric Chấm Điểm Qua Cấp (Thang 100 Điểm)

| Tiêu chí | Điểm tối đa | Yêu cầu đạt điểm tối đa |
| :--- | :---: | :--- |
| **1. Generic Repository chuẩn** | 20 | Viết đúng `KhoLuuTru<ID, T>` tái sử dụng được, không dùng raw types hay ép kiểu nguy hiểm. |
| **2. Chọn đúng Collections cho từng bài toán** | 30 | Dùng hợp lý `LinkedHashMap`, `TreeSet`, `Map<String, List<...>>`, `PriorityQueue`, `ArrayDeque`. |
| **3. Sắp xếp `Comparator` & Xóa an toàn** | 20 | Sắp xếp đa tiêu chí chính xác, không dính `ConcurrentModificationException`. |
| **4. Clean Code, `BigDecimal` & Validation** | 15 | Tính tiền bằng `BigDecimal`, tách lớp rõ ràng, xử lý tốt trường hợp kho rỗng / mã không tồn tại. |
| **5. Hoàn thành bài tập & Checklist** | 15 | Đạt tối thiểu 100% Phần A, 80% Phần B, 60% Phần C ở `02-bai-tap.md` và 100% Checklist. |
| **Tổng cộng** | **100** | **Đạt >= 80/100 → MỞ KHÓA LEVEL 5** |

### Tiêu chí loại trực tiếp
- Dùng `ArrayList` duyệt vòng lặp tìm kiếm theo mã ở mọi nơi thay vì dùng `Map`.
- Dùng raw types (`List ds = new ArrayList()`) không có Generics.
- Tự viết lại vòng lặp Bubble Sort thủ công thay vì dùng `Comparator` / `Collections.sort` / `List.sort`.
