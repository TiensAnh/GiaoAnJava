// Chương trình mẫu Level 6: Minh họa Java Serialization, serialVersionUID và từ khóa transient.
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;

public class BaiMau03_SerializationVaTransient {

    // Điểm khởi đầu minh họa tuần tự hóa đối tượng sang mảng byte và phục hồi lại.
    public static void main(String[] args) throws IOException, ClassNotFoundException {
        TaiKhoanNguoiDung goc = new TaiKhoanNguoiDung("an.nguyen", "an@example.com", "MatKhauBiMat123");
        System.out.println("Truoc khi serialize: " + goc);

        // Tuần tự hóa đối tượng thành mảng byte trong bộ nhớ.
        byte[] duLieuByte;
        try (ByteArrayOutputStream luongRa = new ByteArrayOutputStream();
             ObjectOutputStream boGhiObj = new ObjectOutputStream(luongRa)) {
            boGhiObj.writeObject(goc);
            duLieuByte = luongRa.toByteArray();
        }

        // Giải tuần tự hóa ngược lại thành đối tượng Java.
        TaiKhoanNguoiDung phucHoi;
        try (ByteArrayInputStream luongVao = new ByteArrayInputStream(duLieuByte);
             ObjectInputStream boDocObj = new ObjectInputStream(luongVao)) {
            phucHoi = (TaiKhoanNguoiDung) boDocObj.readObject();
        }

        // Kiểm chứng: trường transient (matKhau) sẽ trở thành null sau khi đọc lại.
        System.out.println("Sau khi deserialize: " + phucHoi);
    }
}

// Lớp minh họa cài Serializable kèm serialVersionUID và trường mật khẩu đánh dấu transient.
class TaiKhoanNguoiDung implements Serializable {
    private static final long serialVersionUID = 1L;

    private final String tenDangNhap;
    private final String email;
    // Đánh dấu transient để không ghi mật khẩu khi tuần tự hóa.
    private transient String matKhau;

    // Khởi tạo đối tượng tài khoản.
    public TaiKhoanNguoiDung(String tenDangNhap, String email, String matKhau) {
        this.tenDangNhap = tenDangNhap;
        this.email = email;
        this.matKhau = matKhau;
    }

    // Trả về chuỗi mô tả trạng thái đối tượng.
    @Override
    public String toString() {
        return String.format("TaiKhoan[user=%s, email=%s, matKhau=%s]", tenDangNhap, email, matKhau);
    }
}
