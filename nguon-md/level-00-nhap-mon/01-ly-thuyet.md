# Level 0 — Nhập Môn & Thiết Lập Môi Trường Java 21

> **Mục tiêu cấp độ:** Hiểu cách Java hoạt động từ lúc gõ code đến lúc máy tính thực thi, tự cài đặt và kiểm tra được môi trường JDK 21 LTS, tự biên dịch và chạy chương trình Java bằng dòng lệnh (CLI), đồng thời biết cách đọc lỗi biên dịch cơ bản.

---

## 1. Lập Trình Là Gì & Tại Sao Học Java?

- **Lập trình** là việc viết ra một danh sách các chỉ dẫn chính xác (mã nguồn — *source code*) để máy tính thực hiện từng bước.
- **Java** là ngôn ngữ lập trình hướng đối tượng, kiểu dữ liệu chặt (*strongly typed*), chạy ổn định và đa nền tảng. Java được dùng rộng rãi trong hệ thống Backend doanh nghiệp (Spring Boot), ứng dụng ngân hàng/tài chính, Big Data và Android.
- **Java 21 LTS (Long-Term Support)** là phiên bản hỗ trợ dài hạn hiện đại, giữ đầy đủ nền tảng kinh điển đồng thời bổ sung nhiều tính năng gọn gàng và hiệu năng cao.

---

## 2. Hành Trình Của Một Chương Trình Java (Biên Dịch & Thực Thi)

Khác với nhiều ngôn ngữ biên dịch thẳng ra mã máy của từng hệ điều hành, Java đi qua **2 bước**:

```text
[File mã nguồn]         [Trình biên dịch]       [Mã trung gian]         [Máy ảo Java]
XinChao.java   ------>       javac      ------>  XinChao.class  ------>      JVM       ------> Kết quả trên màn hình
(Con người đọc)                                    (Bytecode)          (Windows/Mac/Linux)
```

1. **Bước 1 — Biên dịch (Compile):** Công cụ `javac` kiểm tra lỗi cú pháp trong file `.java`. Nếu hợp lệ, nó sinh ra file `.class` chứa **Bytecode**.
2. **Bước 2 — Thực thi (Run):** Công cụ `java` khởi động **JVM (Java Virtual Machine)** để đọc Bytecode và dịch sang mã máy tương ứng với Windows, macOS hoặc Linux.

Nhờ Bytecode và JVM, Java có triết lý nổi tiếng: **"Write Once, Run Anywhere" (Viết một lần, chạy mọi nơi)**.

---

## 3. Phân Biệt JDK, JRE và JVM

Đây là 3 khái niệm hay bị nhầm nhất khi mới bắt đầu:

| Thành phần | Tên đầy đủ | Chức năng chính | Dành cho ai? |
| :--- | :--- | :--- | :--- |
| **JVM** | Java Virtual Machine | Máy ảo thực thi Bytecode (`.class`), quản lý bộ nhớ (Stack/Heap) và dọn rác (Garbage Collection). | Hệ thống chạy chương trình |
| **JRE** | Java Runtime Environment | Gồm **JVM + thư viện chuẩn** (`java.lang`, `java.util`...) đủ để **chạy** ứng dụng Java. | Người dùng chỉ cần chạy app |
| **JDK** | Java Development Kit | Gồm **JRE + bộ công cụ phát triển** (`javac`, `jshell`, `jar`, `javap`, debugger...). | **Lập trình viên** (bạn cần cài cái này) |

Mối quan hệ lồng nhau: `JDK ⊃ JRE ⊃ JVM`.

---

## 4. Thiết Lập Môi Trường (JDK 21 LTS)

### Bước 1: Kiểm tra máy đã có JDK 21 chưa
Mở PowerShell / Terminal và chạy:

```powershell
java -version
javac -version
```

- Nếu hiện `java version "21.x.x"` và `javac 21.x.x` là bạn đã sẵn sàng.
- Nếu báo không tìm thấy lệnh, hãy tải **Oracle JDK 21** hoặc **Eclipse Temurin (OpenJDK 21)**, sau đó cấu hình biến môi trường `JAVA_HOME` (trỏ tới thư mục JDK) và thêm `%JAVA_HOME%\bin` vào `PATH`.

### Bước 2: Công cụ viết code
- **Ở Level 0:** Nên gõ bằng trình soạn thảo đơn giản (VS Code hoặc Notepad++) và tự gõ lệnh `javac` / `java` ở terminal để hiểu bản chất biên dịch.
- **Từ Level 1 trở đi:** Nên dùng **IntelliJ IDEA Community Edition** (miễn phí, chuẩn ngành Java) hoặc VS Code kèm *Extension Pack for Java*.

