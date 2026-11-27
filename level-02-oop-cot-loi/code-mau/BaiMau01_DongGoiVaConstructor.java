// Chương trình mẫu Level 2: Minh họa Class, Object, Constructor Overloading, Encapsulation và static.
public class BaiMau01_DongGoiVaConstructor {

    // Điểm khởi đầu chương trình chạy thử đối tượng Tài khoản ngân hàng.
    public static void main(String[] args) {
        TaiKhoanNganHang tk1 = new TaiKhoanNganHang("TK001", "Nguyen Van An", 500_000);
        TaiKhoanNganHang tk2 = new TaiKhoanNganHang("TK002", "Tran Thi Binh");

        // Thao tác nạp và rút tiền thông qua phương thức có kiểm soát.
        tk1.napTien(250_000);
        boolean rutThanhCong = tk1.rutTien(300_000);
        boolean rutVuotHanMuc = tk2.rutTien(100_000);

        System.out.println(tk1.layThongTin());
        System.out.println("TK001 rut 300.000 thanh cong? " + rutThanhCong);
        System.out.println(tk2.layThongTin());
        System.out.println("TK002 rut 100.000 thanh cong? " + rutVuotHanMuc);
        System.out.println("Tong so tai khoan da mo: " + TaiKhoanNganHang.layTongSoTaiKhoan());
    }
}

// Lớp mô tả tài khoản ngân hàng tuân thủ đóng gói (Encapsulation).
class TaiKhoanNganHang {
    // Biến static dùng chung để đếm tổng số tài khoản đã tạo.
    private static int tongSoTaiKhoan = 0;

    // Các thuộc tính thực thể đều là private để bảo vệ dữ liệu.
    private final String soTaiKhoan;
    private String chuTaiKhoan;
    private double soDu;

    // Constructor đầy đủ tham số kèm kiểm tra số dư ban đầu.
    public TaiKhoanNganHang(String soTaiKhoan, String chuTaiKhoan, double soDuBanDau) {
        this.soTaiKhoan = soTaiKhoan;
        this.chuTaiKhoan = chuTaiKhoan;
        this.soDu = (soDuBanDau >= 0) ? soDuBanDau : 0;
        tongSoTaiKhoan++;
    }

    // Constructor nạp chồng gọi chéo sang constructor đầy đủ với số dư mặc định bằng 0.
    public TaiKhoanNganHang(String soTaiKhoan, String chuTaiKhoan) {
        this(soTaiKhoan, chuTaiKhoan, 0);
    }

    // Nạp tiền vào tài khoản nếu số tiền dương.
    public boolean napTien(double soTien) {
        if (soTien <= 0) {
            return false;
        }
        this.soDu += soTien;
        return true;
    }

    // Rút tiền khỏi tài khoản nếu số tiền hợp lệ và không vượt số dư.
    public boolean rutTien(double soTien) {
        if (soTien <= 0 || soTien > this.soDu) {
            return false;
        }
        this.soDu -= soTien;
        return true;
    }

    // Trả về chuỗi tóm tắt thông tin tài khoản.
    public String layThongTin() {
        return String.format("[%s] Chu TK: %s | So du: %.0f VND", soTaiKhoan, chuTaiKhoan, soDu);
    }

    // Trả về tổng số tài khoản đã tạo trong toàn chương trình.
    public static int layTongSoTaiKhoan() {
        return tongSoTaiKhoan;
    }
}
