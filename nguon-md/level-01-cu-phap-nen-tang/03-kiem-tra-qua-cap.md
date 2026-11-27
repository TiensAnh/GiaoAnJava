# Level 1 — Cổng Kiểm Tra Qua Cấp (Mastery Gate)

> **Quy tắc mở khóa Level 2 (OOP):** Bạn chỉ chuyển sang Level 2 khi hoàn thành đủ bài tập tối thiểu ở [02-bai-tap.md](./02-bai-tap.md), đánh dấu đạt **100% Checklist** bên dưới và đạt **>= 80/100 điểm** ở Mini-project cuối cấp.

---

## 1. Checklist Kiến Thức Bắt Buộc (Phải Đạt 100%)

- [ ] Phân biệt được 8 kiểu nguyên thủy (Primitive) và kiểu tham chiếu (Reference).
- [ ] Biết khi nào xảy ra mất dữ liệu khi ép kiểu và cách tránh bẫy chia nguyên.
- [ ] Viết thành thạo `if/else` và **Switch Expressions (`->`, `yield`)** chuẩn Java 21.
- [ ] Chọn đúng loại vòng lặp (`for`, `while`, `do-while`, `for-each`) cho từng bài toán.
- [ ] Biết tách chương trình lớn thành nhiều hàm (`Method`) nhỏ, mỗi hàm làm 1 việc rõ ràng.
- [ ] Hiểu rõ Java truyền tham trị (*pass-by-value*) với biến nguyên thủy và với mảng.
- [ ] Thao tác thành thạo mảng 1 chiều, mảng 2 chiều và xử lý không bị vượt biên mảng.
- [ ] Giải thích được tại sao phải dùng `.equals()` thay vì `==` khi so sánh `String`, và khi nào phải dùng `StringBuilder`.
- [ ] Xử lý được lỗi trôi lệnh của `Scanner` khi nhập xen kẽ số và chuỗi.

---

## 2. Câu Hỏi Kiểm Tra Bẫy & Hiểu Bản Chất (6 Câu)

1. Kết quả của `double x = 7 / 2;` là bao nhiêu? Vì sao?
2. Đoạn code sau in ra `true` hay `false`? Giải thích:
   ```java
   String a = new String("Java");
   String b = new String("Java");
   System.out.println(a == b);
   System.out.println(a.equals(b));
   ```
3. Điểm khác biệt quan trọng nhất giữa `switch` cổ điển và **Switch Expressions (`->`)** là gì?
4. Nếu truyền một biến `int x = 10` vào hàm và bên trong hàm gán `x = 99`, giá trị `x` ngoài hàm `main` có đổi thành `99` không? Còn nếu truyền mảng `int[] arr = {10}` và gán `arr[0] = 99` thì sao?
5. Tại sao nối `String` bằng dấu `+` trong một vòng lặp 100.000 lần lại chậm hơn dùng `StringBuilder`?
6. Trong biểu thức `if (arr != null && arr.length > 0)`, nếu đổi thứ tự thành `if (arr.length > 0 && arr != null)` thì điều gì có thể xảy ra?

<details>
<summary>Xem đáp án đối chiếu</summary>

1. `3.0`. Vì `7` và `2` đều là `int` nên `7 / 2` thực hiện chia nguyên cho ra `3`, sau đó mới gán sang `double` thành `3.0`.
2. Dòng 1 in `false` (vì `new String` tạo 2 đối tượng khác địa chỉ trong Heap); dòng 2 in `true` (vì `.equals()` so sánh nội dung ký tự).
3. Switch Expressions dùng `->` nên không cần `break` (tránh lỗi fall-through) và trả trực tiếp giá trị về một biến.
4. Với `int x`, ngoài `main` vẫn là `10` (truyền bản sao giá trị). Với `int[] arr`, `arr[0]` ngoài `main` đổi thành `99` (vì bản sao địa chỉ tham chiếu vẫn trỏ tới cùng mảng trong Heap).
5. Vì `String` bất biến; mỗi lần `+` tạo ra đối tượng `String` mới và sao chép toàn bộ nội dung cũ, tốn bộ nhớ và CPU. `StringBuilder` sửa trực tiếp trên bộ đệm bên trong.
6. Nếu `arr` là `null`, gọi `arr.length` trước sẽ văng lỗi `NullPointerException`. Nhờ tính ngắn mạch (`&&`), kiểm tra `arr != null` trước sẽ an toàn.

