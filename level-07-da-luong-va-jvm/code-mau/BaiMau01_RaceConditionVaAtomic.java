// Chương trình mẫu Level 7: Minh họa Race Condition và cách khắc phục an toàn bằng AtomicInteger.
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;

public class BaiMau01_RaceConditionVaAtomic {

    // Bộ đếm thường (không an toàn đa luồng) và bộ đếm nguyên tử (an toàn đa luồng).
    private static int demKhongAnToan = 0;
    private static final AtomicInteger demAnToan = new AtomicInteger(0);

    // Điểm khởi đầu chạy 10 luồng song song để so sánh kết quả giữa int thường và AtomicInteger.
    public static void main(String[] args) {
        int soLuong = 10;
        int soLanTangMoiLuong = 10_000;
        int kyVong = soLuong * soLanTangMoiLuong;

        // Dùng try-with-resources trên ExecutorService (Java 19+ tự chờ và đóng pool an toàn).
        try (ExecutorService pool = Executors.newFixedThreadPool(soLuong)) {
            for (int i = 0; i < soLuong; i++) {
                pool.submit(() -> {
                    for (int j = 0; j < soLanTangMoiLuong; j++) {
                        demKhongAnToan++;
                        demAnToan.incrementAndGet();
                    }
                });
            }
        }

        System.out.println("Gia tri ky vong            : " + kyVong);
        System.out.println("int thuong (bi race)       : " + demKhongAnToan);
        System.out.println("AtomicInteger (chinh xac)  : " + demAnToan.get());
    }
}
