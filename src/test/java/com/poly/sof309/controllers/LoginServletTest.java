package com.poly.sof309.controllers;

import dao.CuDanDAO;
import dao.TaiKhoanDAO;
import entity.CuDan;
import entity.TaiKhoan;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import servlet.LoginServlet;
import util.PasswordUtil;

import java.io.IOException;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.lang.reflect.Field;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

/**
 * [Y3] Unit test cho LoginServlet (POST /login) - không cần DB, không cần Tomcat.
 * DAO được thay bằng mock; servlet được gọi qua service() với method = POST.
 */
class LoginServletTest {

    private static final String PASS = "123456";
    private static String passHash;

    private LoginServlet servlet;
    private TaiKhoanDAO taiKhoanDAO;
    private CuDanDAO cuDanDAO;
    private HttpServletRequest req;
    private HttpServletResponse resp;
    private HttpSession session;
    private StringWriter body;

    @BeforeAll
    static void hashOnce() {
        passHash = PasswordUtil.hash(PASS); // BCrypt cost 12 chậm ~0.3s nên chỉ băm 1 lần
    }

    @BeforeEach
    void setUp() throws Exception {
        servlet = new LoginServlet();
        taiKhoanDAO = mock(TaiKhoanDAO.class);
        cuDanDAO = mock(CuDanDAO.class);
        inject(servlet, "taiKhoanDAO", taiKhoanDAO);
        inject(servlet, "cuDanDAO", cuDanDAO);

        req = mock(HttpServletRequest.class);
        resp = mock(HttpServletResponse.class);
        session = mock(HttpSession.class);
        body = new StringWriter();

        when(resp.getWriter()).thenReturn(new PrintWriter(body, true));
        when(req.getMethod()).thenReturn("POST");
        when(req.getContextPath()).thenReturn("/chungcu");
        when(req.getSession(true)).thenReturn(session);
    }

    // ---------- helpers ----------
    private static void inject(Object target, String field, Object value) throws Exception {
        Field f = target.getClass().getDeclaredField(field);
        f.setAccessible(true);
        f.set(target, value);
    }

    private String post(String user, String pass, String role) throws Exception {
        when(req.getParameter("tenDangNhap")).thenReturn(user);
        when(req.getParameter("matKhau")).thenReturn(pass);
        when(req.getParameter("vaiTro")).thenReturn(role);
        servlet.service((ServletRequest) req, (ServletResponse) resp);
        return body.toString();
    }

    private TaiKhoan taiKhoan(String vaiTro, String boPhan, String trangThai) {
        TaiKhoan t = new TaiKhoan();
        t.setId(11);
        t.setTenDangNhap("user.test");
        t.setMatKhau(passHash);
        t.setVaiTro(vaiTro);
        t.setBoPhanCode(boPhan);
        t.setTrangThaiHoatDong(trangThai);
        return t;
    }

    private void assertFail(String json, String messageFragment) {
        assertTrue(json.contains("\"success\":false"), "Phải trả success=false nhưng nhận: " + json);
        assertTrue(json.contains(messageFragment), "Thiếu thông báo '" + messageFragment + "' trong: " + json);
    }

    // ---------- kiểm tra biên của form (@ParameterizedTest + @CsvSource) ----------
    @ParameterizedTest(name = "[{index}] user=[{0}] pass=[{1}] -> báo thiếu thông tin")
    @CsvSource(value = {
            ", 123456",          // user null
            "cudan.p101, ",      // pass null
            "'', 123456",        // user rỗng
            "cudan.p101, ''",    // pass rỗng
            "'   ', 123456",     // user toàn khoảng trắng
            "cudan.p101, '   '", // pass toàn khoảng trắng
            "'   ', '   '"       // cả hai khoảng trắng
    })
    @DisplayName("Đăng nhập thất bại khi thiếu tên đăng nhập hoặc mật khẩu")
    void blankInput_isRejected(String user, String pass) throws Exception {
        assertFail(post(user, pass, "cudan"), "Vui lòng nhập đầy đủ");
        verify(taiKhoanDAO, never()).findByTenDangNhap(anyString()); // không được chạm DB
    }

    @Test
    @DisplayName("Tên đăng nhập không tồn tại")
    void unknownUser() throws Exception {
        when(taiKhoanDAO.findByTenDangNhap("ghost")).thenReturn(null);
        assertFail(post("ghost", PASS, "cudan"), "không tồn tại");
    }

    @Test
    @DisplayName("Tài khoản bị khóa không được đăng nhập, dù đúng mật khẩu")
    void lockedAccount() throws Exception {
        when(taiKhoanDAO.findByTenDangNhap("user.test")).thenReturn(taiKhoan("CD", null, "Khoa"));
        assertFail(post("user.test", PASS, "cudan"), "bị khóa");
        verify(req, never()).getSession(true);
    }

    @Test
    @DisplayName("Sai mật khẩu")
    void wrongPassword() throws Exception {
        when(taiKhoanDAO.findByTenDangNhap("user.test")).thenReturn(taiKhoan("CD", null, "HoatDong"));
        assertFail(post("user.test", "saimatkhau", "cudan"), "Mật khẩu không chính xác");
    }

