# Nhật ký AI: Debug lỗi test (Tuần 5 - Y6)

> Cách dùng: mỗi lần test hoặc pipeline đỏ, dán stack trace vào mục "Log lỗi", ghi lại phân tích của AI và cách bạn sửa. Mục A là các lỗi đã gặp ở Tuần 2-4; mục B điền khi chạy Actions lần đầu.

## A. Lỗi đã gặp và đã xử lý
| # | Triệu chứng | Nguyên nhân (AI phân tích) | Cách sửa |
| :-: | :-- | :-- | :-- |
| 1 | `mvn test` không chạy: pom báo lỗi XML | `pom.xml` còn dấu xung đột merge `<<<<<<< HEAD … >>>>>>>` | Gộp hai nhánh thành một pom, giữ dependency của web + JUnit 5 + Mockito |
| 2 | `NoSuchElementException: #error-message` | Locator mẫu của template không có trong `dang-nhap.jsp` | Đổi sang `#errorBanner span`; nút đăng nhập là `#btnSubmitLogin` |
| 3 | Mở `/login` bằng GET bị 404 / không thấy form | Trang giao diện là `/dang-nhap`, `/login` chỉ nhận POST (AJAX) | `LoginPage.open()` đi tới `/dang-nhap` |
| 4 | Assert URL sai ngay sau khi bấm đăng nhập | JS chuyển trang sau ~1 giây, assert chạy trước | `WebDriverWait` + `urlContains`, không dùng `Thread.sleep` |
| 5 | Test "đăng ký" không có trang để mở | Web không có trang tự đăng ký | `RegisterPage` dùng modal "Tạo tài khoản" của Ban quản lý |
| 6 | Mẫu `SampleControllerTest` kiểu Spring `@WebMvcTest` không chạy | Dự án là Servlet/JSP, không có Spring | Viết lại bằng Mockito, gọi servlet qua `service()` |

## B. Vấn đề gặp khi đưa pipeline lên GitHub Actions (Tuần 5)
Lần chạy đầu tiên của workflow mới (run #27, commit `f1c616b`) **xanh cả 2 job**, nên không có stack trace lỗi trên CI cần debug. Các vấn đề thật gặp trong quá trình làm Tuần 5:

| # | Triệu chứng | Nguyên nhân (AI phân tích) | Cách xử lý |
| :-: | :-- | :-- | :-- |
| B1 | `Copy-Item : Cannot find path '...\.github\workflows\test.yml' because it does not exist`, sau đó `git commit` báo nothing to commit và `git push` báo Everything up-to-date | Thư mục `.github` là thư mục ẩn, bản giải nén không có file này nên workflow mới chưa vào repo; Git thấy file không đổi nên không có gì để commit | Đóng riêng `test.yml` ở gốc file zip, giải nén rồi chép vào `.github/workflows/`; `git status` thấy `modified` mới commit và push |
| B2 | `mvn : The term 'mvn' is not recognized` khi chạy trong PowerShell | Máy chưa cài Maven vào PATH (chỉ dùng Maven đi kèm IntelliJ) | Chạy `mvn test` bằng tab Maven của IntelliJ; trên GitHub Actions runner đã có sẵn Maven nên không cần cài |
| B3 | Annotations: "Node.js 20 is deprecated" và "setup-java v4 is deprecated, please migrate to actions/setup-java@v5" | Các action `checkout@v4`, `setup-java@v4` dùng Node.js 20 sắp bị loại | Chỉ là cảnh báo, pipeline vẫn xanh; ghi nhận, chưa nâng lên v5 để không đổi workflow đang chạy tốt trước hạn nộp |

**Kết quả lần chạy đầu:** Unit Test (JUnit 5) 24 giây, UI Test (Selenium + TestNG, Chrome headless) 2 phút 5 giây, tổng 2 phút 34 giây, trạng thái Success, có 2 Artifacts (`junit-reports`, `ui-test-results`).
