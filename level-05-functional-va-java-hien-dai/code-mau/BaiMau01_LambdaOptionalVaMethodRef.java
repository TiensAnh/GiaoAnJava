// Chương trình mẫu Level 5: Minh họa Lambda, 4 Functional Interface chuẩn, Method Reference và Optional.
import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.Supplier;

public class BaiMau01_LambdaOptionalVaMethodRef {

    // Điểm khởi đầu minh họa lập trình hàm và xử lý an toàn với Optional.
    public static void main(String[] args) {
        // 4 Functional Interface cốt lõi trong java.util.function.
        Predicate<Integer> laSoChanDuong = n -> n > 0 && n % 2 == 0;
        Function<String, String> chuanHoaChuHoa = s -> s.trim().toUpperCase();
        Consumer<String> inThongBao = s -> System.out.println("[LOG] " + s);
        Supplier<String> taoMaMacDinh = () -> "KH-MAC-DINH";

        inThongBao.accept("12 la so chan duong? " + laSoChanDuong.test(12));
        inThongBao.accept("Chuan hoa: " + chuanHoaChuHoa.apply("  java 21  "));

        // Tìm kiếm trả về Optional và dùng orElseGet (lazy) thay vì orElse.
        List<String> danhSachMa = List.of("KH01", "KH02", "KH03");
        Optional<String> ketQuaTim = timMaBatDauBang(danhSachMa, "KH9");
        String maHienThi = ketQuaTim.orElseGet(taoMaMacDinh);
        inThongBao.accept("Ket qua tim: " + maHienThi);

        // Method Reference rút gọn Lambda in từng phần tử.
        System.out.println("Danh sach ma goc:");
        danhSachMa.forEach(System.out::println);
    }

    // Tìm phần tử đầu tiên bắt đầu bằng tiền tố cho trước, trả về Optional.
    public static Optional<String> timMaBatDauBang(List<String> danhSach, String tienTo) {
        return danhSach.stream()
                .filter(ma -> ma.startsWith(tienTo))
                .findFirst();
    }
}
