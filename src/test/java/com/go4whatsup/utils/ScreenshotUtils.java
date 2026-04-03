package com.go4whatsup.utils;

import com.go4whatsup.config.ConfigReader;
import org.apache.commons.io.FileUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;

import java.io.File;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;

/**
 * ScreenshotUtils
 * Captures screenshots and saves to /screenshots folder
 */
public class ScreenshotUtils {

    private static final Logger log = LogManager.getLogger(ScreenshotUtils.class);
    private static final String SCREENSHOTS_DIR = ConfigReader.getOrDefault("screenshots.dir", "screenshots");

    /**
     * Capture screenshot and return file path
     * @param driver   WebDriver instance
     * @param testName Name used in filename
     * @return absolute path to saved screenshot
     */
    public static String capture(WebDriver driver, String testName) {
        String timestamp = new SimpleDateFormat("yyyyMMdd_HHmmss").format(new Date());
        String fileName  = testName.replaceAll("[^a-zA-Z0-9_]", "_") + "_" + timestamp + ".png";
        String filePath  = SCREENSHOTS_DIR + File.separator + fileName;

        try {
            File src  = ((TakesScreenshot) driver).getScreenshotAs(OutputType.FILE);
            File dest = new File(filePath);
            dest.getParentFile().mkdirs();
            FileUtils.copyFile(src, dest);
            log.info("📸 Screenshot saved: {}", filePath);
            return dest.getAbsolutePath();
        } catch (IOException e) {
            log.error("❌ Screenshot failed: {}", e.getMessage());
            return "";
        }
    }

    /**
     * Capture with FAILED_ prefix (for test failures)
     */
    public static String captureOnFailure(WebDriver driver, String testName) {
        return capture(driver, "FAILED_" + testName);
    }
}
