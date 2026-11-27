// Chương trình mẫu Level 4: Minh họa Generic Class, Generic Repository và Wildcards (PECS).
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class BaiMau01_GenericsVaWildcards {

    // Điểm khởi đầu minh họa Generic Repository và quy tắc PECS.
    public static void main(String[] args) {
        // Dùng Generic Repository để lưu trữ chuỗi theo khóa String.
        KhoBoNho<String, String> khoMonHoc = new KhoBoNho<>();
        khoMonHoc.luu("JV01", "Java Core Can Ban");
        khoMonHoc.luu("JV02", "Java Collections & Generics");
        System.out.println("Tim JV02: " + khoMonHoc.timTheoId("JV02"));

        // Minh họa Producer Extends: đọc tổng từ cả List<Integer> lẫn List<Double>.
        List<Integer> danhSachNguyen = List.of(10, 20, 30);
        List<Double> danhSachThuc = List.of(1.5, 2.5, 3.0);
        System.out.println("Tong so nguyen: " + tinhTongSo(danhSachNguyen));
        System.out.println("Tong so thuc  : " + tinhTongSo(danhSachThuc));

        // Minh họa Consumer Super: ghi Integer vào danh sách kiểu cha List<Number>.
        List<Number> danhSachDich = new ArrayList<>();
        themSoNguyenMacDinh(danhSachDich);
        System.out.println("Danh sach Number sau khi them: " + danhSachDich);
    }

    // Tính tổng mọi danh sách chứa Number hoặc lớp con của Number (Producer Extends).
    public static double tinhTongSo(List<? extends Number> danhSach) {
        double tong = 0.0;
        for (Number so : danhSach) {
            tong += so.doubleValue();
        }
        return tong;
    }

    // Thêm các giá trị Integer vào danh sách kiểu Integer hoặc lớp cha của Integer (Consumer Super).
    public static void themSoNguyenMacDinh(List<? super Integer> dich) {
        dich.add(100);
        dich.add(200);
        dich.add(300);
    }
}

// Lớp kho lưu trữ tổng quát dùng LinkedHashMap để tra cứu O(1) và giữ thứ tự chèn.
class KhoBoNho<ID, T> {
    private final Map<ID, T> duLieu = new LinkedHashMap<>();

    // Lưu hoặc cập nhật một đối tượng theo khóa định danh.
    public void luu(ID id, T doiTuong) {
        duLieu.put(id, doiTuong);
    }

    // Tìm đối tượng theo khóa định danh.
    public T timTheoId(ID id) {
        return duLieu.get(id);
    }

    // Trả về danh sách bản sao của toàn bộ đối tượng hiện có.
    public List<T> layTatCa() {
        return new ArrayList<>(duLieu.values());
    }
}
