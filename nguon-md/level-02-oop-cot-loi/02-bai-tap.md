# Level 2 — Hệ Thống Bài Tập (Cơ Bản → Nâng Cao)

> **Quy tắc làm bài:**
> - Làm lần lượt từ **Phần A → Phần B → Phần C**.
> - Yêu cầu tối thiểu để mở cổng qua cấp: **100% Phần A (5/5)**, **80% Phần B (tối thiểu 4/5)**, **60% Phần C (tối thiểu 2/3)**.
> - Không dùng `static` cho dữ liệu nghiệp vụ của từng đối tượng. Chỉ xem [code-mau](../../level-02-oop-cot-loi/code-mau/) sau khi đã tự giải.

---

## Phần A — Cơ Bản (Bắt buộc 5/5)

### Bài A1: Thiết kế Class `HinhChuNhat` với Encapsulation
- **Yêu cầu:** Tạo class `HinhChuNhat` có 2 thuộc tính `private` là `chieuDai` và `chieuRong`.
  - Constructor kiểm tra nếu `<= 0` thì gán giá trị mặc định là `1.0`.
  - Viết getter/setter có kiểm tra hợp lệ, và 2 phương thức `tinhChuVi()`, `tinhDienTich()`.

### Bài A2: Tài khoản ngân hàng an toàn (`TaiKhoanNganHang`)
- **Yêu cầu:** Thuộc tính `private` gồm `soTaiKhoan`, `chuTaiKhoan`, `soDu`.
  - **Không** tạo hàm `setSoDu`.
  - Chỉ cho phép thay đổi `soDu` thông qua `napTien(double soTien)` (yêu cầu `> 0`) và `rutTien(double soTien)` (yêu cầu `> 0` và `<= soDu`, trả về `boolean` báo thành công/thất bại).

### Bài A3: Constructor Overloading & `static` đếm đối tượng
- **Yêu cầu:** Tạo class `SanPham` có `maSp`, `tenSp`, `giaBan`, `tonKho`.
  - Viết 2 constructor (1 nhận đủ 4 tham số, 1 chỉ nhận 3 tham số và gọi chéo bằng `this(...)` với `tonKho = 0`).
  - Dùng 1 biến `private static int tongSoSanPham` tăng lên mỗi khi tạo đối tượng mới và hàm `static layTongSoSanPham()`.

### Bài A4: Kế thừa cơ bản — `DongVat`, `Cho`, `Meo`
- **Yêu cầu:** Tạo lớp cha `DongVat` có thuộc tính `ten` và phương thức `phatTiengKeu()`.
  - Tạo 2 lớp con `Cho` và `Meo` kế thừa `DongVat`, dùng `@Override` ghi đè `phatTiengKeu()`.
  - Trong `main`, tạo mảng `DongVat[]` chứa cả `Cho` và `Meo`, duyệt vòng lặp gọi `phatTiengKeu()` để quan sát **đa hình lúc chạy (Runtime Polymorphism)**.

### Bài A5: Làm quen `Enum` và `Record` (Java 21)
- **Yêu cầu:**
  1. Tạo `enum CapDoUuTien { THAP, TRUNG_BINH, CAO }` có thêm thuộc tính `tenHienThi` tiếng Việt.
  2. Tạo `record CongViec(String tieuDe, CapDoUuTien uuTien)` và in danh sách công việc bằng `toString()` tự sinh của `record`.

---

## Phần B — Trung Bình (Tối thiểu 4/5)

### Bài B1: Hệ thống tính lương nhân viên (`abstract class`)
- **Yêu cầu:** Tạo lớp trừu tượng `NhanVien` (`maNv`, `hoTen`, hàm trừu tượng `tinhLuong()`).
  - Lớp con `NhanVienFullTime`: có `luongCoBan`, `tienThuong`.
  - Lớp con `NhanVienPartTime`: có `soGioLam`, `luongMoiGio`.
  - Trong `main`, lưu hỗn hợp hai loại nhân viên vào mảng `NhanVien[]`, tính tổng quỹ lương toàn công ty mà không cần dùng `if/else` kiểm tra loại nhân viên.

