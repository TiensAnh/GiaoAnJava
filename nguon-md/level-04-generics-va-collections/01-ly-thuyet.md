# Level 4 — Generics & Java Collections Framework (Java 21)

> **Mục tiêu cấp độ:** Viết code tái sử dụng an toàn kiểu bằng **Generics**, làm chủ toàn bộ **Java Collections Framework** (`List`, `Set`, `Queue/Deque`, `Map`), hiểu cơ chế hoạt động bên trong của `HashMap`, chọn đúng cấu trúc dữ liệu theo độ phức tạp Big-O, thành thạo `Comparable`/`Comparator`, `Iterator` và **Sequenced Collections** mới trên Java 21.

---

## 1. Generics — Lập Trình Tổng Quát An Toàn Kiểu

Generics cho phép tham số hóa kiểu dữ liệu (ví dụ `List<String>`, `KhoLuuTru<T>`) để bắt lỗi sai kiểu **ngay lúc biên dịch** thay vì bị lỗi `ClassCastException` lúc chạy.

- **Generic Class, Generic Interface & Generic Method:**
  ```java
  public class HopChua<T> {
      private T giaTri;
      public T layGiaTri() { return giaTri; }
  }

  public interface KhoLuuTru<ID, T> {
      void luu(ID id, T doiTuong);
  }

  // Generic Method: khai báo <T> ngay trước kiểu trả về
  public static <T> void inPhanTuDau(List<T> ds) { ... }
  ```
- **Bounded Type Parameters:** Ràng buộc kiểu dữ liệu (ví dụ `<T extends Number>` chỉ nhận các lớp số).
- **Wildcards & Quy tắc PECS (*Producer Extends, Consumer Super*):**
  - `List<? extends Number>`: Dùng để **đọc ra** (Producer) các phần tử là `Number` hoặc lớp con của `Number`.
  - `List<? super Integer>`: Dùng để **thêm vào** (Consumer) các phần tử kiểu `Integer`.
  - `List<?>`: Chỉ đọc dạng `Object` khi không quan tâm kiểu cụ thể.
- **Type Erasure (Xóa kiểu lúc biên dịch):** Java giữ tương thích ngược bằng cách xóa thông tin `<T>` trong bytecode; vì vậy không thể viết `new T()` hay dùng kiểu nguyên thủy trực tiếp như `List<int>` (phải dùng `List<Integer>`).

---

## 2. Kiến Trúc Java Collections Framework

Collections chia làm 2 nhánh độc lập: `Collection<E>` (tập hợp đơn) và `Map<K, V>` (cặp khóa–giá trị).

| Interface | Lớp cài đặt phổ biến | Đặc điểm chính | Độ phức tạp tiêu biểu |
| :--- | :--- | :--- | :--- |
| **`List`** | `ArrayList` | Có thứ tự, cho phép trùng, truy cập theo chỉ số cực nhanh | `get(i)`: O(1), `add` cuối: O(1) trung bình |
| **`List`** | `LinkedList` | Danh sách liên kết đôi, thêm/xóa đầu-cuối nhanh, truy cập giữa chậm | `get(i)`: O(n), thêm/xóa đầu: O(1) |
| **`Set`** | `HashSet` | **Không trùng lặp**, không giữ thứ tự | `add`/`contains`: O(1) trung bình |
| **`Set`** | `LinkedHashSet` | Không trùng lặp + **giữ đúng thứ tự chèn** | `add`/`contains`: O(1) trung bình |
| **`Set`** | `TreeSet` | Không trùng lặp + **tự động sắp xếp** (cây Đỏ-Đen) | `add`/`contains`: O(log n) |
| **`Queue/Deque`** | `ArrayDeque` | Hàng đợi FIFO hoặc ngăn xếp LIFO hiệu năng cao (tốt hơn `Stack` cũ) | `offer`/`poll`/`push`/`pop`: O(1) |
| **`Queue`** | `PriorityQueue` | Hàng đợi ưu tiên (Heap), luôn lấy ra phần tử ưu tiên nhất | `offer`/`poll`: O(log n) |
| **`Map`** | `HashMap` | Ánh xạ Key → Value, Key duy nhất, không giữ thứ tự | `put`/`get`: O(1) trung bình |
| **`Map`** | `LinkedHashMap` | Giữ thứ tự chèn (hoặc thứ tự truy cập — dùng làm LRU Cache) | `put`/`get`: O(1) trung bình |
| **`Map`** | `TreeMap` | Tự động sắp xếp theo Key | `put`/`get`: O(log n) |

