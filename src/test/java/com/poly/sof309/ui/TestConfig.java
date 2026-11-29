package com.poly.sof309.ui;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;

import java.time.Duration;

/** Cấu hình dùng chung cho test giao diện (JUnit + TestNG). */
public final class TestConfig {
    private TestConfig() {}

    /** Đổi bằng: mvn test -Dbase.url=http://localhost:8080/chungcu */
    public static final String BASE_URL = System.getProperty("base.url", "http://localhost:8080/chungcu");

    /** Mật khẩu demo của các tài khoản seed (xem js/login.js). */
    public static final String DEMO_PASSWORD = "123456";

    public static WebDriver newDriver() {
        ChromeOptions options = new ChromeOptions();
        boolean ci = Boolean.parseBoolean(System.getenv("CI")) || Boolean.getBoolean("headless");
        if (ci) {
            options.addArguments("--headless=new", "--no-sandbox", "--disable-dev-shm-usage", "--window-size=1920,1080");
        }
        WebDriver driver = new ChromeDriver(options);
        // Không dùng implicitlyWait: chỉ dùng WebDriverWait tường minh trong các Page class
        driver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(30));
        if (!ci) driver.manage().window().maximize();
        return driver;
    }
}
