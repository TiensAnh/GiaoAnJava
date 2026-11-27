// Minh họa Integration Test với Testcontainers (@ServiceConnection), Spring Cache, @Async và @Scheduled

package com.hocjava.level13.mau;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.concurrent.CompletableFuture;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

// Cấu hình kích hoạt Cache, Async và Scheduling cho ứng dụng
@Configuration
@EnableCaching
@EnableAsync
@EnableScheduling
class CauHinhHieuNangMau {
}

// Service minh họa sử dụng bộ 3 annotation Cache (@Cacheable, @CachePut, @CacheEvict)
@Service
class DanhMucCacheServiceMau {

    // Lưu kết quả đọc vào cache theo khóa id để giảm truy vấn DB
    @Cacheable(value = "danhMuc", key = "#id", unless = "#result == null")
    public String layTenDanhMuc(Long id) {
        return "Danh muc #" + id;
    }

    // Luôn chạy hàm cập nhật và ghi đè giá trị mới vào cache
    @CachePut(value = "danhMuc", key = "#id")
    public String capNhatTenDanhMuc(Long id, String tenMoi) {
        return tenMoi;
    }

    // Xóa bản ghi khỏi cache khi danh mục bị xóa
    @CacheEvict(value = "danhMuc", key = "#id")
    public void xoaDanhMuc(Long id) {
        // Thực hiện xóa trong DB trước khi Spring tự xóa khóa khỏi cache
    }
}

// Service tách riêng cho tác vụ bất đồng bộ (@Async) và định kỳ (@Scheduled)
@Service
class TacVuNenServiceMau {

    // Chạy tác vụ gửi email trên luồng riêng không chặn HTTP request
    @Async
    public CompletableFuture<String> guiEmailXacNhan(String email) {
        String thongDiep = "Da gui email den " + email + " tren luong " + Thread.currentThread().getName();
        return CompletableFuture.completedFuture(thongDiep);
    }

    // Chạy định kỳ sau mỗi 60 giây kể từ lúc lần trước kết thúc
    @Scheduled(fixedDelay = 60_000)
    public void donDepPhienHetHan() {
        // Thực hiện xóa các Refresh Token quá hạn trong cơ sở dữ liệu
    }
}

// Lớp Integration Test khởi chạy PostgreSQL thật bằng Testcontainers và @ServiceConnection
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Testcontainers
public class BaiMau02_TestcontainersVaCachingAsync {

    // Tự động bật container postgres:16-alpine và nối thẳng vào DataSource của Spring Boot
    @Container
    @ServiceConnection
    static PostgreSQLContainer<?> postgresContainer = new PostgreSQLContainer<>("postgres:16-alpine");

    // Kiểm chứng container PostgreSQL đã khởi chạy thành công
    @Test
    @DisplayName("Container PostgreSQL 16 khoi chay thanh cong va san sang ket noi")
    void nenKhoiChayThanhCongPostgresContainer() {
        assertTrue(postgresContainer.isCreated());
        assertTrue(postgresContainer.isRunning());
    }
}
