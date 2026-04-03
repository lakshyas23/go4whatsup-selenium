package com.go4whatsup.listeners;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.testng.ITestContext;
import org.testng.ITestListener;
import org.testng.ITestResult;

/**
 * TestListener — prints clean test status to console
 */
public class TestListener implements ITestListener {

    private static final Logger log = LogManager.getLogger(TestListener.class);

    @Override
    public void onTestStart(ITestResult result) {
        log.info("\n══════════════════════════════════════════════════");
        log.info("  ▶ TEST: {}", result.getName());
        log.info("══════════════════════════════════════════════════");
    }

    @Override
    public void onTestSuccess(ITestResult result) {
        log.info("  ✅ PASSED  — {}", result.getName());
    }

    @Override
    public void onTestFailure(ITestResult result) {
        log.error("  ❌ FAILED  — {} | Reason: {}",
                result.getName(), result.getThrowable().getMessage());
    }

    @Override
    public void onTestSkipped(ITestResult result) {
        log.warn("  ⚠️ SKIPPED — {}", result.getName());
    }

    @Override
    public void onFinish(ITestContext context) {
        log.info("\n══════════════════════════════════════════════════");
        log.info("  Suite Complete: {}", context.getName());
        log.info("  ✅ Passed : {}", context.getPassedTests().size());
        log.info("  ❌ Failed : {}", context.getFailedTests().size());
        log.info("  ⚠️ Skipped: {}", context.getSkippedTests().size());
        log.info("══════════════════════════════════════════════════\n");
    }
}
