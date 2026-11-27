# Level 5 — Hệ Thống Bài Tập (Cơ Bản → Nâng Cao)

> **Quy tắc làm bài:**
> - Làm lần lượt từ **Phần A → Phần B → Phần C**.
> - Yêu cầu tối thiểu để mở cổng qua cấp: **100% Phần A (5/5)**, **80% Phần B (tối thiểu 3/4)**, **60% Phần C (tối thiểu 2/3)**.
> - Chỉ tham khảo [code-mau](../../level-05-functional-va-java-hien-dai/code-mau/) sau khi đã tự làm.

---

## Phần A — Cơ Bản (Bắt buộc 5/5)

### Bài A1: Thực hành 4 Functional Interface chuẩn
- **Yêu cầu:** Viết chương trình sử dụng đủ 4 loại:
  - `Predicate<Integer>` kiểm tra số chẵn dương.
  - `Function<String, Integer>` trả về độ dài chuỗi sau khi `trim()`.
  - `Consumer<String>` in chuỗi kèm tiền tố `"[LOG] "`.
  - `Supplier<String>` trả về mã ngẫu nhiên dạng `"ID-" + số`.

### Bài A2: Lọc, Biến đổi và Sắp xếp bằng Stream API
- **Yêu cầu:** Cho `List<String>` tên sinh viên. Dùng Stream API (không dùng vòng `for`) để:
  1. Lọc các tên có độ dài >= 5 ký tự.
  2. Chuyển sang chữ hoa bằng Method Reference (`String::toUpperCase`).
  3. Sắp xếp A → Z, loại bỏ trùng lặp và thu về `List<String>` bằng `.toList()`.

### Bài A3: Tìm kiếm an toàn với `Optional<T>`
- **Yêu cầu:** Viết hàm `Optional<SanPham> timTheoMa(List<SanPham> ds, String ma)` trả về `Optional`.
  - Gọi thử với mã tồn tại và mã không tồn tại, dùng `ifPresentOrElse`, `orElseGet` và `orElseThrow`.

### Bài A4: `reduce()` và `Collectors.joining()`
- **Yêu cầu:** Cho `List<Double>` danh sách điểm số.
  1. Dùng `reduce` tính tổng điểm.
  2. Dùng `map` + `Collectors.joining(" | ")` để ghép các điểm đạt (`>= 5.0`) thành một chuỗi báo cáo duy nhất.

### Bài A5: Sealed Interface + Pattern Matching for `switch` (Java 21)
- **Yêu cầu:** Tạo `sealed interface HinhHoc permits HinhTron, HinhChuNhat` với 2 `record` tương ứng.
  - Viết hàm `tinhDienTich(HinhHoc hinh)` dùng **Pattern Matching for `switch` + Record Patterns** để bóc thẳng bán kính / chiều dài, chiều rộng ngay trong nhánh `case`.

---

## Phần B — Trung Bình (Tối thiểu 3/4)

### Bài B1: Phân biệt `orElse()` vs `orElseGet()` (Thí nghiệm thực tế)
- **Yêu cầu:** Viết một hàm `taoGiaTriMacDinh()` có in ra dòng `"Dang chay ham tao mac dinh..."`.
  - Tạo một `Optional` **đã có giá trị**, lần lượt gọi `.orElse(taoGiaTriMacDinh())` và `.orElseGet(() -> taoGiaTriMacDinh())`. Quan sát sự khác biệt trên console và ghi giải thích.

### Bài B2: Làm phẳng dữ liệu lồng nhau bằng `flatMap`
- **Yêu cầu:** Cho `List<DonHang>`, trong đó mỗi `DonHang` chứa `List<String> danhSachSanPham`.
  - Dùng `flatMap` để lấy ra danh sách **tất cả tên sản phẩm duy nhất** đã từng được bán trong toàn bộ các đơn hàng, sắp xếp theo bảng chữ cái.

### Bài B3: Gom nhóm & Thống kê với `Collectors.groupingBy` và `partitioningBy`
- **Yêu cầu:** Cho `List<NhanVien>(ma, ten, phongBan, luong)`:
  1. Dùng `groupingBy` gom nhân viên theo `phongBan`.
  2. Dùng `groupingBy` kết hợp `Collectors.averagingDouble(...)` tính lương trung bình từng phòng ban.
  3. Dùng `partitioningBy` chia toàn bộ công ty thành 2 nhóm: lương `>= 20_000_000` và `< 20_000_000`.

### Bài B4: Guarded Patterns (`when`) trong `switch` Java 21
- **Yêu cầu:** Tạo `sealed interface ThongBao permits Email, Sms, DayThongBao`.
  - Dùng `switch` kèm từ khóa `when` để xử lý ưu tiên riêng các Email khẩn cấp, SMS vượt quá 160 ký tự, và thông báo thường.

---

## Phần C — Nâng Cao (Tối thiểu 2/3)

### Bài C1: Truy vấn phân tích dữ liệu đa bước không dùng vòng lặp
- **Yêu cầu:** Cho danh sách 15+ giao dịch `(maGd, khachHang, danhMuc, soTien, trangThai)`.
  - Dùng Stream API để tìm **Top 3 khách hàng** có tổng chi tiêu cao nhất (chỉ tính các giao dịch có trạng thái `THANH_CONG`), sắp xếp giảm dần theo tổng chi tiêu.

### Bài C2: Xử lý chuỗi `Optional` nhiều tầng (`flatMap` trên `Optional`)
- **Yêu cầu:** Mô hình `CongTy` → có `Optional<PhongBan>` → có `Optional<TruongPhong>` → có `Optional<String> email`.
  - Viết hàm lấy email trưởng phòng chỉ bằng 1 chuỗi `flatMap` + `orElse("Chua co email")`, **không dùng một câu lệnh `if (x != null)` nào**.

### Bài C3: Tự xây dựng bộ lọc động kết hợp nhiều `Predicate`
- **Yêu cầu:** Cho danh sách `SanPham`. Cho phép người dùng bật/tắt tùy ý các tiêu chí lọc (theo danh mục, khoảng giá min–max, còn hàng > 0).
  - Ghép động các tiêu chí bằng `Predicate.and(...)` (khởi đầu từ `p -> true`) rồi truyền vào 1 dòng `.stream().filter(boLocTongHop).toList()`.