### Bài B2: Hệ thống thanh toán đa cổng (`interface`)
- **Yêu cầu:** Tạo interface `PhuongThucThanhToan` với phương thức `boolean thanhToan(double soTien)` và `String layTenPhuongThuc()`.
  - Tạo 3 lớp cài đặt: `ThanhToanTienMat`, `ThanhToanTheNganHang` (có hạn mức), `ThanhToanViDienTu` (có số dư ví).
  - Viết lớp `DichVuThanhToan` chỉ phụ thuộc vào interface `PhuongThucThanhToan` để xử lý thanh toán.

### Bài B3: Đa kế thừa hành vi bằng nhiều `interface`
- **Yêu cầu:** Tạo 2 interface `CoTheBay` (`bay()`) và `CoTheBoi` (`boi()`).
  - Tạo lớp `Vit` cài đặt cả 2 interface, lớp `Ca` chỉ cài `CoTheBoi`, lớp `MayBay` chỉ cài `CoTheBay`.
  - Bổ sung 1 `default` method mô tả chung trong mỗi interface.

### Bài B4: Áp dụng Composition thay cho Inheritance
- **Yêu cầu:** Xây dựng mô hình `HoaDon` gồm:
  - `KhachHang` (class hoặc record: mã, tên, số điện thoại).
  - Mảng `ChiTietHoaDon[]` (mỗi dòng gồm `SanPham` và `soLuong`).
  - Phương thức `tinhTongTien()` và `inHoaDon()` trên `HoaDon`.

### Bài B5: Nâng cấp bài Quản lý điểm Level 1 sang OOP
- **Yêu cầu:** Refactor (viết lại) bài **Quản lý điểm sinh viên** của Level 1:
  - Thay mảng song song `String[]` + `double[]` bằng một class `SinhVien` (gồm `maSv`, `hoTen`, `diem`, hàm `layXepLoai()`).
  - Dùng duy nhất 1 mảng `SinhVien[]` trong lớp `QuanLySinhVien`. Quan sát việc sắp xếp trở nên gọn và không bao giờ lệch dữ liệu như thế nào.

---

## Phần C — Nâng Cao (Tối thiểu 2/3)

### Bài C1: Hệ thống hình học đa hình + `final` & `Record`
- **Yêu cầu:** Thiết kế `interface HinhHoc` (`tinhDienTich()`, `tinhChuVi()`) và các lớp `HinhTron`, `HinhChuNhat`, `HinhTamGiac` (kiểm tra bất đẳng thức tam giác khi khởi tạo).
  - Lưu tất cả vào `HinhHoc[]`, viết hàm tìm hình có diện tích lớn nhất và tính tổng chu vi.
  - Đảm bảo mọi hình đều là **bất biến (immutable)** sau khi khởi tạo.

### Bài C2: Thiết kế Builder Pattern đơn giản bằng `static nested class`
- **Yêu cầu:** Tạo class `MayTinh` có nhiều thuộc tính (`cpu`, `ramGb` bắt buộc; `ssdGb`, `cardDoHoa`, `coWifi` tùy chọn).
  - Dùng `public static class Builder` bên trong `MayTinh` để khởi tạo linh hoạt theo dạng chuỗi gọi hàm mà không cần viết hàng chục constructor.

### Bài C3: Phân tích thiết kế SOLID (SRP & OCP)
- **Yêu cầu:** Cho một hệ thống tính chiết khấu (`KhachThuong` giảm 0%, `KhachVIP` giảm 10%, `KhachDaiLy` giảm 20%).
  - Thiết kế bằng `interface ChinhSachGiamGia` sao cho khi công ty thêm loại mới (`KhachSinhVien` giảm 15%), bạn **chỉ cần thêm 1 class mới**, hoàn toàn không phải sửa code tính tiền cũ (tuân thủ Open/Closed Principle).
