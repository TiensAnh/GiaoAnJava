# Level 4 — Hệ Thống Bài Tập (Cơ Bản → Nâng Cao)

> **Quy tắc làm bài:**
> - Làm lần lượt từ **Phần A → Phần B → Phần C**.
> - Yêu cầu tối thiểu để mở cổng qua cấp: **100% Phần A (5/5)**, **80% Phần B (tối thiểu 3/4)**, **60% Phần C (tối thiểu 2/3)**.
> - Chỉ tham khảo [code-mau](../../level-04-generics-va-collections/code-mau/) sau khi đã tự giải.

---

## Phần A — Cơ Bản (Bắt buộc 5/5)

### Bài A1: Viết Generic Class `CapGiaTri<K, V>` & Generic Method
- **Yêu cầu:** Tạo lớp tổng quát `CapGiaTri<K, V>` lưu cặp `khoa` và `giaTri`.
- Viết hàm tổng quát `<T> void inDanhSach(List<T> danhSach)` chạy được cho cả `List<String>` lẫn `List<Integer>`.

### Bài A2: Thao tác `ArrayList` & Sequenced Collections (Java 21)
- **Yêu cầu:** Tạo một `List<String>` chứa danh sách môn học:
  - Thêm, sửa, xóa phần tử, kiểm tra tồn tại bằng `contains()`.
  - Dùng các hàm mới của Java 21: `getFirst()`, `getLast()` và duyệt ngược bằng `reversed()`.

### Bài A3: Lọc trùng & So sánh 3 loại `Set`
- **Yêu cầu:** Cho một danh sách chuỗi có phần tử trùng lặp `{"Java", "SQL", "Java", "Spring", "Docker", "SQL"}`.
  - Đưa vào `HashSet`, `LinkedHashSet` và `TreeSet`, sau đó in ra để quan sát sự khác biệt về thứ tự phần tử.

### Bài A4: Đếm tần suất từ bằng `HashMap`
- **Yêu cầu:** Cho một đoạn văn bản tiếng Việt/Anh bất kỳ. Tách từ (chuyển về chữ thường, bỏ dấu câu cơ bản) và dùng `HashMap<String, Integer>` kết hợp `getOrDefault(...)` hoặc `merge(...)` để đếm số lần xuất hiện của mỗi từ.

### Bài A5: Sắp xếp đối tượng bằng `Comparable` & `Comparator`
- **Yêu cầu:** Tạo class/record `SanPham(String ma, String ten, double gia)`.
  - Sắp xếp danh sách theo `gia` tăng dần, sau đó sắp xếp theo `gia` giảm dần — nếu cùng giá thì xếp theo `ten` A → Z bằng `Comparator.comparingDouble(...).reversed().thenComparing(...)`.

---

## Phần B — Trung Bình (Tối thiểu 3/4)

### Bài B1: Xử lý an toàn lỗi `ConcurrentModificationException`
- **Yêu cầu:** Cho `List<Integer>` gồm các số từ `1` đến `20`.
  1. Thử xóa số chẵn bằng vòng `for-each` thường để tận mắt thấy `ConcurrentModificationException`.
  2. Sửa lại bằng **2 cách đúng**: dùng `Iterator.remove()` và dùng `removeIf(...)`.

### Bài B2: Áp dụng Wildcards (PECS)
- **Yêu cầu:**
  1. Viết hàm `tinhTong(List<? extends Number> danhSach)` tính tổng `double` cho cả `List<Integer>`, `List<Double>`, `List<Long>`.
  2. Viết hàm `themSoNguyenMacDinh(List<? super Integer> dich)` thêm `{1, 2, 3}` vào được cả `List<Integer>`, `List<Number>`, và `List<Object>`.

### Bài B3: Hàng đợi & Ngăn xếp bằng `ArrayDeque` và `PriorityQueue`
- **Yêu cầu:**
  1. Dùng `ArrayDeque` làm **Stack (LIFO)** để kiểm tra một chuỗi ngoặc có hợp lệ hay không (ví dụ `"({[]})"` → hợp lệ, `"([)]"` → không hợp lệ).
  2. Dùng `PriorityQueue` mô phỏng hàng đợi khám bệnh theo mức độ khẩn cấp (`1` cao nhất → `5` thấp nhất).

### Bài B4: Tạo Generic Repository `KhoLuuTru<ID, T>`
- **Yêu cầu:** Xây dựng interface `KhoLuuTru<ID, T>` (`luu(ID id, T doiTuong)`, `timTheoId(ID id)`, `xoa(ID id)`, `layTatCa()`) và lớp cài đặt `KhoLuuTruBoNho<ID, T>` dùng `LinkedHashMap<ID, T>` bên trong. Thử dùng cùng lớp đó cho cả `SinhVien` và `SanPham`.

---

## Phần C — Nâng Cao (Tối thiểu 2/3)

### Bài C1: Tự xây dựng **LRU Cache** đơn giản bằng `LinkedHashMap`
- **Yêu cầu:** Tìm hiểu tham số `accessOrder = true` và phương thức `removeEldestEntry(...)` của `LinkedHashMap`.
  - Tạo lớp `BoNhoDemLRU<K, V>` có sức chứa cố định `sucChuaToiDa = 3`: khi thêm phần tử thứ 4, tự động loại bỏ phần tử ít được truy cập gần đây nhất (*Least Recently Used*).

### Bài C2: Nhóm dữ liệu đa cấp bằng `Map<String, List<T>>`
- **Yêu cầu:** Cho danh sách nhân viên gồm `(ma, ten, phongBan, luong)`.
  - Dùng `Map<String, List<NhanVien>>` kết hợp `computeIfAbsent(...)` để gom nhóm nhân viên theo từng `phongBan`.
  - Tìm phòng ban có tổng lương cao nhất và in ra nhân viên lương cao nhất của từng phòng ban.

### Bài C3: Mô phỏng bảng băm đơn giản (Mini HashMap)
- **Yêu cầu:** Tự cài đặt một lớp `BangBamDonGian<K, V>` chỉ dùng mảng các `LinkedList<Entry<K, V>>` (Separate Chaining) với các hàm `put(K, V)`, `get(K)`, `size()`.
  - Mục tiêu: hiểu tường tận `hashCode()`, `Math.floorMod`, đụng độ băm (*collision*) và `equals()`.
