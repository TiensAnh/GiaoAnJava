// Chương trình mẫu Level 4: Minh họa Comparator đa tiêu chí và xóa phần tử an toàn bằng Iterator/removeIf.
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;

public class BaiMau03_ComparableComparatorVaIterator {

    // Điểm khởi đầu minh họa sắp xếp đa tiêu chí và xóa an toàn trên ArrayList.
    public static void main(String[] args) {
        List<MatHang> danhSach = new ArrayList<>(List.of(
            new MatHang("SP01", "Ban phim co", 1_200_000, 5),
            new MatHang("SP02", "Chuot khong day", 600_000, 0),
            new MatHang("SP03", "Tai nghe", 600_000, 12),
            new MatHang("SP04", "Man hinh 27 inch", 4_500_000, 3)
        ));

        // Sắp xếp theo giá tăng dần; nếu cùng giá thì xếp theo tên A -> Z.
        Comparator<MatHang> boSoSanh = Comparator
                .comparingLong(MatHang::gia)
                .thenComparing(MatHang::ten);
        danhSach.sort(boSoSanh);

        System.out.println("Danh sach sau sap xep:");
        for (MatHang mh : danhSach) {
            System.out.println("  " + mh);
        }

        // Xóa an toàn các mặt hàng đã hết tồn kho bằng Iterator (tránh ConcurrentModificationException).
        Iterator<MatHang> boDuyet = danhSach.iterator();
        while (boDuyet.hasNext()) {
            MatHang hienTai = boDuyet.next();
            if (hienTai.tonKho() == 0) {
                boDuyet.remove();
            }
        }

        System.out.println("Sau khi loc bo mat hang het ton kho:");
        for (MatHang mh : danhSach) {
            System.out.println("  " + mh);
        }
    }
}

// Record biểu diễn một mặt hàng trong kho.
record MatHang(String ma, String ten, long gia, int tonKho) {
}
