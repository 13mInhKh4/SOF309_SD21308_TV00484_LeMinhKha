# Nhật ký AI: Selenium POM + TestNG (Tuần 3-4 - Y4)

## 1. Ngữ cảnh & Mục tiêu
- Page Object Model cho LoginPage / RegisterPage / CrudPage; WebDriverWait; TestNG groups="smoke", dependsOnMethods, @DataProvider, ITestListener chụp ảnh khi fail.

## 2. Yêu cầu gửi cho AI (tóm tắt)
Nhờ AI xây dựng khung Selenium Page Object Model và nâng cấp lên TestNG (Tuần 3 và 4), dựa trên mã nguồn dự án đã cung cấp.

## 3. Kết quả AI sinh ra (tóm tắt)
- `BasePage`, `LoginPage`, `RegisterPage`, `CrudPage`, `TestConfig`; `LoginTestNG`, `AccountTestNG`, `ScreenshotListener`, `DriverHolder`, `testng.xml`.

## 4. Chỉnh sửa & lý do
- Locator mẫu của template sai: nút đăng nhập dùng `#btnSubmitLogin`, banner lỗi là `#errorBanner span` (không phải `#error-message`), URL trang là `/dang-nhap` (GET `/login` không có).
- Đăng nhập là AJAX và JS chuyển trang sau 1 giây → chờ bằng `urlContains`, không dùng `Thread.sleep`.
- Dự án không có trang đăng ký công khai/xóa tài khoản → `RegisterPage` = modal "Tạo tài khoản" của Ban quản lý, `CrudPage` = bảng tài khoản (xem, khóa/mở, reset pass).
- Kết quả chạy thực tế `LoginTest` (JUnit 5 + Selenium, Chrome mở thật, web chạy local `localhost:8080/chungcu`) ngày 01/12/2026: **3/3 test pass** trong 23 giây, exit code 0. Chi tiết: mở trang đăng nhập thấy đủ form (1,3 giây); đăng nhập Ban quản lý chuyển sang `/banquanly/binh-chon` (4,9 giây); sai mật khẩu hiện banner lỗi (15 giây).
- Console có cảnh báo `Unable to find CDP implementation matching 158` vì Chrome 158 mới hơn Selenium 4.20.0; chỉ là cảnh báo, test vẫn pass nên không xử lý.

- Chạy lại bằng Maven (profile testng) ngày 01/12/2026: Tests run: 16, Failures: 0, Errors: 0, Skipped: 0 - BUILD SUCCESS, thời gian 1 phút 4 giây. Con số 16 là số test thật của suite testng.xml.
