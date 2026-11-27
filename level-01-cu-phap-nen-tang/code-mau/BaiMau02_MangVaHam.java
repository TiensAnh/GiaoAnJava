// Chương trình mẫu Level 1: Minh họa tách hàm (Method), thao tác mảng 1 chiều, sắp xếp và tìm kiếm nhị phân.
import java.util.Arrays;

public class BaiMau02_MangVaHam {

    // Điểm khởi đầu chương trình chạy thử các thao tác trên mảng.
    public static void main(String[] args) {
        int[] mangSo = {42, 15, 8, 23, 4, 16};

        System.out.println("Mang ban dau  : " + Arrays.toString(mangSo));

        // Tính và hiển thị các thông số thống kê cơ bản.
        double diemTrungBinh = tinhTrungBinh(mangSo);
        int giaTriLonNhat = timGiaTriLonNhat(mangSo);
        System.out.printf("Trung binh    : %.2f%n", diemTrungBinh);
        System.out.printf("Gia tri lon nhat: %d%n", giaTriLonNhat);

        // Sắp xếp mảng tăng dần bằng thuật toán tự cài đặt.
        sapXepChonTangDan(mangSo);
        System.out.println("Mang sau sap xep: " + Arrays.toString(mangSo));

        // Tìm kiếm nhị phân trên mảng đã sắp xếp.
        int giaTriCanTim = 23;
        int viTriTimThay = timKiemNhiPhan(mangSo, giaTriCanTim);
        System.out.printf("Vi tri cua %d trong mang da sap xep: %d%n", giaTriCanTim, viTriTimThay);
    }

    // Tính giá trị trung bình các phần tử trong mảng số nguyên.
    public static double tinhTrungBinh(int[] mang) {
        if (mang == null || mang.length == 0) {
            return 0.0;
        }

        int tong = 0;
        // Cộng dồn từng phần tử trong mảng.
        for (int giaTri : mang) {
            tong += giaTri;
        }

        return (double) tong / mang.length;
    }

    // Tìm giá trị lớn nhất trong mảng số nguyên.
    public static int timGiaTriLonNhat(int[] mang) {
        int lonNhat = mang[0];

        // Duyệt từ phần tử thứ hai để cập nhật giá trị lớn nhất.
        for (int i = 1; i < mang.length; i++) {
            if (mang[i] > lonNhat) {
                lonNhat = mang[i];
            }
        }

        return lonNhat;
    }

    // Sắp xếp mảng tăng dần tại chỗ bằng thuật toán Selection Sort.
    public static void sapXepChonTangDan(int[] mang) {
        int doDai = mang.length;

        // Đưa phần tử nhỏ nhất của đoạn chưa sắp xếp về đầu đoạn.
        for (int i = 0; i < doDai - 1; i++) {
            int viTriNhoNhat = i;

            for (int j = i + 1; j < doDai; j++) {
                if (mang[j] < mang[viTriNhoNhat]) {
                    viTriNhoNhat = j;
                }
            }

            // Hoán đổi nếu tìm thấy phần tử nhỏ hơn vị trí hiện tại.
            if (viTriNhoNhat != i) {
                int bienTam = mang[i];
                mang[i] = mang[viTriNhoNhat];
                mang[viTriNhoNhat] = bienTam;
            }
        }
    }

    // Tìm kiếm nhị phân trên mảng đã sắp xếp tăng dần; trả về -1 nếu không tìm thấy.
    public static int timKiemNhiPhan(int[] mangDaSapXep, int giaTriCanTim) {
        int trai = 0;
        int phai = mangDaSapXep.length - 1;

        // Thu hẹp khoảng tìm kiếm cho đến khi gặp phần tử hoặc hết khoảng.
        while (trai <= phai) {
            int giua = trai + (phai - trai) / 2;

            if (mangDaSapXep[giua] == giaTriCanTim) {
                return giua;
            } else if (mangDaSapXep[giua] < giaTriCanTim) {
                trai = giua + 1;
            } else {
                phai = giua - 1;
            }
        }

        return -1;
    }
}
