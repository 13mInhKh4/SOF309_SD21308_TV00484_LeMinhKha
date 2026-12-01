package com.poly.sof309.ui.testng;

import com.poly.sof309.ui.TestConfig;
import com.poly.sof309.ui.pages.LoginPage;
import com.poly.sof309.ui.pages.LoginPage.Role;
import org.testng.Assert;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Listeners;
import org.testng.annotations.Test;

/** Tuần 4: TestNG + groups + dependsOnMethods + @DataProvider + chụp ảnh khi fail. */
@Listeners(ScreenshotListener.class)
public class LoginTestNG extends BaseTestNG {

    /** 6 tài khoản demo (js/login.js) và trang đích kỳ vọng (LoginServlet.calculateRedirectUrl). */
    @DataProvider(name = "validAccounts")
    public Object[][] validAccounts() {
        return new Object[][]{
                {"cudan.p101", Role.CUDAN, "/cudan/thong-bao"},
                {"letan.thi", Role.LETAN, "/letan/su-co"},
                {"kythuat.nam", Role.KYTHUAT, "/kythuat/cong-viec"},
                {"ketoan.lan", Role.KETOAN, "/ketoan/chi-so"},
                {"baove.hung", Role.BAOVE, "/baove/dashboard"},
                {"bql.admin", Role.BANQUANLY, "/banquanly/binh-chon"},
        };
    }

    @DataProvider(name = "invalidAccounts")
    public Object[][] invalidAccounts() {
        return new Object[][]{
                {"bql.admin", "sai-mat-khau", Role.BANQUANLY, "Mật khẩu không chính xác"},
                {"khong.ton.tai", "123456", Role.CUDAN, "Tên đăng nhập không tồn tại"},
                {"cudan.p101", "123456", Role.BANQUANLY, "Tên đăng nhập hoặc mật khẩu không đúng"}, // sai tab vai trò
                {"", "123456", Role.CUDAN, "Vui lòng nhập đầy đủ"},
                {"bql.admin", "", Role.BANQUANLY, "Vui lòng nhập đầy đủ"},
        };
    }

    @Test(groups = "smoke", description = "Mở trang đăng nhập")
    public void openLoginPage() {
        LoginPage page = new LoginPage(driver).open();
        Assert.assertTrue(page.isFormDisplayed(), "Form đăng nhập phải hiển thị");
        Assert.assertTrue(page.title().contains("Đăng Nhập"), "Tiêu đề trang: " + page.title());
    }

    // Chỉ chạy nếu openLoginPage PASS (dependsOnMethods)
    @Test(groups = "smoke", dependsOnMethods = "openLoginPage", dataProvider = "validAccounts")
    public void loginValid(String user, Role role, String expectedPath) {
        LoginPage page = new LoginPage(driver).open();
        page.login(user, TestConfig.DEMO_PASSWORD, role);
        page.waitUrlContains(expectedPath);
        Assert.assertTrue(page.currentUrl().contains(expectedPath), "URL hiện tại: " + page.currentUrl());
    }

    @Test(groups = "smoke", dependsOnMethods = "openLoginPage", dataProvider = "invalidAccounts")
    public void loginInvalid(String user, String pass, Role role, String expectedMessage) {
        LoginPage page = new LoginPage(driver).open();
        page.login(user, pass, role);
        Assert.assertTrue(page.waitBannerContains(expectedMessage), "Banner: " + page.getBannerMessage());
        Assert.assertFalse(page.currentUrl().contains("/banquanly/") || page.currentUrl().contains("/cudan/"),
                "Không được chuyển trang khi đăng nhập thất bại");
    }

    /** Cố tình FAIL để lấy ảnh minh chứng trong screenshots/. Không nằm trong testng.xml chính. */
    @Test(groups = "evidence")
    public void intentionalFailure_forScreenshotEvidence() {
        LoginPage page = new LoginPage(driver).open();
        Assert.assertEquals(page.title(), "Tiêu đề cố tình sai", "Fail có chủ đích để chụp ảnh");
    }
}
