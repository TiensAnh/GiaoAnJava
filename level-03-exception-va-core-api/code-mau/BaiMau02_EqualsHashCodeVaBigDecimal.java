// Chương trình mẫu Level 3: Minh họa hợp đồng equals/hashCode và tính tiền chính xác bằng BigDecimal.
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

public class BaiMau02_EqualsHashCodeVaBigDecimal {

    // Điểm khởi đầu minh họa so sánh đối tượng và tính toán tiền tệ không sai số.
    public static void main(String[] args) {
        // So sánh sai số của double với độ chính xác của BigDecimal.
        double tongDouble = 0.1 + 0.2;
        BigDecimal tongChinhXac = new BigDecimal("0.1").add(new BigDecimal("0.2"));
        System.out.println("0.1 + 0.2 bang double    : " + tongDouble);
        System.out.println("0.1 + 0.2 bang BigDecimal: " + tongChinhXac);

        // Tính tổng hóa đơn có VAT 10% và chia đều cho 3 người.
        BigDecimal donGia = new BigDecimal("125000");
        BigDecimal soLuong = new BigDecimal("3");
        BigDecimal tienHang = donGia.multiply(soLuong);
        BigDecimal tienThue = tienHang.multiply(new BigDecimal("0.10"));
        BigDecimal tongThanhToan = tienHang.add(tienThue);
        BigDecimal moiNguoiTra = tongThanhToan.divide(new BigDecimal("3"), 2, RoundingMode.HALF_UP);

        System.out.println("Tong hoa don (gom VAT 10%): " + tongThanhToan + " VND");
        System.out.println("Chia deu 3 nguoi          : " + moiNguoiTra + " VND");

        // Kiểm chứng hợp đồng equals() và hashCode() trên lớp KhachHang.
        KhachHang kh1 = new KhachHang("KH001", "Nguyen Van An");
        KhachHang kh2 = new KhachHang("KH001", "Nguyen Van An (Cap nhat)");
        System.out.println("kh1.equals(kh2)               : " + kh1.equals(kh2));
        System.out.println("kh1.hashCode() == kh2.hashCode(): " + (kh1.hashCode() == kh2.hashCode()));
    }
}

// Lớp Khách hàng định nghĩa đồng nhất theo mã khách hàng (maKh).
class KhachHang {
    private final String maKh;
    private final String hoTen;

    // Khởi tạo thông tin khách hàng.
    public KhachHang(String maKh, String hoTen) {
        this.maKh = maKh;
        this.hoTen = hoTen;
    }

    // So sánh hai khách hàng dựa trên mã khách hàng duy nhất.
    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof KhachHang khac)) {
            return false;
        }
        return Objects.equals(this.maKh, khac.maKh);
    }

    // Sinh mã băm nhất quán với các trường dùng trong equals().
    @Override
    public int hashCode() {
        return Objects.hash(maKh);
    }

    // Trả về chuỗi mô tả dễ đọc cho đối tượng khách hàng.
    @Override
    public String toString() {
        return String.format("KhachHang[maKh=%s, hoTen=%s]", maKh, hoTen);
    }
}
