package com.poly.sof309.ui.pages;

import com.poly.sof309.ui.TestConfig;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;

/**
 * Page Object cho bảng danh sách tài khoản /banquanly/tai-khoan:
 * Read (bảng), Update (công tắc Hoạt động/Khóa, Reset Pass). Hệ thống không có chức năng xóa tài khoản.
 */
public class CrudPage extends BasePage {

    private final By rows = By.cssSelector("table tbody tr");

    public CrudPage(WebDriver driver) {
        super(driver);
    }

    public CrudPage open() {
        driver.get(TestConfig.BASE_URL + "/banquanly/tai-khoan");
        waitVisible(rows);
        return this;
    }

    /** XPath dùng chung tới ô tên đăng nhập trong bảng (tên đặt trong nháy kép). */
    private String usernameXpath(String username) {
        return "//strong[normalize-space()=\"" + username + "\"]";
    }

    private By usernameCell(String username) {
        return By.xpath("//tbody" + usernameXpath(username));
    }

    private By statusSwitch(String username) {
        return By.id("switch_" + username);
    }

    private By statusLabel(String username) {
        return By.id("lbl_" + username);
    }

    public int rowCount() {
        waitVisible(rows);
        return driver.findElements(rows).size();
    }

    public boolean hasAccount(String username) {
        return !driver.findElements(usernameCell(username)).isEmpty();
    }

    public boolean isActive(String username) {
        waitVisible(statusLabel(username));
        return driver.findElement(statusSwitch(username)).isSelected();
    }

    /** Đảo trạng thái; chờ nhãn đổi sang giá trị mới ("Hoạt động" / "Khoá"). */
    public void toggleStatus(String username) {
        boolean wasActive = isActive(username);
        click(statusSwitch(username));
        String expected = wasActive ? "Khoá" : "Hoạt động";
        wait.until(ExpectedConditions.textToBe(statusLabel(username), expected));
    }

    public String getStatusText(String username) {
        return textOf(statusLabel(username));
    }

    /** Bấm Reset Pass: confirm -> OK, rồi đọc alert kết quả. */
    public String resetPassword(String username) {
        click(By.xpath(usernameXpath(username) + "/ancestor::tr//button[contains(.,\"Reset Pass\")]"));
        acceptAlert();          // hộp confirm "Bạn có chắc chắn..."
        return acceptAlert();   // alert kết quả
    }
}
