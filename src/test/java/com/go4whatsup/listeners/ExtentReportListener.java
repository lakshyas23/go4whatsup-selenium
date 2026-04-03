package com.go4whatsup.listeners;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;
import com.aventstack.extentreports.reporter.configuration.Theme;
import com.go4whatsup.utils.DriverManager;
import com.go4whatsup.utils.ScreenshotUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.testng.ITestContext;
import org.testng.ITestListener;
import org.testng.ITestResult;

import java.text.SimpleDateFormat;
import java.util.Date;

/**
 * ExtentReportListener
 * Generates a beautiful HTML report in reports/ folder after each run
 * Automatically attaches screenshots on test failure
 */
public class ExtentReportListener implements ITestListener {

    private static final Logger log = LogManager.getLogger(ExtentReportListener.class);

    private static ExtentReports          extent;
    private static ThreadLocal<ExtentTest> extentTest = new ThreadLocal<>();

    @Override
    public void onStart(ITestContext context) {
        String timestamp  = new SimpleDateFormat("yyyyMMdd_HHmmss").format(new Date());
        String reportPath = "reports/Go4Whatsup_Report_" + timestamp + ".html";

        ExtentSparkReporter spark = new ExtentSparkReporter(reportPath);
        spark.config().setTheme(Theme.DARK);
        spark.config().setDocumentTitle("Go4Whatsup Test Report");
        spark.config().setReportName("Selenium Automation — Go4Whatsup");
        spark.config().setTimelineEnabled(true);

        extent = new ExtentReports();
        extent.attachReporter(spark);
        extent.setSystemInfo("App URL",    "https://app.go4whatsup.com");
        extent.setSystemInfo("Browser",    "Chrome");
        extent.setSystemInfo("Framework",  "Selenium 4 + TestNG + Maven");
        extent.setSystemInfo("Tester",     "Lakshya Shakya");
        extent.setSystemInfo("Environment","QA");

        log.info("📊 Extent Report initialized: {}", reportPath);
    }

    @Override
    public void onTestStart(ITestResult result) {
        ExtentTest test = extent.createTest(
                result.getMethod().getDescription().isEmpty()
                        ? result.getName()
                        : result.getMethod().getDescription()
        );
        extentTest.set(test);
        log.info("▶ Starting test: {}", result.getName());
    }

    @Override
    public void onTestSuccess(ITestResult result) {
        extentTest.get().pass("✅ Test PASSED");
        log.info("✅ PASSED: {}", result.getName());
    }

    @Override
    public void onTestFailure(ITestResult result) {
        extentTest.get().fail("❌ Test FAILED: " + result.getThrowable());

        // Attach screenshot
        try {
            String screenshotPath = ScreenshotUtils.captureOnFailure(
                    DriverManager.getDriver(), result.getName()
            );
            extentTest.get().addScreenCaptureFromPath(screenshotPath, "Failure Screenshot");
        } catch (Exception e) {
            log.warn("Could not attach screenshot: {}", e.getMessage());
        }

        log.error("❌ FAILED: {} | {}", result.getName(), result.getThrowable().getMessage());
    }

    @Override
    public void onTestSkipped(ITestResult result) {
        extentTest.get().skip("⚠️ Test SKIPPED: " + result.getThrowable());
        log.warn("⚠️ SKIPPED: {}", result.getName());
    }

    @Override
    public void onFinish(ITestContext context) {
        if (extent != null) {
            extent.flush();
            log.info("📊 Report generated in reports/ folder");
        }
    }
}
