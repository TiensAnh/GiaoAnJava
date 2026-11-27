# Level 0 — Cổng Kiểm Tra Qua Cấp (Mastery Gate)

> **Quy tắc mở khóa Level 1:** Bạn chỉ chuyển sang [Level 1](../level-01-cu-phap-nen-tang/01-ly-thuyet.md) khi hoàn thành đủ bài tập tối thiểu ở [02-bai-tap.md](./02-bai-tap.md), đánh dấu đạt **100% Checklist** bên dưới và đạt **>= 80/100 điểm** ở Mini-project cuối cấp.

---

## 1. Checklist Kiến Thức Bắt Buộc (Phải Đạt 100%)

Tự kiểm tra — chỉ đánh dấu `[x]` khi bạn có thể giải thích rõ ràng mà không cần nhìn tài liệu:

- [ ] Phân biệt được **JDK**, **JRE**, **JVM** và biết lập trình viên cần cài cái nào.
- [ ] Giải thích được luồng `.java` → `javac` → `.class` (Bytecode) → `JVM` → kết quả.
- [ ] Tự kiểm tra được phiên bản Java bằng `java -version` và `javac -version`.
- [ ] Biết quy tắc đặt tên file trùng với tên `public class` và hiểu vai trò của `public static void main(String[] args)`.
- [ ] Biết tự biên dịch tách thư mục (`javac -d ...`) và chạy bằng `-cp`.
- [ ] Biết dùng `JShell` để thử nhanh biểu thức Java.
- [ ] Đọc hiểu và tự sửa được các lỗi biên dịch cơ bản (thiếu `;`, sai tên class, sai chữ ký `main`).

---

## 2. Câu Hỏi Kiểm Tra Hiểu Bản Chất (5 Câu)

Hãy tự trả lời trước khi mở xem đáp án gợi ý ở cuối mục:

1. Tại sao Java có thể "Viết một lần, chạy mọi nơi" (Write Once, Run Anywhere)?
2. Nếu một file có tên là `Hello.java` nhưng bên trong khai báo `public class XinChao`, chuyện gì sẽ xảy ra khi chạy `javac Hello.java`?
3. Lệnh `java Hello.class` đúng hay sai? Giải thích.
4. `JShell` khác gì với việc viết file `.java` thông thường?
5. Khi nào nên dùng `javac -encoding UTF-8`?

<details>
<summary>Xem đáp án đối chiếu</summary>

1. Vì `javac` biên dịch mã nguồn thành **Bytecode** (`.class`) độc lập với hệ điều hành; mỗi hệ điều hành có JVM riêng để thực thi Bytecode đó.
2. Báo lỗi biên dịch vì tên file phải trùng chính xác với tên `public class`.
3. **Sai.** Lệnh `java` nhận **tên class** (`java Hello`), không kèm đuôi `.class`.
4. `JShell` là công cụ REPL chạy từng dòng code tức thì để thử nghiệm nhanh, không cần tạo `class` và hàm `main`.
5. Khi mã nguồn chứa ký tự Unicode (như tiếng Việt có dấu) để tránh lỗi biên dịch hoặc sai ký tự trên các hệ điều hành có bảng mã mặc định khác UTF-8.

</details>

---

## 3. Mini-Project Cuối Cấp Level 0: "Thẻ Giới Thiệu Lập Trình Viên (CLI)"

### Đề bài
Xây dựng một ứng dụng console tên `TheGioiThieu.java` đặt trong cấu trúc thư mục tách biệt (`src/` và `out/`):
1. Khi khởi chạy:
   - Nếu người dùng truyền tên qua tham số dòng lệnh (`args`), sử dụng tên đó để chào mừng.
   - Nếu không truyền `args`, yêu cầu người dùng nhập **Họ tên** từ bàn phím bằng `Scanner`.
2. Tiếp tục hỏi người dùng nhập:
   - **Nghề nghiệp / Vai trò hiện tại**
   - **Mục tiêu sau khi xong Java Core**
3. In ra màn hình một **Thẻ Giới Thiệu** có khung viền đẹp, căn chỉnh rõ ràng bằng `printf` / `println`, hiển thị đầy đủ thông tin kèm dòng xác nhận phiên bản Java đang chạy (gợi ý: `System.getProperty("java.version")`).
4. Biên dịch bằng `javac -encoding UTF-8 -d out src/TheGioiThieu.java` và chạy bằng `java -cp out TheGioiThieu`.

---

## 4. Rubric Chấm Điểm Qua Cấp (Thang 100 Điểm)

| Tiêu chí | Điểm tối đa | Yêu cầu đạt điểm tối đa |
| :--- | :---: | :--- |
| **1. Cấu trúc & Biên dịch CLI** | 25 | Tách đúng `src/` và `out/`, biên dịch bằng `javac -d`, chạy bằng `java -cp` không lỗi. |
| **2. Xử lý `args` & `Scanner`** | 25 | Chạy mượt cả 2 trường hợp (có truyền `args` và không truyền `args`), không crash. |
| **3. Trình bày đầu ra & Định dạng** | 20 | Khung hiển thị gọn gàng, dùng hợp lý `printf`/`println`, in đúng phiên bản Java đang chạy. |
| **4. Chất lượng code & Comment** | 15 | Đặt tên biến rõ nghĩa, trình bày thụt lề chuẩn, có comment tiếng Việt ngắn gọn ở đầu file & các khối chính. |
| **5. Hoàn thành bài tập & Checklist** | 15 | Đạt tối thiểu 100% Phần A, 80% Phần B, 60% Phần C ở `02-bai-tap.md` và 100% Checklist. |
| **Tổng cộng** | **100** | **Đạt >= 80/100 → MỞ KHÓA LEVEL 1** |

### Tiêu chí loại trực tiếp (Chưa qua cấp nếu dính 1 trong các lỗi sau)
- Chương trình không biên dịch được bằng `javac`.
- Văng lỗi `ArrayIndexOutOfBoundsException` khi chạy không truyền `args`.
- Chép nguyên code mẫu mà không giải thích được từng dòng đang làm gì.
