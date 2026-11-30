# Nhật ký AI: Thiết kế Test Plan & Test Case (Tuần 1 - Y2)

## 1. Ngữ cảnh & Mục tiêu
- Web Polybuilding (Jakarta Servlet/JSP + Hibernate + SQL Server) không có trang tự đăng ký, tài khoản do Ban quản lý cấp.
- Cần `SPECIFICATIONS.md`, `TEST_PLAN.md`, `TEST_CASES.md` bám sát code thật thay vì bản mẫu của template, áp dụng phân vùng tương đương (EP) và phân tích giá trị biên (BVA).

## 2. Prompt đã gửi cho AI
### Lần 1: sinh tài liệu
> "Bạn là QA Lead. Dưới đây là đặc tả nghiệp vụ và mã nguồn dự án Web của tôi: [đính kèm mã nguồn]. Hãy áp dụng kỹ thuật Phân vùng tương đương và Phân tích giá trị biên để thiết kế Test Plan và Bộ Test Case chi tiết cho Controller và UI."
>
> *(Nếu bạn đã dùng câu khác, thay câu trên bằng đúng câu của bạn.)*

### Lần 2: rà soát lại tài liệu so với repo
> "giờ giúp tôi làm các tuần" và "bạn xem coi tôi còn thiếu phần nào" (kèm file zip repo và ảnh bảng lộ trình trong README).

## 3. Kết quả do AI sinh ra (tóm tắt)
**Lần 1**
- `SPECIFICATIONS.md`: 6 vai trò và trang đích sau đăng nhập, luồng `POST /login` (AJAX), quy tắc phân quyền của `AuthFilter`, các CRUD được chọn (Quản lý tài khoản, Phản ánh sự cố, Ghi chỉ số điện nước).
- `TEST_PLAN.md`: mục tiêu, phạm vi, bảng công cụ theo tầng, kỹ thuật EP/BVA/bảng quyết định, môi trường, tiêu chí hoàn thành, lịch trình.
- `TEST_CASES.md`: 73 test case thuộc 7 nhóm: TC_AUTH (16), TC_AUTHZ (7), TC_REDIR (3), TC_PWD (8), TC_ACC (11), TC_INC (13), TC_METER (15); đánh dấu `[UI]` hoặc `[UT]`.
- Mục "Rủi ro & lỗi tiềm ẩn": mã bộ phận viết tắt `LT/KT/BV` ở `LoginServlet` nhưng `AuthFilter` chỉ nhận `LeTan/KeToan/BaoVe`; tạo tài khoản không ràng buộc độ dài mật khẩu.

**Lần 2 (rà soát bằng AI)**
- `README.md` còn dấu xung đột merge `<<<<<<< HEAD`.
- `TEST_PLAN.md` còn placeholder `[Họ và tên - MSSV]`.
- Thiếu file `docs/ai-logs/01_test_design_ai.md`.
- `TEST_PLAN.md` ghi Page Object là `AccountPage`, `IncidentPage`, `MeterPage` và unit test cho `luuSingleChiSo`, nhưng code test thật là `LoginPage`, `RegisterPage`, `CrudPage` và unit test cho `LoginServlet`, `AuthFilter`, `TaiKhoanAdminServlet`, các Util.

## 4. Chỉnh sửa của Sinh viên & Lý do sửa
| Chỗ AI làm sai hoặc thiếu | Cách sửa | Lý do |
| :-- | :-- | :-- |
| README còn dấu xung đột merge, không đọc được | Gộp thành một README: thông tin nhóm, công nghệ, cách chạy web, liên kết tài liệu | Dấu xung đột là lỗi khi merge hai nhánh, repo nộp phải sạch |
| `TEST_PLAN.md` chưa có tên và MSSV | Điền `Lê Minh Kha - TV00484 - SD21308` | Tài liệu nộp phải có thông tin sinh viên |
| Thiếu `01_test_design_ai.md` | Tạo file này | Bắt buộc có đủ 6 file ai-logs để đạt điểm A |
| Kế hoạch ghi tên Page Object và đối tượng unit test không khớp code thật | Sửa lại `TEST_PLAN.md` đúng với các class đã viết | Tài liệu phải khớp với mã nguồn, tránh bị hỏi vấn đáp |
| Cột Trạng thái | Giữ **Chưa chạy** cho đến khi có kết quả thật | Không ghi Pass khi chưa chạy |
