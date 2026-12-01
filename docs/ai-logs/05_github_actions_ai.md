# Nhật ký AI: Viết workflow GitHub Actions (Tuần 5 - Y5)

## 1. Ngữ cảnh & Mục tiêu
- Chạy tự động toàn bộ test khi push/PR, Chrome headless trên Ubuntu, đẩy báo cáo và ảnh lỗi lên Artifacts.
- File `test.yml` cũ chỉ chạy `mvn clean test` và upload `target/surefire-reports/`; chưa chạy Selenium nên chưa kiểm thử được web thật.

## 2. Yêu cầu gửi cho AI (tóm tắt)
Nhờ AI dựng workflow GitHub Actions cho Tuần 5 (chạy JUnit và Selenium ở chế độ headless, upload báo cáo), dựa trên mã nguồn và các file test hiện có của dự án.

## 3. Kết quả AI sinh ra (tóm tắt)
- Workflow 2 job: `unit-test` (JUnit) và `ui-test` (SQL Server Docker → import DB → build WAR → Tomcat → TestNG headless → upload Artifacts).

## 4. Chỉnh sửa & lý do (các điểm khác bản mẫu của template)
- Template dùng `mvn clean test -Dgroups=smoke`, nhưng dự án có 2 profile Surefire (`junit` mặc định, `testng` cho Selenium) → job UI chạy `mvn test -Ptestng`.
- UI test cần web đang chạy → thêm SQL Server 2022 (Docker) + Tomcat 10.1 (web dùng Servlet 6 / `jakarta.*`, Tomcat 9 không chạy được).
- `QLCCNew2.sql` có đường dẫn file kiểu Windows `C:\Program Files\...` → CI tạo DB rỗng rồi chỉ chạy từ dòng `USE [QLCCNew2]`.
- SQL Server từ chối mật khẩu `123` (cần mật khẩu mạnh) → CI dùng mật khẩu riêng và `sed` vào `persistence.xml` ngay trong runner, không sửa file trong repo.
- Headless: không cần thêm code, vì `TestConfig` đã bật `--headless=new` khi có biến môi trường `CI` (GitHub tự đặt `CI=true`).
- Upload Artifacts dùng `if: always()` để vẫn có báo cáo và ảnh khi pipeline đỏ.
- Kết quả lần chạy đầu (run #27, commit `f1c616b`, ngày 01/12/2026): **cả 2 job xanh**. Unit Test (JUnit 5) 24 giây, UI Test (Selenium + TestNG, Chrome headless) 2 phút 5 giây, tổng 2 phút 34 giây. Tab Artifacts có `junit-reports` (22,3 KB) và `ui-test-results` (819 KB).
- Workflow chạy xanh ngay lần đầu nên tôi không phải sửa thêm nội dung `test.yml`. Cảnh báo duy nhất là `setup-java@v4` và Node.js 20 sắp bị loại (xem log 04, mục B3).
