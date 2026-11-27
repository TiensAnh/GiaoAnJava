// Chương trình mẫu Level 0: Minh họa đọc tham số dòng lệnh (String[] args) an toàn.
public class BaiMau02_ThamSoDongLenh {

    // Điểm khởi đầu chương trình, nhận mảng tham số args từ terminal.
    public static void main(String[] args) {
        // Kiểm tra người dùng có truyền tham số hay không.
        if (args.length == 0) {
            System.out.println("Ban chua truyen ten vao dong lenh.");
            System.out.println("Cach dung: java BaiMau02_ThamSoDongLenh <TenCuaBan>");
            return;
        }

        // Lấy tham số đầu tiên làm tên người dùng.
        String tenNguoiDung = args[0];
        System.out.println("Xin chao " + tenNguoiDung + "! Ban da truyen tham so thanh cong.");

        // Nếu có thêm tham số thứ hai thì in kèm vai trò.
        if (args.length >= 2) {
            String vaiTro = args[1];
            System.out.printf("Vai tro cua ban: %s%n", vaiTro);
        }
    }
}
