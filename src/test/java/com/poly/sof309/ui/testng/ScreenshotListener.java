package com.poly.sof309.ui.testng;

import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.testng.ITestListener;
import org.testng.ITestResult;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.text.SimpleDateFormat;
import java.util.Date;

/** Tự chụp ảnh màn hình vào thư mục screenshots/ mỗi khi một test FAIL. */
public class ScreenshotListener implements ITestListener {

    @Override
    public void onTestFailure(ITestResult result) {
        WebDriver driver = DriverHolder.get();
        if (!(driver instanceof TakesScreenshot)) return;
        try {
            File src = ((TakesScreenshot) driver).getScreenshotAs(OutputType.FILE);
            Path dir = Path.of("screenshots");
            Files.createDirectories(dir);
            String time = new SimpleDateFormat("yyyyMMdd_HHmmss").format(new Date());
            Path target = dir.resolve(result.getMethod().getMethodName() + "_" + time + ".png");
            Files.copy(src.toPath(), target, StandardCopyOption.REPLACE_EXISTING);
            System.out.println("[ScreenshotListener] Đã lưu ảnh lỗi: " + target.toAbsolutePath());
        } catch (IOException | RuntimeException e) {
            System.err.println("[ScreenshotListener] Không chụp được ảnh: " + e.getMessage());
        }
    }
}
