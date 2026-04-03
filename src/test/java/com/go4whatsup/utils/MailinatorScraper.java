package com.go4whatsup.utils;

import io.github.bonigarcia.wdm.WebDriverManager;
import org.openqa.selenium.*;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;

/**
 * MailinatorScraper v2 — Run as Java Application
 * Fixes: uses JS click to bypass ElementNotInteractableException
 * Goal: find exact selector for inbox row + OTP iframe
 */
public class MailinatorScraper {

    private static final String INBOX_URL =
        "https://www.mailinator.com/v4/public/inboxes.jsp?to=stage01";

    public static void main(String[] args) throws Exception {
        System.out.println("\n══════════════════════════════════════════════════");
        System.out.println("   Mailinator Scraper v2");
        System.out.println("══════════════════════════════════════════════════\n");

        WebDriverManager.chromedriver().setup();
        ChromeOptions opts = new ChromeOptions();
        opts.addArguments("--start-maximized");

        WebDriver driver = new ChromeDriver(opts);
        JavascriptExecutor js = (JavascriptExecutor) driver;
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(20));

        try {
            // ── Open inbox ────────────────────────────────────────────────
            System.out.println("🌐 Opening: " + INBOX_URL);
            driver.get(INBOX_URL);
            Thread.sleep(4000);

            System.out.println("📄 Title : " + driver.getTitle());
            System.out.println("🔗 URL   : " + driver.getCurrentUrl());

            // ── Print ALL table rows with their HTML ──────────────────────
            System.out.println("\n── ALL TR ELEMENTS ─────────────────────────────────");
            List<WebElement> allRows = driver.findElements(By.tagName("tr"));
            System.out.println("Total <tr> count: " + allRows.size());
            for (int i = 0; i < allRows.size(); i++) {
                String txt  = allRows.get(i).getText().trim();
                String html = allRows.get(i).getAttribute("outerHTML");
                if (!txt.isEmpty() || html.length() > 50) {
                    System.out.println("\n  ── TR[" + i + "] ──");
                    System.out.println("  Text: " + txt.substring(0, Math.min(100, txt.length())));
                    System.out.println("  HTML: " + html.substring(0, Math.min(300, html.length())));
                }
            }

            // ── Print all elements with 'inbox' or 'msg' in id/class ──────
            System.out.println("\n── ELEMENTS WITH inbox/msg/mail IN ID OR CLASS ─────");
            List<WebElement> allEls = driver.findElements(By.cssSelector("[id],[class]"));
            for (WebElement el : allEls) {
                String id  = el.getAttribute("id");
                String cls = el.getAttribute("class");
                String tag = el.getTagName();
                if ((id != null && (id.contains("inbox") || id.contains("msg") || id.contains("mail"))) ||
                    (cls != null && (cls.contains("inbox") || cls.contains("msg") || cls.contains("mail")))) {
                    String txt = el.getText().trim();
                    System.out.printf("  <%s> id='%s' class='%s'%n    text='%s'%n",
                        tag, id, cls,
                        txt.substring(0, Math.min(150, txt.length())).replace("\n", " | "));
                }
            }

            // ── Try JS click on each row until something changes ──────────
            System.out.println("\n── TRYING JS CLICK ON EACH ROW ────────────────────");
            String urlBefore = driver.getCurrentUrl();

            for (int i = 0; i < Math.min(allRows.size(), 30); i++) {
                WebElement row = allRows.get(i);
                String txt = row.getText().trim();
                if (txt.isEmpty()) continue;

                System.out.println("  JS clicking TR[" + i + "]: " + txt.substring(0, Math.min(80, txt.length())));
                try {
                    js.executeScript("arguments[0].click();", row);
                    Thread.sleep(2000);

                    String urlAfter = driver.getCurrentUrl();
                    if (!urlAfter.equals(urlBefore)) {
                        System.out.println("  ✅ URL changed to: " + urlAfter);
                        urlBefore = urlAfter;
                    }

                    // Check iframes immediately after click
                    List<WebElement> frames = driver.findElements(By.tagName("iframe"));
                    System.out.println("  Iframes found: " + frames.size());
                    for (WebElement frame : frames) {
                        String fId = frame.getAttribute("id");
                        System.out.println("    iframe id='" + fId + "'");
                        if (fId != null && !fId.isEmpty()) {
                            try {
                                driver.switchTo().frame(frame);
                                String body = driver.findElement(By.tagName("body")).getText();
                                System.out.println("    BODY (first 500): " +
                                    body.substring(0, Math.min(500, body.length())));
                                if (body.contains("OTP") || body.matches(".*\\d{4,6}.*")) {
                                    System.out.println("    🎯 OTP IS IN THIS IFRAME! id='" + fId + "'");
                                }
                                driver.switchTo().defaultContent();
                            } catch (Exception e) {
                                driver.switchTo().defaultContent();
                            }
                        }
                    }
                } catch (Exception e) {
                    System.out.println("  ⚠️ Click failed: " + e.getMessage().split("\n")[0]);
                }
            }

            // ── After clicking, print all visible text on page ────────────
            System.out.println("\n── FULL PAGE TEXT AFTER CLICKS ─────────────────────");
            String pageText = driver.findElement(By.tagName("body")).getText();
            System.out.println(pageText.substring(0, Math.min(3000, pageText.length())));

            // ── Print iframes one more time ───────────────────────────────
            System.out.println("\n── FINAL IFRAME CHECK ──────────────────────────────");
            List<WebElement> frames = driver.findElements(By.tagName("iframe"));
            System.out.println("Iframes: " + frames.size());
            for (WebElement frame : frames) {
                String fId   = frame.getAttribute("id");
                String fName = frame.getAttribute("name");
                System.out.println("  id='" + fId + "' name='" + fName + "'");
                try {
                    driver.switchTo().frame(frame);
                    String body = driver.findElement(By.tagName("body")).getText();
                    System.out.println("  Body (800): " + body.substring(0, Math.min(800, body.length())));
                    driver.switchTo().defaultContent();
                } catch (Exception e) {
                    System.out.println("  ⚠️ " + e.getMessage().split("\n")[0]);
                    driver.switchTo().defaultContent();
                }
            }

            System.out.println("\n══════════════════════════════════════════════════");
            System.out.println("   Done — keeping browser open 60s for inspection");
            System.out.println("══════════════════════════════════════════════════");
            Thread.sleep(60000);

        } finally {
            driver.quit();
        }
    }
}
