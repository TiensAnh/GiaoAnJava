# Level 7 — Cổng Kiểm Tra Tốt Nghiệp Java Core (Final Mastery Gate)

> **Cột mốc tốt nghiệp:** Khi vượt qua cổng kiểm tra Level 7 (**100% Checklist** + **>= 80/100 điểm** Capstone Project), bạn chính thức hoàn thành lộ trình **Java Core từ con số 0 đến thành thạo (Java 21 LTS)** và đủ nền tảng vững chắc để bước sang **Spring Boot, SQL/JPA, Microservices hoặc Android**.

---

## 1. Checklist Kiến Thức Tốt Nghiệp (Phải Đạt 100%)

- [ ] Giải thích được Race Condition, Deadlock và biết cách phòng tránh (`Atomic*`, `synchronized`, `ReentrantLock`, `ConcurrentHashMap`).
- [ ] Thành thạo `ExecutorService` (`try-with-resources`), `Callable`/`Future` và `CompletableFuture`.
- [ ] Giải thích rõ sự khác nhau giữa **Platform Thread** và **Virtual Thread (Java 21)**, biết khi nào nên dùng loại nào.
- [ ] Trình bày được cấu trúc bộ nhớ **JVM** (Stack vs Heap, Young/Old Gen), nguyên lý **Garbage Collection** và nguyên nhân gây Memory Leak trong Java.
- [ ] Viết được Custom Annotation (`@Retention(RUNTIME)`) và đọc/xử lý bằng Reflection cơ bản.
- [ ] Tự biên dịch, đóng gói thành **Executable JAR** và chạy độc lập bằng `java -jar`.

---

## 2. Câu Hỏi Phỏng Vấn Java Core Cấp Độ Mid/Junior (6 Câu)

1. Tại sao `volatile` không đủ để bảo vệ phép toán `count++` khi nhiều luồng cùng chạy?
2. Khi nào **Virtual Threads (Java 21)** giúp tăng tốc vượt trội, và khi nào chúng **không** nhanh hơn Platform Thread?
3. Phân biệt `StackOverflowError` và `OutOfMemoryError` trong JVM.
4. Tại sao nói "Java có Garbage Collector nhưng vẫn bị Memory Leak"? Cho 1 ví dụ cụ thể.
5. `ConcurrentHashMap` khác gì `Collections.synchronizedMap(new HashMap<>())` về mặt hiệu năng?
6. Tại sao Spring Boot hay JUnit cần gắn `@Retention(RetentionPolicy.RUNTIME)` cho các Annotation của chúng?

<details>
<summary>Xem đáp án đối chiếu</summary>

1. Vì `count++` gồm 3 bước không nguyên tử (đọc → cộng 1 → ghi lại). `volatile` chỉ đảm bảo thấy giá trị mới nhất, không ngăn 2 luồng cùng đọc 1 giá trị cũ rồi ghi đè nhau. Phải dùng `AtomicInteger` hoặc khóa.
2. Vượt trội với tác vụ **I/O-bound** (chờ mạng, DB, file) vì JVM tự giải phóng Carrier Thread trong lúc luồng ảo đang chờ. Với tác vụ **CPU-bound** (tính toán thuần túy dùng 100% nhân CPU), Virtual Threads không tạo thêm nhân CPU nên không nhanh hơn.
3. `StackOverflowError` xảy ra khi bộ nhớ **Stack** của 1 luồng bị tràn (thường do đệ quy không có điểm dừng); `OutOfMemoryError` xảy ra khi **Heap** hết dung lượng cấp phát đối tượng mới.
4. GC chỉ thu hồi đối tượng **không còn tham chiếu**. Nếu bạn liên tục thêm đối tượng vào một `static Map` / cache không có giới hạn xóa, tham chiếu vẫn còn nên GC không bao giờ dọn được → tràn Heap.
5. `synchronizedMap` khóa **toàn bộ** bảng cho mỗi thao tác (đọc cũng chặn đọc/ghi); `ConcurrentHashMap` cho phép đọc không khóa và chỉ khóa cục bộ ở mức từng bucket/node khi ghi → thông lượng cao hơn rất nhiều.
6. Vì mặc định retention của Annotation là `CLASS` (bị bỏ qua lúc chạy). Phải có `RUNTIME` thì JVM mới giữ lại trong bộ nhớ để Reflection đọc được khi ứng dụng đang chạy.

