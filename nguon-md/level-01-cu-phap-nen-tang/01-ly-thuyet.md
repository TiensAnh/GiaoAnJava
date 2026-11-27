# Level 1 — Cú Pháp Nền Tảng & Tư Duy Lập Trình (Java 21)

> **Mục tiêu cấp độ:** Thành thạo toàn bộ nền tảng lập trình cấu trúc trong Java 21 — biến, kiểu dữ liệu, toán tử, rẽ nhánh (gồm Switch Expressions), vòng lặp, tách hàm (`Method`), mảng (`Array`), và xử lý chuỗi (`String` / `StringBuilder`) — để sẵn sàng bước sang Lập trình Hướng đối tượng (OOP) ở Level 2.

---

## 1. Biến (Variables), Hằng Số & `var`

Java là ngôn ngữ **kiểu tĩnh chặt (*statically & strongly typed*)**: mọi biến đều phải có kiểu dữ liệu xác định trước khi dùng.

```java
int tuoi = 20;                 // Biến thông thường
final double PI = 3.14159;     // Hằng số (không thể gán lại giá trị)
var tenMonHoc = "Java Core";   // Java 10+: trình biên dịch tự suy luận là String
```

- **Quy ước đặt tên chuẩn Java:**
  - Biến và hàm: `camelCase` (ví dụ: `diemTrungBinh`, `tinhTong`).
  - Hằng số (`final`): `UPPER_SNAKE_CASE` (ví dụ: `SO_SINH_VIEN_TOI_DA`).
  - Class: `PascalCase` (ví dụ: `QuanLyDiem`).
- **Lưu ý về `var`:** Chỉ dùng cho biến cục bộ (*local variable*) có khởi tạo giá trị ngay lập tức. Không lạm dụng khi làm người đọc khó đoán kiểu dữ liệu.
- **Phạm vi biến (Scope):** Biến khai báo trong cặp ngoặc `{ ... }` nào thì chỉ tồn tại bên trong cặp ngoặc đó.

---

## 2. Kiểu Dữ Liệu: Primitive vs Reference

Java chia dữ liệu làm 2 nhóm lớn:

### 2.1. 8 Kiểu nguyên thủy (Primitive Types)
Lưu trực tiếp **giá trị** trong bộ nhớ, hiệu năng cao, không thể nhận `null`:

| Kiểu | Kích thước | Lưu trữ gì? | Ví dụ |
| :--- | :---: | :--- | :--- |
| `byte` | 8-bit | Số nguyên nhỏ (`-128` → `127`) | `byte b = 100;` |
| `short` | 16-bit | Số nguyên vừa (`-32,768` → `32,767`) | `short s = 30000;` |
| `int` | 32-bit | Số nguyên mặc định (~±2.1 tỷ) | `int n = 1_000_000;` |
| `long` | 64-bit | Số nguyên rất lớn (thêm hậu tố `L`) | `long id = 9_000_000_000L;` |
| `float` | 32-bit | Số thực độ chính xác đơn (thêm `f`) | `float f = 3.5f;` |
| `double` | 64-bit | Số thực mặc định độ chính xác kép | `double d = 9.75;` |
| `char` | 16-bit | 1 ký tự Unicode (đặt trong nháy đơn) | `char c = 'A';` |
| `boolean` | 1-bit* | Giá trị đúng/sai (`true` / `false`) | `boolean dat = true;` |

### 2.2. Kiểu tham chiếu (Reference Types)
Gồm `String`, Mảng (`int[]`), và mọi `class` / `interface`. Biến tham chiếu lưu **địa chỉ trỏ tới đối tượng** trên bộ nhớ Heap và có thể nhận giá trị `null`.

---

## 3. Ép Kiểu (Type Casting) & Bẫy Chia Nguyên

1. **Ép kiểu ngầm định (Widening — nhỏ → lớn):** An toàn, Java tự làm.
   `byte → short → int → long → float → double`
2. **Ép kiểu tường minh (Narrowing — lớn → nhỏ):** Có thể mất phần thập phân hoặc tràn số, phải tự ghi `(kiểu)`:
   ```java
   double diem = 8.75;
   int phanNguyen = (int) diem; // Kết quả: 8 (bị cắt bỏ .75, không làm tròn)
   ```
3. **Bẫy chia nguyên:** Hai số `int` chia nhau luôn ra `int`:
   ```java
   int a = 5;
   int b = 2;
   double sai = a / b;           // 2.0 (vì 5/2 = 2 trước rồi mới chuyển sang double)
   double dung = (double) a / b; // 2.5
   ```

---

## 4. Toán Tử (Operators)

