# Nhật ký AI: Thiết kế Test Plan & Test Case (Tuần 1 - Y2)

## 1. Ngữ cảnh & Mục tiêu
- Web Polybuilding (Jakarta Servlet/JSP + Hibernate + SQL Server) không có trang tự đăng ký, tài khoản do Ban quản lý cấp.
- Cần `SPECIFICATIONS.md`, `TEST_PLAN.md`, `TEST_CASES.md` bám sát code thật thay vì bản mẫu của template, áp dụng phân vùng tương đương (EP) và phân tích giá trị biên (BVA).

## 2. Prompt đã gửi cho AI
> (Sửa lại đúng câu bạn đã dùng. Mẫu theo cẩm nang:) "Bạn là QA Lead. Dưới đây là đặc tả nghiệp vụ và mã nguồn dự án Web của tôi: [dán nội dung / đính kèm zip]. Hãy áp dụng kỹ thuật Phân vùng tương đương và Phân tích giá trị biên để thiết kế Test Plan và Bộ Test Case chi tiết cho Controller và UI."

## 3. Kết quả do AI sinh ra (tóm tắt)
- `SPECIFICATIONS.md`: 6 vai trò và trang đích sau đăng nhập, luồng `POST /login` (AJAX), quy tắc phân quyền của `AuthFilter`, các CRUD được chọn (Quản lý tài khoản, Phản ánh sự cố, Ghi chỉ số điện nước).
- `TEST_PLAN.md`: mục tiêu, phạm vi, bảng công cụ theo tầng, kỹ thuật EP/BVA/bảng quyết định, môi trường, tiêu chí hoàn thành, lịch trình.
- `TEST_CASES.md`: 73 test case thuộc 7 nhóm: TC_AUTH (16), TC_AUTHZ (7), TC_REDIR (3), TC_PWD (8), TC_ACC (11), TC_INC (13), TC_METER (15); đánh dấu `[UI]` (Selenium) hoặc `[UT]` (JUnit).
- Mục "Rủi ro & lỗi tiềm ẩn" ghi các điểm AI phát hiện khi đọc code, ví dụ mã bộ phận viết tắt `LT/KT/BV` ở `LoginServlet` nhưng `AuthFilter` chỉ nhận `LeTan/KeToan/BaoVe`; tạo tài khoản không ràng buộc độ dài mật khẩu.

## 4. Chỉnh sửa của Sinh viên & Lý do sửa
- Template giả định có trang `/register` và CRUD sản phẩm; web thật không có, nên đổi sang cấp tài khoản của Ban quản lý, Phản ánh sự cố, Ghi chỉ số.
- Cột Trạng thái để **Chưa chạy** cho đến khi có kết quả thật, không ghi Pass sẵn.
- Điền tên và MSSV vào `TEST_PLAN.md`.
- (Sinh viên điền) Những điểm AI làm sai hoặc thiếu mà tôi đã tự sửa: ........
- (Sinh viên điền) Test case tôi tự thêm / bỏ và lý do: ........
- (Sinh viên điền) Đã tự kiểm chứng các "lỗi tiềm ẩn" trên web chưa: ........
