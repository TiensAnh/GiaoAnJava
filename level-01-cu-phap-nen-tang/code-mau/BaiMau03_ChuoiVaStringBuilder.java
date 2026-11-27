// Chương trình mẫu Level 1: Minh họa String Pool, .equals() vs ==, Text Blocks và StringBuilder.
public class BaiMau03_ChuoiVaStringBuilder {

    // Điểm khởi đầu chương trình minh họa xử lý chuỗi trong Java 21.
    public static void main(String[] args) {
        // Minh họa bẫy so sánh String bằng == và cách dùng đúng .equals().
        String chuoiLiteral = "Java 21";
        String chuoiMoi = new String("Java 21");

        boolean soSanhDiaChi = (chuoiLiteral == chuoiMoi);
        boolean soSanhNoiDung = chuoiLiteral.equals(chuoiMoi);
        System.out.println("So sanh bang ==       : " + soSanhDiaChi);
        System.out.println("So sanh bang .equals(): " + soSanhNoiDung);

        // Minh họa Text Blocks (Java 15+) để trình bày khối văn bản nhiều dòng.
        String tieuDe = """
                ------------------------------------
                KET QUA CHUAN HOA & NEN CHUOI
                ------------------------------------""";
        System.out.println(tieuDe);

        // Chạy thử hàm chuẩn hóa họ tên bằng StringBuilder.
        String hoTenTho = "   nGuYeN    vAn   aN  ";
        String hoTenChuan = chuanHoaHoTen(hoTenTho);
        System.out.println("Truoc chuan hoa: [" + hoTenTho + "]");
        System.out.println("Sau chuan hoa  : [" + hoTenChuan + "]");

        // Chạy thử hàm nén chuỗi Run-Length Encoding.
        String chuoiGoc = "aaaaabbbcc";
        String chuoiDaNen = nenChuoiCoBan(chuoiGoc);
        System.out.println("Chuoi goc      : " + chuoiGoc);
        System.out.println("Chuoi sau nen  : " + chuoiDaNen);
    }

    // Chuẩn hóa họ tên: xóa khoảng trắng thừa và viết hoa chữ cái đầu mỗi từ.
    public static String chuanHoaHoTen(String chuoiGoc) {
        if (chuoiGoc == null || chuoiGoc.isBlank()) {
            return "";
        }

        // Cắt khoảng trắng đầu/cuối và tách theo một hoặc nhiều khoảng trắng.
        String[] danhSachTu = chuoiGoc.trim().split("\\s+");
        StringBuilder ketQua = new StringBuilder();

        // Chuyển từng từ về dạng chữ đầu viết hoa, phần còn lại viết thường.
        for (int i = 0; i < danhSachTu.length; i++) {
            String tuHienTai = danhSachTu[i].toLowerCase();
            char kyTuDau = Character.toUpperCase(tuHienTai.charAt(0));
            String phanConLai = tuHienTai.substring(1);

            ketQua.append(kyTuDau).append(phanConLai);

            // Chỉ thêm khoảng trắng giữa các từ, không thêm ở cuối.
            if (i < danhSachTu.length - 1) {
                ketQua.append(" ");
            }
        }

        return ketQua.toString();
    }

    // Nén chuỗi theo thuật toán Run-Length Encoding; trả về chuỗi gốc nếu không ngắn hơn.
    public static String nenChuoiCoBan(String chuoi) {
        if (chuoi == null || chuoi.length() <= 1) {
            return chuoi;
        }

        StringBuilder boNen = new StringBuilder();
        int demLienTiep = 1;

        // Duyệt từng ký tự để đếm số lần lặp liên tiếp.
        for (int i = 1; i < chuoi.length(); i++) {
            char kyTuHienTai = chuoi.charAt(i);
            char kyTuTruoc = chuoi.charAt(i - 1);

            if (kyTuHienTai == kyTuTruoc) {
                demLienTiep++;
            } else {
                boNen.append(kyTuTruoc).append(demLienTiep);
                demLienTiep = 1;
            }
        }

        // Ghi nhóm ký tự cuối cùng vào kết quả nén.
        char kyTuCuoi = chuoi.charAt(chuoi.length() - 1);
        boNen.append(kyTuCuoi).append(demLienTiep);

        String chuoiNen = boNen.toString();

        // Chỉ trả về chuỗi nén nếu thực sự ngắn hơn chuỗi ban đầu.
        if (chuoiNen.length() < chuoi.length()) {
            return chuoiNen;
        } else {
            return chuoi;
        }
    }
}
