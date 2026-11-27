# Level 7 — Hệ Thống Bài Tập (Cơ Bản → Nâng Cao)

> **Quy tắc làm bài:**
> - Làm lần lượt từ **Phần A → Phần B → Phần C**.
> - Yêu cầu tối thiểu để tốt nghiệp khóa Java Core: **100% Phần A (5/5)**, **80% Phần B (tối thiểu 3/4)**, **60% Phần C (tối thiểu 2/3)**.
> - Chỉ tham khảo [code-mau](../../level-07-da-luong-va-jvm/code-mau/) sau khi đã tự giải.

---

## Phần A — Cơ Bản (Bắt buộc 5/5)

### Bài A1: Tái hiện và Khắc phục Race Condition
- **Yêu cầu:** Tạo 10 luồng cùng tăng một bộ đếm lên 10.000 lần (kỳ vọng tổng = `100.000`).
  1. Chạy với biến `int` thường để tận mắt thấy kết quả bị thiếu (< `100.000`).
  2. Sửa lại bằng `AtomicInteger` (và thử thêm 1 bản dùng `synchronized`) để đạt chính xác `100.000`.

### Bài A2: Quản lý tác vụ song song với `ExecutorService`
- **Yêu cầu:** Dùng `try (ExecutorService pool = Executors.newFixedThreadPool(4))` để gửi 10 tác vụ `Callable<Integer>` tính tổng các đoạn số khác nhau, thu kết quả từ danh sách `Future<Integer>` và cộng thành tổng cuối cùng.

### Bài A3: Trải nghiệm Virtual Threads trên Java 21
- **Yêu cầu:** Dùng `Executors.newVirtualThreadPerTaskExecutor()` chạy song song **1.000 tác vụ** giả lập chờ I/O (`Thread.sleep(Duration.ofMillis(100))`). Đo tổng thời gian chạy bằng `System.nanoTime()` hoặc `Instant.now()` và so sánh với việc chạy tuần tự.

### Bài A4: Tự tạo Custom Annotation & đọc bằng Reflection
- **Yêu cầu:** Tạo annotation `@KiemThu(moTa = "...")` với `@Retention(RetentionPolicy.RUNTIME)` và `@Target(ElementType.METHOD)`.
  - Gắn lên 2 trong 3 hàm của một class mẫu, rồi viết hàm dùng Reflection tự quét và chỉ chạy các hàm có gắn `@KiemThu` (mô phỏng mini JUnit!).

### Bài A5: Đóng gói và chạy Executable JAR
- **Yêu cầu:** Lấy 1 chương trình nhỏ đã viết (ví dụ từ Level 3 hoặc Level 5), biên dịch vào `out/`, đóng gói bằng `jar cfe app.jar ... -C out .` và chạy thành công bằng `java -jar app.jar`.

---

## Phần B — Trung Bình (Tối thiểu 3/4)

### Bài B1: Nối chuỗi bất đồng bộ với `CompletableFuture`
- **Yêu cầu:** Giả lập 3 dịch vụ chạy song song:
  1. `layThongTinNguoiDung(id)` (mất 200ms)
  2. `layLichSuDonHang(id)` (mất 300ms)
  3. `layDiemTichLuy(id)` (mất 150ms)
  - Dùng `CompletableFuture.supplyAsync(...)` + `CompletableFuture.allOf(...)` để tổng hợp thành một đối tượng `HoSoTongHop` trong ~300ms thay vì 650ms, có kèm `.exceptionally(...)` khi 1 dịch vụ lỗi.

### Bài B2: Tái hiện và Phòng tránh Deadlock
- **Yêu cầu:** Mô phỏng chuyển tiền đồng thời giữa 2 tài khoản A → B và B → A.
  - Khắc phục triệt để nguy cơ Deadlock bằng cách luôn sắp xếp thứ tự khóa theo `maTaiKhoan` (hoặc dùng `ReentrantLock.tryLock`).

### Bài B3: Đếm tần suất từ đa luồng an toàn với `ConcurrentHashMap`
- **Yêu cầu:** Cho 10 file văn bản (hoặc 10 đoạn văn lớn). Dùng `ExecutorService` xử lý song song và cập nhật vào một `ConcurrentHashMap<String, LongAdder>` (hoặc `merge`) dùng chung, đảm bảo không mất dữ liệu và không cần `synchronized` toàn bộ bảng.

### Bài B4: Khảo sát bộ nhớ Heap JVM bằng `Runtime`
- **Yêu cầu:** Viết chương trình in ra `maxMemory`, `totalMemory`, `freeMemory` của JVM; thử chạy với cờ `-Xmx128m` (`java -Xmx128m ...`) và quan sát sự thay đổi thông số bộ nhớ.

---

## Phần C — Nâng Cao (Tối thiểu 2/3)

### Bài C1: Mô hình Producer – Consumer với `BlockingQueue`
- **Yêu cầu:** Xây dựng hệ thống hàng đợi xử lý đơn hàng dùng `ArrayBlockingQueue<DonHang>(10)`:
  - 2 luồng Producer sinh đơn hàng liên tục.
  - 3 luồng Consumer lấy đơn ra xử lý và ghi nhận kết quả.
  - Cơ chế dừng gọn gàng (*graceful shutdown*) bằng tín hiệu kết thúc (*Poison Pill*) không bỏ sót đơn nào trong hàng đợi.

### Bài C2: Bộ kiểm tra dữ liệu (Mini Validator Framework) bằng Annotation + Reflection
- **Yêu cầu:** Tự tạo 2 annotation `@KhongDeTrong` và `@KhoangGiaTri(min = ..., max = ...)`.
  - Viết lớp `BoKiemTraDoiTuong.kiemTra(Object obj)` dùng Reflection duyệt toàn bộ `DeclaredFields`, kiểm tra các trường có gắn annotation tương ứng và trả về `List<String>` các lỗi vi phạm.

### Bài C3: So sánh thực nghiệm Platform Thread Pool vs Virtual Threads (Java 21)
- **Yêu cầu:** Viết benchmark nhỏ chạy **2.000 tác vụ I/O giả lập** (`Thread.sleep(50ms)`) bằng:
  1. `Executors.newFixedThreadPool(50)`
  2. `Executors.newVirtualThreadPerTaskExecutor()`
  - In bảng so sánh thời gian hoàn thành và giải thích bằng comment tại sao có sự chênh lệch lớn như vậy.