---

## 5. Giải Phẫu Chương Trình Java Đầu Tiên

Xem file mẫu đầy đủ tại [BaiMau01_XinChao.java](./code-mau/BaiMau01_XinChao.java):

```java
public class BaiMau01_XinChao {
    public static void main(String[] args) {
        System.out.println("Xin chao Java 21!");
    }
}
```

Giải thích từng thành phần:
- `public class BaiMau01_XinChao`: Khai báo một lớp (*class*). **Quy tắc bắt buộc:** Tên file phải trùng chính xác (kể cả chữ hoa/thường) với tên `public class` → `BaiMau01_XinChao.java`.
- `{ ... }`: Cặp dấu ngoặc nhọn đánh dấu phạm vi (khối lệnh) của class hoặc hàm.
- `public static void main(String[] args)`: **Điểm khởi đầu (entry point)** của mọi chương trình Java. Khi chạy `java BaiMau01_XinChao`, JVM luôn tìm đúng hàm `main` này để chạy đầu tiên.
  - `String[] args`: Mảng chứa các tham số dòng lệnh người dùng truyền vào khi chạy.
- `System.out.println(...)`: In chuỗi ra màn hình console và tự xuống dòng.
  - `System.out.print(...)`: In nhưng **không** xuống dòng.
  - `System.out.printf(...)`: In có định dạng (ví dụ `%s` cho chuỗi, `%d` cho số nguyên).
- `;` (dấu chấm phẩy): Kết thúc một câu lệnh trong Java. Thiếu `;` sẽ gây lỗi biên dịch.

### Ghi chú (Comments) trong Java
Máy tính bỏ qua comment, chỉ dùng cho con người đọc:
- `// Ghi chú trên 1 dòng`
- `/* Ghi chú trên nhiều dòng */`
- `/** Ghi chú chuẩn Javadoc cho class/hàm */`

---

## 6. Dùng Thử Nhanh Với JShell & JEP 330

### 6.1. JShell (Java REPL — từ Java 9+)
`jshell` cho phép bạn gõ từng dòng code Java và xem kết quả ngay lập tức mà không cần tạo `class` hay hàm `main`:

```powershell
jshell
```
Bên trong JShell:
```java
jshell> 10 + 25
$1 ==> 35

jshell> System.out.println("Hoc Java Core")
Hoc Java Core

jshell> /vars      // Xem các biến đang tồn tại
jshell> /list      // Xem các lệnh đã gõ
jshell> /exit      // Thoát JShell
```

### 6.2. Chạy trực tiếp 1 file nguồn (JEP 330 — từ Java 11+)
Ngoài cách chuẩn 2 bước:
```powershell
javac -encoding UTF-8 TenFile.java
java TenFile
```
Với file đơn giản không phụ thuộc file khác, Java cho phép chạy trực tiếp bằng 1 lệnh (JVM tự biên dịch trong bộ nhớ):
```powershell
java TenFile.java
```

---

## 7. Các Lỗi Kinh Điển Ở Level 0 & Cách Đọc Lỗi

1. **`class X is public, should be declared in a file named X.java`**: Tên file không trùng với tên `public class` (lưu ý Java phân biệt chữ HOA và chữ thường).
2. **`';' expected`**: Quên dấu chấm phẩy `;` ở cuối câu lệnh.
3. **`Main method not found in class ...`**: Viết sai chữ ký hàm `main` (ví dụ thiếu `static`, thiếu `String[] args`, viết nhầm `Main` hoa).
4. **`Error: Could not find or load main class ...`**: Đứng sai thư mục khi chạy lệnh `java` hoặc gõ thừa đuôi `.class` (đúng: `java BaiMau01_XinChao`, sai: `java BaiMau01_XinChao.class`).
5. **Lỗi font tiếng Việt trên Windows**: Thêm `-encoding UTF-8` khi biên dịch bằng `javac`.

---

## 8. Nguồn Tham Khảo Đã Đối Chiếu

- Oracle Dev.java — *Getting Started with Java*: https://dev.java/learn/getting-started/
- Oracle Dev.java — *Launching Single-File Source-Code Programs*: https://dev.java/learn/launching-single-file-source-code-programs/
- Oracle JDK 21 — *JShell User's Guide*: https://docs.oracle.com/en/java/javase/21/jshell/
- Baeldung — *Difference Between JVM, JRE, and JDK*: https://www.baeldung.com/jvm-jre-jdk
