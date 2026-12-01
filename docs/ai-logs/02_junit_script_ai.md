# Nhật ký AI: Viết Unit Test cho Controller (Tuần 2 - Y3)

## 1. Ngữ cảnh & Mục tiêu
- Dự án Polybuilding (Jakarta Servlet + JSP, Tomcat 11, SQL Server). Cần unit test cho controller (servlet), dùng `@ParameterizedTest` + `@CsvSource` kiểm tra biên và `assertThrows()` kiểm thử ngoại lệ nghiệp vụ.

## 2. Yêu cầu gửi cho AI (tóm tắt)
Nhờ AI hoàn thành phần Tuần 2 và các tuần kế tiếp theo bảng lộ trình trong README (gửi kèm ảnh), sau đó cung cấp file zip mã nguồn dự án làm đầu vào để viết unit test.

## 3. Kết quả AI sinh ra (tóm tắt)
- Lần 1 (khi chưa có code): khung mẫu dùng Spring `@WebMvcTest`, `ProductController` (không đúng với dự án).
- Lần 2 (sau khi đọc code): `LoginServletTest`, `AuthFilterTest`, `TaiKhoanAdminServletTest` (Mockito mock DAO/request/response), `PasswordUtilTest`, `NFCTheUtilTest`, `SaoKeParserTest` (assertThrows).

## 4. Chỉnh sửa & lý do
- Sửa: dự án là Servlet/JSP chứ không phải Spring MVC → bỏ `@WebMvcTest`, gọi servlet qua `service()` với method POST, thay DAO private bằng mock qua reflection.
- Sửa `pom.xml`: file đang còn dấu xung đột merge (`<<<<<<< HEAD`), gộp lại + thêm Mockito.
- Bỏ `SampleControllerTest` (chỉ test hàm giả `authenticate`), thay bằng test servlet thật.
- Kết quả `mvn test` lúc hoàn thành Tuần 2: Tests run: 116, Failures: 0, Errors: 0, Skipped: 1 (test @Disabled của file mẫu LoginTest), BUILD SUCCESS. Sang Tuần 3, `LoginTest` được thay bằng bản Selenium gắn `@Tag("ui")` nên bị loại khỏi `mvn test` mặc định (xem dòng kết quả chạy lại ở cuối file).
- Lần chạy đầu bị lỗi biên dịch (`package org.openqa.selenium does not exist`): file mẫu LoginTest.java và LoginPage.java của template dùng Selenium nhưng pom.xml AI đưa chưa có thư viện này. Tôi tự thêm dependency `selenium-java` 4.20.0 (scope test) vào pom.xml rồi reload Maven.
- Lần chạy thứ hai có 1 test lỗi: `PasswordUtilTest.hash_emptyReturnsNull` báo "Record at index 1 contains invalid CSV" vì AI viết dòng `""` trong @CsvSource, JUnit không chấp nhận. Tôi đổi sang `@NullAndEmptySource` (thêm import tương ứng) và chạy lại thì pass.
- Chạy lại ngày 30/11/2026 (sau khi hoàn thành Tuần 3): Tests run: 115, Failures: 0, Errors: 0, Skipped: 0 - BUILD SUCCESS. Test UI Selenium gắn @Tag("ui") bị loại khỏi lần chạy này nên không còn test bị bỏ qua.
