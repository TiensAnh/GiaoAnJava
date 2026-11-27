// Chương trình mẫu Level 4: Minh họa HashMap, TreeSet, ArrayDeque và Sequenced Collections (Java 21).
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;

public class BaiMau02_CollectionsVaHashMap {

    // Điểm khởi đầu minh họa chọn đúng Collection cho từng bài toán.
    public static void main(String[] args) {
        // 1. Đếm tần suất từ bằng HashMap và merge().
        String cauVan = "java core rat hay va java 21 rat manh me";
        Map<String, Integer> tanSuatTu = new HashMap<>();
        for (String tu : cauVan.split("\\s+")) {
            tanSuatTu.merge(tu, 1, Integer::sum);
        }
        System.out.println("Tan suat tu: " + tanSuatTu);

        // 2. Lọc trùng và tự động sắp xếp A -> Z bằng TreeSet.
        Set<String> tuDuyNhatSapXep = new TreeSet<>(tanSuatTu.keySet());
        System.out.println("Tu duy nhat (TreeSet): " + tuDuyNhatSapXep);

        // 3. Kiểm tra ngoặc hợp lệ bằng ArrayDeque đóng vai trò Stack (LIFO).
        System.out.println("({[]}) hop le? " + kiemTraNgoacHopLe("({[]})"));
        System.out.println("([)]   hop le? " + kiemTraNgoacHopLe("([)]"));

        // 4. Sequenced Collections trên Java 21 (getFirst, getLast, reversed).
        List<String> loTrinh = new ArrayList<>(List.of("Level 0", "Level 1", "Level 2", "Level 4"));
        System.out.println("Dau tien : " + loTrinh.getFirst());
        System.out.println("Cuoi cung: " + loTrinh.getLast());
        System.out.println("Dao nguoc: " + loTrinh.reversed());
    }

    // Kiểm tra tính cân bằng của chuỗi ngoặc (), {}, [] bằng ngăn xếp ArrayDeque.
    public static boolean kiemTraNgoacHopLe(String chuoi) {
        Deque<Character> nganXep = new ArrayDeque<>();

        for (char kyTu : chuoi.toCharArray()) {
            if (kyTu == '(' || kyTu == '{' || kyTu == '[') {
                nganXep.push(kyTu);
            } else if (kyTu == ')' || kyTu == '}' || kyTu == ']') {
                if (nganXep.isEmpty()) {
                    return false;
                }
                char ngoacMo = nganXep.pop();
                boolean khop = (ngoacMo == '(' && kyTu == ')')
                        || (ngoacMo == '{' && kyTu == '}')
                        || (ngoacMo == '[' && kyTu == ']');
                if (!khop) {
                    return false;
                }
            }
        }

        return nganXep.isEmpty();
    }
}
