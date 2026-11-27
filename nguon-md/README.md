# Giáo Án Học Java Core — Từ Con Số 0 Đến Thành Thạo (Java 21 LTS)

Giáo án tự học và giảng dạy **Java Core** được thiết kế theo mô hình **Mastery Gate (Qua cấp có điều kiện)**: người học đi từ con số 0 tuyệt đối, rèn bài tập từ **Cơ bản → Trung bình → Nâng cao** trong từng cấp độ, và chỉ mở khóa cấp độ tiếp theo khi đạt đủ **điều kiện qua cấp**.

- **Phiên bản chuẩn:** Java 21 LTS (bao phủ nền tảng kinh điển từ Java 8 đến các tính năng hiện đại của Java 21).
- **Nguồn đối chiếu:** `dev.java` (Oracle), Oracle JDK 21 Documentation & JLS 21, OpenJDK JEPs, `roadmap.sh/java`, Baeldung. Xem chi tiết tại `00-Nguon-Tham-Khao.docx`.

---

## 1. Quy Tắc Học & Cơ Chế Qua Cấp (Mastery Gate)

### Cấu trúc thư mục
- **Ngoài cùng (thư mục gốc & từng `level-XX-*`):** Các file Word (`.docx`) để mở học trực tiếp và thư mục `code-mau/` chứa file `.java` chạy được.
- **`nguon-md/`:** Lưu toàn bộ bản gốc Markdown (`.md`) để dễ chỉnh sửa và xuất lại file Word hàng loạt bằng `python scripts/chuyen_md_sang_docx.py`.

```text
level-XX-ten-cap-do/
├── 01-ly-thuyet.docx         # Kiến thức cốt lõi, trích dẫn nguồn
├── 02-bai-tap.docx           # File bài tập riêng: Cơ bản -> Trung bình -> Nâng cao
├── 03-kiem-tra-qua-cap.docx  # Checklist + Câu hỏi bẫy + Mini-project + Rubric chấm đạt
└── code-mau/                 # Thư mục code .java ví dụ minh họa riêng biệt
```

### Phương pháp học hiệu quả (Không đọc lý thuyết 1 lèo)
- **Học cuốn chiếu từng mẩu nhỏ:** Đọc 1 mục lý thuyết (15–20 phút) → dừng lại tự gõ code và làm ngay bài tập tương ứng trong `02-bai-tap.docx`.
- **Tỷ lệ 20/80:** Tối đa 20% đọc lý thuyết, 80% tự tay gõ code và debug. Chỉ xem `code-mau/` sau khi đã tự thử sức.

### Quy định mở khóa cấp độ tiếp theo
Để được phép chuyển từ `Level N` sang `Level N+1`, người học **bắt buộc** đạt đủ 3 điều kiện sau:
1. **Hoàn thành bài tập 3 tầng** trong `02-bai-tap.docx`: **100% Cơ bản**, **>= 80% Trung bình**, **>= 60% Nâng cao**.
2. **Đạt 100% Checklist kiến thức** trong `03-kiem-tra-qua-cap.docx`.
3. **Vượt qua Mini-project / Capstone Project cuối cấp** với tối thiểu **80/100 điểm** theo Rubric và không vi phạm tiêu chí loại trực tiếp.

---

## 2. Bản Đồ Lộ Trình Trọn Bộ 8 Cấp Độ (Level 0 → Level 7)

