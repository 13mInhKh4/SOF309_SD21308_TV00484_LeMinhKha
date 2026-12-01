package com.poly.sof309.ui.testng;

import com.poly.sof309.ui.TestConfig;
import com.poly.sof309.ui.pages.LoginPage;
import org.openqa.selenium.WebDriver;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;

public abstract class BaseTestNG {
    protected WebDriver driver;

    @BeforeMethod(alwaysRun = true)
    public void setUp() {
        driver = TestConfig.newDriver();
        DriverHolder.set(driver);
    }

    @AfterMethod(alwaysRun = true)
    public void tearDown() {
        if (driver != null) driver.quit();
        DriverHolder.remove();
    }

    /** Đăng nhập tài khoản Ban quản lý mẫu và chờ vào được trang sau đăng nhập. */
    protected void loginAsBql() {
        LoginPage page = new LoginPage(driver).open();
        page.login("bql.admin", TestConfig.DEMO_PASSWORD, LoginPage.Role.BANQUANLY);
        page.waitUrlContains("/banquanly/");
    }
}
