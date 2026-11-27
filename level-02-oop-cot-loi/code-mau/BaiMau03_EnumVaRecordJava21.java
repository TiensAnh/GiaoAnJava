// Chương trình mẫu Level 2: Minh họa Enum có thuộc tính và Record bất biến chuẩn Java 21.
public class BaiMau03_EnumVaRecordJava21 {

    // Điểm khởi đầu chương trình chạy thử Enum và Record.
    public static void main(String[] args) {
        PhieuCongViec viec1 = new PhieuCongViec("CV01", "On tap 4 tru cot OOP", MucDoUuTien.CAO);
        PhieuCongViec viec2 = new PhieuCongViec("CV02", "Lam mini-project Thu Vien", MucDoUuTien.TRUNG_BINH);

        // In thông tin tự sinh của Record và nhãn hiển thị từ Enum.
        System.out.println(viec1);
        System.out.printf("Ma: %s | Uu tien: %s%n", viec1.ma(), viec1.uuTien().layTenHienThi());
        System.out.printf("Ma: %s | Uu tien: %s%n", viec2.ma(), viec2.uuTien().layTenHienThi());
    }
}

// Enum định nghĩa các mức độ ưu tiên kèm nhãn tiếng Việt.
enum MucDoUuTien {
    THAP("Thap"),
    TRUNG_BINH("Trung binh"),
    CAO("Cao - Can lam ngay");

    private final String tenHienThi;

    // Constructor của Enum luôn ngầm định là private.
    MucDoUuTien(String tenHienThi) {
        this.tenHienThi = tenHienThi;
    }

    // Trả về tên hiển thị thân thiện của mức độ ưu tiên.
    public String layTenHienThi() {
        return tenHienThi;
    }
}

// Record bất biến dùng để lưu thông tin một phiếu công việc (Java 16+).
record PhieuCongViec(String ma, String tieuDe, MucDoUuTien uuTien) {

    // Compact constructor kiểm tra dữ liệu đầu vào trước khi tạo đối tượng.
    public PhieuCongViec {
        if (ma == null || ma.isBlank()) {
            throw new IllegalArgumentException("Ma cong viec khong duoc de trong");
        }
        if (tieuDe == null || tieuDe.isBlank()) {
            throw new IllegalArgumentException("Tieu de khong duoc de trong");
        }
    }
}
