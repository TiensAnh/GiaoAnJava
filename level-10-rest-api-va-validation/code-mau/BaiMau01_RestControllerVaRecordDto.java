// Chương trình mẫu Level 10: Minh họa @RestController, Java 21 record DTO, Bean Validation (jakarta.validation.*) và ResponseEntity.
package vn.hocjava.level10;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.math.BigDecimal;
import java.net.URI;
import java.time.Instant;
import java.util.List;

// Lớp bao chứa các DTO và Controller mẫu minh họa thiết kế REST API chuẩn Spring Boot 3.
public class BaiMau01_RestControllerVaRecordDto {

    // Request DTO bất biến bằng Java 21 record kèm các ràng buộc jakarta.validation.*.
    public record TaoSanPhamRequest(
            @NotBlank(message = "Ma san pham khong duoc de trong")
            @Pattern(regexp = "^SP-[0-9]{4}$", message = "Ma san pham phai theo dinh dang SP-XXXX")
            String maSanPham,

            @NotBlank(message = "Ten san pham khong duoc de trong")
            @Size(min = 3, max = 120, message = "Ten san pham phai tu 3 den 120 ky tu")
            String tenSanPham,

            @NotNull(message = "Gia ban khong duoc de trong")
            @Positive(message = "Gia ban phai lon hon 0")
            BigDecimal giaBan,

            @Min(value = 0, message = "So luong ton khong duoc am")
            int soLuongTon,

            @NotBlank(message = "Email lien he khong duoc de trong")
            @Email(message = "Email lien he khong dung dinh dang")
            String emailLienHe
    ) {
    }

    // Response DTO tách biệt hoàn toàn với dữ liệu nội bộ để chỉ trả về thông tin an toàn.
    public record SanPhamResponse(
            Long id,
            String maSanPham,
            String tenSanPham,
            BigDecimal giaBan,
            int soLuongTon,
            Instant ngayTao
    ) {
    }

    // Giao diện tầng Service được tiêm vào Controller qua Constructor Injection.
    public interface SanPhamService {
        List<SanPhamResponse> timTatCa(String tuKhoa, int trang, int kichThuoc);
        SanPhamResponse timTheoId(Long id);
        SanPhamResponse taoMoi(TaoSanPhamRequest yeuCau);
        SanPhamResponse capNhat(Long id, TaoSanPhamRequest yeuCau);
        void xoaTheoId(Long id);
    }

    // REST Controller cung cấp các endpoint CRUD chuẩn cho tài nguyên sản phẩm.
    @RestController
    @RequestMapping("/api/v1/san-pham")
    public static class SanPhamController {

        private final SanPhamService sanPhamService;

        // Tiêm phụ thuộc bằng Constructor Injection với trường private final.
        public SanPhamController(SanPhamService sanPhamService) {
            this.sanPhamService = sanPhamService;
        }

        // Lấy danh sách sản phẩm có hỗ trợ lọc theo từ khóa và phân trang qua @RequestParam.
        @GetMapping
        public ResponseEntity<List<SanPhamResponse>> layDanhSach(
                @RequestParam(required = false) String tuKhoa,
                @RequestParam(defaultValue = "0") @Min(0) int trang,
                @RequestParam(defaultValue = "10") @Min(1) int kichThuoc
        ) {
            List<SanPhamResponse> danhSach = sanPhamService.timTatCa(tuKhoa, trang, kichThuoc);
            return ResponseEntity.ok(danhSach);
        }

        // Tra cứu chi tiết một sản phẩm theo ID dương hợp lệ.
        @GetMapping("/{id}")
        public ResponseEntity<SanPhamResponse> layChiTiet(@PathVariable @Positive Long id) {
            SanPhamResponse sanPham = sanPhamService.timTheoId(id);
            return ResponseEntity.ok(sanPham);
        }

        // Tạo mới sản phẩm, kích hoạt kiểm tra @Valid và trả về 201 Created kèm header Location.
        @PostMapping
        public ResponseEntity<SanPhamResponse> taoMoi(@Valid @RequestBody TaoSanPhamRequest yeuCau) {
            SanPhamResponse daTao = sanPhamService.taoMoi(yeuCau);

            // Xây dựng URI của tài nguyên vừa tạo để gắn vào header Location.
            URI diaChiTaiNguyen = ServletUriComponentsBuilder
                    .fromCurrentRequest()
                    .path("/{id}")
                    .buildAndExpand(daTao.id())
                    .toUri();

            return ResponseEntity.created(diaChiTaiNguyen).body(daTao);
        }

        // Cập nhật toàn phần thông tin sản phẩm theo ID và trả về 200 OK.
        @PutMapping("/{id}")
        public ResponseEntity<SanPhamResponse> capNhat(
                @PathVariable @Positive Long id,
                @Valid @RequestBody TaoSanPhamRequest yeuCau
        ) {
            SanPhamResponse daCapNhat = sanPhamService.capNhat(id, yeuCau);
            return ResponseEntity.ok(daCapNhat);
        }

        // Xóa sản phẩm theo ID và trả về 204 No Content khi thành công.
        @DeleteMapping("/{id}")
        public ResponseEntity<Void> xoa(@PathVariable @Positive Long id) {
            sanPhamService.xoaTheoId(id);
            return ResponseEntity.noContent().build();
        }
    }
}
