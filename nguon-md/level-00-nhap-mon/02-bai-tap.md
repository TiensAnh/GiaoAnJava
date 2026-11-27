# Level 0 — Hệ Thống Bài Tập (Cơ Bản → Nâng Cao)

> **Quy tắc làm bài:**
> - Làm lần lượt từ **Phần A → Phần B → Phần C**.
> - Yêu cầu đạt tối thiểu để mở cổng qua cấp: **100% Phần A**, **80% Phần B (tối thiểu 3/4 bài)**, **60% Phần C (tối thiểu 2/3 bài)**.
> - Tự tạo thư mục làm bài của riêng bạn (ví dụ `bai-lam/level-00/`) và chỉ xem thư mục [code-mau](./code-mau/) sau khi đã tự thử sức.

---

## Phần A — Cơ Bản (Bắt buộc 5/5)

### Bài A1: Kiểm tra môi trường JDK 21
- **Yêu cầu:** Mở terminal, chạy lệnh kiểm tra phiên bản `java`, `javac`, và mở `jshell` rồi thoát bằng `/exit`.
- **Kết quả cần đạt:** Ghi lại phiên bản JDK đang cài trên máy bạn và xác nhận đường dẫn `JAVA_HOME` (nếu đã thiết lập).

### Bài A2: Chương trình Java đầu tiên bằng dòng lệnh
- **Yêu cầu:** Tạo file `XinChaoJava.java`, viết hàm `main` in ra 3 dòng:
  1. Họ tên của bạn.
  2. Mục tiêu học Java Core.
  3. Phiên bản Java đang dùng (`Java 21 LTS`).
- **Ràng buộc:** Bắt buộc biên dịch bằng `javac` và chạy bằng `java` từ terminal (không bấm nút Run của IDE).

### Bài A3: Phân biệt `print`, `println` và `printf`
- **Yêu cầu:** Viết chương trình `InThongTin.java` in ra một bảng thông tin cá nhân gọn gàng, trong đó:
  - Dùng `System.out.print` ít nhất 2 lần để nối nội dung trên cùng 1 dòng.
  - Dùng `System.out.println` để xuống dòng.
  - Dùng `System.out.printf` để in tên (`%s`) và tuổi (`%d`).

### Bài A4: Thực hành ghi chú (Comments)
- **Yêu cầu:** Trong file `InThongTin.java`, bổ sung đủ 3 loại comment:
  - Comment 1 dòng (`//`) giải thích từng khối lệnh.
  - Comment nhiều dòng (`/* ... */`) ở đầu file ghi tên tác giả và ngày làm bài.
  - Comment Javadoc (`/** ... */`) trước khai báo `class`.

### Bài A5: Làm quen với JShell
- **Yêu cầu:** Mở `jshell` và lần lượt thực hiện:
  1. Tính `125 * 8 + 50`.
  2. Khai báo biến chuỗi chứa tên của bạn và in ra màn hình.
  3. Chạy lệnh `/vars` và `/list` để quan sát kết quả, sau đó thoát bằng `/exit`.

---

## Phần B — Trung Bình (Tối thiểu 3/4)

### Bài B1: Ký tự đặc biệt (Escape Sequences)
- **Yêu cầu:** Viết chương trình `VeKhungMenu.java` chỉ dùng các lệnh in ra console để vẽ khung sau (dùng `\n`, `\t`, `\"`, `\\`):
```text
====================================
    CHUONG TRINH HOC "JAVA CORE"
    Thu muc: D:\code\Giao_An
====================================
```

### Bài B2: Đọc tham số từ dòng lệnh (`String[] args`)
- **Yêu cầu:** Viết chương trình `ChaoTheoTen.java` nhận tên người dùng từ tham số dòng lệnh:
  - Nếu người dùng chạy `java ChaoTheoTen An` → in ra `Xin chao An!`.
  - Nếu người dùng chạy `java ChaoTheoTen` (không truyền tham số) → không được văng lỗi, phải in ra hướng dẫn: `Vui long truyen ten. Vi du: java ChaoTheoTen An`.
- **Tham khảo sau khi làm:** [BaiMau02_ThamSoDongLenh.java](./code-mau/BaiMau02_ThamSoDongLenh.java).

### Bài B3: Săn lỗi biên dịch (Debug cơ bản)
- **Yêu cầu:** Đoạn code dưới đây cố tình chứa **5 lỗi**. Hãy tạo file `SuaLoi.java`, tự tìm, ghi lại tên từng lỗi và sửa lại để biên dịch và chạy thành công:
```java
public class SuaLoiCode {
    public void main(String[] args) {
        System.out.println("Bat dau hoc Java")
        system.out.println("Sua loi thanh cong!");
    }
```

### Bài B4: Nhập thông tin tương tác với `Scanner`
- **Yêu cầu:** Viết chương trình `NhapHoSo.java` dùng `java.util.Scanner` để hỏi người dùng nhập:
  - Họ và tên
  - Năm sinh
  - Mục tiêu học tập
  Sau đó in lại phiếu thông tin đầy đủ ra màn hình.
- **Tham khảo sau khi làm:** [BaiMau03_NhapThongTinConsole.java](./code-mau/BaiMau03_NhapThongTinConsole.java).

---

## Phần C — Nâng Cao (Tối thiểu 2/3)

### Bài C1: Biên dịch tách mã nguồn (`src`) và file bytecode (`out`)
- **Yêu cầu:**
  1. Tạo cấu trúc thư mục `demo-cli/src/` chứa file `XinChaoJava.java`.
  2. Biên dịch sao cho file `.class` được xuất riêng vào thư mục `demo-cli/out/` bằng cờ `-d` của `javac`.
  3. Chạy chương trình từ thư mục gốc `demo-cli/` bằng cờ `-cp` (classpath) của `java`.
- **Gợi ý:** Tìm hiểu `javac -d out src/XinChaoJava.java` và `java -cp out XinChaoJava`.

### Bài C2: Khám phá Bytecode bằng `javap`
- **Yêu cầu:** Dùng công cụ `javap -c` có sẵn trong JDK lên file `.class` bạn vừa biên dịch ở Bài C1.
- **Câu hỏi cần trả lời (ghi ra giấy hoặc file note):**
  1. File `.class` có phải là mã máy Windows (`.exe`) không?
  2. Trong kết quả `javap -c`, bạn thấy dòng nào tương ứng với lệnh `System.out.println`?

### Bài C3: Xử lý chuẩn UTF-8 cho tiếng Việt trên Windows
- **Yêu cầu:** Viết chương trình `TiengVietChuan.java` in ra câu tiếng Việt có dấu đầy đủ (`Xin chào! Tôi đang học Java 21 LTS.`).
  1. Biên dịch với cờ `-encoding UTF-8`.
  2. Cấu hình console PowerShell Windows (`chcp 65001`, `[Console]::OutputEncoding = [System.Text.Encoding]::UTF8`) và chạy kèm cờ `"-Dstdout.encoding=UTF-8"` (chuẩn Java 21) để chữ tiếng Việt hiển thị không bị lỗi dấu `?`.