    @ParameterizedTest(name = "[{index}] tab={0}, DB vaiTro={1}, boPhan={2} -> từ chối")
    @CsvSource({
            "banquanly, CD, ",
            "cudan, BQL, BanQuanLy",
            "letan, NV, KeToan",
            "kythuat, NV, LeTan",
            "ketoan, NV, BaoVe",
            "baove, NV, KeToan",
            "khongco, CD, "
    })
    @DisplayName("Chọn sai tab vai trò thì bị từ chối")
    void roleMismatch(String tab, String vaiTroDb, String boPhanDb) throws Exception {
        when(taiKhoanDAO.findByTenDangNhap("user.test")).thenReturn(taiKhoan(vaiTroDb, boPhanDb, "HoatDong"));
        assertFail(post("user.test", PASS, tab), "Tên đăng nhập hoặc mật khẩu không đúng");
    }

    @Test
    @DisplayName("Cư dân chưa gán căn hộ (không có hồ sơ cư dân)")
    void residentWithoutProfile() throws Exception {
        when(taiKhoanDAO.findByTenDangNhap("user.test")).thenReturn(taiKhoan("CD", null, "HoatDong"));
        when(cuDanDAO.findByMaTaiKhoan(anyInt())).thenReturn(null);
        assertFail(post("user.test", PASS, "cudan"), "chưa được gán với căn hộ");
    }

    @Test
    @DisplayName("Cư dân có hồ sơ nhưng maCanHo = null")
    void residentWithoutApartment() throws Exception {
        CuDan cd = mock(CuDan.class);
        when(cd.getMaCanHo()).thenReturn(null);
        when(taiKhoanDAO.findByTenDangNhap("user.test")).thenReturn(taiKhoan("CD", null, "HoatDong"));
        when(cuDanDAO.findByMaTaiKhoan(anyInt())).thenReturn(cd);
        assertFail(post("user.test", PASS, "cudan"), "chưa được gán với căn hộ");
    }

    @Test
    @DisplayName("Cư dân đăng nhập thành công: tạo session + chuyển hướng đúng")
    void residentLoginSuccess() throws Exception {
        CuDan cd = mock(CuDan.class);
        when(cd.getId()).thenReturn(5);
        when(cd.getMaCanHo()).thenReturn(101);
        when(cd.getHoTen()).thenReturn("Nguyễn Văn A");
        when(taiKhoanDAO.findByTenDangNhap("user.test")).thenReturn(taiKhoan("CD", null, "HoatDong"));
        when(cuDanDAO.findByMaTaiKhoan(anyInt())).thenReturn(cd);

        String json = post("user.test", PASS, "cudan");

        assertTrue(json.contains("\"success\":true"), json);
        assertTrue(json.contains("\"redirectUrl\":\"/chungcu/cudan/thong-bao\""), json);
        verify(session).setAttribute("vaiTro", "CD");
        verify(session).setAttribute("maCuDan", 5);
        verify(session).setAttribute("maCanHo", 101);
        verify(session).setAttribute("hoTen", "Nguyễn Văn A");
    }

    @Test
    @DisplayName("Lỗi DB được bắt và trả JSON 'Lỗi hệ thống', không ném ra ngoài")
    void databaseError_isCaught() throws Exception {
        when(taiKhoanDAO.findByTenDangNhap(anyString())).thenThrow(new RuntimeException("DB down"));
        assertFail(post("user.test", PASS, "cudan"), "Lỗi hệ thống: DB down");
    }

    // ---------- assertThrows: ngoại lệ I/O không bị nuốt ----------
    @Test
    @DisplayName("assertThrows: response.getWriter() lỗi -> IOException được ném ra ngoài")
    void writerFailure_propagatesIOException() throws Exception {
        when(resp.getWriter()).thenThrow(new IOException("connection closed"));
        IOException ex = assertThrows(IOException.class,
                () -> servlet.service((ServletRequest) req, (ServletResponse) resp));
        assertEquals("connection closed", ex.getMessage());
    }

    // ---------- calculateRedirectUrl (hàm static thuần logic) ----------
    @ParameterizedTest(name = "[{index}] {0}/{1} -> {2}")
    @CsvSource({
            "CD,  ,          /app/cudan/thong-bao",
            "BQL, BanQuanLy, /app/banquanly/binh-chon",
            "NV,  LeTan,     /app/letan/su-co",
            "NV,  LT,        /app/letan/su-co",
            "NV,  KyThuat,   /app/kythuat/cong-viec",
            "NV,  NVKT,      /app/kythuat/cong-viec",
            "NV,  KeToan,    /app/ketoan/chi-so",
            "NV,  KT,        /app/ketoan/chi-so",
            "NV,  BaoVe,     /app/baove/dashboard",
            "NV,  BV,        /app/baove/dashboard",
            "NV,  BanQuanLy, /app/banquanly/binh-chon",
            "NV,  MAIN,      /app/banquanly/binh-chon",
            "NV,  PhongLa,   /app/dang-nhap",
            "NV,  ,          /app/dang-nhap",
            "XX,  ,          /app/index.jsp"
    })
    @DisplayName("calculateRedirectUrl: điều hướng theo vai trò / bộ phận")
    void redirectUrl(String vaiTro, String boPhan, String expected) {
        assertEquals(expected, LoginServlet.calculateRedirectUrl("/app", vaiTro, boPhan));
    }

    @Test
    @DisplayName("calculateRedirectUrl: contextPath rỗng (deploy ở ROOT)")
    void redirectUrl_emptyContext() {
        assertEquals("/baove/dashboard", LoginServlet.calculateRedirectUrl("", "NV", "BaoVe"));
    }
}
