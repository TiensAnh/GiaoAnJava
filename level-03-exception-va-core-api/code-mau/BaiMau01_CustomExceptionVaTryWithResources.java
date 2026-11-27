// Chương trình mẫu Level 3: Minh họa Custom Exception, Exception Chaining và try-with-resources.
public class BaiMau01_CustomExceptionVaTryWithResources {

    // Điểm khởi đầu chương trình chạy thử bắt ngoại lệ nghiệp vụ và tự động đóng tài nguyên.
    public static void main(String[] args) {
        // Dùng try-with-resources để đảm bảo tài nguyên luôn tự động đóng.
        try (PhienGiaoDich phien = new PhienGiaoDich("PHIEN-01")) {
            phien.rutTien(500_000, 800_000);
        } catch (SoDuKhongDuException e) {
            // Bắt đúng ngoại lệ nghiệp vụ và in thông tin chi tiết.
            System.out.println("Loi nghiep vu: " + e.getMessage());
            System.out.printf("So tien con thieu: %,d VND%n", e.laySoTienThieu());
        }
    }
}

// Custom Exception biểu diễn lỗi không đủ số dư khi rút tiền.
class SoDuKhongDuException extends RuntimeException {
    private final long soTienThieu;

    // Khởi tạo ngoại lệ kèm thông điệp và số tiền bị thiếu.
    public SoDuKhongDuException(String thongDiep, long soTienThieu) {
        super(thongDiep);
        this.soTienThieu = soTienThieu;
    }

    // Trả về số tiền còn thiếu để nơi gọi hiển thị cho người dùng.
    public long laySoTienThieu() {
        return soTienThieu;
    }
}

// Lớp tài nguyên giả lập cài AutoCloseable để dùng với try-with-resources.
class PhienGiaoDich implements AutoCloseable {
    private final String maPhien;

    // Mở phiên giao dịch mới.
    public PhienGiaoDich(String maPhien) {
        this.maPhien = maPhien;
        System.out.println("Da mo " + maPhien);
    }

    // Kiểm tra và thực hiện rút tiền; ném ngoại lệ nếu vượt số dư.
    public void rutTien(long soDuHienTai, long soTienMuonRut) {
        if (soTienMuonRut > soDuHienTai) {
            long conThieu = soTienMuonRut - soDuHienTai;
            throw new SoDuKhongDuException("So du khong du de thuc hien giao dich", conThieu);
        }
        System.out.println("Rut tien thanh cong!");
    }

    // Phương thức tự động được gọi khi thoát khỏi khối try-with-resources.
    @Override
    public void close() {
        System.out.println("Da tu dong dong " + maPhien + " an toan.");
    }
}
