// Chương trình mẫu Level 7: Minh họa Custom Annotation (@Retention RUNTIME) và Reflection cơ bản.
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import java.lang.reflect.Method;

public class BaiMau03_CustomAnnotationVaReflection {

    // Điểm khởi đầu minh họa bộ chạy kiểm thử mini (giống JUnit) bằng Reflection.
    public static void main(String[] args) throws Exception {
        BoKiemThuMau doiTuongTest = new BoKiemThuMau();
        Class<?> lop = doiTuongTest.getClass();

        int soBaiPass = 0;

        // Quét toàn bộ phương thức khai báo trong lớp để tìm các hàm gắn @KiemThuTuDong.
        for (Method phuongThuc : lop.getDeclaredMethods()) {
            if (phuongThuc.isAnnotationPresent(KiemThuTuDong.class)) {
                KiemThuTuDong thongTin = phuongThuc.getAnnotation(KiemThuTuDong.class);
                System.out.printf("Dang chay: %s (%s)... ", phuongThuc.getName(), thongTin.moTa());

                // Gọi thực thi phương thức động lúc chạy bằng Reflection.
                phuongThuc.invoke(doiTuongTest);
                System.out.println("PASS");
                soBaiPass++;
            }
        }

        System.out.println("Tong so bai kiem thu da chay thanh cong: " + soBaiPass);
    }
}

// Custom Annotation đánh dấu các hàm kiểm thử cần được chạy tự động lúc runtime.
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.METHOD)
@interface KiemThuTuDong {
    String moTa() default "";
}

// Lớp mẫu chứa cả hàm có gắn annotation kiểm thử và hàm phụ không gắn.
class BoKiemThuMau {

    @KiemThuTuDong(moTa = "Kiem tra phep cong co ban")
    public void testPhepCong() {
        if (2 + 3 != 5) {
            throw new AssertionError("Phep cong sai");
        }
    }

    @KiemThuTuDong(moTa = "Kiem tra chuoi khong rong")
    public void testChuoiHopLe() {
        String s = "Java 21";
        if (s.isBlank()) {
            throw new AssertionError("Chuoi bi rong");
        }
    }

    // Hàm hỗ trợ không gắn @KiemThuTuDong nên bộ chạy Reflection sẽ bỏ qua.
    public void hamHoTroKhongChay() {
        System.out.println("Ham nay se khong tu dong chay.");
    }
}
