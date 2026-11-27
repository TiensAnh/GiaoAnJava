# Level 7 — Đa Luồng, Virtual Threads (Java 21), JVM & Thành Thạo Thực Chiến

> **Mục tiêu cấp độ:** Làm chủ lập trình đa luồng an toàn (`ExecutorService`, `CompletableFuture`, `Atomic*`, `ConcurrentHashMap`), ứng dụng **Virtual Threads của Java 21**, hiểu sâu kiến trúc bộ nhớ **JVM & Garbage Collection**, hiểu cơ chế **Annotation & Reflection** đứng sau các framework như Spring/JUnit, và biết đóng gói ứng dụng thành file **JAR** chạy độc lập.

---

## 1. Đa Luồng Cơ Bản & Các Bẫy Đồng Thời

- **Process vs Thread:** Một ứng dụng Java chạy là 1 Process; bên trong có thể chạy nhiều **Thread** (luồng) cùng chia sẻ bộ nhớ Heap nhưng mỗi luồng có Stack riêng.
- **`Runnable` vs `Callable<V>`:** `Runnable` không trả về giá trị và không ném Checked Exception; `Callable<V>` trả về kết quả `V` qua `Future<V>` và có thể ném Exception.
- **2 Lỗi kinh điển trong đa luồng:**
  1. **Race Condition (Tranh chấp dữ liệu):** Nhiều luồng cùng đọc-sửa-ghi 1 biến (ví dụ `dem++`) cùng lúc làm mất cập nhật.
     - *Cách khắc phục:* Dùng `synchronized`, `ReentrantLock`, các lớp nguyên tử (`AtomicInteger`, `AtomicLong`, `LongAdder` — tối ưu khi nhiều luồng cộng dồn liên tục), hoặc cấu trúc an toàn luồng (`ConcurrentHashMap`, `CopyOnWriteArrayList`, `BlockingQueue` như `ArrayBlockingQueue` với `put()`/`take()` cho mô hình Producer–Consumer).
  2. **Deadlock (Khóa chết):** Luồng A giữ khóa 1 chờ khóa 2, trong khi Luồng B giữ khóa 2 chờ khóa 1 → đứng hình vĩnh viễn.
     - *Cách phòng tránh:* Luôn khóa tài nguyên theo một thứ tự cố định, hoặc dùng `tryLock(timeout)` trên `ReentrantLock`.
- **`volatile`:** Đảm bảo giá trị biến luôn được đọc/ghi thẳng lên bộ nhớ chính (tính *visibility*), nhưng **không** đảm bảo tính nguyên tử cho phép toán ghép như `dem++`.

---

## 2. `ExecutorService` & `CompletableFuture`

Trong thực tế **không tự tạo `new Thread()` thủ công bừa bãi**, mà quản lý qua `ExecutorService` (từ Java 19+, `ExecutorService` cài `AutoCloseable` nên dùng được trực tiếp trong `try-with-resources`!):
- `Executors.newFixedThreadPool(n)`: Nhóm `n` luồng cố định, phù hợp tác vụ nặng CPU (*CPU-bound*). Gửi `Callable<V>` qua `pool.submit(...)` trả về `Future<V>`, gọi `future.get()` để nhận kết quả.
- **`CompletableFuture<T>`:** Lập trình bất đồng bộ theo chuỗi không chặn luồng chính:
  - `supplyAsync(...)` → chạy bất đồng bộ có trả về kết quả.
  - `thenApply(...)` / `thenCompose(...)` / `thenCombine(...)` → biến đổi hoặc gộp kết quả khi xong.
  - `allOf(...)` → đợi nhiều tác vụ song song cùng hoàn tất; dùng `.join()` để chờ lấy kết quả cuối.
  - `exceptionally(...)` → xử lý lỗi gọn gàng trong chuỗi bất đồng bộ.
- **Tạm dừng luồng & đo thời gian:** `Thread.sleep(Duration.ofMillis(...))` (Java 19+) và đo bằng `Instant.now()` + `Duration.between(...)` hoặc `System.nanoTime()`.

---

## 3. Virtual Threads (Java 21 — JEP 444)

Đây là bước ngoặt lớn nhất của Java 21 về hiệu năng đồng thời:

| Tiêu chí | Platform Thread (Truyền thống) | Virtual Thread (Java 21) |
| :--- | :--- | :--- |
| **Ánh xạ OS** | 1:1 với luồng hệ điều hành | N:M — do **JVM** lập lịch lên các Carrier Thread |
| **Tài nguyên** | Nặng (~1 MB stack/luồng), chỉ nên tạo vài trăm | Siêu nhẹ (vài KB), có thể tạo **hàng chục nghìn → hàng trăm nghìn** luồng |
| **Phù hợp nhất** | Tác vụ tính toán nặng CPU (*CPU-bound*) | Tác vụ chờ I/O (*I/O-bound*: gọi HTTP, đọc DB, đọc file) |
| **Cách tạo** | `Executors.newFixedThreadPool(n)` | `Executors.newVirtualThreadPerTaskExecutor()` hoặc `Thread.startVirtualThread(...)` |

