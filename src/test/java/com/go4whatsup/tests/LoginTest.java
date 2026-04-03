package com.go4whatsup.tests;

import com.go4whatsup.config.ConfigReader;
import com.go4whatsup.config.Selectors;
import com.go4whatsup.pages.LoginPage;
import com.go4whatsup.utils.MailinatorOTPHelper;
import com.go4whatsup.utils.WaitUtils;
import org.openqa.selenium.By;
import org.testng.Assert;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

/**
 * LoginTest
 * TC01 — Page loads (no OTP)
 * TC02 — Mobile number entry (no OTP)
 * TC03 — Send OTP button enabled (no OTP click)
 * TC04 — Full login flow (ONLY test that sends OTP)
 */
public class LoginTest extends BaseTest {

    private LoginPage loginPage;
    private String    mobileNumber;

    @BeforeClass(alwaysRun = true)
    @Override
    public void setUp() {
        super.setUp();
        mobileNumber = ConfigReader.get("mobile.number");
        loginPage    = new LoginPage(getDriver());
        loginPage.open();
    }

    @Test(priority = 1,
          description = "TC01 — Login page loads correctly")
    public void tc01_loginPageLoads() {
        log.info("▶ TC01: Login page loads");

        Assert.assertTrue(loginPage.isMobileInputDisplayed(),
                "Mobile input should be visible");
        Assert.assertTrue(loginPage.isSendOTPButtonDisplayed(),
                "Send OTP button should be visible");

        String title = getDriver().getTitle();
        Assert.assertFalse(title.isEmpty(), "Page title should not be empty");

        log.info("✅ TC01 PASSED — title: '{}'", title);
        takeScreenshot("TC01_login_page");
    }

    @Test(priority = 2,
          description = "TC02 — Mobile number can be typed")
    public void tc02_mobileNumberEntry() {
        log.info("▶ TC02: Mobile entry");

        loginPage.open();
        String digits = mobileNumber.replaceAll("^\\+?91", "");
        loginPage.enterMobileNumber(mobileNumber);

        String val = getDriver()
                .findElement(By.cssSelector(Selectors.Login.CSS.MOBILE_INPUT))
                .getAttribute("value");

        Assert.assertEquals(val, digits, "Input value should be: " + digits);
        log.info("✅ TC02 PASSED — value: '{}'", val);
        takeScreenshot("TC02_mobile_entered");
    }

    @Test(priority = 3,
          description = "TC03 — Send OTP button is visible and enabled")
    public void tc03_sendOtpButtonEnabled() {
        log.info("▶ TC03: Send OTP button check (no click)");

        loginPage.open();
        loginPage.enterMobileNumber(mobileNumber);

        Assert.assertTrue(loginPage.isSendOTPButtonDisplayed(),
                "Send OTP button should be visible");

        boolean enabled = getDriver()
                .findElement(By.cssSelector(Selectors.Login.CSS.SEND_OTP_BTN))
                .isEnabled();
        Assert.assertTrue(enabled, "Send OTP button should be enabled");

        log.info("✅ TC03 PASSED");
        takeScreenshot("TC03_button_enabled");
    }

    @Test(priority = 4,
          description = "TC04 — Full OTP login flow",
          groups = { "smoke", "regression" })
    public void tc04_fullOTPLoginFlow() {
        log.info("▶ TC04: Full OTP login — ONLY test that sends OTP");

        loginPage.open();
        long beforeOtp = System.currentTimeMillis();

        loginPage.enterMobileNumber(mobileNumber);
        takeScreenshot("TC04_01_mobile");

        loginPage.clickSendOTP();
        log.info("📤 OTP sent to stage01@mailinator.com");
        takeScreenshot("TC04_02_otp_sent");

        WaitUtils.waitForOTPEmail(ConfigReader.getInt("otp.wait.seconds"));

        String otp = MailinatorOTPHelper.fetchOTP(beforeOtp);
        Assert.assertNotNull(otp, "OTP must be fetched");
        Assert.assertTrue(otp.matches("\\d{4,6}"), "OTP must be 4-6 digits: " + otp);
        log.info("🔑 OTP: {}", otp);

        loginPage.enterOTP(otp);
        takeScreenshot("TC04_03_otp_filled");

        loginPage.clickLogin();

        boolean ok = WaitUtils.waitForUrlContains(getDriver(), "/dashboard", 25);
        Assert.assertTrue(ok, "Should be on /dashboard. URL: " + getDriver().getCurrentUrl());

        log.info("✅ TC04 PASSED — {}", getDriver().getCurrentUrl());
        takeScreenshot("TC04_04_dashboard");
    }
}
