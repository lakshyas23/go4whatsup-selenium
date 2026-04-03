package com.go4whatsup.pages;

import com.go4whatsup.config.ConfigReader;
import com.go4whatsup.config.Selectors;
import com.go4whatsup.utils.WaitUtils;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;

/**
 * DashboardPage — Page Factory
 * https://stageapp.go4whatsup.com/dashboard
 *
 * Expected values loaded from config.properties:
 *   expected.user.name  = moj water
 *   expected.user.phone = +919229225551
 */
public class DashboardPage extends BasePage {

    private final String expectedName  = ConfigReader.get("expected.user.name");
    private final String expectedPhone = ConfigReader.get("expected.user.phone");

    // ── @FindBy CSS ───────────────────────────────────────────────────────

    @FindBy(css = "h4[_ngcontent-ng-c268674071]")
    private WebElement userNameExact;

    @FindBy(css = "p[_ngcontent-ng-c268674071]")
    private WebElement userPhoneExact;

    @FindBy(css = "h4")
    private WebElement userNameFallback;

    @FindBy(css = "app-root")
    private WebElement appRoot;

    @FindBy(css = "input#phone")
    private WebElement loginMobileInput;

    @FindBy(css = "a#loginBtn")
    private WebElement loginBtn;

    @FindBy(css = "button.btn_theme")
    private WebElement sendOtpBtn;

    // ── @FindBy XPath ─────────────────────────────────────────────────────

    // XPath uses values from config — dynamic based on expected values
    @FindBy(xpath = "//h4[contains(@class,'name') or contains(@class,'user')] | //h4")
    private WebElement userNameXPath;

    @FindBy(xpath = "//p[contains(text(),'+91')]")
    private WebElement userPhoneXPath;

    @FindBy(xpath = "//h4[contains(text(),'moj') or contains(text(),'water') or contains(text(),'Lakshya')]")
    private WebElement userNameContains;

    // ── Constructor ───────────────────────────────────────────────────────

    public DashboardPage(WebDriver driver) {
        super(driver);
    }

    // ── URL ───────────────────────────────────────────────────────────────

    public boolean isDashboardLoaded() {
        boolean ok = WaitUtils.waitForUrlContains(driver, "/dashboard", 25);
        log.info("🌐 Dashboard URL: {} | OK: {}", getCurrentUrl(), ok);
        return ok;
    }

    // ── Login form gone ───────────────────────────────────────────────────

    public boolean isLoginFormGone() {
        boolean r1 = !isDisplayed(loginMobileInput);
        boolean r2 = !isDisplayed(loginBtn);
        boolean r3 = !isDisplayed(sendOtpBtn);
        log.info("🔒 Login form gone: mobile={} loginBtn={} otpBtn={}", r1, r2, r3);
        return r1 && r2 && r3;
    }

    // ── User name ─────────────────────────────────────────────────────────

    public String getUserName() {
        try {
            String name = getText(userNameExact);
            log.info("👤 Name (CSS exact): '{}'", name);
            return name;
        } catch (Exception e) {
            try {
                String name = getText(userNameContains);
                log.info("👤 Name (XPath contains): '{}'", name);
                return name;
            } catch (Exception e2) {
                String name = getText(userNameFallback);
                log.info("👤 Name (CSS fallback h4): '{}'", name);
                return name;
            }
        }
    }

    public String getUserNameByXPath() {
        // Build XPath dynamically using expected name from config
        String xpath = "//h4[contains(normalize-space(),'" + expectedName + "')]";
        try {
            return getTextByXPath(xpath);
        } catch (Exception e) {
            log.warn("XPath name '{}' not found, trying generic h4", xpath);
            return getText(userNameFallback);
        }
    }

    public boolean isUserNameCorrect() {
        String actual = getUserName();
        boolean ok = actual.contains(expectedName);
        log.info("✅ Name: expected='{}' actual='{}' match={}", expectedName, actual, ok);
        return ok;
    }

    // ── Phone ─────────────────────────────────────────────────────────────

    public String getUserPhone() {
        try {
            String phone = getText(userPhoneExact);
            log.info("📱 Phone (CSS exact): '{}'", phone);
            return phone;
        } catch (Exception e) {
            String phone = getText(userPhoneXPath);
            log.info("📱 Phone (XPath +91): '{}'", phone);
            return phone;
        }
    }

    public String getUserPhoneByXPath() {
        String xpath = "//p[contains(normalize-space(),'" + expectedPhone + "')]";
        try {
            return getTextByXPath(xpath);
        } catch (Exception e) {
            log.warn("XPath phone '{}' not found, fallback", xpath);
            return getText(userPhoneXPath);
        }
    }

    public boolean isUserPhoneCorrect() {
        String actual = getUserPhone();
        boolean ok = actual.contains(expectedPhone);
        log.info("✅ Phone: expected='{}' actual='{}' match={}", expectedPhone, actual, ok);
        return ok;
    }

    // ── Helpers ───────────────────────────────────────────────────────────

    private String getTextByXPath(String xpath) {
        return findByXPath(xpath).getText().trim();
    }

    public String getExpectedName()  { return expectedName;  }
    public String getExpectedPhone() { return expectedPhone; }
}
