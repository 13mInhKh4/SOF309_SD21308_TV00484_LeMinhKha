package com.poly.sof309.controllers;

import dao.TaiKhoanDAO;
import entity.TaiKhoan;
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
import org.mockito.ArgumentCaptor;
import servlet.TaiKhoanAdminServlet;

import java.io.PrintWriter;
import java.io.StringWriter;
import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/** [Y3] Unit test cho TaiKhoanAdminServlet (POST /banquanly/tai-khoan): toggle, resetPassword, create. */
class TaiKhoanAdminServletTest {

    private TaiKhoanAdminServlet servlet;
    private TaiKhoanDAO dao;
    private HttpServletRequest req;
    private HttpServletResponse resp;
    private final Map<String, String> params = new HashMap<>();
    private StringWriter body;

    @BeforeEach
    void setUp() throws Exception {
        servlet = new TaiKhoanAdminServlet();
        dao = mock(TaiKhoanDAO.class);
        Field f = TaiKhoanAdminServlet.class.getDeclaredField("taiKhoanDAO");
        f.setAccessible(true);
        f.set(servlet, dao);

        req = mock(HttpServletRequest.class);
        resp = mock(HttpServletResponse.class);
        HttpSession session = mock(HttpSession.class);
        body = new StringWriter();
        params.clear();

        when(req.getMethod()).thenReturn("POST");
        when(req.getSession(false)).thenReturn(session);
        when(session.getAttribute("tenDangNhap")).thenReturn("bql.admin");
        when(resp.getWriter()).thenReturn(new PrintWriter(body, true));
        when(req.getParameter(anyString())).thenAnswer(inv -> params.get(inv.<String>getArgument(0)));
    }

    private String post() throws Exception {
        servlet.service((ServletRequest) req, (ServletResponse) resp);
        return body.toString();
    }

    private void assertMsg(String json, boolean success, String fragment) {
        assertTrue(json.contains("\"success\":" + success), json);
        assertTrue(json.contains(fragment), "Thiếu \"" + fragment + "\" trong: " + json);
    }

    @ParameterizedTest(name = "[{index}] action=[{0}] -> Action không hợp lệ")
    @CsvSource(value = {"xoa", "''", "TOGGLEE"}, ignoreLeadingAndTrailingWhitespace = true)
    void invalidAction(String action) throws Exception {
        params.put("action", action);
        assertMsg(post(), false, "Action không hợp lệ");
    }

    @Test
    void invalidAction_null() throws Exception {
        assertMsg(post(), false, "Action không hợp lệ");
    }

    // ---------- toggle ----------
    @Test
    @DisplayName("toggle: thiếu tên đăng nhập")
    void toggle_blankUser() throws Exception {
        params.put("action", "toggle");
        params.put("tenDangNhap", "   ");
        assertMsg(post(), false, "Tên đăng nhập không hợp lệ");
        verify(dao, never()).toggleAccountStatus(anyString());
    }

    @Test
    @DisplayName("toggle: không được tự khóa chính mình (không phân biệt hoa thường)")
    void toggle_selfLock() throws Exception {
        params.put("action", "toggle");
        params.put("tenDangNhap", "BQL.Admin");
        assertMsg(post(), false, "Không thể tự khóa");
        verify(dao, never()).toggleAccountStatus(anyString());
    }

    @ParameterizedTest(name = "[{index}] DAO trả {0} -> success={0}")
    @CsvSource({"true", "false"})
    void toggle_result(boolean updated) throws Exception {
        params.put("action", "toggle");
        params.put("tenDangNhap", " letan.thi ");
        when(dao.toggleAccountStatus("letan.thi")).thenReturn(updated);
        assertMsg(post(), updated, updated ? "thành công" : "Không tìm thấy tài khoản");
    }

