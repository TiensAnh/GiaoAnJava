# Level 2 — Lập Trình Hướng Đối Tượng (OOP) Cốt Lõi (Java 21)

> **Mục tiêu cấp độ:** Chuyển đổi tư duy từ lập trình cấu trúc (mảng song song + hàm rời rạc ở Level 1) sang tư duy **hướng đối tượng (Object-Oriented Programming)**: thiết kế `Class`, `Object`, 4 trụ cột OOP, phân biệt `Abstract Class` vs `Interface`, sử dụng đúng `static`/`final`, `Enum` và `Record` (Java 16–21).

---

## 1. Class, Object, Constructor và Từ Khóa `this`

- **Class (Lớp):** Bản thiết kế định nghĩa **trạng thái** (*fields/thuộc tính*) và **hành vi** (*methods/phương thức*).
- **Object (Đối tượng):** Một thực thể cụ thể được tạo ra từ `Class` bằng từ khóa `new` và lưu trên bộ nhớ **Heap**.
- **Constructor (Hàm khởi tạo):**
  - Trùng tên với `Class`, **không có kiểu trả về** (kể cả `void`).
  - Tự động chạy khi gọi `new`. Nếu bạn không viết constructor nào, Java tự tạo một constructor mặc định không tham số.
  - Có thể **Overload** nhiều constructor và gọi chéo nhau bằng `this(...)` (phải đặt ở dòng đầu tiên).
- **Từ khóa `this`:** Tham chiếu tới chính đối tượng hiện tại (dùng để phân biệt thuộc tính `this.ten` với tham số `ten`).

---

## 2. Access Modifiers & Đóng Gói (Encapsulation)

**Đóng gói (Encapsulation)** là che giấu dữ liệu nội bộ (`private`) và chỉ cho phép tương tác qua các phương thức kiểm soát được (Getter/Setter hoặc phương thức nghiệp vụ có kiểm tra hợp lệ).

| Modifier | Cùng Class | Cùng Package | Subclass khác Package | Mọi nơi |
| :--- | :---: | :---: | :---: | :---: |
| `private` | Có | Không | Không | Không |
| *(default / package-private)* | Có | Có | Không | Không |
| `protected` | Có | Có | Có | Không |
| `public` | Có | Có | Có | Có |

> **Nguyên tắc vàng:** Mặc định để toàn bộ thuộc tính là `private`. Không tạo Setter bừa bãi cho dữ liệu không được phép thay đổi tự do (ví dụ: không viết `setSoDu(double)` cho tài khoản ngân hàng, mà viết `napTien(double)` và `rutTien(double)` có kiểm tra điều kiện).

---

## 3. Kế Thừa (Inheritance) & Đa Hình (Polymorphism)

### 3.1. Kế thừa (`extends`)
- Cho phép lớp con (*Subclass*) kế thừa thuộc tính và phương thức của lớp cha (*Superclass*) theo quan hệ **"is-a"** (ví dụ: `NhanVienFullTime` **là một** `NhanVien`).
- Java chỉ hỗ trợ **đơn kế thừa** cho `class` (mỗi class chỉ `extends` tối đa 1 class cha).
- Dùng `super(...)` ở dòng đầu constructor lớp con để gọi constructor lớp cha.
- **Method Overriding (Ghi đè):** Lớp con định nghĩa lại hành vi của lớp cha với cùng chữ ký hàm, luôn gắn annotation `@Override` để trình biên dịch kiểm tra giúp.

### 3.2. Đa hình (Polymorphism)
- **Compile-time Polymorphism:** Nạp chồng phương thức (*Method Overloading* — cùng tên, khác tham số).
- **Runtime Polymorphism (Quan trọng nhất):** Một biến có kiểu lớp cha (hoặc `Interface`) có thể trỏ tới đối tượng lớp con; khi gọi phương thức, JVM quyết định chạy phiên bản của **đối tượng thực tế** lúc chạy (*Dynamic Method Dispatch*).
  ```java
  NhanVien nv = new NhanVienFullTime("An", 15_000_000);
  double luong = nv.tinhLuong(); // Chạy hàm tinhLuong() của NhanVienFullTime
  ```

### 3.3. Ưu tiên Composition hơn Inheritance ("Has-a" vs "Is-a")
- Chỉ dùng `extends` khi quan hệ "is-a" thực sự đúng về bản chất.
- Trong thực tế, **Composition** (chứa đối tượng khác như một thuộc tính, ví dụ `DonHang` *có* `KhachHang`) linh hoạt và ít ràng buộc hơn kế thừa.

---

## 4. Trừu Tượng (Abstraction): Abstract Class vs Interface