### 2.1. Các phương thức tiện ích cốt lõi của `Map`, `Deque` & `LinkedHashMap`
- **`Map` hiện đại (Java 8+):**
  - `map.getOrDefault(key, macDinh)`: Trả về giá trị của `key`, hoặc `macDinh` nếu chưa có.
  - `map.merge(key, giaTriMoi, (cu, moi) -> ...)`: Thêm mới hoặc gộp vào giá trị cũ (rất gọn khi đếm tần suất).
  - `map.computeIfAbsent(key, k -> new ArrayList<>())`: Nếu chưa có `key` thì tự tạo và gắn giá trị mới rồi trả về (rất gọn khi gom nhóm `Map<String, List<T>>`).
- **`LinkedHashMap` mở rộng:** Constructor `new LinkedHashMap<>(capacity, 0.75f, true)` bật chế độ `accessOrder = true` (sắp xếp theo thứ tự truy cập gần nhất), kết hợp ghi đè `removeEldestEntry(Map.Entry<K, V> eldest)` để tự động loại bỏ phần tử cũ nhất khi vượt sức chứa.
- **`ArrayDeque` & `PriorityQueue`:** Dùng `push`/`pop`/`peek` cho Stack (LIFO), `offer`/`poll`/`peek` cho Queue (FIFO / Priority). `PriorityQueue` có thể nhận `Comparator` ở constructor để định nghĩa tiêu chí ưu tiên.

---

## 3. Cơ Chế Bên Trong `HashMap` (Câu Hỏi Phỏng Vấn Kinh Điển)

1. `HashMap` lưu dữ liệu trong một mảng các **Bucket** (mặc định 16 bucket, hệ số tải `loadFactor = 0.75`).
2. Khi gọi `map.put(key, value)`:
   - Gọi `key.hashCode()` và tính chỉ số bucket.
   - Nếu bucket trống → đặt node mới vào đó.
   - Nếu bucket đã có phần tử (**Hash Collision** — đụng độ băm) → duyệt các phần tử trong bucket và so sánh bằng `key.equals(...)`: trùng thì ghi đè value, không trùng thì nối thêm vào danh sách.
   - Từ Java 8+, nếu một bucket vượt quá **8 phần tử** (và bảng đủ lớn >= 64), Java tự chuyển danh sách liên kết thành **Cây Đỏ-Đen (Red-Black Tree)** để giảm độ phức tạp tìm kiếm từ O(n) xuống O(log n).
3. **Quy tắc bắt buộc:** Key của `HashMap` nên là đối tượng **bất biến (immutable)** (như `String`, `Integer`, `Record`) và phải ghi đè chuẩn `equals()` + `hashCode()`.

---

## 4. `Comparable` vs `Comparator`

- **`Comparable<T>` (`compareTo`):** Định nghĩa **thứ tự sắp xếp tự nhiên mặc định** ngay bên trong class (ví dụ `SinhVien` mặc định sắp theo `maSv`).
- **`Comparator<T>` (`compare`):** Định nghĩa **nhiều tiêu chí sắp xếp linh hoạt bên ngoài** mà không cần sửa class gốc:
  ```java
  danhSach.sort(Comparator.comparingDouble(SanPham::layGia).reversed()
                          .thenComparing(SanPham::layTen));
  ```

---

## 5. `Iterator` & Lỗi `ConcurrentModificationException`

- Khi đang duyệt một `List`/`Set` bằng vòng lặp `for-each`, nếu bạn gọi trực tiếp `list.remove(x)` sẽ văng **`ConcurrentModificationException`**.
- **2 Cách xóa an toàn:**
  1. Dùng `Iterator` và gọi `iterator.remove()`.
  2. Dùng `list.removeIf(x -> dieuKien)` (gọn và chuẩn từ Java 8+).

---

## 6. Sequenced Collections (Tính Năng Mới Java 21 — JEP 431)

Java 21 bổ sung các interface `SequencedCollection`, `SequencedSet`, `SequencedMap` thống nhất cách truy cập phần tử đầu/cuối và đảo ngược cho `ArrayList`, `LinkedHashSet`, `LinkedHashMap`, `TreeSet`...:
- `list.getFirst()`, `list.getLast()`, `list.addFirst(x)`, `list.removeLast()`
- `list.reversed()` — trả về view đảo ngược mà không cần sao chép toàn bộ mảng.

---

## 7. Nguồn Tham Khảo Đã Đối Chiếu

- Oracle Dev.java — *Generics*: https://dev.java/learn/generics/
- Oracle Dev.java — *The Collections Framework*: https://dev.java/learn/api/collections-framework/
- OpenJDK JEP 431 — *Sequenced Collections (Java 21)*: https://openjdk.org/jeps/431
- Baeldung — *How a HashMap Works in Java*: https://www.baeldung.com/java-hashmap
