package com.poly.sof309.ui.testng;

import com.poly.sof309.ui.pages.CrudPage;
import com.poly.sof309.ui.pages.LoginPage;
import com.poly.sof309.ui.pages.RegisterPage;
import org.testng.Assert;
import org.testng.annotations.Listeners;
import org.testng.annotations.Test;

import java.text.SimpleDateFormat;
import java.util.Date;

/**
 * CRUD tài khoản (Ban quản lý). LƯU Ý: test tạo tài khoản GHI vào DB thật; hệ thống không có nút xóa,
 * nên dọn bằng SQL:  DELETE ... WHERE tenDangNhap LIKE autotest_%  (xóa nhanVien liên quan trước).
 */
@Listeners(ScreenshotListener.class)
public class AccountTestNG extends BaseTestNG {

    // TestNG dùng 1 instance cho cả class nên biến này được chia sẻ giữa các test phụ thuộc nhau
    private static final String NEW_USER = "autotest_" + new SimpleDateFormat("yyMMddHHmmss").format(new Date());

    @Test(groups = "crud")
    public void accountListShowsSeedAccounts() {
        loginAsBql();
        CrudPage crud = new CrudPage(driver).open();
        Assert.assertTrue(crud.rowCount() > 0, "Bảng tài khoản không được rỗng");
        Assert.assertTrue(crud.hasAccount("bql.admin"), "Phải thấy tài khoản bql.admin");
    }

    @Test(groups = "crud", dependsOnMethods = "accountListShowsSeedAccounts")
    public void createDuplicateAccount_showsError() {
        loginAsBql();
        RegisterPage reg = new RegisterPage(driver).open().openModal();
        reg.fillForm("bql.admin", "123456", "BQL", null, "Trùng Tên", null, null);
        String alert = reg.submitAndGetAlert();
        Assert.assertTrue(alert.contains("đã tồn tại"), "Alert: " + alert);
    }

    @Test(groups = "crud", dependsOnMethods = "accountListShowsSeedAccounts")
    public void createStaffAccount_success() {
        loginAsBql();
        RegisterPage reg = new RegisterPage(driver).open().openModal();
        reg.fillForm(NEW_USER, "123456", "NV", "LeTan", "Nhân Viên Auto Test", "0901234567", "autotest@example.com");
        String alert = reg.submitAndGetAlert();
        Assert.assertTrue(alert.contains("thành công"), "Alert: " + alert);
        Assert.assertTrue(new CrudPage(driver).open().hasAccount(NEW_USER), "Tài khoản mới phải có trong bảng");
    }

    @Test(groups = "crud", dependsOnMethods = "createStaffAccount_success")
    public void lockNewAccount_thenLoginIsRejected() {
        loginAsBql();
        CrudPage crud = new CrudPage(driver).open();
        crud.toggleStatus(NEW_USER);
        Assert.assertEquals(crud.getStatusText(NEW_USER), "Khoá");

        // đăng xuất bằng cách mở lại trang đăng nhập trong phiên mới
        driver.manage().deleteAllCookies();
        LoginPage login = new LoginPage(driver).open();
        login.login(NEW_USER, "123456", LoginPage.Role.LETAN);
        Assert.assertTrue(login.waitBannerContains("bị khóa"), "Banner: " + login.getBannerMessage());
    }
}
