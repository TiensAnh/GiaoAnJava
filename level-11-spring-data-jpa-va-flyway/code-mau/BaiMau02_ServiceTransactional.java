// Minh họa sử dụng @Transactional (readOnly, rollbackFor, REQUIRES_NEW) tránh Self-Invocation

package com.hocjava.level11.mau;

import java.math.BigDecimal;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

// DTO trả dữ liệu sản phẩm ra tầng Controller (không trả Entity trực tiếp)
record SanPhamDto(Long id, String maSanPham, String ten, BigDecimal gia, String tenDanhMuc) {
}

// Checked Exception minh họa cho thuộc tính rollbackFor
class LoiNghiepVuKhoException extends Exception {

    // Khởi tạo ngoại lệ nghiệp vụ với thông điệp lỗi
    public LoiNghiepVuKhoException(String thongDiep) {
        super(thongDiep);
    }
}

// Service tách riêng để ghi nhật ký trong transaction độc lập (tránh lỗi Self-Invocation)
@Service
class NhatKyGiaoDichServiceMau {

    // Mở transaction độc lập mới để log vẫn được lưu dù giao dịch chính bị rollback
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void ghiNhatKyDocLap(String hanhDong, String noiDung) {
        // Giả lập lưu bản ghi vào bảng nhat_ky_giao_dich qua Repository tương ứng
        String banGhi = "[" + hanhDong + "] " + noiDung;
        System.out.println("Da ghi nhat ky doc lap: " + banGhi);
    }
}

// Service chính minh họa phân tách transaction đọc và transaction ghi
@Service
public class BaiMau02_ServiceTransactional {

    private final SanPhamRepositoryMau sanPhamRepository;
    private final NhatKyGiaoDichServiceMau nhatKyService;

    // Tiêm phụ thuộc qua Constructor Injection
    public BaiMau02_ServiceTransactional(
            SanPhamRepositoryMau sanPhamRepository,
            NhatKyGiaoDichServiceMau nhatKyService) {
        this.sanPhamRepository = sanPhamRepository;
        this.nhatKyService = nhatKyService;
    }

    // Transaction chỉ đọc giúp tắt Dirty Checking và map sang DTO ngay trong Service
    @Transactional(readOnly = true)
    public List<SanPhamDto> layDanhSachDangBanTheoTrang(int soTrang, int kichThuoc) {
        Pageable phanTrang = PageRequest.of(soTrang, kichThuoc, Sort.by("gia").ascending());
        Page<SanPham> trangSanPham = sanPhamRepository.timTheoTrangThaiKemDanhMuc(
                TrangThaiSanPham.DANG_BAN,
                phanTrang
        );

        // Chuyển đổi Entity sang DTO trước khi đóng session (khi open-in-view=false)
        return trangSanPham.getContent().stream()
                .map(sp -> new SanPhamDto(
                        sp.getId(),
                        sp.getMaSanPham(),
                        sp.getTen(),
                        sp.getGia(),
                        sp.getDanhMuc().getTen()
                ))
                .toList();
    }

    // Transaction ghi có khai báo rollbackFor cho cả Checked Exception
    @Transactional(rollbackFor = Exception.class)
    public void xuatKhoSanPham(String maSanPham, int soLuong) throws LoiNghiepVuKhoException {
        // Ghi nhật ký độc lập qua bean riêng (đi qua Spring AOP Proxy)
        nhatKyService.ghiNhatKyDocLap("XUAT_KHO", "Yeu cau xuat " + soLuong + " ma " + maSanPham);

        // Tìm sản phẩm trong DB
        SanPham sanPham = sanPhamRepository.findByMaSanPham(maSanPham)
                .orElseThrow(() -> new LoiNghiepVuKhoException("Khong tim thay ma san pham: " + maSanPham));

        // Kiểm tra hạn mức xuất tối đa mỗi lần
        if (soLuong > 100) {
            throw new LoiNghiepVuKhoException("Vuot qua han muc xuat kho 100 san pham moi lan");
        }

        // Trừ tồn kho; Hibernate tự flush thay đổi khi kết thúc transaction
        sanPham.giamTonKho(soLuong);
    }
}
