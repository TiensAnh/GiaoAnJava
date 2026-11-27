// Chương trình mẫu Level 3: Minh họa java.time (LocalDate, LocalDateTime, Period, Duration) và Regex.
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Period;
import java.time.format.DateTimeFormatter;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class BaiMau03_DateTimeVaRegex {

    // Điểm khởi đầu minh họa xử lý ngày giờ chuẩn java.time và trích xuất dữ liệu bằng Regex.
    public static void main(String[] args) {
        // Định dạng và tính khoảng cách ngày bằng LocalDate & Period.
        DateTimeFormatter dinhDangNgay = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        LocalDate ngaySinh = LocalDate.parse("15/08/2000", dinhDangNgay);
        LocalDate homNay = LocalDate.of(2026, 11, 27);
        Period khoangTuoi = Period.between(ngaySinh, homNay);
        System.out.printf("Tuoi tinh den %s: %d tuoi %d thang %d ngay%n",
                homNay.format(dinhDangNgay), khoangTuoi.getYears(), khoangTuoi.getMonths(), khoangTuoi.getDays());

        // Tính thời lượng giữa hai mốc thời gian bằng Duration.
        LocalDateTime gioVao = LocalDateTime.of(2026, 11, 27, 8, 15);
        LocalDateTime gioRa = LocalDateTime.of(2026, 11, 27, 11, 45);
        Duration thoiLuong = Duration.between(gioVao, gioRa);
        System.out.printf("Thoi luong lam viec: %d gio %d phut%n",
                thoiLuong.toHours(), thoiLuong.toMinutesPart());

        // Kiểm tra mã giao dịch bằng Regex biên dịch sẵn.
        Pattern mauMaGd = Pattern.compile("^GD\\d{4}$");
        System.out.println("GD2026 hop le? " + mauMaGd.matcher("GD2026").matches());
        System.out.println("GD12A  hop le? " + mauMaGd.matcher("GD12A").matches());

        // Trích xuất toàn bộ số điện thoại từ một đoạn văn bản bằng Matcher.find().
        String vanBan = "Lien he An: 0912345678 hoac ho tro ky thuat: 0987654321.";
        Pattern mauSdt = Pattern.compile("\\b0\\d{9}\\b");
        Matcher boKhop = mauSdt.matcher(vanBan);

        System.out.print("Cac so dien thoai tim thay: ");
        while (boKhop.find()) {
            System.out.print(boKhop.group() + "  ");
        }
        System.out.println();
    }
}
