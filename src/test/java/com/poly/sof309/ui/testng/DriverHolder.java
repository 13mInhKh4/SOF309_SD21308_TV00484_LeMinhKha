package com.poly.sof309.ui.testng;

import org.openqa.selenium.WebDriver;

/** Giữ WebDriver theo từng luồng để ScreenshotListener lấy được driver của test đang fail. */
public final class DriverHolder {
    private static final ThreadLocal<WebDriver> HOLDER = new ThreadLocal<>();
    private DriverHolder() {}
    public static void set(WebDriver driver) { HOLDER.set(driver); }
    public static WebDriver get() { return HOLDER.get(); }
    public static void remove() { HOLDER.remove(); }
}
