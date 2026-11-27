// Chương trình mẫu Level 0: Minh họa cấu trúc chương trình Java đầu tiên và các lệnh in ra màn hình.
public class BaiMau01_XinChao {

    // Điểm khởi đầu của chương trình Java.
    public static void main(String[] args) {
        // Khai báo thông tin cơ bản để hiển thị.
        String tenKhoaHoc = "Java Core tu con so 0 den thanh thao";
        int phienBanJava = 21;

        // In thông tin có xuống dòng bằng println.
        System.out.println("=========================================");
        System.out.println("Xin chao! Chao mung den voi " + tenKhoaHoc);

        // In nối tiếp trên cùng một dòng bằng print.
        System.out.print("Phien ban chuan: ");
        System.out.println("Java " + phienBanJava + " LTS");

        // In có định dạng bằng printf (%s cho chuỗi, %d cho số nguyên, %n để xuống dòng).
        System.out.printf("Trang thai: %s - Cap do: Level %d%n", "San sang", 0);
        System.out.println("=========================================");
    }
}
