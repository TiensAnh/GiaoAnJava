// Chương trình mẫu Level 9: Minh họa Constructor Injection, @Primary/@Qualifier, @PostConstruct/@PreDestroy và @ConfigurationProperties dạng Java record.
package vn.hocjava.level09;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;

// Khai báo lớp bao chứa các thành phần mẫu trong cùng một file tham khảo.
public class BaiMau01_ConstructorDiVaConfigProperties {

    // Ánh xạ nhóm cấu hình app.thong-bao từ application.yml thành Java record bất biến.
    @ConfigurationProperties(prefix = "app.thong-bao")
    public record ThongBaoProperties(
            String kenhMacDinh,
            int soLanThuLaiToiDa,
            long nguongCanhBaoChamMs
    ) {
    }

    // Giao diện trừu tượng cho các kênh gửi thông báo.
    public interface KenhThongBao {
        void gui(String nguoiNhan, String noiDung);
    }

    // Kênh gửi Email được đánh dấu @Primary làm lựa chọn mặc định khi tiêm phụ thuộc.
    @Component("emailKenhThongBao")
    @Primary
    public static class EmailKenhThongBao implements KenhThongBao {

        private static final Logger log = LoggerFactory.getLogger(EmailKenhThongBao.class);

        // Thực hiện gửi thông báo qua kênh Email bằng SLF4J.
        @Override
        public void gui(String nguoiNhan, String noiDung) {
            log.info("[EMAIL] Gui toi '{}' | Noi dung: {}", nguoiNhan, noiDung);
        }
    }

    // Kênh gửi SMS được định danh rõ tên Bean để chọn bằng @Qualifier.
    @Component("smsKenhThongBao")
    public static class SmsKenhThongBao implements KenhThongBao {

        private static final Logger log = LoggerFactory.getLogger(SmsKenhThongBao.class);

        // Thực hiện gửi thông báo qua kênh SMS bằng SLF4J.
        @Override
        public void gui(String nguoiNhan, String noiDung) {
            log.info("[SMS] Gui toi '{}' | Noi dung: {}", nguoiNhan, noiDung);
        }
    }

    // Tầng nghiệp vụ điều phối thông báo dùng 100% Constructor Injection với trường private final.
    @Service
    public static class ThongBaoService {

        private static final Logger log = LoggerFactory.getLogger(ThongBaoService.class);

        private final KenhThongBao kenhMacDinh;
        private final KenhThongBao kenhSms;
        private final ThongBaoProperties cauHinh;

        // Spring tự động tiêm các Bean phù hợp qua constructor duy nhất mà không cần @Autowired.
        public ThongBaoService(
                KenhThongBao kenhMacDinh,
                @Qualifier("smsKenhThongBao") KenhThongBao kenhSms,
                ThongBaoProperties cauHinh
        ) {
            this.kenhMacDinh = kenhMacDinh;
            this.kenhSms = kenhSms;
            this.cauHinh = cauHinh;
        }

        // Chạy tự động ngay sau khi Bean được khởi tạo và tiêm đủ phụ thuộc.
        @PostConstruct
        public void khoiTaoService() {
            log.info(
                    "Khoi tao ThongBaoService thanh cong (kenhMacDinh={}, thuLaiToiDa={})",
                    cauHinh.kenhMacDinh(),
                    cauHinh.soLanThuLaiToiDa()
            );
        }

        // Gửi thông báo qua kênh mặc định (@Primary) hoặc kênh SMS (@Qualifier) tùy mức độ khẩn.
        public void guiThongBao(String nguoiNhan, String noiDung, boolean khanCap) {
            boolean laVirtualThread = Thread.currentThread().isVirtual();
            log.debug("Dang xu ly gui thong bao tren luong {} (isVirtual={})",
                    Thread.currentThread().getName(), laVirtualThread);

            if (khanCap) {
                kenhSms.gui(nguoiNhan, noiDung);
            } else {
                kenhMacDinh.gui(nguoiNhan, noiDung);
            }
        }

        // Chạy tự động ngay trước khi Spring ApplicationContext đóng lại.
        @PreDestroy
        public void donDepTruocKhiTat() {
            log.info("Dang dong ThongBaoService va giai phong tai nguyen.");
        }
    }
}
