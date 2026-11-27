# Level 1 — Hệ Thống Bài Tập (Cơ Bản → Nâng Cao)

> **Quy tắc làm bài:**
> - File bài tập này tách hoàn toàn khỏi code mẫu. Hãy tự tạo thư mục `bai-lam/level-01/` để tự code và chạy thử từng bài.
> - Yêu cầu đạt tối thiểu để mở cổng qua cấp: **100% Phần A (6/6)**, **80% Phần B (tối thiểu 4/5)**, **60% Phần C (tối thiểu 3/4)**.
> - Chỉ tham khảo [code-mau](./code-mau/) sau khi đã tự viết và chạy thử.

---

## Phần A — Cơ Bản (Bắt buộc 6/6)

### Bài A1: Chuyển đổi nhiệt độ & Ép kiểu
- **Yêu cầu:** Nhập vào nhiệt độ độ C (`double`), tính và in ra độ F theo công thức `F = C * 9.0 / 5.0 + 32` (làm tròn 2 chữ số thập phân bằng `printf`). Đồng thời in ra phần nguyên của độ F bằng ép kiểu tường minh.
- **Mục tiêu rèn luyện:** Kiểu `double`, ép kiểu, tránh bẫy chia nguyên `9 / 5`.

### Bài A2: Kiểm tra năm nhuận & Xếp loại học lực
- **Yêu cầu:**
  1. Nhập một năm dương lịch, kiểm tra có phải năm nhuận hay không (chia hết cho 400, hoặc chia hết cho 4 và không chia hết cho 100).
  2. Nhập điểm trung bình (`0.0` → `10.0`). Nếu ngoài khoảng hợp lệ thì báo lỗi; nếu hợp lệ thì xếp loại: `>= 9.0` Xuất sắc, `>= 8.0` Giỏi, `>= 6.5` Khá, `>= 5.0` Trung bình, `< 5.0` Yếu.

### Bài A3: Máy tính 4 phép tính bằng Switch Expressions
- **Yêu cầu:** Nhập 2 số thực `a`, `b` và 1 ký tự phép toán (`+`, `-`, `*`, `/`). Dùng **Switch Expressions (`->`)** của Java 21 để tính kết quả. Xử lý riêng trường hợp chia cho `0`.

### Bài A4: Vòng lặp — Bảng cửu chương & Tổng chữ số
- **Yêu cầu:**
  1. Nhập số nguyên `n` (`1..9`), in ra bảng cửu chương của `n`.
  2. Nhập một số nguyên dương `k`, dùng vòng lặp `while` tính tổng các chữ số của `k` (ví dụ `1234` → `10`).

### Bài A5: Tách hàm (`Method`) cơ bản
- **Yêu cầu:** Viết chương trình có tối thiểu 3 hàm tách biệt ngoài `main`:
  - `laSoNguyenTo(int n)` trả về `boolean`.
  - `timSoLonNhat(int a, int b, int c)` trả về `int`.
  - `inCacSoNguyenTo(int gioiHan)` in tất cả số nguyên tố từ `2` đến `gioiHan`.

### Bài A6: Thao tác mảng 1 chiều cơ bản
- **Yêu cầu:** Nhập số lượng phần tử `n` và nhập `n` số nguyên vào mảng. Viết các hàm riêng để tính và in:
  - Tổng và trung bình cộng (dạng `double`).
  - Giá trị lớn nhất, nhỏ nhất và vị trí (index) của chúng.
  - Đếm có bao nhiêu số chẵn và bao nhiêu số lẻ.

---

## Phần B — Trung Bình (Tối thiểu 4/5)

### Bài B1: Chuẩn hóa họ và tên bằng `StringBuilder`
- **Yêu cầu:** Nhập một chuỗi họ tên lộn xộn, ví dụ: `"   nGuYeN    vAn   aN  "`.
- Viết hàm `chuanHoaHoTen(String chuoiGoc)` trả về `"Nguyen Van An"` (xóa khoảng trắng thừa đầu/cuối và giữa các từ, viết hoa chữ cái đầu mỗi từ, các chữ còn lại viết thường).
- **Ràng buộc:** Dùng `StringBuilder` để ghép kết quả.

### Bài B2: Kiểm tra chuỗi đối xứng (Palindrome)
- **Yêu cầu:** Viết hàm `laChuoiDoiXung(String chuoi)` kiểm tra chuỗi đọc xuôi hay ngược đều giống nhau, **bỏ qua khoảng trắng và không phân biệt hoa/thường**.
- **Ví dụ:** `"Madam"` → `true`, `"nurses run"` → `true`, `"Java"` → `false`.

