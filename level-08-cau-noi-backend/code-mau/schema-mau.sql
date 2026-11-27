-- Script SQL mẫu Level 8: Thiết kế bảng PostgreSQL, tạo B-Tree Index và truy vấn JOIN/GROUP BY/HAVING.

-- Xóa bảng cũ nếu tồn tại để chạy lại script an toàn trong môi trường học tập.
DROP TABLE IF EXISTS giao_dich;
DROP TABLE IF EXISTS tai_khoan;

-- Tạo bảng tài khoản với ràng buộc số dư không âm.
CREATE TABLE tai_khoan (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    so_tai_khoan VARCHAR(20) NOT NULL UNIQUE,
    chu_tai_khoan VARCHAR(100) NOT NULL,
    so_du NUMERIC(18, 2) NOT NULL CHECK (so_du >= 0),
    ngay_tao TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- Tạo bảng lịch sử giao dịch có khóa ngoại tham chiếu bảng tài khoản.
CREATE TABLE giao_dich (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    tai_khoan_nguon_id BIGINT NOT NULL REFERENCES tai_khoan(id),
    tai_khoan_dich_id BIGINT NOT NULL REFERENCES tai_khoan(id),
    so_tien NUMERIC(18, 2) NOT NULL CHECK (so_tien > 0),
    noi_dung VARCHAR(255),
    thoi_gian TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- Tạo B-Tree Index hỗ trợ truy vấn lịch sử giao dịch theo tài khoản nguồn và thời gian.
CREATE INDEX idx_giao_dich_nguon_thoi_gian
    ON giao_dich (tai_khoan_nguon_id, thoi_gian DESC);

-- Chèn dữ liệu mẫu ban đầu cho hai tài khoản.
INSERT INTO tai_khoan (so_tai_khoan, chu_tai_khoan, so_du)
VALUES
    ('100001', 'Nguyen Van An', 5000000.00),
    ('100002', 'Tran Thi Binh', 2000000.00);

-- Minh họa câu truy vấn thống kê bằng LEFT JOIN, GROUP BY và HAVING.
SELECT
    tk.so_tai_khoan,
    tk.chu_tai_khoan,
    COUNT(gd.id) AS so_lan_chuyen,
    COALESCE(SUM(gd.so_tien), 0) AS tong_tien_da_chuyen
FROM tai_khoan tk
LEFT JOIN giao_dich gd ON tk.id = gd.tai_khoan_nguon_id
GROUP BY tk.id, tk.so_tai_khoan, tk.chu_tai_khoan
HAVING COUNT(gd.id) >= 1
ORDER BY tong_tien_da_chuyen DESC;
