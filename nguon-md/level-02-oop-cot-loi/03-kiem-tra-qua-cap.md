# Level 2 — Cổng Kiểm Tra Qua Cấp (Mastery Gate)

> **Quy tắc mở khóa Level 3:** Hoàn thành đủ bài tập tối thiểu ở `02-bai-tap.md`, đạt **100% Checklist** bên dưới và đạt **>= 80/100 điểm** ở Mini-project cuối cấp.

---

## 1. Checklist Kiến Thức Bắt Buộc (Phải Đạt 100%)

- [ ] Thiết kế được Class chuẩn đóng gói (`private` fields + hành vi có kiểm soát dữ liệu).
- [ ] Hiểu rõ vai trò của `Constructor`, `this`, `super`, và thứ tự gọi constructor khi kế thừa.
- [ ] Phân biệt được 4 mức Access Modifiers (`private`, default, `protected`, `public`).
- [ ] Phân biệt được **Overloading** (nạp chồng) và **Overriding** (ghi đè), luôn dùng `@Override`.
- [ ] Giải thích và minh họa được **Đa hình lúc chạy (Runtime Polymorphism)**.
- [ ] Biết khi nào nên chọn `abstract class` và khi nào nên chọn `interface`.
- [ ] Biết khi nào nên dùng **Composition (Has-a)** thay vì **Inheritance (Is-a)**.
- [ ] Biết sử dụng `static`, `final`, `Enum` và `Record` (Java 21) đúng ngữ cảnh.

---

## 2. Câu Hỏi Kiểm Tra Hiểu Bản Chất & Mental Tracing (5 Câu)

1. Tại sao Java không cho phép một `class` kế thừa nhiều `class` cùng lúc, nhưng lại cho `implements` nhiều `interface`?
2. Đoạn code sau in ra gì? (Tự đoán trước khi chạy):
   ```java
   class Cha {
       void chao() { System.out.println("Cha"); }
   }
   class Con extends Cha {
       @Override
       void chao() { System.out.println("Con"); }
   }
   // Trong main:
   Cha doiTuong = new Con();
   doiTuong.chao();
   ```
3. Vì sao không nên viết `setSoDu(double soDuMoi)` cho class `TaiKhoanNganHang`?
4. `Record` trong Java 21 phù hợp cho loại class nào, và **không** phù hợp khi nào?
5. Trong một hàm `static`, vì sao không thể dùng từ khóa `this`?

<details>
<summary>Xem đáp án đối chiếu</summary>

1. Để tránh **Diamond Problem** (xung đột khi 2 lớp cha có cùng thuộc tính/trạng thái và phương thức). `Interface` không lưu trạng thái thực thể, và nếu 2 interface trùng `default` method thì lớp con bắt buộc phải tự ghi đè rõ ràng.
2. In ra **`Con`** nhờ cơ chế đa hình lúc chạy (Runtime Polymorphism — JVM gọi hàm theo kiểu đối tượng thực tế `new Con()`).
3. Vì phá vỡ quy tắc nghiệp vụ và đóng gói: bất kỳ đâu cũng có thể gán số dư âm hoặc cộng tiền không qua kiểm tra/ghi nhận giao dịch.
4. Phù hợp làm đối tượng chứa dữ liệu **bất biến (immutable)** như DTO, tọa độ, kết quả tính toán. Không phù hợp cho đối tượng cần thay đổi trạng thái liên tục hoặc cần kế thừa một lớp cha khác (`record` ngầm là `final`).
5. Vì hàm `static` thuộc về Class và có thể chạy mà không cần tạo đối tượng nào, nên không có đối tượng hiện tại để `this` trỏ tới.

</details>

---

## 3. Mini-Project Cuối Cấp Level 2: "Hệ Thống Quản Lý Thư Viện (Chuẩn OOP)"

### Đề bài
Xây dựng ứng dụng console quản lý thư viện với thiết kế tách rõ các Class/Interface/Enum/Record (chỉ dùng mảng cơ bản cho danh sách, chưa cần `ArrayList`):

1. **Mô hình dữ liệu OOP:**
   - `enum TrangThaiTaiLieu { CO_SAN, DANG_MUON }`
   - `abstract class TaiLieu` (`maTaiLieu`, `tieuDe`, `namXuatBan`, `trangThai`, phương thức trừu tượng `tinhPhiPhatTreHan(int soNgayTre)` và `layThongTinChiTiet()`).
   - Ít nhất 2 lớp con: `Sach` (thêm `tacGia`, `soTrang`, phạt 5.000đ/ngày) và `TapChi` (thêm `soPhatHanh`, phạt 3.000đ/ngày).
   - `interface CoTheMuonTra` (`boolean muon()`, `boolean tra()`).
   - `record PhieuMuon(String maTaiLieu, String tenNguoiMuon, int soNgayMuon)`.
2. **Lớp quản lý `ThuVien` (không dùng biến `static` cho dữ liệu):**
   - Thêm tài liệu (`Sach` hoặc `TapChi`) vào kho `TaiLieu[]`.
   - Hiển thị danh sách toàn bộ tài liệu (dùng đa hình `layThongTinChiTiet()`).
   - Tìm kiếm tài liệu theo tiêu đề hoặc mã.
   - Mượn tài liệu (đổi trạng thái sang `DANG_MUON`, lưu `PhieuMuon`) & Trả tài liệu (đổi về `CO_SAN`, tính phí phạt nếu quá hạn bằng đa hình `tinhPhiPhatTreHan`).
3. **Lớp `Main`:** Chỉ làm nhiệm vụ hiển thị menu và gọi các phương thức của đối tượng `ThuVien`.

---

## 4. Rubric Chấm Điểm Qua Cấp (Thang 100 Điểm)

| Tiêu chí | Điểm tối đa | Yêu cầu đạt điểm tối đa |
| :--- | :---: | :--- |
| **1. Thiết kế 4 trụ cột OOP chuẩn** | 30 | Đóng gói `private` chuẩn, kế thừa hợp lý, dùng `abstract class` + `interface` + đa hình rõ ràng. |
| **2. Áp dụng `Enum` & `Record` (Java 21)** | 15 | Dùng đúng `Enum` cho trạng thái và `Record` cho dữ liệu bất biến (`PhieuMuon`). |
| **3. Đầy đủ chức năng nghiệp vụ thư viện** | 25 | Thêm, xem, tìm, mượn, trả, tính phạt hoạt động đúng; không cho mượn tài liệu đang `DANG_MUON`. |
| **4. Tách trách nhiệm & Clean Code** | 15 | `Main` gọn gàng; không lạm dụng `static`; comment rõ ràng từng class/method. |
| **5. Hoàn thành bài tập & Checklist** | 15 | Đạt tối thiểu 100% Phần A, 80% Phần B, 60% Phần C ở `02-bai-tap.md` và 100% Checklist. |
| **Tổng cộng** | **100** | **Đạt >= 80/100 → MỞ KHÓA LEVEL 3** |

### Tiêu chí loại trực tiếp
- Nhồi toàn bộ logic và dữ liệu vào 1 file duy nhất bằng biến/hàm `static`.
- Để thuộc tính `public` trực tiếp thay vì đóng gói `private`.
- Dùng `if (tl instanceof Sach) ... else if ...` để tính phí phạt thay vì dùng đa hình `@Override`.