### Bài B3: Thống kê tần suất & Lọc trùng trên mảng 1 chiều
- **Yêu cầu:** Cho một mảng số nguyên (ví dụ `{4, 2, 4, 5, 2, 4, 1}`).
  1. In ra số lần xuất hiện của từng giá trị khác nhau (mỗi giá trị chỉ in 1 lần).
  2. Tạo ra một mảng mới chỉ chứa các phần tử duy nhất (giữ nguyên thứ tự xuất hiện đầu tiên).
- **Ràng buộc:** Chỉ dùng mảng cơ bản của Level 1 (chưa dùng `HashMap` hay `HashSet`).

### Bài B4: Mảng 2 chiều — Ma trận vuông
- **Yêu cầu:** Nhập ma trận vuông kích thước `n x n`:
  1. In ma trận dạng bảng thẳng cột.
  2. Tính tổng các phần tử trên đường chéo chính và đường chéo phụ.
  3. Tạo và in ma trận chuyển vị (đổi hàng thành cột).

### Bài B5: Menu lặp an toàn không bị trôi `Scanner`
- **Yêu cầu:** Xây dựng chương trình có menu lặp `do-while` hiển thị bằng **Text Blocks (`"""`)** gồm 3 chức năng bất kỳ (tái sử dụng từ Phần A) và phím `0` để thoát.
- **Yêu cầu kỹ thuật:** Nhập số rồi nhập chuỗi liên tiếp không được bị trôi lệnh `Scanner`, và nếu người dùng nhập lựa chọn ngoài menu thì in thông báo rõ ràng rồi quay lại menu.

---

## Phần C — Nâng Cao (Tối thiểu 3/4)

### Bài C1: Tự cài đặt Sắp xếp & Tìm kiếm nhị phân (Binary Search)
- **Yêu cầu:** Không sử dụng `Arrays.sort()` và `Arrays.binarySearch()`.
  1. Viết hàm `sapXepTangDan(int[] mang)` bằng thuật toán Bubble Sort hoặc Selection Sort.
  2. Viết hàm `timKiemNhiPhan(int[] mangDaSapXep, int giaTriCanTim)` trả về chỉ số tìm thấy hoặc `-1` nếu không có.
  3. Kiểm chứng bằng cách in mảng trước/sau sắp xếp và thử tìm cả phần tử có tồn tại lẫn không tồn tại.

### Bài C2: Nén chuỗi Run-Length Encoding
- **Yêu cầu:** Viết hàm `nenChuoi(String chuoi)` nén các ký tự giống nhau đứng liên tiếp thành `<ký tự><số lần>`:
  - `"aaabbc"` → `"a3b2c1"` (bằng độ dài gốc → trả về `"aaabbc"`).
  - `"aaaaabbbcc"` → `"a5b3c2"` (ngắn hơn gốc → trả về `"a5b3c2"`).
  - Chuỗi rỗng hoặc dài 1 ký tự → trả về nguyên gốc.
- **Ràng buộc:** Bắt buộc dùng `StringBuilder`.

### Bài C3: Bộ kiểm tra độ mạnh mật khẩu
- **Yêu cầu:** Viết hàm phân tích mật khẩu đầu vào theo 5 tiêu chí:
  1. Độ dài tối thiểu 8 ký tự.
  2. Có ít nhất 1 chữ cái viết hoa (`A-Z`).
  3. Có ít nhất 1 chữ cái viết thường (`a-z`).
  4. Có ít nhất 1 chữ số (`0-9`).
  5. Có ít nhất 1 ký tự đặc biệt (ví dụ `!@#$%^&*()-_=+`) và **không chứa khoảng trắng**.
- In ra danh sách chi tiết các tiêu chí còn thiếu và đánh giá mức độ: `Yeu` (<= 2 tiêu chí), `Trung binh` (3–4 tiêu chí), `Manh` (đủ 5 tiêu chí và không có khoảng trắng).

### Bài C4: Dãy con liên tiếp có tổng lớn nhất (Thuật toán Kadane)
- **Yêu cầu:** Cho mảng số nguyên gồm cả số âm và số dương, ví dụ `{-2, 1, -3, 4, -1, 2, 1, -5, 4}`.
- Viết hàm tìm **tổng lớn nhất** của một dãy con liên tiếp (ví dụ trên là `6`, từ dãy `{4, -1, 2, 1}`) và in ra cả vị trí bắt đầu (`startIndex`) lẫn vị trí kết thúc (`endIndex`) của dãy con đó.
- **Gợi ý:** Xử lý luôn trường hợp biên khi **tất cả** phần tử trong mảng đều là số âm.
