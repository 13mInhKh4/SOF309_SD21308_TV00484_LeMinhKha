package com.poly.sof309.ui.pages;

import com.poly.sof309.ui.TestConfig;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.ElementClickInterceptedException;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebElement;

/**
 * Page Object cho trang /dang-nhap (dang-nhap.jsp + js/login.js).
 * Form gửi AJAX tới /login rồi JS tự chuyển trang sau ~1 giây, nên mọi kiểm tra đều dùng WebDriverWait.
 */
public class LoginPage extends BasePage {

    /** 6 tab vai trò trên trang đăng nhập (id lấy từ dang-nhap.jsp). */
    public enum Role {
        CUDAN("roleCudan"), LETAN("roleLetan"), KYTHUAT("roleKythuat"),
        KETOAN("roleKetoan"), BAOVE("roleBaove"), BANQUANLY("roleBanquanly");

        private final By tab;
        Role(String id) { this.tab = By.id(id); }
    }

    private final By txtUsername = By.id("username");
    private final By txtPassword = By.id("password");
    private final By btnLogin = By.id("btnSubmitLogin");
    private final By banner = By.id("errorBanner");
    private final By bannerText = By.cssSelector("#errorBanner span");

    public LoginPage(WebDriver driver) {
        super(driver);
    }

    public LoginPage open() {
        driver.get(TestConfig.BASE_URL + "/dang-nhap");
        waitVisible(txtUsername);
        return this;
    }

    public boolean isFormDisplayed() {
        return waitVisible(txtUsername).isDisplayed()
                && waitVisible(txtPassword).isDisplayed()
                && waitVisible(btnLogin).isDisplayed();
    }

    public LoginPage chooseRole(Role role) {
        click(role.tab);
        return this;
    }

    public LoginPage enterUsername(String username) {
        type(txtUsername, username);
        return this;
    }

    public LoginPage enterPassword(String password) {
        type(txtPassword, password);
        return this;
    }

    public void clickLogin() {
        WebElement button = waitClickable(btnLogin);
        // Cuộn nút vào giữa màn hình để không bị phần tử khác che
        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block: 'center'});", button);
        try {
            button.click();
        } catch (ElementClickInterceptedException e) {
            // Dự phòng: nếu vẫn bị che thì click bằng JavaScript
            ((JavascriptExecutor) driver).executeScript("arguments[0].click();", button);
        }
    }

    public void login(String username, String password, Role role) {
        chooseRole(role);
        enterUsername(username);
        enterPassword(password);
        clickLogin();
    }

    /** Chờ banner xuất hiện và chứa đoạn thông báo mong đợi. */
    public boolean waitBannerContains(String fragment) {
        return wait.until(ExpectedConditions.textToBePresentInElementLocated(bannerText, fragment));
    }

    public String getBannerMessage() {
        return textOf(bannerText);
    }

    public boolean isBannerVisible() {
        return waitVisible(banner).isDisplayed();
    }
}