- **Số học:** `+`, `-`, `*`, `/`, `%` (chia lấy dư).
- **Tăng/giảm:** `++i` (tăng trước rồi mới lấy giá trị) vs `i++` (lấy giá trị hiện tại rồi mới tăng).
- **So sánh:** `==`, `!=`, `>`, `<`, `>=`, `<=`.
- **Logic ngắn mạch (Short-circuit):**
  - `&&` (AND): Nếu vế trái `false`, Java **không chạy** vế phải.
  - `||` (OR): Nếu vế trái `true`, Java **không chạy** vế phải.
  - `!` (NOT): Phủ định.
- **Gán kết hợp:** `+=`, `-=`, `*=`, `/=`, `%=`.
- **Toán tử 3 ngôi (`dieuKien ? giaTriDung : giaTriSai`):** Cách viết gọn cho `if-else` đơn giản khi trả về 1 giá trị (ví dụ `int max = (a > b) ? a : b;`). Không lồng nhiều toán tử 3 ngôi vào nhau vì khó đọc.

---

## 5. Cấu Trúc Rẽ Nhánh (`if/else` & Switch Expressions)

### 5.1. `if / else if / else`
Dùng cho điều kiện khoảng giá trị hoặc biểu thức logic phức tạp:
```java
if (diem >= 8.0) {
    xepLoai = "Gioi";
} else if (diem >= 6.5) {
    xepLoai = "Kha";
} else {
    xepLoai = "Can co gang";
}
```

### 5.2. Switch Expressions (Chuẩn hiện đại Java 14 → 21)
Thay vì `switch` cổ điển dễ quên `break` gây trôi nhánh (*fall-through*), Java hiện đại dùng mũi tên `->` để **trả thẳng giá trị** về biến:

```java
String loaiNgay = switch (thu) {
    case 2, 3, 4, 5, 6 -> "Ngay lam viec";
    case 7, 8 -> "Cuoi tuan";
    default -> "Khong hop le";
};
```
Khi một nhánh cần nhiều dòng xử lý trước khi trả về giá trị, dùng khối `{ ... }` kết hợp từ khóa `yield`:
```java
int soNgay = switch (thang) {
    case 1, 3, 5, 7, 8, 10, 12 -> 31;
    case 4, 6, 9, 11 -> 30;
    case 2 -> {
        boolean laNamNhuan = (nam % 4 == 0 && nam % 100 != 0) || (nam % 400 == 0);
        yield laNamNhuan ? 29 : 28;
    }
    default -> -1;
};
```

---

## 6. Vòng Lặp (Loops)

- **`for`:** Dùng khi biết rõ số lần lặp hoặc cần chỉ số `i`.
- **`while`:** Kiểm tra điều kiện **trước** khi lặp (có thể chạy 0 lần).
- **`do-while`:** Chạy thân vòng lặp **ít nhất 1 lần** rồi mới kiểm tra điều kiện (rất hợp làm menu console).
- **`for-each`:** Duyệt nhanh từng phần tử của mảng/collection khi không cần sửa chỉ số `i`:
  ```java
  for (int giaTri : danhSachSo) {
      System.out.println(giaTri);
  }
  ```
- **`break`:** Thoát khỏi vòng lặp hiện tại ngay lập tức.
- **`continue`:** Bỏ qua phần còn lại của lượt lặp hiện tại, sang lượt tiếp theo.

---

## 7. Hàm (Methods) & Chia Nhỏ Bài Toán

Tách logic thành các hàm nhỏ giúp code dễ đọc, dễ tái sử dụng và dễ kiểm thử:

```java
public static double tinhTrungBinh(double[] mangDiem) {
    // ...
    return ketQua;
}
```

- **Kiểu trả về:** Nếu hàm không trả về giá trị thì dùng `void`.
- **Pass-by-value (Truyền tham trị):** Java **luôn** truyền bản sao của giá trị tham số.
  - Với kiểu nguyên thủy (`int`, `double`...): thay đổi trong hàm **không** ảnh hưởng biến gốc bên ngoài.
  - Với mảng (`int[]`): Java truyền bản sao của **địa chỉ tham chiếu**, nên thay đổi **phần tử bên trong mảng** (`arr[0] = 99`) sẽ ảnh hưởng ra bên ngoài.
- **Method Overloading (Nạp chồng hàm):** Nhiều hàm có thể **cùng tên** trong 1 class miễn là khác danh sách tham số (số lượng hoặc kiểu dữ liệu).

---

## 8. Mảng (Arrays)

Mảng là cấu trúc lưu trữ **cố định kích thước** các phần tử **cùng kiểu dữ liệu**, đánh chỉ số từ `0` đến `length - 1`.

