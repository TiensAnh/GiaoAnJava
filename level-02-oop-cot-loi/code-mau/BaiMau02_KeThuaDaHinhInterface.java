// Chương trình mẫu Level 2: Minh họa Abstract Class, Interface, Kế thừa và Đa hình lúc chạy.
public class BaiMau02_KeThuaDaHinhInterface {

    // Điểm khởi đầu chương trình tính tổng quỹ lương bằng đa hình.
    public static void main(String[] args) {
        // Mảng kiểu lớp cha chứa nhiều đối tượng lớp con khác nhau.
        NhanVien[] danhSachNhanVien = {
            new NhanVienFullTime("NV01", "Le Minh Quan", 15_000_000, 2_500_000),
            new NhanVienPartTime("NV02", "Pham Thu Ha", 80, 75_000)
        };

        double tongQuyLuong = 0;

        // Duyệt mảng và gọi phương thức đa hình mà không cần kiểm tra instanceof.
        for (NhanVien nv : danhSachNhanVien) {
            double luong = nv.tinhLuong();
            tongQuyLuong += luong;
            System.out.printf("%s -> Luong: %,.0f VND%n", nv.layMoTa(), luong);
        }

        System.out.printf("Tong quy luong cong ty: %,.0f VND%n", tongQuyLuong);
    }
}

// Hợp đồng hành vi cho mọi đối tượng có thể tính lương.
interface CoTheTinhLuong {
    double tinhLuong();
}

// Lớp trừu tượng chứa thông tin chung của mọi nhân viên.
abstract class NhanVien implements CoTheTinhLuong {
    private final String maNv;
    private final String hoTen;

    // Khởi tạo thông tin cơ bản cho nhân viên.
    protected NhanVien(String maNv, String hoTen) {
        this.maNv = maNv;
        this.hoTen = hoTen;
    }

    // Trả về mô tả cơ bản dùng chung cho các lớp con.
    public String layMoTa() {
        return String.format("[%s] %s", maNv, hoTen);
    }
}

// Lớp nhân viên toàn thời gian kế thừa NhanVien.
class NhanVienFullTime extends NhanVien {
    private final double luongCoBan;
    private final double tienThuong;

    // Khởi tạo nhân viên toàn thời gian và gọi constructor lớp cha bằng super.
    public NhanVienFullTime(String maNv, String hoTen, double luongCoBan, double tienThuong) {
        super(maNv, hoTen);
        this.luongCoBan = luongCoBan;
        this.tienThuong = tienThuong;
    }

    // Ghi đè công thức tính lương riêng cho nhân viên toàn thời gian.
    @Override
    public double tinhLuong() {
        return luongCoBan + tienThuong;
    }
}

// Lớp nhân viên bán thời gian kế thừa NhanVien.
class NhanVienPartTime extends NhanVien {
    private final int soGioLam;
    private final double luongMoiGio;

    // Khởi tạo nhân viên bán thời gian.
    public NhanVienPartTime(String maNv, String hoTen, int soGioLam, double luongMoiGio) {
        super(maNv, hoTen);
        this.soGioLam = soGioLam;
        this.luongMoiGio = luongMoiGio;
    }

    // Ghi đè công thức tính lương theo giờ làm.
    @Override
    public double tinhLuong() {
        return soGioLam * luongMoiGio;
    }
}