</details>

---

## 3. Mini-Project Cuối Cấp Level 1: "Quản Lý Điểm Sinh Viên (Console)"

### Đề bài
Xây dựng ứng dụng `QuanLyDiemSinhVien.java` **chỉ sử dụng kiến thức Level 1** (mảng song song `String[] danhSachTen` và `double[] danhSachDiem` cùng biến đếm `soLuongHienTai`, tối đa 100 sinh viên — chưa dùng OOP/Class riêng hay `ArrayList`).

Chương trình chạy theo menu lặp (`do-while`) hiển thị bằng Text Blocks với 6 chức năng:
1. **Thêm sinh viên mới:**
   - Nhập họ tên → tự động chuẩn hóa tên (xóa khoảng trắng thừa, viết hoa đầu từ).
   - Nhập điểm (`0.0` → `10.0`) → nếu nhập ngoài khoảng hoặc không phải số thì yêu cầu nhập lại (hoặc báo lỗi rõ ràng, không cho lưu điểm sai).
   - Kiểm tra mảng đã đầy chưa trước khi thêm.
2. **Hiển thị danh sách sinh viên:**
   - In dạng bảng căn cột gọn gàng bằng `printf`: `STT | Ho va ten | Diem | Xep loai`.
   - Xếp loại dùng **Switch** hoặc hàm riêng (`>= 9.0` Xuat sac, `>= 8.0` Gioi, `>= 6.5` Kha, `>= 5.0` Trung binh, `< 5.0` Yeu).
   - Nếu danh sách rỗng thì thông báo rõ ràng.
3. **Tìm kiếm sinh viên theo tên:**
   - Nhập từ khóa, tìm tất cả sinh viên có tên chứa từ khóa đó (không phân biệt chữ hoa/thường).
4. **Sắp xếp danh sách theo điểm giảm dần:**
   - Tự viết thuật toán sắp xếp (nhớ hoán đổi **đồng thời** cả `danhSachDiem` và `danhSachTen` để không lệch tên và điểm!).
5. **Thống kê lớp học:**
   - In tổng số sinh viên, điểm trung bình cả lớp, sinh viên điểm cao nhất, sinh viên điểm thấp nhất, và đếm số lượng theo từng mức xếp loại.
6. **Thoát (`0`).**

---

## 4. Rubric Chấm Điểm Qua Cấp (Thang 100 Điểm)

| Tiêu chí | Điểm tối đa | Yêu cầu đạt điểm tối đa |
| :--- | :---: | :--- |
| **1. Đầy đủ 5 chức năng + Menu lặp** | 30 | Tất cả chức năng chạy đúng logic, menu không bị trôi `Scanner`, xử lý tốt trường hợp danh sách rỗng / đầy. |
| **2. Tổ chức tách hàm (`Method`)** | 20 | Mỗi chức năng được tách thành hàm riêng rõ ràng, hàm `main` gọn gàng dễ đọc (không nhồi hết code vào `main`). |
| **3. Xử lý Chuỗi & Mảng chuẩn xác** | 20 | Chuẩn hóa tên dùng `StringBuilder`, so sánh chuỗi bằng `.equals()`, sắp xếp đồng bộ tên và điểm không bị lệch. |
| **4. Clean Code & Comment (Java 21)** | 15 | Đặt tên biến/hàm tiếng Việt không dấu hoặc tiếng Anh nhất quán, dùng Switch Expressions / Text Blocks hợp lý, comment rõ ràng. |
| **5. Hoàn thành bài tập & Checklist** | 15 | Đạt tối thiểu 100% Phần A, 80% Phần B, 60% Phần C ở `02-bai-tap.md` và 100% Checklist. |
| **Tổng cộng** | **100** | **Đạt >= 80/100 → MỞ KHÓA LEVEL 2 (OOP)** |

### Tiêu chí loại trực tiếp (Chưa qua cấp nếu dính 1 trong các lỗi sau)
- Chương trình không biên dịch được.
- Bị lỗi lệch dữ liệu giữa tên và điểm sau khi sắp xếp.
- Dùng `==` để so sánh `String` trong chức năng tìm kiếm hoặc kiểm tra chuỗi.
- Crash `ArrayIndexOutOfBoundsException` khi danh sách rỗng hoặc khi thêm/duyệt phần tử.
