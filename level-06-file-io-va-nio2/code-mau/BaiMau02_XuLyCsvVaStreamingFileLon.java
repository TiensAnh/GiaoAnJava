// Chương trình mẫu Level 6: Minh họa đọc và xuất dữ liệu CSV an toàn từ luồng văn bản.
import java.io.BufferedReader;
import java.io.IOException;
import java.io.StringReader;
import java.util.ArrayList;
import java.util.List;

public class BaiMau02_XuLyCsvVaStreamingFileLon {

    // Điểm khởi đầu minh họa phân tích dữ liệu CSV có kiểm tra dòng lỗi.
    public static void main(String[] args) throws IOException {
        // Dữ liệu CSV giả lập (có 1 dòng sai định dạng điểm để kiểm thử xử lý lỗi).
        String duLieuCsv = """
                maSv,hoTen,diem
                SV001,Nguyen Van An,8.5
                SV002,Tran Thi Binh,9.2
                SV003,Dong Bi Loi,khong-phai-so
                SV004,Le Quoc Cuong,7.8
                """;

        List<SinhVienCsv> danhSach = docDanhSachCsv(duLieuCsv);
        System.out.println("Doc thanh cong " + danhSach.size() + " sinh vien hop le:");
        danhSach.forEach(System.out::println);
    }

    // Đọc từng dòng CSV bằng BufferedReader, bỏ qua header và dòng lỗi mà không làm dừng chương trình.
    public static List<SinhVienCsv> docDanhSachCsv(String noiDungCsv) throws IOException {
        List<SinhVienCsv> ketQua = new ArrayList<>();

        try (BufferedReader boDoc = new BufferedReader(new StringReader(noiDungCsv))) {
            // Bỏ qua dòng tiêu đề đầu tiên.
            String dongHienTai = boDoc.readLine();
            int soDong = 1;

            while ((dongHienTai = boDoc.readLine()) != null) {
                soDong++;
                if (dongHienTai.isBlank()) {
                    continue;
                }

                String[] cot = dongHienTai.split(",");
                if (cot.length != 3) {
                    System.out.printf("[CANH BAO] Bo qua dong %d: sai so cot.%n", soDong);
                    continue;
                }

                try {
                    double diem = Double.parseDouble(cot[2].trim());
                    ketQua.add(new SinhVienCsv(cot[0].trim(), cot[1].trim(), diem));
                } catch (NumberFormatException e) {
                    System.out.printf("[CANH BAO] Bo qua dong %d: diem khong hop le (%s).%n", soDong, cot[2]);
                }
            }
        }

        return ketQua;
    }
}

// Record đại diện một bản ghi sinh viên đọc từ CSV.
record SinhVienCsv(String maSv, String hoTen, double diem) {
}
