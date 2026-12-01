# Nhật ký AI: Code review mã nguồn test (Tuần 6 - Y6)

## 1. Ngữ cảnh & Mục tiêu
- Nhờ AI rà soát code test (Page Object, TestNG, listener) trước khi bảo vệ: tối ưu selector, bỏ code lặp, refactor cấu trúc.

## 2. Yêu cầu gửi cho AI (tóm tắt)
Nhờ AI rà soát mã nguồn test của Tuần 2 đến 4 theo yêu cầu Tuần 6 (tối ưu selector, bớt code lặp, refactor cấu trúc), rồi ghi lại nhận xét.

## 3. Nhận xét của AI sau khi đọc code
**Điểm tốt**
- Đúng POM: locator nằm trong `pages/`, test class không chứa selector.
- Không có `Thread.sleep`; mọi thao tác chờ nằm trong `BasePage` (`WebDriverWait`).
- `ScreenshotListener` dùng `ThreadLocal` (`DriverHolder`) nên an toàn khi chạy song song.
- Data-driven bằng `@DataProvider` cho 6 vai trò và 5 ca đăng nhập sai.

**Đề xuất cải thiện**
1. `CrudPage` lặp lại chuỗi XPath `//strong[normalize-space()="…"]` ở 2 chỗ (`usernameCell` và `resetPassword`).
2. `hasAccount()` dùng `findElements` không chờ, có thể trượt nếu bảng nạp chậm (hiện `open()` đã chờ nên rủi ro thấp).
3. Username đưa thẳng vào XPath giữa cặp nháy kép: username có dấu `"` sẽ làm vỡ XPath (test chỉ dùng chữ và số nên chưa lỗi).
4. `AccountTestNG` ghi tài khoản `autotest_...` vào DB thật và web không có chức năng xóa tài khoản, nên cần dọn dữ liệu.
5. `@Listeners(ScreenshotListener.class)` và `<listener>` trong `testng.xml` có thể khai báo trùng.
6. Mật khẩu demo `TestConfig.DEMO_PASSWORD` đang hard-code, trong khi URL đã cho ghi đè bằng `-Dbase.url`.

## 4. Em đã áp dụng / không áp dụng
| # | Quyết định | Lý do |
| :-: | :-- | :-- |
| 1 | **Đã áp dụng** | Tách hàm `usernameXpath(username)` trong `CrudPage`, `usernameCell` và `resetPassword` cùng dùng. XPath sinh ra giống hệt trước khi sửa nên hành vi không đổi, chỉ bớt lặp. |
| 2 | Không áp dụng | `open()` đã chờ bảng hiển thị trước khi `hasAccount()` được gọi, và cả 16 test đã pass; không cần thêm chờ. |
| 3 | Không áp dụng | Dữ liệu test chỉ gồm chữ và số do chính test sinh ra; ghi nhận làm giới hạn đã biết. |
| 4 | Không áp dụng | Trên GitHub Actions DB là bản tạm, bị hủy sau mỗi lần chạy. Ở máy local, tài khoản `autotest_...` dọn bằng câu SQL `DELETE ... WHERE tenDangNhap LIKE 'autotest_%'` khi cần. |
| 5 | Không áp dụng | `testng-evidence.xml` không khai báo `<listener>`, nên phải giữ `@Listeners` trên class để suite đó vẫn chụp ảnh khi fail. |
| 6 | Không áp dụng | Mật khẩu demo là dữ liệu seed cố định của database mẫu, không phải bí mật; chưa cần cấu hình lại. |

**Nhận xét về AI:** không có đề xuất nào của AI sai về kỹ thuật. Điểm cần tự cân nhắc là AI đề xuất thêm nhiều việc nhưng không phải việc nào cũng đáng làm; em chỉ chọn việc có lợi rõ ràng và không làm đổi hành vi của test đang pass.
