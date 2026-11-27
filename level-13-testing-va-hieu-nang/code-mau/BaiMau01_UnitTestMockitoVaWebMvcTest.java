// Minh họa Unit Test (JUnit 5 + Mockito) và Slice Test (@WebMvcTest + MockMvc + @MockitoBean của Spring Boot 3.4+)

package com.hocjava.level13.mau;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.math.BigDecimal;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

// DTO sản phẩm mẫu dùng trong bài test
record SanPhamTestDto(Long id, String ten, BigDecimal gia) {
}

// Repository giả định để minh họa Mockito
interface KhoSanPhamRepository {

    // Tìm sản phẩm theo mã định danh
    Optional<SanPhamTestDto> timTheoId(Long id);
}

// Service nghiệp vụ đơn giản cần kiểm thử đơn vị
class SanPhamNghiepVuService {

    private final KhoSanPhamRepository repository;

    // Tiêm repository qua constructor
    public SanPhamNghiepVuService(KhoSanPhamRepository repository) {
        this.repository = repository;
    }

    // Lấy chi tiết sản phẩm hoặc ném ngoại lệ nếu không tồn tại
    public SanPhamTestDto layChiTiet(Long id) {
        return repository.timTheoId(id)
                .orElseThrow(() -> new IllegalArgumentException("Khong tim thay san pham id=" + id));
    }
}

// Controller mẫu phục vụ minh họa @WebMvcTest
@RestController
@RequestMapping("/api/san-pham")
class SanPhamMauController {

    private final SanPhamNghiepVuService service;

    // Tiêm service qua constructor
    public SanPhamMauController(SanPhamNghiepVuService service) {
        this.service = service;
    }

    // Endpoint lấy thông tin sản phẩm theo ID
    @GetMapping("/{id}")
    public SanPhamTestDto layTheoId(@PathVariable Long id) {
        return service.layChiTiet(id);
    }
}

// Phần 1: Unit Test thuần JUnit 5 + Mockito (không khởi động Spring Context)
@ExtendWith(MockitoExtension.class)
public class BaiMau01_UnitTestMockitoVaWebMvcTest {

    @Mock
    private KhoSanPhamRepository repository;

    @InjectMocks
    private SanPhamNghiepVuService service;

    private SanPhamTestDto sanPhamMau;

    // Khởi tạo dữ liệu mẫu trước mỗi test case
    @BeforeEach
    void chuanBiDuLieu() {
        sanPhamMau = new SanPhamTestDto(1L, "Ban phim co", new BigDecimal("1500000"));
    }

    // Kiểm tra luồng tìm thấy sản phẩm thành công
    @Test
    @DisplayName("Tra ve dung DTO khi tim thay san pham theo ID")
    void nenTraVeSanPhamKhiTonTai() {
        // Arrange: giả lập repository trả về sản phẩm mẫu
        when(repository.timTheoId(1L)).thenReturn(Optional.of(sanPhamMau));

        // Act: gọi hàm nghiệp vụ cần kiểm thử
        SanPhamTestDto ketQua = service.layChiTiet(1L);

        // Assert: kiểm chứng dữ liệu trả về và số lần gọi repository
        assertEquals("Ban phim co", ketQua.ten());
        verify(repository, times(1)).timTheoId(1L);
    }

    // Kiểm tra luồng ném ngoại lệ khi ID không tồn tại
    @Test
    @DisplayName("Nem IllegalArgumentException khi khong tim thay san pham")
    void nenNemNgoaiLeKhiKhongTonTai() {
        // Arrange: giả lập repository không tìm thấy bản ghi
        when(repository.timTheoId(99L)).thenReturn(Optional.empty());

        // Act & Assert: xác nhận đúng loại ngoại lệ được ném ra
        assertThrows(IllegalArgumentException.class, () -> service.layChiTiet(99L));
    }
}

// Phần 2: Web Slice Test với @WebMvcTest, MockMvc và @MockitoBean (Spring Boot 3.4+)
@WebMvcTest(SanPhamMauController.class)
class SanPhamControllerSliceTestMau {

    @Autowired
    private MockMvc mockMvc;

    // Dùng @MockitoBean mới thay thế cho @MockBean đã deprecated
    @MockitoBean
    private SanPhamNghiepVuService service;

    // Kiểm chứng HTTP 200 và cấu trúc JSON trả về từ Controller
    @Test
    @DisplayName("GET /api/san-pham/1 tra ve 200 OK va dung ten san pham")
    void nenTraVe200VaJsonHopLe() throws Exception {
        // Arrange: cấu hình hành vi giả lập cho service bean
        SanPhamTestDto dto = new SanPhamTestDto(1L, "Chuot khong day", new BigDecimal("850000"));
        when(service.layChiTiet(1L)).thenReturn(dto);

        // Act & Assert: gửi request giả lập và kiểm tra phản hồi JSON
        mockMvc.perform(get("/api/san-pham/1").accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.ten").value("Chuot khong day"));
    }
}
