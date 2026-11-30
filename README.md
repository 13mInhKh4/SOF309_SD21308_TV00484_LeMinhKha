# SOF309 - Kiểm thử nâng cao cùng AI

**Sinh viên:** Lê Minh Kha - TV00484 - lớp SD21308
**Đề tài:** Polybuilding - Hệ thống quản lý chung cư (Java 17, Jakarta Servlet/JSP, Hibernate, SQL Server)
**GV hướng dẫn:** ThS. Trần Quang Bình

> Dự án gốc do nhóm **Fight Club** (FPT Polyschool) thực hiện: Hà Trần Hải Đăng, Hà Huy Hoàng, Trần Lê Nguyễn, Lê Minh Kha.

## Công nghệ
* Java 17, Jakarta Servlet 6 + JSP/JSTL, Hibernate 6 (JPA), BCrypt
* SQL Server (database `QLCCNew2`), Tomcat 10/11
* IntelliJ IDEA, Maven

## Chạy web ở local
1. Chạy file `QLCCNew2.sql` trong SQL Server.
2. Chỉnh user/password database trong `src/main/resources/META-INF/persistence.xml`.
3. Mở project bằng IntelliJ, deploy lên Tomcat với context path `/chungcu`.
4. Truy cập `http://localhost:8080/chungcu`.

## Tài liệu kiểm thử
| File | Nội dung |
| :-- | :-- |
| [`docs/SPECIFICATIONS.md`](docs/SPECIFICATIONS.md) | Đặc tả nghiệp vụ (vai trò, đăng nhập, phân quyền, CRUD) |
| [`docs/TEST_PLAN.md`](docs/TEST_PLAN.md) | Kế hoạch kiểm thử |
| [`docs/TEST_CASES.md`](docs/TEST_CASES.md) | Bộ test case |
| [`docs/ai-logs/`](docs/ai-logs/) | Nhật ký làm việc với AI (Y6) |
| [`docs/HUONG_DAN_CHI_TIET_6_TUAN.md`](docs/HUONG_DAN_CHI_TIET_6_TUAN.md) | Cẩm nang 6 tuần của giảng viên |

## Chạy test
```bash
mvn test
```
