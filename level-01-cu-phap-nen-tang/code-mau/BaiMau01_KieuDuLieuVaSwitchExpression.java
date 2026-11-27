// Chương trình mẫu Level 1: Minh họa kiểu dữ liệu nguyên thủy, ép kiểu, var và Switch Expressions (Java 21).
public class BaiMau01_KieuDuLieuVaSwitchExpression {

    // Điểm khởi đầu chương trình minh họa cú pháp nền tảng.
    public static void main(String[] args) {
        // Minh họa khai báo kiểu nguyên thủy và suy luận kiểu bằng var.
        int soA = 7;
        int soB = 2;
        var thongDiep = "Minh hoa ep kieu va Switch Expressions";

        // Minh họa sự khác biệt giữa chia nguyên và chia số thực.
        double ketQuaChiaNguyen = soA / soB;
        double ketQuaChiaThuc = (double) soA / soB;

        System.out.println(thongDiep);
        System.out.printf("Chia nguyen (7 / 2) = %.2f%n", ketQuaChiaNguyen);
        System.out.printf("Chia thuc ((double) 7 / 2) = %.2f%n", ketQuaChiaThuc);

        // Minh họa Switch Expressions trả giá trị trực tiếp về biến.
        int thang = 2;
        int nam = 2024;
        int soNgayTrongThang = laySoNgayCuaThang(thang, nam);
        System.out.printf("Thang %d/%d co %d ngay.%n", thang, nam, soNgayTrongThang);

        // Minh họa Switch Expressions cho phân loại ngày trong tuần.
        int thu = 7;
        String loaiNgay = switch (thu) {
            case 2, 3, 4, 5, 6 -> "Ngay lam viec";
            case 7, 8 -> "Cuoi tuan";
            default -> "Thu khong hop le";
        };
        System.out.printf("Thu %d la: %s%n", thu, loaiNgay);
    }

    // Trả về số ngày của một tháng trong năm bằng Switch Expressions và từ khóa yield.
    public static int laySoNgayCuaThang(int thang, int nam) {
        return switch (thang) {
            case 1, 3, 5, 7, 8, 10, 12 -> 31;
            case 4, 6, 9, 11 -> 30;
            case 2 -> {
                // Kiểm tra điều kiện năm nhuận trước khi trả kết quả bằng yield.
                boolean laNamNhuan = (nam % 4 == 0 && nam % 100 != 0) || (nam % 400 == 0);
                if (laNamNhuan) {
                    yield 29;
                } else {
                    yield 28;
                }
            }
            default -> -1;
        };
    }
}