```java
int[] diem = new int[5];            // Cấp phát 5 phần tử mặc định = 0
String[] monHoc = {"Toan", "Ly"};   // Khởi tạo trực tiếp
int[][] maTran = new int[3][4];     // Mảng 2 chiều (3 hàng, 4 cột)
```

Các tiện ích hay dùng trong `java.util.Arrays`:
- `Arrays.toString(arr)` — Chuyển mảng 1 chiều thành chuỗi để in đẹp.
- `Arrays.sort(arr)` — Sắp xếp tăng dần tại chỗ.
- `Arrays.copyOf(arr, newLength)` — Sao chép hoặc mở rộng kích thước mảng.
- `Arrays.equals(arr1, arr2)` — So sánh nội dung hai mảng (không dùng `==`).

---

## 9. Chuỗi (`String`), Text Blocks & `StringBuilder`

### 9.1. Tính bất biến (Immutability) & String Pool
- `String` trong Java là **bất biến**: mỗi lần nối chuỗi bằng `+` sẽ tạo ra đối tượng `String` mới.
- Chuỗi literal (ví dụ `"Java"`) được JVM lưu dùng chung trong **String Pool** để tiết kiệm bộ nhớ.
- **QUY TẮC VÀNG:** Luôn so sánh nội dung chuỗi bằng `.equals()` hoặc `.equalsIgnoreCase()`, **tuyệt đối không dùng `==`** (vì `==` chỉ so sánh địa chỉ tham chiếu).

### 9.2. Các hàm `String` & `Character` cần thuộc lòng
- **`String`:** `length()`, `charAt(i)`, `substring(start, end)`, `trim()` / `strip()`, `toLowerCase()`, `toUpperCase()`, `contains(...)`, `startsWith(...)`, `endsWith(...)`, `replace(...)`, `split(...)`, `isBlank()`.
- **`Character` (kiểm tra & đổi kiểu từng ký tự `char`):** `Character.isUpperCase(c)`, `Character.isLowerCase(c)`, `Character.isDigit(c)`, `Character.isWhitespace(c)`, `Character.toUpperCase(c)`, `Character.toLowerCase(c)`.
- **Đọc 1 ký tự từ `Scanner`:** `char kyTu = boDoc.nextLine().charAt(0);`.

### 9.3. Text Blocks (Java 15+)
Viết chuỗi nhiều dòng sạch sẽ bằng 3 dấu nháy kép `"""`:
```java
String menu = """
        === MENU ===
        1. Them moi
        2. Hien thi
        """;
```

### 9.4. `StringBuilder`
Khi cần nối chuỗi lặp đi lặp lại trong vòng lặp (hàng trăm/nghìn lần), dùng `StringBuilder` thay vì `+` để tránh tạo rác bộ nhớ và tăng tốc độ rõ rệt:
```java
StringBuilder boGhep = new StringBuilder();
boGhep.append("Xin chao ").append("Java 21");
String ketQua = boGhep.toString();
```

---

## 10. 4 Bẫy Kinh Điển Ở Level 1

1. **Bẫy `Scanner` trôi lệnh:** Sau khi gọi `nextInt()` / `nextDouble()`, phím Enter (`\n`) vẫn còn trong bộ đệm, khiến `nextLine()` ngay sau đó đọc phải chuỗi rỗng. **Cách khắc phục an toàn:** Đọc mọi thứ bằng `nextLine()` rồi chuyển đổi bằng `Integer.parseInt(...)` / `Double.parseDouble(...)`, hoặc gọi thêm 1 lệnh `boDoc.nextLine()` để xả bộ đệm.
2. **Dùng `==` để so sánh `String`:** Dễ đúng lúc test với literal nhưng sai khi so sánh với chuỗi nhập từ `Scanner`.
3. **Truy cập ngoài biên mảng (`ArrayIndexOutOfBoundsException`):** Mảng có `n` phần tử thì chỉ số hợp lệ chỉ từ `0` đến `n - 1`.
4. **Chia nguyên mất phần thập phân:** `9 / 2` cho kết quả `4`, không phải `4.5`.

---

## 11. Nguồn Tham Khảo Đã Đối Chiếu

- Oracle Dev.java — *Getting to Know the Language*: https://dev.java/learn/language-basics/
- Oracle Dev.java — *Numbers and Strings*: https://dev.java/learn/numbers-strings/
- Oracle JDK 21 — *Java Language Updates*: https://docs.oracle.com/en/java/javase/21/language/index.html
- Oracle JDK 21 API — `String`, `StringBuilder`, `Arrays`, `Math`: https://docs.oracle.com/en/java/javase/21/docs/api/index.html
- Baeldung — *Switch Expressions*, *Java Arrays*, *String vs StringBuilder*: https://www.baeldung.com/java-back-to-basics
