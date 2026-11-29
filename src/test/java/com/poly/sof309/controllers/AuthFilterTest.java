package com.poly.sof309.controllers;

import dao.TaiKhoanDAO;
import dao.ThongBaoDAO;
import entity.TaiKhoan;
import filter.AuthFilter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.lang.reflect.Field;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

/** [Y3] Unit test cho AuthFilter: whitelist, chưa đăng nhập, tài khoản bị khóa, phân quyền theo vai trò. */
class AuthFilterTest {

    private AuthFilter filter;
    private TaiKhoanDAO taiKhoanDAO;
    private HttpServletRequest req;
    private HttpServletResponse resp;
    private HttpSession session;
    private FilterChain chain;
    private RequestDispatcher forbiddenView;

    @BeforeEach
    void setUp() throws Exception {
        filter = new AuthFilter();
        taiKhoanDAO = mock(TaiKhoanDAO.class);
        inject("taiKhoanDAO", taiKhoanDAO);
        inject("thongBaoDAO", mock(ThongBaoDAO.class));

        req = mock(HttpServletRequest.class);
        resp = mock(HttpServletResponse.class);
        session = mock(HttpSession.class);
        chain = mock(FilterChain.class);
        forbiddenView = mock(RequestDispatcher.class);

        when(req.getContextPath()).thenReturn("/chungcu");
        when(req.getRequestDispatcher("/WEB-INF/views/403.jsp")).thenReturn(forbiddenView);
    }

    private void inject(String field, Object value) throws Exception {
        Field f = AuthFilter.class.getDeclaredField(field);
        f.setAccessible(true);
        f.set(filter, value);
    }

    private void requestPath(String path) {
        when(req.getRequestURI()).thenReturn("/chungcu" + path);
    }

    private void loggedIn(String vaiTro, String boPhan, String trangThaiDb) {
        when(req.getSession(false)).thenReturn(session);
        when(session.getAttribute("idTaiKhoan")).thenReturn(11);
        when(session.getAttribute("tenDangNhap")).thenReturn("user.test");
        when(session.getAttribute("vaiTro")).thenReturn(vaiTro);
        when(session.getAttribute("boPhanCode")).thenReturn(boPhan);
        TaiKhoan tk = new TaiKhoan();
        tk.setTenDangNhap("user.test");
        tk.setTrangThaiHoatDong(trangThaiDb);
        when(taiKhoanDAO.findByTenDangNhap(anyString())).thenReturn(tk);
    }

    private void run() throws Exception {
        filter.doFilter((ServletRequest) req, (ServletResponse) resp, chain);
    }

    @ParameterizedTest(name = "whitelist: {0}")
    @ValueSource(strings = {"/", "/index.jsp", "/dang-nhap", "/dang-nhap-the", "/login", "/logout",
            "/css/style.css", "/js/login.js", "/assets/mau-sao-ke.csv", "/favicon.ico"})
    @DisplayName("Đường dẫn công khai đi thẳng, không cần session")
    void whitelistedPaths_passThrough(String path) throws Exception {
        requestPath(path);
        run();
        verify(chain).doFilter(req, resp);
        verify(resp, never()).sendRedirect(anyString());
    }

    @Test
    @DisplayName("Chưa đăng nhập -> chuyển về /dang-nhap")
    void noSession_redirectsToLogin() throws Exception {
        requestPath("/banquanly/binh-chon");
        when(req.getSession(false)).thenReturn(null);
        run();
        verify(resp).sendRedirect("/chungcu/dang-nhap");
        verify(chain, never()).doFilter(req, resp);
    }

    @Test
    @DisplayName("Session thiếu thông tin tài khoản -> chuyển về /dang-nhap")
    void sessionWithoutAccount_redirectsToLogin() throws Exception {
        requestPath("/cudan/thong-bao");
        when(req.getSession(false)).thenReturn(session); // các attribute đều null
        run();
        verify(resp).sendRedirect("/chungcu/dang-nhap");
    }

    @Test
    @DisplayName("Tài khoản bị khóa giữa chừng -> hủy session và đá về /dang-nhap")
    void lockedAccount_isLoggedOut() throws Exception {
        requestPath("/banquanly/binh-chon");
        loggedIn("BQL", "BanQuanLy", "Khoa");
        run();
        verify(session).invalidate();
        verify(resp).sendRedirect("/chungcu/dang-nhap");
        verify(chain, never()).doFilter(req, resp);
    }

    @ParameterizedTest(name = "[{index}] {0} với {1}/{2} -> bị chặn 403 = {3}")
    @CsvSource({
            "/banquanly/tai-khoan, BQL, BanQuanLy, false",
            "/banquanly/tai-khoan, CD,  ,          true",
            "/banquanly/tai-khoan, NV,  LeTan,     true",
            "/cudan/thong-bao,     CD,  ,          false",
            "/cudan/thong-bao,     BQL, BanQuanLy, true",
            "/letan/su-co,         NV,  LeTan,     false",
            "/letan/su-co,         NV,  KeToan,    true",
            "/kythuat/cong-viec,   NV,  KyThuat,   false",
            "/kythuat/cong-viec,   NV,  LeTan,     true",
            "/ketoan/chi-so,       NV,  KeToan,    false",
            "/ketoan/chi-so,       NV,  BaoVe,     true",
            "/baove/dashboard,     NV,  BaoVe,     false",
            "/baove/dashboard,     CD,  ,          true",
            "/nhanvien/cham-cong,  NV,  LeTan,     false",
            "/nhanvien/cham-cong,  BQL, BanQuanLy, false",
            "/nhanvien/cham-cong,  CD,  ,          true"
    })
    @DisplayName("Phân quyền theo vai trò / bộ phận")
    void roleBasedAccess(String path, String vaiTro, String boPhan, boolean forbidden) throws Exception {
        requestPath(path);
        loggedIn(vaiTro, boPhan, "HoatDong");
        run();
        if (forbidden) {
            verify(resp).setStatus(HttpServletResponse.SC_FORBIDDEN);
            verify(forbiddenView).forward(req, resp);
            verify(chain, never()).doFilter(req, resp);
        } else {
            verify(chain).doFilter(req, resp);
            verify(resp, never()).setStatus(HttpServletResponse.SC_FORBIDDEN);
        }
    }
}
