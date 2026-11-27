# Multi-stage Dockerfile chuẩn Production cho ứng dụng Java 21 + Spring Boot 3.x

# Giai đoạn 1: Build file JAR bằng Maven và JDK 21
FROM maven:3.9-eclipse-temurin-21 AS builder

# Thiết lập thư mục làm việc trong container build
WORKDIR /workspace

# Copy riêng pom.xml và tải trước thư viện để tận dụng Docker Layer Cache
COPY pom.xml .
RUN mvn dependency:go-offline -B

# Copy mã nguồn và đóng gói file JAR (bỏ qua test vì đã chạy trong bước CI/local)
COPY src ./src
RUN mvn clean package -DskipTests -B

# Giai đoạn 2: Chạy ứng dụng trên image JRE 21 Alpine siêu nhẹ
FROM eclipse-temurin:21-jre-alpine AS runtime

# Thiết lập thư mục làm việc trong container chạy thật
WORKDIR /app

# Tạo nhóm và người dùng không có quyền root để tăng cường bảo mật container
RUN addgroup -S appgroup && adduser -S appuser -G appgroup

# Copy duy nhất file JAR đã đóng gói từ giai đoạn builder và cấp quyền cho appuser
COPY --from=builder /workspace/target/*.jar app.jar
RUN chown appuser:appgroup app.jar

# Chuyển sang chạy bằng người dùng thường (non-root)
USER appuser

# Khai báo cổng mặc định của ứng dụng Spring Boot
EXPOSE 8080

# Kiểm tra sức khỏe container định kỳ qua Spring Boot Actuator
HEALTHCHECK --interval=30s --timeout=5s --start-period=20s --retries=3 \
  CMD wget -qO- http://localhost:8080/actuator/health || exit 1

# Khởi chạy ứng dụng theo dạng exec form để JVM nhận tín hiệu SIGTERM khi dừng
ENTRYPOINT ["java", "-jar", "app.jar"]