    // ---------- resetPassword ----------
    @ParameterizedTest(name = "[{index}] newPassword=[{0}] -> dùng [{1}]")
    @CsvSource(value = {", 123456", "'', 123456", "'   ', 123456", "' Abc@2026 ', Abc@2026"})
    void resetPassword_defaultsTo123456(String input, String expected) throws Exception {
        params.put("action", "resetPassword");
        params.put("tenDangNhap", "letan.thi");
        params.put("newPassword", input);
        when(dao.resetPassword(anyString(), anyString())).thenReturn(true);
        assertMsg(post(), true, "thành công");
        verify(dao).resetPassword("letan.thi", expected);
    }

    // ---------- create: kiểm tra biên dữ liệu bắt buộc ----------
    @ParameterizedTest(name = "[{index}] user=[{0}] pass=[{1}] role=[{2}] -> thiếu thông tin")
    @CsvSource(value = {
            ", 123456, NV",
            "a.b, , NV",
            "a.b, 123456, ",
            "'   ', 123456, NV",
            "a.b, '   ', NV",
            "a.b, 123456, '   '"
    })
    void create_missingRequiredFields(String user, String pass, String role) throws Exception {
        params.put("action", "create");
        params.put("tenDangNhap", user);
        params.put("matKhau", pass);
        params.put("vaiTro", role);
        assertMsg(post(), false, "Vui lòng điền đầy đủ");
        verify(dao, never()).findByTenDangNhap(anyString());
    }

    @Test
    @DisplayName("create: tên đăng nhập trùng")
    void create_duplicate() throws Exception {
        fillCreate("bql.admin", "123456", "NV", null);
        when(dao.findByTenDangNhap("bql.admin")).thenReturn(new TaiKhoan());
        assertMsg(post(), false, "đã tồn tại");
        verify(dao, never()).createAccountFull(any(), any(), any(), any(), any(), any(), any());
    }

    @ParameterizedTest(name = "[{index}] vaiTro={0}, boPhan nhập={1} -> boPhan lưu={2}")
    @CsvSource({
            "CD,  KeToan,   ",
            "BQL, LeTan,    BanQuanLy",
            "NV,  KeToan,   KeToan",
            "NV,  ,         LeTan"
    })
    @DisplayName("create: suy ra bộ phận từ vai trò")
    void create_derivesBoPhan(String vaiTro, String boPhanInput, String expected) throws Exception {
        fillCreate("new.user", "123456", vaiTro, boPhanInput);
        when(dao.findByTenDangNhap("new.user")).thenReturn(null);

        assertMsg(post(), true, "Tạo tài khoản");

        ArgumentCaptor<TaiKhoan> cap = ArgumentCaptor.forClass(TaiKhoan.class);
        verify(dao).createAccountFull(cap.capture(), any(), any(), any(), any(), any(), eq("123456"));
        assertEquals(expected, cap.getValue().getBoPhanCode());
        assertEquals("HoatDong", cap.getValue().getTrangThaiHoatDong());
    }

    @Test
    @DisplayName("create: maCanHo không phải số thì bị bỏ qua (null), không ném NumberFormatException")
    void create_invalidApartmentIgnored() throws Exception {
        fillCreate("cd.new", "123456", "CD", null);
        params.put("maCanHo", "abc");
        assertMsg(post(), true, "thành công");
        verify(dao).createAccountFull(any(TaiKhoan.class), isNull(), any(), any(), any(), any(), anyString());
    }

    @Test
    @DisplayName("create: lỗi DB được trả về trong JSON")
    void create_dbError() throws Exception {
        fillCreate("new.user", "123456", "NV", "LeTan");
        doThrow(new Exception("Violation of UNIQUE KEY")).when(dao)
                .createAccountFull(any(), any(), any(), any(), any(), any(), any());
        assertMsg(post(), false, "Lỗi DB SQL Server: Violation of UNIQUE KEY");
    }

    private void fillCreate(String user, String pass, String role, String boPhan) {
        params.put("action", "create");
        params.put("tenDangNhap", user);
        params.put("matKhau", pass);
        params.put("vaiTro", role);
        if (boPhan != null) params.put("boPhanCode", boPhan);
        params.put("hoTen", "Người Test");
    }
}
