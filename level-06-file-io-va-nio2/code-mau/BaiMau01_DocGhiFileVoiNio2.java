// Chương trình mẫu Level 6: Minh họa đọc/ghi văn bản UTF-8, Atomic Save và Files.lines() với NIO.2.
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.stream.Stream;

public class BaiMau01_DocGhiFileVoiNio2 {

    // Điểm khởi đầu minh họa ghi file an toàn và đọc theo dòng bằng NIO.2 trên thư mục cục bộ.
    public static void main(String[] args) throws IOException {
        Path thuMucThu = Path.of("level-06-file-io-va-nio2", "code-mau", "du-lieu-thu");
        Path fileGoc = thuMucThu.resolve("nhat-ky.txt");

        try {
            // Đảm bảo thư mục cha tồn tại trước khi ghi file.
            Files.createDirectories(thuMucThu);

            String noiDung = """
                    [INFO] Khoi dong ung dung Java 21
                    [WARN] Dung luong bo nho tam dat 80%
                    [ERROR] Khong tim thay ma san pham SP999
                    [INFO] Hoan tat phien lam viec
                    """;

            // Ghi dữ liệu bằng kỹ thuật Atomic Save (ghi file tạm trước rồi thay thế).
            ghiFileAnToan(fileGoc, noiDung);

            // Đọc file theo dạng Stream (lazy) và lọc các dòng chứa [ERROR].
            try (Stream<String> cacDong = Files.lines(fileGoc, StandardCharsets.UTF_8)) {
                List<String> dongLoi = cacDong
                        .filter(dong -> dong.contains("[ERROR]"))
                        .toList();
                System.out.println("So dong loi tim thay: " + dongLoi.size());
                dongLoi.forEach(System.out::println);
            }
        } finally {
            // Dọn dẹp file thử nghiệm để giữ sạch thư mục code mẫu.
            Files.deleteIfExists(fileGoc);
            Files.deleteIfExists(thuMucThu);
        }
    }

    // Ghi nội dung vào file tạm trước rồi chuyển sang file đích để tránh hỏng dữ liệu giữa chừng.
    public static void ghiFileAnToan(Path fileDich, String noiDung) throws IOException {
        Path fileTam = fileDich.resolveSibling(fileDich.getFileName() + ".tmp");
        Files.writeString(fileTam, noiDung, StandardCharsets.UTF_8);
        Files.move(fileTam, fileDich, StandardCopyOption.REPLACE_EXISTING);
    }
}
