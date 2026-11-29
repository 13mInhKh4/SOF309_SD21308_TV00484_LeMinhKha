package com.poly.sof309.ui.tests;

import com.poly.sof309.ui.TestConfig;
import com.poly.sof309.ui.pages.LoginPage;
import com.poly.sof309.ui.pages.LoginPage.Role;
import org.junit.jupiter.api.*;
import org.openqa.selenium.WebDriver;

/**
 * Kịch bản Selenium bằng JUnit 5 (tuần 3). Gắn @Tag("ui") nên mặc định "mvn test" bỏ qua.
 * Chạy: bật Tomcat rồi  mvn test -Dtests.excluded=none -Dgroups=ui
 */
@Tag("ui")
class LoginTest {
    private WebDriver driver;
    private LoginPage loginPage;

    @BeforeEach
    void setUp() {
        driver = TestConfig.newDriver();
        loginPage = new LoginPage(driver).open();
    }

    @AfterEach
    void tearDown() {
        if (driver != null) driver.quit();
    }

    @Test
    @DisplayName("Mở trang đăng nhập thấy đủ form")
    void loginPageIsDisplayed() {
        Assertions.assertTrue(loginPage.isFormDisplayed());
        Assertions.assertTrue(loginPage.title().contains("Đăng Nhập"));
    }

    @Test
    @DisplayName("Đăng nhập Ban quản lý thành công -> /banquanly/binh-chon")
    void loginBqlSuccess() {
        loginPage.login("bql.admin", TestConfig.DEMO_PASSWORD, Role.BANQUANLY);
        loginPage.waitUrlContains("/banquanly/binh-chon");
        Assertions.assertTrue(loginPage.currentUrl().contains("/banquanly/binh-chon"));
    }

    @Test
    @DisplayName("Sai mật khẩu -> hiện banner lỗi")
    void loginWrongPassword() {
        loginPage.login("bql.admin", "sai-mat-khau", Role.BANQUANLY);
        Assertions.assertTrue(loginPage.waitBannerContains("Mật khẩu không chính xác"));
    }
}