</details>

---

## 3. Capstone Project Tốt Nghiệp: "Hệ Thống Xử Lý Lô Tác Vụ Đồng Thời (Java 21 Batch Processor)"

### Đề bài
Xây dựng một ứng dụng hoàn chỉnh hội tụ **tất cả kiến thức Level 0 → Level 7** và đóng gói thành file **`batch-processor.jar`** chạy độc lập:

1. **Đầu vào:** Một thư mục chứa tối thiểu 10 file CSV dữ liệu giao dịch (`batch-01.csv` → `batch-10.csv`, mỗi file có cả dòng hợp lệ và một vài dòng lỗi cố tình).
2. **Xử lý đồng thời bằng Virtual Threads (Java 21):**
   - Dùng `Files.walk` tìm tất cả file `.csv` trong thư mục đầu vào.
   - Dùng `Executors.newVirtualThreadPerTaskExecutor()` đọc & xử lý song song tất cả các file cùng lúc (mỗi file 1 Virtual Thread).
   - Validate từng bản ghi bằng **Custom Annotation + Reflection** (ví dụ `@KhongDeTrong`, `@SoDuong`) hoặc Regex + `BigDecimal`.
   - Tổng hợp kết quả an toàn đa luồng bằng `ConcurrentHashMap<String, BigDecimal>` (doanh thu theo danh mục) và `AtomicInteger` (đếm tổng dòng hợp lệ / dòng lỗi).
3. **Báo cáo & Lưu trữ bền vững (NIO.2 + Stream API):**
   - Dùng **Stream API** sắp xếp Top danh mục doanh thu cao nhất.
   - Xuất báo cáo tổng hợp ra file `output/bao-cao-tong-hop.txt` bằng kỹ thuật **Atomic Save** (UTF-8), ghi rõ tổng thời gian xử lý (ms) và thông số bộ nhớ JVM đã dùng.
   - Ghi toàn bộ các dòng lỗi kèm tên file & số dòng vào `output/errors.log`.
4. **Đóng gói phát hành:**
   - Biên dịch sạch theo cấu trúc package chuẩn, đóng gói thành `batch-processor.jar` và chạy thử thành công từ terminal bằng `java -jar batch-processor.jar <thu_muc_input>`.

---

## 4. Rubric Chấm Điểm Tốt Nghiệp (Thang 100 Điểm)

| Tiêu chí | Điểm tối đa | Yêu cầu đạt điểm tối đa |
| :--- | :---: | :--- |
| **1. Đa luồng an toàn & Virtual Threads (Java 21)** | 25 | Dùng chuẩn `newVirtualThreadPerTaskExecutor()`, `ConcurrentHashMap`, `AtomicInteger`, không Race Condition / không Deadlock. |
| **2. Tích hợp kiến thức lõi (OOP, Stream, NIO.2, `BigDecimal`)** | 25 | Thiết kế OOP sạch, đọc/ghi NIO.2 `try-with-resources`, tính tiền bằng `BigDecimal`, thống kê bằng Stream API. |
| **3. Reflection / Annotation & Xử lý lỗi** | 15 | Có áp dụng Custom Annotation + Reflection hợp lý, tách log lỗi sạch sẽ không làm chết các luồng khác. |
| **4. Đóng gói JAR & Chạy thực tế qua CLI** | 20 | Đóng gói `batch-processor.jar` thành công, nhận tham số `args`, chạy mượt bằng `java -jar`. |
| **5. Hoàn thành bài tập & Checklist** | 15 | Đạt tối thiểu 100% Phần A, 80% Phần B, 60% Phần C ở `02-bai-tap.md` và 100% Checklist. |
| **Tổng cộng** | **100** | **Đạt >= 80/100 → HOÀN THÀNH TOÀN BỘ JAVA CORE!** |

### Tiêu chí loại trực tiếp
- Dữ liệu tổng hợp bị sai lệch giữa các lần chạy do Race Condition.
- Quên đóng `ExecutorService` hoặc luồng đọc file khiến chương trình bị treo không thoát.
- Không đóng gói và chạy được bằng `java -jar`.
