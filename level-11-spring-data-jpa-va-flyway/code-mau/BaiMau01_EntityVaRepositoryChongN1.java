// Minh họa khai báo Entity bằng jakarta.persistence.* và Repository chống N+1 Query

package com.hocjava.level11.mau;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import java.math.BigDecimal;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

// Enum trạng thái sản phẩm lưu dưới dạng chuỗi trong DB
enum TrangThaiSanPham {
    DANG_BAN,
    TAM_NGUNG,
    HET_HANG
}

// Entity ánh xạ bảng danh_muc
@Entity
@Table(name = "danh_muc")
class DanhMuc {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "ten", nullable = false, unique = true, length = 120)
    private String ten;

    // Constructor mặc định bắt buộc cho Hibernate
    protected DanhMuc() {
    }

    // Khởi tạo danh mục mới
    public DanhMuc(String ten) {
        this.ten = ten;
    }

    // Lấy mã định danh danh mục
    public Long getId() {
        return id;
    }

    // Lấy tên danh mục
    public String getTen() {
        return ten;
    }
}

// Entity ánh xạ bảng san_pham với quan hệ LAZY tới DanhMuc
@Entity
@Table(name = "san_pham")
class SanPham {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "ma_san_pham", nullable = false, unique = true, length = 50)
    private String maSanPham;

    @Column(name = "ten", nullable = false, length = 200)
    private String ten;

    @Column(name = "gia", nullable = false, precision = 15, scale = 2)
    private BigDecimal gia;

    @Column(name = "ton_kho", nullable = false)
    private Integer tonKho;

    @Enumerated(EnumType.STRING)
    @Column(name = "trang_thai", nullable = false, length = 30)
    private TrangThaiSanPham trangThai;

    @Version
    @Column(name = "version", nullable = false)
    private Long version;

    // Luôn đặt FetchType.LAZY trên @ManyToOne để tránh tải dữ liệu thừa
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "danh_muc_id", nullable = false)
    private DanhMuc danhMuc;

    // Constructor mặc định bắt buộc cho Hibernate
    protected SanPham() {
    }

    // Lấy mã định danh sản phẩm
    public Long getId() {
        return id;
    }

    // Lấy mã sản phẩm
    public String getMaSanPham() {
        return maSanPham;
    }

    // Lấy tên sản phẩm
    public String getTen() {
        return ten;
    }

    // Lấy giá bán sản phẩm
    public BigDecimal getGia() {
        return gia;
    }

    // Lấy số lượng tồn kho hiện tại
    public Integer getTonKho() {
        return tonKho;
    }

    // Cập nhật tồn kho mới sau khi kiểm tra hợp lệ
    public void giamTonKho(int soLuongMua) {
        // Kiểm tra tồn kho trước khi trừ
        if (soLuongMua <= 0 || this.tonKho < soLuongMua) {
            throw new IllegalStateException("Ton kho khong du cho san pham: " + this.maSanPham);
        }
        this.tonKho = this.tonKho - soLuongMua;
    }

    // Lấy danh mục liên kết
    public DanhMuc getDanhMuc() {
        return danhMuc;
    }
}

// Repository mẫu minh họa JOIN FETCH kèm countQuery và @EntityGraph chống N+1
interface SanPhamRepositoryMau extends JpaRepository<SanPham, Long> {

    // Derived Query tìm sản phẩm theo mã duy nhất
    Optional<SanPham> findByMaSanPham(String maSanPham);

    // Chống N+1 bằng JOIN FETCH và tách riêng countQuery để phân trang chuẩn
    @Query(
            value = "SELECT sp FROM SanPham sp JOIN FETCH sp.danhMuc WHERE sp.trangThai = :trangThai",
            countQuery = "SELECT COUNT(sp) FROM SanPham sp WHERE sp.trangThai = :trangThai"
    )
    Page<SanPham> timTheoTrangThaiKemDanhMuc(
            @Param("trangThai") TrangThaiSanPham trangThai,
            Pageable pageable);

    // Chống N+1 bằng @EntityGraph kết hợp Slice (không phát sinh câu COUNT)
    @EntityGraph(attributePaths = {"danhMuc"})
    Slice<SanPham> findByGiaLessThanEqual(BigDecimal giaToiDa, Pageable pageable);
}
