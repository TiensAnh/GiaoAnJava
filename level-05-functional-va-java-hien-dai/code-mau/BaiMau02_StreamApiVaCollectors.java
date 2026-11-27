// Chương trình mẫu Level 5: Minh họa Stream API (filter, map, flatMap, reduce, Collectors.groupingBy).
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class BaiMau02_StreamApiVaCollectors {

    // Điểm khởi đầu minh họa phân tích dữ liệu đơn hàng bằng Stream API.
    public static void main(String[] args) {
        List<DonHangMau> danhSachDon = List.of(
            new DonHangMau("DH01", "An", List.of(
                new HangMua("Ban phim", "Phu kien", new BigDecimal("1200000")),
                new HangMua("Chuot", "Phu kien", new BigDecimal("500000"))
            )),
            new DonHangMau("DH02", "Binh", List.of(
                new HangMua("Man hinh", "Thiet bi", new BigDecimal("4500000")),
                new HangMua("Chuot", "Phu kien", new BigDecimal("500000"))
            ))
        );

        // Dùng flatMap để làm phẳng toàn bộ hàng mua từ tất cả các đơn hàng.
        List<HangMua> tatCaHangMua = danhSachDon.stream()
                .flatMap(don -> don.chiTiet().stream())
                .toList();

        // Tính tổng doanh thu toàn bộ bằng reduce trên BigDecimal.
        BigDecimal tongDoanhThu = tatCaHangMua.stream()
                .map(HangMua::gia)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        System.out.println("Tong doanh thu: " + tongDoanhThu + " VND");

        // Gom nhóm và tính tổng doanh thu theo từng danh mục bằng groupingBy + reducing.
        Map<String, BigDecimal> doanhThuTheoDanhMuc = tatCaHangMua.stream()
                .collect(Collectors.groupingBy(
                    HangMua::danhMuc,
                    Collectors.reducing(BigDecimal.ZERO, HangMua::gia, BigDecimal::add)
                ));
        System.out.println("Doanh thu theo danh muc: " + doanhThuTheoDanhMuc);

        // Lấy danh sách tên sản phẩm duy nhất nối thành chuỗi bằng joining.
        String cacSanPhamDaBan = tatCaHangMua.stream()
                .map(HangMua::ten)
                .distinct()
                .sorted()
                .collect(Collectors.joining(", "));
        System.out.println("Cac san pham da ban: " + cacSanPhamDaBan);
    }
}

// Record mô tả một mặt hàng trong đơn.
record HangMua(String ten, String danhMuc, BigDecimal gia) {
}

// Record mô tả một đơn hàng chứa danh sách mặt hàng.
record DonHangMau(String maDon, String khachHang, List<HangMua> chiTiet) {
}
