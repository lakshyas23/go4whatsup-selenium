package com.go4whatsup.tests;

import com.go4whatsup.utils.DriverManager;
import com.go4whatsup.utils.ScreenshotUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.WebDriver;
import org.testng.ITestResult;
import org.testng.annotations.AfterClass;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeClass;

/**
 * BaseTest — Parent for ALL test classes
 * Provides: driver init/quit, log, takeScreenshot(), getDriver()
 */
public abstract class BaseTest {

    protected final Logger log = LogManager.getLogger(this.getClass());

    @BeforeClass(alwaysRun = true)
    public void setUp() {
        log.info("═══════════════════════════════════════════════");
        log.info("  Starting: {}", this.getClass().getSimpleName());
        log.info("═══════════════════════════════════════════════");
        DriverManager.initDriver();
    }

    @AfterClass(alwaysRun = true)
    public void tearDown() {
        DriverManager.quitDriver();
        log.info("═══════════════════════════════════════════════");
        log.info("  Finished: {}", this.getClass().getSimpleName());
        log.info("═══════════════════════════════════════════════");
    }

    @AfterMethod(alwaysRun = true)
    public void captureOnFailure(ITestResult result) {
        if (result.getStatus() == ITestResult.FAILURE) {
            String path = ScreenshotUtils.captureOnFailure(getDriver(), result.getName());
            log.error("❌ FAILED: {} | Screenshot: {}", result.getName(), path);
        }
    }

    protected WebDriver getDriver() {
        return DriverManager.getDriver();
    }

    protected void takeScreenshot(String name) {
        ScreenshotUtils.capture(getDriver(), name);
    }
}
