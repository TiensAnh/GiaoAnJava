// Chương trình mẫu Level 0: Minh họa nhập thông tin từ bàn phím bằng Scanner và in phiếu hồ sơ.
import java.util.Scanner;

public class BaiMau03_NhapThongTinConsole {

    // Điểm khởi đầu chương trình đọc dữ liệu console.
    public static void main(String[] args) {
        // Khởi tạo đối tượng Scanner để đọc dữ liệu từ bàn phím.
        Scanner boDoc = new Scanner(System.in);

        // Đọc thông tin từng dòng từ người dùng.
        System.out.print("Nhap ho va ten: ");
        String hoTen = boDoc.nextLine();

        System.out.print("Nhap nam sinh: ");
        String namSinhChuoi = boDoc.nextLine();

        System.out.print("Nhap muc tieu hoc Java Core: ");
        String mucTieu = boDoc.nextLine();

        // Lấy phiên bản Java hiện tại từ hệ thống JVM.
        String phienBanJvm = System.getProperty("java.version");

        // In khung thẻ giới thiệu kết quả.
        System.out.println();
        System.out.println("============= THE GIOI THIEU =============");
        System.out.printf("Ho va ten : %s%n", hoTen);
        System.out.printf("Nam sinh  : %s%n", namSinhChuoi);
        System.out.printf("Muc tieu  : %s%n", mucTieu);
        System.out.printf("Moi truong: Java %s%n", phienBanJvm);
        System.out.println("==========================================");

        // Đóng Scanner sau khi hoàn tất đọc dữ liệu.
        boDoc.close();
    }
}