> **Lưu ý quan trọng:** Không dùng pool cố định cho Virtual Threads (tạo mới mỗi tác vụ vì chúng cực rẻ), và tránh giữ `synchronized` quanh tác vụ I/O dài (gây *pinning* trên Java 21 — nên ưu tiên `ReentrantLock`).

---

## 4. Kiến Trúc Bộ Nhớ JVM & Garbage Collection (GC)

- **Stack (Riêng từng Thread):** Lưu các lời gọi hàm (*Stack Frame*), biến cục bộ nguyên thủy và địa chỉ tham chiếu. Quá sâu (đệ quy vô hạn) → `StackOverflowError`.
- **Heap (Dùng chung mọi Thread):** Lưu toàn bộ **Object** và mảng. Chia thành **Young Generation** (Eden, Survivor — nơi object mới sinh ra và chết nhanh) và **Old Generation** (object sống lâu). Đầy Heap → `OutOfMemoryError`.
- **Garbage Collector (GC):** Tự động thu hồi các đối tượng không còn bất kỳ tham chiếu nào từ GC Roots. Mặc định trên Java 21 là **G1GC** (cân bằng thông lượng và độ trễ); khi cần độ trễ siêu thấp (< 1ms) có **Generational ZGC** (`-XX:+UseZGC -XX:+ZGenerational`).
- **Memory Leak vẫn có thể xảy ra trong Java!** Ví dụ: một `static List` hoặc `Map` cứ `.add()` mãi mà không bao giờ xóa, hoặc quên đóng luồng/kết nối → GC không thể thu hồi vì vẫn còn tham chiếu.
- **Quan sát & giới hạn Heap JVM:** Dùng `Runtime.getRuntime()` để đọc `maxMemory()`, `totalMemory()`, `freeMemory()` (đơn vị byte); truyền cờ `-Xmx128m` lúc chạy `java -Xmx128m ...` để giới hạn Heap tối đa là 128 MB.

---

## 5. Custom Annotation & Reflection Cơ Bản

Đây là cơ chế cốt lõi giúp Spring Boot (`@Service`, `@Autowired`), Jackson và JUnit (`@Test`) hoạt động:
- **Custom Annotation:** Khai báo bằng `@interface`, kèm `@Retention(RetentionPolicy.RUNTIME)` (giữ lại lúc chạy để Reflection đọc được) và `@Target(ElementType.METHOD / FIELD / TYPE)`.
- **Reflection (`java.lang.reflect`):** Cho phép kiểm tra thông tin Class, Field, Method, Annotation và tương tác động lúc chạy:
  - Trên phương thức: `lop.getDeclaredMethods()`, `isAnnotationPresent(...)`, `getAnnotation(...)`, `method.invoke(obj)`.
  - Trên thuộc tính: `lop.getDeclaredFields()`, `field.setAccessible(true)` (để đọc trường `private`), `field.get(obj)`.
- **Nguyên tắc dùng:** Chỉ dùng Reflection ở tầng framework/thư viện hoặc công cụ nội bộ; tránh lạm dụng trong logic nghiệp vụ vì chậm hơn gọi trực tiếp và khó theo dõi lúc biên dịch.

---

## 6. Đóng Gói Ứng Dụng Thành Executable JAR

Để gửi ứng dụng Java chạy độc lập trên bất kỳ máy nào có JVM:
```powershell
# 1. Biên dịch mã nguồn vào thư mục out
javac -encoding UTF-8 -d out src/Main.java

# 2. Đóng gói thành file JAR chỉ định lớp chứa hàm main (-e)
jar cfe ung-dung.jar Main -C out .

# 3. Chạy ứng dụng từ file JAR
java -jar ung-dung.jar
```

---

## 7. Nguồn Tham Khảo Đã Đối Chiếu

- Oracle Dev.java — *Virtual Threads (Java 21)*: https://dev.java/learn/new-features/virtual-threads/
- OpenJDK JEP 444 — *Virtual Threads*: https://openjdk.org/jeps/444
- Oracle JDK 21 — *HotSpot Virtual Machine Garbage Collection Tuning Guide*: https://docs.oracle.com/en/java/javase/21/gctuning/
- Oracle Java Tutorials — *Concurrency & Reflection*: https://docs.oracle.com/javase/tutorial/essential/concurrency/
- Baeldung — *Guide to CompletableFuture*: https://www.baeldung.com/java-completablefuture