| Tiêu chí | `abstract class` | `interface` |
| :--- | :--- | :--- |
| **Ý nghĩa** | Bản khung chung cho các lớp cùng họ (*is-a*) | Bản hợp đồng hành vi (*can-do*, ví dụ `CoTheThanhToan`) |
| **Đa kế thừa** | 1 class chỉ `extends` **1** abstract class | 1 class có thể `implements` **nhiều** interface |
| **Thuộc tính** | Có thể có mọi loại thuộc tính (kể cả `private`, trạng thái thay đổi) | Chỉ có hằng số (`public static final`) |
| **Constructor** | Có (dùng cho lớp con gọi `super()`) | Không có |
| **Phương thức** | Có cả phương thức `abstract` lẫn đã cài đặt sẵn | Phương thức mặc định là `public abstract`; từ Java 8+ có thêm `default` và `static` method; Java 9+ có `private` helper method |

Ví dụ cú pháp `default` method trong `interface` (cung cấp hành vi mặc định, lớp cài đặt có thể dùng luôn hoặc `@Override`):
```java
public interface CoTheBay {
    void bay();
    default String layMoTaBay() {
        return "Doi tuong nay co kha nang bay";
    }
}
```

### 4.1. Hai nguyên lý thiết kế SOLID cơ bản (SRP & OCP)
- **SRP (Single Responsibility Principle — Đơn trách nhiệm):** Mỗi class chỉ nên đảm nhận **1 trách nhiệm duy nhất** (ví dụ: tách lớp dữ liệu `SinhVien` khỏi lớp nghiệp vụ `QuanLySinhVien` và lớp giao diện `Main`).
- **OCP (Open/Closed Principle — Đóng với sửa đổi, mở với mở rộng):** Thiết kế dựa trên `interface` / `abstract class` sao cho khi cần thêm hành vi mới, bạn chỉ cần **tạo class mới cài đặt interface** mà không phải sửa lại code tính toán cũ.

---

## 5. Từ Khóa `static`, `final` và Nested Classes

- **`static`:** Thuộc về **Class** chứ không thuộc về từng đối tượng riêng lẻ (dùng chung cho mọi object). Hàm `static` không truy cập trực tiếp được biến/hàm non-static (`this`).
- **`final`:**
  - Trên biến: chỉ gán giá trị 1 lần (hằng số).
  - Trên phương thức: cấm lớp con `@Override`.
  - Trên class: cấm kế thừa (ví dụ `String` là `final class`).
- **Nested Classes:** Gồm `static nested class` (phổ biến nhất, không cần đối tượng lớp ngoài để khởi tạo, hay dùng thiết kế Builder Pattern) và `inner class` (gắn với một đối tượng lớp ngoài):
  ```java
  public class LopNgoai {
      public static class LopLongTinh {
          // Khởi tạo từ bên ngoài: new LopNgoai.LopLongTinh()
      }
  }
  ```

---

## 6. `Enum` và `Record` (Chuẩn Hiện Đại Java 16 → 21)

### 6.1. `Enum` (Kiểu liệt kê)
Dùng cho tập hợp hằng số hữu hạn, an toàn kiểu hơn `int` hay `String` rời rạc. `Enum` trong Java có thể có thuộc tính, constructor và phương thức riêng:
```java
public enum TrangThaiDonHang {
    MOI_TAO("Moi tao"),
    DANG_GIAO("Dang giao"),
    HOAN_TAT("Hoan tat");
    // ...
}
```

### 6.2. `Record` (Java 16+)
Dùng cho các lớp chuyên chở dữ liệu bất biến (*immutable data carrier*). Chỉ cần 1 dòng, Java tự sinh `private final` fields, constructor, accessor methods (`ten()`, `diem()`), `equals()`, `hashCode()` và `toString()`:
```java
public record DiemSo(String monHoc, double diem) {
    // Compact constructor để kiểm tra dữ liệu hợp lệ
    public DiemSo {
        if (diem < 0.0 || diem > 10.0) {
            throw new IllegalArgumentException("Diem khong hop le");
        }
    }
}
```

---

## 7. Các Lỗi Kinh Điển Ở Level 2

1. **Nhồi mọi thứ vào `static`** giống Level 1 → đánh mất hoàn toàn tính hướng đối tượng.
2. **Để tất cả field là `public`** → phá vỡ tính đóng gói, dữ liệu dễ bị sửa sai ở mọi nơi.
3. **Quên `@Override`** khi ghi đè → gõ nhầm tên hàm thành ra tạo hàm mới mà không biết.
4. **Lạm dụng kế thừa** cho những lớp không thực sự có quan hệ "is-a".

---

## 8. Nguồn Tham Khảo Đã Đối Chiếu

- Oracle Dev.java — *Classes and Objects*: https://dev.java/learn/classes-objects/
- Oracle Dev.java — *Inheritance & Interfaces*: https://dev.java/learn/inheritance/
- Oracle Dev.java — *Using Record to Model Immutable Data*: https://dev.java/learn/records/
- Baeldung — *OOP Concepts in Java*: https://www.baeldung.com/java-oop
