package com.go4whatsup.utils;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * MailinatorOTPHelper
 *
 * Key insight from testing:
 *   - JS click on row does NOT trigger Angular router navigation
 *   - When email URL (?msgid=...) is opened DIRECTLY, iframe loads correctly
 *   - Solution: extract msgid from row id attribute → navigate directly to URL
 *
 * Row HTML confirmed:
 *   <tr id="row_stage01-1775193405-01283186223012" ...>
 *   The row ID itself IS the message ID (strip "row_" prefix)
 *
 * Direct URL:
 *   https://www.mailinator.com/v4/public/inboxes.jsp?msgid=stage01-1775193405-01283186223012
 */
public class MailinatorOTPHelper {

    private static final Logger log = LogManager.getLogger(MailinatorOTPHelper.class);

    private static final String INBOX_URL =
        "https://www.mailinator.com/v4/public/inboxes.jsp?to=stage01";
    private static final String MSG_URL =
        "https://www.mailinator.com/v4/public/inboxes.jsp?msgid=";

    private static final int  MAX_RETRY = 12;
    private static final long POLL_MS   = 5000L;
    private static final int  WAIT_SEC  = 20;

    public static String fetchOTP(long afterEpochMs) {
        log.info("📬 Opening Mailinator tab...");

        WebDriver driver = DriverManager.getDriver();
        String    appTab = driver.getWindowHandle();

        try {
            // Open new tab and go to inbox
            driver.switchTo().newWindow(WindowType.TAB);
            driver.get(INBOX_URL);
            log.info("🌐 Mailinator: {}", driver.getCurrentUrl());

            for (int attempt = 1; attempt <= MAX_RETRY; attempt++) {
                log.info("📨 Attempt {}/{}", attempt, MAX_RETRY);

                try {
                    String otp = tryGetOTP(driver, afterEpochMs);
                    if (otp != null) {
                        log.info("✅ OTP: [{}]", otp);
                        return otp;
                    }
                } catch (Exception e) {
                    log.warn("Attempt {} error: {}", attempt,
                        e.getMessage().split("\n")[0]);
                }

                if (attempt < MAX_RETRY) {
                    log.info("🔄 Refreshing inbox in {}ms...", POLL_MS);
                    Thread.sleep(POLL_MS);
                    driver.get(INBOX_URL);
                    Thread.sleep(3000);
                }
            }

            throw new RuntimeException(
                "OTP not found in Mailinator after " + MAX_RETRY + " attempts.");

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException("Interrupted", e);
        } finally {
            try {
                driver.switchTo().defaultContent();
                driver.close();
                driver.switchTo().window(appTab);
                log.info("↩️ Back to app tab");
            } catch (Exception e) {
                log.warn("Tab switch: {}", e.getMessage());
            }
        }
    }

    // ─── Core: find row → extract msgid → navigate directly ─────────────

    private static String tryGetOTP(WebDriver driver,
                                     long afterEpochMs) throws InterruptedException {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(WAIT_SEC));

        // Wait for inbox rows to appear
        try {
            wait.until(ExpectedConditions.presenceOfElementLocated(
                By.cssSelector("tr[id^='row_']")));
        } catch (Exception e) {
            log.warn("No inbox rows visible yet");
            return null;
        }

        List<WebElement> rows = driver.findElements(
            By.cssSelector("tr[id^='row_']"));
        log.info("📋 Found {} row(s)", rows.size());

        for (WebElement row : rows) {
            String rowId   = row.getAttribute("id");   // e.g. row_stage01-1775193405-...
            String rowText = row.getText().trim();
            log.info("  Row: id='{}' text='{}'", rowId, rowText);

            if (rowId == null || rowId.isEmpty()) continue;

            // Extract the message ID — strip "row_" prefix
            // rowId = "row_stage01-1775193405-01283186223012"
            // msgId = "stage01-1775193405-01283186223012"
            String msgId = rowId.startsWith("row_")
                ? rowId.substring(4)
                : rowId;

            // Extract timestamp from msgId to check it's newer than afterEpochMs
            // msgId format: stage01-{epochSeconds}-{random}
            try {
                String[] parts = msgId.split("-");
                if (parts.length >= 2) {
                    long msgEpochMs = Long.parseLong(parts[1]) * 1000L;
                    if (msgEpochMs < afterEpochMs) {
                        log.info("  ⏭️ Skipping old email ({}ms < {}ms)",
                            msgEpochMs, afterEpochMs);
                        continue;
                    }
                }
            } catch (Exception e) {
                log.debug("Could not parse timestamp from msgId: {}", msgId);
                // Don't skip — try anyway
            }

            // Navigate DIRECTLY to the message URL (this triggers Angular router)
            String directUrl = MSG_URL + msgId;
            log.info("🌐 Navigating directly to: {}", directUrl);
            driver.get(directUrl);
            Thread.sleep(4000); // wait for Angular to render

            log.info("  Current URL: {}", driver.getCurrentUrl());

            // Now try reading from iframes
            String otp = readFromIframe(driver, "html_msg_body");
            if (otp != null) return otp;

            otp = readFromIframe(driver, "texthtml_msg_body");
            if (otp != null) return otp;

            // Go back to inbox for next attempt
            driver.get(INBOX_URL);
            Thread.sleep(2000);
        }