| Cấp độ | Thư mục & Tên chặng | Trọng tâm kiến thức | Cổng qua cấp (Mini-project / Kiểm tra) | Trạng thái |
| :--- | :--- | :--- | :--- | :---: |
| **Level 0** | `level-00-nhap-mon` — Nhập môn & Môi trường | JDK/JRE/JVM, cài JDK 21, CLI (`javac`/`java`), `JShell`, cấu trúc chương trình Java đầu tiên | Thẻ giới thiệu CLI biên dịch tách `src/` & `out/` | Hoàn thiện |
| **Level 1** | `level-01-cu-phap-nen-tang` — Cú pháp nền tảng | Biến, Primitive vs Reference, ép kiểu, toán tử, `if/else`, Switch Expressions, vòng lặp, `Method`, `Array`, `String` & `StringBuilder` | Ứng dụng **Quản lý điểm sinh viên** (mảng song song + hàm tách module) | Hoàn thiện |
| **Level 2** | `level-02-oop-cot-loi` — OOP Cốt lõi | Class, Object, Constructor, Encapsulation, Inheritance, Polymorphism, Abstract Class vs Interface, `static`, `final`, `Enum`, `Record` | Hệ thống **Quản lý Thư viện** chuẩn OOP đa hình | Hoàn thiện |
| **Level 3** | `level-03-exception-va-core-api` — Exceptions & Core API | `package`, Exception Handling, `try-with-resources`, Custom Exception, `equals`/`hashCode`, `BigDecimal`, `java.time`, Regex | **Sổ quản lý chi tiêu cá nhân** dùng `BigDecimal`, `LocalDateTime`, Regex & Custom Exception | Hoàn thiện |
| **Level 4** | `level-04-generics-va-collections` — Generics & Collections | Generics, Wildcards (PECS), `List`, `Set`, `Queue/Deque`, `Map` (cơ chế `HashMap`), `Comparable`/`Comparator`, `Iterator`, Sequenced Collections (Java 21) | **Quản lý kho hàng** dùng Generic Repository + Collections tối ưu | Hoàn thiện |
| **Level 5** | `level-05-functional-va-java-hien-dai` — Functional & Java 21 | Functional Interface, Lambda, Method Reference, `Optional`, `Stream API`, Collectors, `Sealed Classes`, Pattern Matching for `switch` & Record Patterns | **Bộ phân tích dữ liệu đơn hàng** bằng Stream API + `Optional` + Pattern Matching Java 21 | Hoàn thiện |
| **Level 6** | `level-06-file-io-va-nio2` — File I/O, NIO.2 & Serialization | Byte/Char Streams, Buffered I/O, NIO.2 (`Path`, `Files`, `Files.lines`, `Files.walk`), CSV, Atomic Save, Serialization & `transient` | **Quản lý danh bạ bền vững** (CSV + Atomic Save + Backup tự động) | Hoàn thiện |
| **Level 7** | `level-07-da-luong-va-jvm` — Đa luồng, Virtual Threads & JVM | Race Condition, Deadlock, `Atomic*`, `ConcurrentHashMap`, `ExecutorService`, `CompletableFuture`, **Virtual Threads (Java 21)**, JVM Memory & GC, Annotation/Reflection, đóng gói JAR | **Capstone: Batch Processor đa luồng** dùng Virtual Threads + xuất báo cáo + đóng gói Executable JAR | Hoàn thiện |

---

## 3. Bảng Theo Dõi Tiến Độ Cá Nhân

- [ ] **Level 0** — Nhập môn & Môi trường (`>= 80/100`)
- [ ] **Level 1** — Cú pháp nền tảng & Tư duy lập trình (`>= 80/100`)
- [ ] **Level 2** — Lập trình hướng đối tượng (OOP) Cốt lõi (`>= 80/100`)
- [ ] **Level 3** — Xử lý lỗi, Gói & Core API thiết yếu (`>= 80/100`)
- [ ] **Level 4** — Generics & Collections Framework (`>= 80/100`)
- [ ] **Level 5** — Lập trình hàm & Java Hiện đại (`>= 80/100`)
- [ ] **Level 6** — Làm việc với File (I/O, NIO.2) & Serialization (`>= 80/100`)
- [ ] **Level 7** — Đa luồng, Virtual Threads, JVM & Tốt nghiệp (`>= 80/100`)

---

## 4. Lệnh Chạy Code Mẫu & Cập Nhật File Word

```powershell
# Chạy trực tiếp bất kỳ file code mẫu nào trên Java 21 (JEP 330)
java level-00-nhap-mon/code-mau/BaiMau01_XinChao.java

# Xuất lại toàn bộ file Word (.docx) sau khi chỉnh sửa bản gốc trong nguon-md/
python scripts/chuyen_md_sang_docx.py
```
