// Chương trình mẫu Level 8: Kết nối PostgreSQL bằng JDBC, dùng PreparedStatement và quản lý Transaction ACID.
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class BaiMau01_JdbcPreparedStatementTransaction {

    // Khởi chạy kịch bản minh họa tra cứu và chuyển khoản an toàn trong một Transaction.
    public static void main(String[] args) {
        // Đọc thông tin kết nối từ biến môi trường để không lưu cứng mật khẩu trong mã nguồn.
        String jdbcUrl = System.getenv().getOrDefault("DB_URL", "jdbc:postgresql://localhost:5432/hoc_backend");
        String dbUser = System.getenv().getOrDefault("DB_USER", "postgres");
        String dbPassword = System.getenv().getOrDefault("DB_PASSWORD", "thay_bang_mat_khau_cua_ban");

        // Mở Connection trong try-with-resources để tự động giải phóng tài nguyên khi kết thúc.
        try (Connection ketNoi = DriverManager.getConnection(jdbcUrl, dbUser, dbPassword)) {
            chuyenKhoanAnToan(ketNoi, "100001", "100002", new BigDecimal("500000.00"), "Chuyen tien hoc phi");
            inThongTinTaiKhoan(ketNoi, "100001");
            inThongTinTaiKhoan(ketNoi, "100002");
        } catch (SQLException loiSql) {
            System.err.println("Loi ket noi hoac truy van JDBC: " + loiSql.getMessage());
        }
    }

    // Thực hiện chuyển khoản nguyên tử giữa hai tài khoản bằng Transaction thủ công.
    public static void chuyenKhoanAnToan(
            Connection ketNoi,
            String soTkNguon,
            String soTkDich,
            BigDecimal soTien,
            String noiDung
    ) throws SQLException {
        // Tắt chế độ tự động commit để gom toàn bộ các câu lệnh vào chung một Transaction.
        boolean trangThaiAutoCommitCu = ketNoi.getAutoCommit();
        ketNoi.setAutoCommit(false);

        String sqlTruTien = "UPDATE tai_khoan SET so_du = so_du - ? WHERE so_tai_khoan = ? AND so_du >= ?";
        String sqlCongTien = "UPDATE tai_khoan SET so_du = so_du + ? WHERE so_tai_khoan = ?";
        String sqlGhiLichSu = """
                INSERT INTO giao_dich (tai_khoan_nguon_id, tai_khoan_dich_id, so_tien, noi_dung)
                VALUES (
                    (SELECT id FROM tai_khoan WHERE so_tai_khoan = ?),
                    (SELECT id FROM tai_khoan WHERE so_tai_khoan = ?),
                    ?,
                    ?
                )
                """;

        try {
            // Bước 1: Trừ tiền tài khoản nguồn có kiểm tra điều kiện đủ số dư.
            try (PreparedStatement lenhTru = ketNoi.prepareStatement(sqlTruTien)) {
                lenhTru.setBigDecimal(1, soTien);
                lenhTru.setString(2, soTkNguon);
                lenhTru.setBigDecimal(3, soTien);
                int soDongTru = lenhTru.executeUpdate();
                if (soDongTru != 1) {
                    throw new SQLException("Tai khoan nguon khong ton tai hoac khong du so du.");
                }
            }

            // Bước 2: Cộng tiền vào tài khoản đích.
            try (PreparedStatement lenhCong = ketNoi.prepareStatement(sqlCongTien)) {
                lenhCong.setBigDecimal(1, soTien);
                lenhCong.setString(2, soTkDich);
                int soDongCong = lenhCong.executeUpdate();
                if (soDongCong != 1) {
                    throw new SQLException("Tai khoan dich khong ton tai.");
                }
            }

            // Bước 3: Lưu bản ghi lịch sử giao dịch.
            try (PreparedStatement lenhLichSu = ketNoi.prepareStatement(sqlGhiLichSu)) {
                lenhLichSu.setString(1, soTkNguon);
                lenhLichSu.setString(2, soTkDich);
                lenhLichSu.setBigDecimal(3, soTien);
                lenhLichSu.setString(4, noiDung);
                lenhLichSu.executeUpdate();
            }

            // Xác nhận lưu toàn bộ thay đổi khi cả 3 bước đều thành công.
            ketNoi.commit();
            System.out.println("Chuyen khoan thanh cong: " + soTien + " VND");
        } catch (SQLException loiGiaoDich) {
            // Hoàn tác toàn bộ thay đổi nếu bất kỳ bước nào gặp lỗi.
            ketNoi.rollback();
            System.err.println("Da rollback giao dich vi loi: " + loiGiaoDich.getMessage());
            throw loiGiaoDich;
        } finally {
            // Khôi phục lại chế độ autoCommit ban đầu của Connection.
            ketNoi.setAutoCommit(trangThaiAutoCommitCu);
        }
    }

    // Tra cứu và in số dư hiện tại của một tài khoản bằng PreparedStatement chống SQL Injection.
    public static void inThongTinTaiKhoan(Connection ketNoi, String soTaiKhoan) throws SQLException {
        String sqlTraCuu = "SELECT so_tai_khoan, chu_tai_khoan, so_du FROM tai_khoan WHERE so_tai_khoan = ?";

        // Dùng try-with-resources cho cả PreparedStatement và ResultSet.
        try (PreparedStatement lenh = ketNoi.prepareStatement(sqlTraCuu)) {
            lenh.setString(1, soTaiKhoan);

            try (ResultSet ketQua = lenh.executeQuery()) {
                if (ketQua.next()) {
                    String chuTaiKhoan = ketQua.getString("chu_tai_khoan");
                    BigDecimal soDu = ketQua.getBigDecimal("so_du");
                    System.out.println("Tai khoan " + soTaiKhoan + " (" + chuTaiKhoan + ") - So du: " + soDu);
                } else {
                    System.out.println("Khong tim thay tai khoan: " + soTaiKhoan);
                }
            }
        }
    }
}
