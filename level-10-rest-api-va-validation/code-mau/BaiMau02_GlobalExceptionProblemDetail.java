// Chương trình mẫu Level 10: Xử lý ngoại lệ tập trung chuẩn RFC 7807/9457 (ProblemDetail) với @RestControllerAdvice.
package vn.hocjava.level10;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import java.net.URI;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

// Lớp xử lý lỗi tập trung cho toàn bộ REST API, trả về định dạng application/problem+json.
@RestControllerAdvice
public class BaiMau02_GlobalExceptionProblemDetail extends ResponseEntityExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(BaiMau02_GlobalExceptionProblemDetail.class);

    // Ngoại lệ nghiệp vụ đại diện cho lỗi không tìm thấy tài nguyên (HTTP 404).
    public static class KhongTimThayTaiNguyenException extends RuntimeException {
        public KhongTimThayTaiNguyenException(String thongDiep) {
            super(thongDiep);
        }
    }

    // Ngoại lệ nghiệp vụ đại diện cho lỗi xung đột dữ liệu như trùng mã (HTTP 409).
    public static class TrungDuLieuException extends RuntimeException {
        public TrungDuLieuException(String thongDiep) {
            super(thongDiep);
        }
    }

    // Chuyển ngoại lệ không tìm thấy tài nguyên thành ProblemDetail với mã 404 Not Found.
    @ExceptionHandler(KhongTimThayTaiNguyenException.class)
    public ProblemDetail xuLyKhongTimThay(KhongTimThayTaiNguyenException ngoaiLe) {
        ProblemDetail chiTietLoi = ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, ngoaiLe.getMessage());
        chiTietLoi.setTitle("Khong tim thay tai nguyen");
        chiTietLoi.setType(URI.create("https://api.hocjava.vn/errors/not-found"));
        chiTietLoi.setProperty("timestamp", Instant.now());
        return chiTietLoi;
    }

    // Chuyển ngoại lệ trùng dữ liệu thành ProblemDetail với mã 409 Conflict.
    @ExceptionHandler(TrungDuLieuException.class)
    public ProblemDetail xuLyTrungDuLieu(TrungDuLieuException ngoaiLe) {
        ProblemDetail chiTietLoi = ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, ngoaiLe.getMessage());
        chiTietLoi.setTitle("Xung dot du lieu");
        chiTietLoi.setType(URI.create("https://api.hocjava.vn/errors/conflict"));
        chiTietLoi.setProperty("timestamp", Instant.now());
        return chiTietLoi;
    }

    // Ghi đè xử lý lỗi validation trên @RequestBody (@Valid) để trả về danh sách lỗi chi tiết từng trường.
    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(
            MethodArgumentNotValidException ngoaiLe,
            HttpHeaders headers,
            HttpStatusCode status,
            WebRequest request
    ) {
        // Gom toàn bộ lỗi từng trường theo thứ tự xuất hiện để client hiển thị chính xác.
        Map<String, String> loiTheoTruong = new LinkedHashMap<>();
        for (FieldError loiTruong : ngoaiLe.getBindingResult().getFieldErrors()) {
            loiTheoTruong.putIfAbsent(loiTruong.getField(), loiTruong.getDefaultMessage());
        }

        ProblemDetail chiTietLoi = ProblemDetail.forStatusAndDetail(
                HttpStatus.BAD_REQUEST,
                "Du lieu dau vao khong hop le. Vui long kiem tra lai cac truong bi loi."
        );
        chiTietLoi.setTitle("Loi kiem tra du lieu");
        chiTietLoi.setType(URI.create("https://api.hocjava.vn/errors/validation-failed"));
        chiTietLoi.setProperty("timestamp", Instant.now());
        chiTietLoi.setProperty("errors", loiTheoTruong);

        return createResponseEntity(chiTietLoi, headers, HttpStatus.BAD_REQUEST, request);
    }

    // Ghi đè xử lý lỗi validation trực tiếp trên @PathVariable và @RequestParam (Spring Boot 3.2+).
    @Override
    protected ResponseEntity<Object> handleHandlerMethodValidationException(
            HandlerMethodValidationException ngoaiLe,
            HttpHeaders headers,
            HttpStatusCode status,
            WebRequest request
    ) {
        // Trích xuất danh sách thông điệp lỗi từ các tham số phương thức vi phạm ràng buộc.
        List<String> danhSachLoi = ngoaiLe.getAllErrors()
                .stream()
                .map(loi -> loi.getDefaultMessage() != null ? loi.getDefaultMessage() : "Tham so khong hop le")
                .toList();

        ProblemDetail chiTietLoi = ProblemDetail.forStatusAndDetail(
                HttpStatus.BAD_REQUEST,
                "Tham so truy van hoac duong dan khong hop le."
        );
        chiTietLoi.setTitle("Loi tham so yeu cau");
        chiTietLoi.setType(URI.create("https://api.hocjava.vn/errors/invalid-parameter"));
        chiTietLoi.setProperty("timestamp", Instant.now());
        chiTietLoi.setProperty("errors", danhSachLoi);

        return createResponseEntity(chiTietLoi, headers, HttpStatus.BAD_REQUEST, request);
    }

    // Xử lý dự phòng mọi lỗi hệ thống bất ngờ: ghi log nội bộ kèm traceId và không làm lộ stack trace ra ngoài.
    @ExceptionHandler(Exception.class)
    public ProblemDetail xuLyLoiHeThong(Exception ngoaiLe) {
        String traceId = UUID.randomUUID().toString();
        log.error("Loi he thong khong mong doi [traceId={}]", traceId, ngoaiLe);

        ProblemDetail chiTietLoi = ProblemDetail.forStatusAndDetail(
                HttpStatus.INTERNAL_SERVER_ERROR,
                "He thong gap su co tam thoi. Vui long thu lai sau hoac cung cap traceId cho bo phan ho tro."
        );
        chiTietLoi.setTitle("Loi he thong noi bo");
        chiTietLoi.setType(URI.create("https://api.hocjava.vn/errors/internal-server-error"));
        chiTietLoi.setProperty("timestamp", Instant.now());
        chiTietLoi.setProperty("traceId", traceId);
        return chiTietLoi;
    }
}
