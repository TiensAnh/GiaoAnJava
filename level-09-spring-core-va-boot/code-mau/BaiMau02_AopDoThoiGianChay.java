// Chương trình mẫu Level 9: Minh họa Spring AOP dùng @Aspect, @Pointcut, @Before và @Around đo thời gian thực thi.
package vn.hocjava.level09;

import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.aspectj.lang.annotation.Pointcut;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

// Aspect giám sát toàn bộ các phương thức trong gói service của ứng dụng.
@Aspect
@Component
public class BaiMau02_AopDoThoiGianChay {

    private static final Logger log = LoggerFactory.getLogger(BaiMau02_AopDoThoiGianChay.class);
    private static final long NGUONG_CANH_BAO_MS = 200L;

    // Định nghĩa Pointcut nhắm tới mọi phương thức trong các lớp thuộc package service.
    @Pointcut("execution(* vn.hocjava..service..*(..))")
    public void moiPhuongThucTangService() {
    }

    // Ghi log ở mức DEBUG ngay trước khi phương thức mục tiêu bắt đầu thực thi.
    @Before("moiPhuongThucTangService()")
    public void ghiLogTruocKhiChay(JoinPoint diemNoi) {
        String tenPhuongThuc = diemNoi.getSignature().toShortString();
        log.debug("Bat dau goi phuong thuc: {}", tenPhuongThuc);
    }

    // Bọc quanh lời gọi phương thức để đo tổng thời gian thực thi và cảnh báo khi chạy chậm.
    @Around("moiPhuongThucTangService()")
    public Object doThoiGianThucThi(ProceedingJoinPoint diemNoi) throws Throwable {
        String tenPhuongThuc = diemNoi.getSignature().toShortString();
        long thoiDiemBatDau = System.nanoTime();

        try {
            // Thực thi phương thức thật thông qua ProceedingJoinPoint.
            Object ketQua = diemNoi.proceed();
            return ketQua;
        } finally {
            // Tính tổng thời gian chạy theo mili-giây dù thành công hay ném ngoại lệ.
            long thoiGianMs = (System.nanoTime() - thoiDiemBatDau) / 1_000_000L;
            if (thoiGianMs > NGUONG_CANH_BAO_MS) {
                log.warn("Phuong thuc {} chay cham: {} ms (vuot nguong {} ms)",
                        tenPhuongThuc, thoiGianMs, NGUONG_CANH_BAO_MS);
            } else {
                log.info("Phuong thuc {} hoan thanh trong {} ms", tenPhuongThuc, thoiGianMs);
            }
        }
    }
}