        return null;
    }

    // ─── Read OTP from iframe by id ───────────────────────────────────────

    private static String readFromIframe(WebDriver driver, String iframeId) {
        try {
            driver.switchTo().defaultContent();

            // Wait for the iframe element to be present
            new WebDriverWait(driver, Duration.ofSeconds(10))
                .until(ExpectedConditions.presenceOfElementLocated(
                    By.id(iframeId)));

            WebElement frame = driver.findElement(By.id(iframeId));
            driver.switchTo().frame(frame);

            // Wait for body to have actual content
            try {
                new WebDriverWait(driver, Duration.ofSeconds(8))
                    .until(d -> {
                        try {
                            String t = d.findElement(By.tagName("body")).getText();
                            return t != null && t.trim().length() > 20;
                        } catch (Exception ex) {
                            return false;
                        }
                    });
            } catch (Exception e) {
                // Body might be in innerHTML even if getText() is empty
                // Try getting innerHTML via JS
                try {
                    String html = (String) ((JavascriptExecutor) driver)
                        .executeScript(
                            "return document.body ? document.body.innerHTML : ''");
                    driver.switchTo().defaultContent();
                    if (html != null && html.length() > 50) {
                        log.info("📄 iframe#{} innerHTML (first 300): {}",
                            iframeId, html.substring(0, Math.min(300, html.length())));
                        // Strip HTML tags for regex matching
                        String plain = html
                            .replaceAll("<[^>]+>", " ")
                            .replaceAll("&nbsp;", " ")
                            .replaceAll("\\s{2,}", " ").trim();
                        return extractOTP(plain);
                    }
                } catch (Exception ex2) {
                    log.debug("innerHTML fallback failed: {}", ex2.getMessage());
                }
                driver.switchTo().defaultContent();
                log.warn("iframe#{} body empty after 8s wait", iframeId);
                return null;
            }

            String bodyText = driver.findElement(By.tagName("body")).getText();
            driver.switchTo().defaultContent();

            log.info("📄 iframe#{} (first 400): {}",
                iframeId, bodyText.substring(0, Math.min(400, bodyText.length())));

            return extractOTP(bodyText);

        } catch (Exception e) {
            log.warn("iframe#{} failed: {}", iframeId,
                e.getMessage().split("\n")[0]);
            try { driver.switchTo().defaultContent(); } catch (Exception ignored) {}
            return null;
        }
    }

    // ─── OTP regex ────────────────────────────────────────────────────────

    private static String extractOTP(String text) {
        if (text == null || text.isEmpty()) return null;

        String[][] patterns = {
            { "one-time password \\(OTP\\) is:\\s*(\\d{4,6})", "Go4Whatsup exact" },
            { "OTP[^\\d]*(\\d{4,6})",                          "OTP + digits"     },
            { "password[^\\d]*(\\d{4,6})",                     "password"         },
            { "is:\\s*(\\d{4,6})",                             "is: XXXX"         },
            { "(?m)^\\s*(\\d{4})\\s*$",                       "4-digit line"     },
            { "(?m)^\\s*(\\d{6})\\s*$",                       "6-digit line"     },
        };

        for (String[] entry : patterns) {
            Matcher m = Pattern.compile(
                entry[0], Pattern.CASE_INSENSITIVE).matcher(text);
            if (m.find()) {
                log.info("🎯 OTP matched [{}]: {}", entry[1], m.group(1));
                return m.group(1).trim();
            }
        }

        log.warn("❌ No OTP pattern matched in: {}",
            text.substring(0, Math.min(200, text.length())));
        return null;
    }
}