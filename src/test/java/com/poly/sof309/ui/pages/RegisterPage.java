package com.poly.sof309.ui.pages;

import com.poly.sof309.ui.TestConfig;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.Select;

/**
 * Hệ thống KHÔNG có trang tự đăng ký; tài khoản do Ban quản lý cấp qua modal "Tạo tài khoản"
 * ở /banquanly/tai-khoan. Page này đại diện cho chức năng đăng ký/cấp tài khoản đó (cần đăng nhập BQL trước).
 */
public class RegisterPage extends BasePage {

    private final By btnOpenModal = By.cssSelector("button[data-bs-target=\"#createAccountModal\"]");
    private final By txtUsername = By.id("newTenDangNhap");
    private final By txtPassword = By.id("newMatKhau");
    private final By selRole = By.id("newVaiTro");
    private final By selDepartment = By.id("newBoPhanCode");
    private final By txtFullName = By.id("newHoTen");
    private final By txtPhone = By.id("newSoDienThoai");
    private final By txtEmail = By.id("newEmail");
    private final By btnSubmit = By.cssSelector("#createAccountForm button[type=\"submit\"]");

    public RegisterPage(WebDriver driver) {
        super(driver);
    }

    public RegisterPage open() {
        driver.get(TestConfig.BASE_URL + "/banquanly/tai-khoan");
        waitClickable(btnOpenModal);
        return this;
    }

    public RegisterPage openModal() {
        click(btnOpenModal);
        waitVisible(txtUsername); // chờ hiệu ứng mở modal của Bootstrap
        return this;
    }

    /** @param role "CD" | "NV" | "BQL"  @param department LeTan | KeToan | KyThuat | BaoVe (chỉ dùng khi role = NV) */
    public RegisterPage fillForm(String username, String password, String role, String department,
                                 String fullName, String phone, String email) {
        type(txtUsername, username);
        type(txtPassword, password);
        new Select(waitVisible(selRole)).selectByValue(role);
        if ("NV".equals(role) && department != null) {
            new Select(waitVisible(selDepartment)).selectByValue(department);
        }
        type(txtFullName, fullName);
        if (phone != null) type(txtPhone, phone);
        if (email != null) type(txtEmail, email);
        return this;
    }

    /** Bấm tạo tài khoản và trả về nội dung alert do trang hiển thị (✅ thành công / ⚠️ lỗi). */
    public String submitAndGetAlert() {
        click(btnSubmit);
        return acceptAlert();
    }
}
