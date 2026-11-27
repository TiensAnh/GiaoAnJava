// Chương trình mẫu Level 7: Minh họa Virtual Threads (Java 21) và CompletableFuture bất đồng bộ.
import java.time.Duration;
import java.time.Instant;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;

public class BaiMau02_VirtualThreadsVaCompletableFutureJava21 {

    // Điểm khởi đầu minh họa chạy 500 tác vụ I/O trên Virtual Threads và nối chuỗi CompletableFuture.
    public static void main(String[] args) {
        // Phần 1: Chạy 500 tác vụ giả lập chờ I/O 50ms bằng Virtual Threads (Java 21).
        AtomicInteger soTacVuHoanThanh = new AtomicInteger(0);
        Instant batDau = Instant.now();

        try (ExecutorService executorAo = Executors.newVirtualThreadPerTaskExecutor()) {
            for (int i = 0; i < 500; i++) {
                executorAo.submit(() -> {
                    nguAnToan(50);
                    soTacVuHoanThanh.incrementAndGet();
                });
            }
        }

        long thoiGianMs = Duration.between(batDau, Instant.now()).toMillis();
        System.out.printf("Virtual Threads hoan thanh %d tac vu I/O trong %d ms%n",
                soTacVuHoanThanh.get(), thoiGianMs);

        // Phần 2: Chạy song song 2 dịch vụ và gộp kết quả bằng CompletableFuture.
        CompletableFuture<String> tacVuTen = CompletableFuture.supplyAsync(() -> {
            nguAnToan(80);
            return "Nguyen Van An";
        });
        CompletableFuture<Integer> tacVuDiem = CompletableFuture.supplyAsync(() -> {
            nguAnToan(80);
            return 950;
        });

        String hoSoTongHop = tacVuTen
                .thenCombine(tacVuDiem, (ten, diem) -> String.format("Khach hang: %s | Diem tich luy: %d", ten, diem))
                .exceptionally(loi -> "Loi tai ho so: " + loi.getMessage())
                .join();

        System.out.println(hoSoTongHop);
    }

    // Hàm hỗ trợ giả lập thời gian chờ I/O và khôi phục cờ interrupt nếu bị ngắt.
    private static void nguAnToan(long miliGiay) {
        try {
            Thread.sleep(Duration.ofMillis(miliGiay));
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
