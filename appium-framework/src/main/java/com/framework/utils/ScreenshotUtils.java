package com.framework.utils;

import io.appium.java_client.AppiumDriver;
import org.apache.commons.io.FileUtils;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;

import java.io.File;
import java.text.SimpleDateFormat;
import java.util.Base64;
import java.util.Date;

/**
 * ScreenshotUtils - Captures screenshots on test failure.
 *
 * ═══ HOW IT WORKS ═══
 * - capture(): Saves screenshot as a file to the screenshots directory
 * - captureBase64(): Returns screenshot as Base64 string (for embedding in reports)
 *
 * Both methods are called from TestListener when a test fails.
 * The file-based screenshot goes into target/screenshots/ for archiving.
 * The Base64 version gets embedded directly into the Extent Report HTML.
 */
public class ScreenshotUtils {

    private static final String SCREENSHOT_DIR = "target/screenshots/";

    /**
     * Capture screenshot and save to file.
     * Returns the file path for report linking.
     */
    public static String capture(AppiumDriver driver, String testName) {
        try {
            String timestamp = new SimpleDateFormat("yyyyMMdd_HHmmss").format(new Date());
            String fileName = testName + "_" + timestamp + ".png";
            String filePath = SCREENSHOT_DIR + fileName;

            File screenshot = ((TakesScreenshot) driver).getScreenshotAs(OutputType.FILE);
            File destination = new File(filePath);
            FileUtils.copyFile(screenshot, destination);

            return filePath;
        } catch (Exception e) {
            System.err.println("Screenshot capture failed: " + e.getMessage());
            return null;
        }
    }

    /**
     * Capture screenshot as Base64 string.
     * Used by Extent Reports to embed screenshot directly in HTML.
     */
    public static String captureBase64(AppiumDriver driver) {
        try {
            return ((TakesScreenshot) driver).getScreenshotAs(OutputType.BASE64);
        } catch (Exception e) {
            System.err.println("Base64 screenshot failed: " + e.getMessage());
            return null;
        }
    }
}
