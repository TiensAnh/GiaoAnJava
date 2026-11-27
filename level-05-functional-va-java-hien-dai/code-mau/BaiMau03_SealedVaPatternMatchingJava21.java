// Chương trình mẫu Level 5: Minh họa Sealed Interface, Record Patterns và Pattern Matching for switch (Java 21).
import java.util.List;

public class BaiMau03_SealedVaPatternMatchingJava21 {

    // Điểm khởi đầu minh họa xử lý đa hình an toàn kiểu không cần default thừa trên Java 21.
    public static void main(String[] args) {
        List<KetQuaXuLy> danhSachKetQua = List.of(
            new ThanhCong("GD001", 2_500_000),
            new ThanhCong("GD002", 300_000),
            new DangCho("GD003"),
            new ThatBai("GD004", "Het han muc the")
        );

        for (KetQuaXuLy kq : danhSachKetQua) {
            System.out.println(taoThongBaoKetQua(kq));
        }
    }

    // Phân nhánh kết quả bằng Pattern Matching for switch + Record Patterns + Guarded Pattern (when).
    public static String taoThongBaoKetQua(KetQuaXuLy ketQua) {
        return switch (ketQua) {
            case ThanhCong(var ma, var soTien) when soTien >= 1_000_000 ->
                String.format("[VIP] %s thanh cong: %,d VND", ma, soTien);
            case ThanhCong(var ma, var soTien) ->
                String.format("[OK] %s thanh cong: %,d VND", ma, soTien);
            case DangCho(var ma) ->
                String.format("[CHO] %s dang cho xac nhan", ma);
            case ThatBai(var ma, var lyDo) ->
                String.format("[LOI] %s that bai: %s", ma, lyDo);
        };
    }
}

// Sealed interface chỉ cho phép đúng 3 record dưới đây cài đặt.
sealed interface KetQuaXuLy permits ThanhCong, DangCho, ThatBai {
}

// Trạng thái giao dịch thành công kèm số tiền.
record ThanhCong(String ma, long soTien) implements KetQuaXuLy {
}

// Trạng thái giao dịch đang chờ xử lý.
record DangCho(String ma) implements KetQuaXuLy {
}

// Trạng thái giao dịch thất bại kèm lý do.
record ThatBai(String ma, String lyDo) implements KetQuaXuLy {
}
