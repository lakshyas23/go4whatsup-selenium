package com.go4whatsup.tests;

import com.go4whatsup.config.ConfigReader;
import com.go4whatsup.pages.DashboardPage;
import com.go4whatsup.pages.LoginPage;
import com.go4whatsup.utils.MailinatorOTPHelper;
import com.go4whatsup.utils.WaitUtils;
import org.testng.Assert;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

/**
 * DashboardTest — TestNG
 * Verifies dashboard after OTP login on staging.
 * Expected: name = "moj water", phone = "+919229225551"
 */
public class DashboardTest extends BaseTest {

    private DashboardPage dashboardPage;
    private LoginPage     loginPage;
    private String        mobileNumber;

    @BeforeClass(alwaysRun = true)
    @Override
    public void setUp() {
        super.setUp();
        loginPage     = new LoginPage(getDriver());
        dashboardPage = new DashboardPage(getDriver());
        mobileNumber  = ConfigReader.get("mobile.number");
        log.info("🔐 Logging in before dashboard tests...");
        performLogin();
        log.info("✅ Login complete");
    }

    private void performLogin() {
        long beforeOtp = System.currentTimeMillis();
        loginPage.open();
        loginPage.enterMobileNumber(mobileNumber);
        loginPage.clickSendOTP();
        WaitUtils.waitForOTPEmail(ConfigReader.getInt("otp.wait.seconds"));
        String otp = MailinatorOTPHelper.fetchOTP(beforeOtp);
        Assert.assertNotNull(otp, "OTP must be fetched");
        loginPage.enterOTP(otp);
        loginPage.clickLogin();
        boolean landed = WaitUtils.waitForUrlContains(getDriver(), "/dashboard", 25);
        Assert.assertTrue(landed, "Must reach dashboard before running dashboard tests");
        takeScreenshot("Setup_login_complete");
    }

    // ──────────────────────────────────────────────────────────────────
    @Test(priority = 5,
          description = "TC05 — Verify URL is /dashboard after login")
    public void tc05_dashboardUrl() {
        log.info("▶ TC05: Dashboard URL");

        boolean loaded = dashboardPage.isDashboardLoaded();
        Assert.assertTrue(loaded, "URL should contain /dashboard");

        String url = dashboardPage.getCurrentUrl();
        Assert.assertTrue(url.contains("/dashboard"),
                "Expected URL to contain /dashboard, got: " + url);
        Assert.assertFalse(url.equals("https://stageapp.go4whatsup.com/"),
                "Should not be on root/login page");

        log.info("✅ TC05 PASSED — URL: {}", url);
        takeScreenshot("TC05_dashboard_url");
    }

    // ──────────────────────────────────────────────────────────────────
    @Test(priority = 6,
          description = "TC06 — Verify login form is no longer visible on dashboard")
    public void tc06_loginFormIsGone() {
        log.info("▶ TC06: Login form dismissed");
        boolean loginGone = dashboardPage.isLoginFormGone();
        Assert.assertTrue(loginGone,
                "Login form elements should not be visible on dashboard");
        log.info("✅ TC06 PASSED");
        takeScreenshot("TC06_login_form_gone");
    }

    // ──────────────────────────────────────────────────────────────────
    @Test(priority = 7,
          description = "TC07 — Verify user name via CSS",
          groups = { "smoke", "regression" })
    public void tc07_userNameViaCss() {
        log.info("▶ TC07: User name via CSS");
        String actual   = dashboardPage.getUserName();
        String expected = dashboardPage.getExpectedName();
        Assert.assertTrue(actual.contains(expected),
                "Expected '" + expected + "' in '" + actual + "'");
        log.info("✅ TC07 PASSED — name: '{}'", actual);
        takeScreenshot("TC07_username_css");
    }

    // ──────────────────────────────────────────────────────────────────
    @Test(priority = 8,
          description = "TC08 — Verify user name via XPath")
    public void tc08_userNameViaXPath() {
        log.info("▶ TC08: User name via XPath");
        String actual   = dashboardPage.getUserNameByXPath();
        String expected = dashboardPage.getExpectedName();
        Assert.assertEquals(actual.trim(), expected,
                "XPath name mismatch: expected '" + expected + "' got '" + actual + "'");
        log.info("✅ TC08 PASSED — name: '{}'", actual);
        takeScreenshot("TC08_username_xpath");
    }

    // ──────────────────────────────────────────────────────────────────
    @Test(priority = 9,
          description = "TC09 — Verify phone number via CSS",
          groups = { "smoke", "regression" })
    public void tc09_userPhoneViaCss() {
        log.info("▶ TC09: Phone via CSS");
        String actual   = dashboardPage.getUserPhone();
        String expected = dashboardPage.getExpectedPhone();
        Assert.assertTrue(actual.contains(expected),
                "Expected '" + expected + "' in '" + actual + "'");
        log.info("✅ TC09 PASSED — phone: '{}'", actual);
        takeScreenshot("TC09_phone_css");
    }

    // ──────────────────────────────────────────────────────────────────
    @Test(priority = 10,
          description = "TC10 — Verify phone number via XPath")
    public void tc10_userPhoneViaXPath() {
        log.info("▶ TC10: Phone via XPath");
        String actual   = dashboardPage.getUserPhoneByXPath();
        String expected = dashboardPage.getExpectedPhone();
        Assert.assertEquals(actual.trim(), expected,
                "XPath phone mismatch: expected '" + expected + "' got '" + actual + "'");
        log.info("✅ TC10 PASSED — phone: '{}'", actual);
        takeScreenshot("TC10_phone_xpath");
    }

    // ──────────────────────────────────────────────────────────────────
    @Test(priority = 11,
          description = "TC11 — Full profile assertion: name + phone + URL",
          groups = { "smoke", "regression" })
    public void tc11_fullProfileAssertion() {
        log.info("▶ TC11: Full profile assertion");
        Assert.assertTrue(dashboardPage.isUserNameCorrect(),  "Name mismatch");
        Assert.assertTrue(dashboardPage.isUserPhoneCorrect(), "Phone mismatch");
        Assert.assertTrue(dashboardPage.isDashboardLoaded(),  "Not on dashboard");
        log.info("🎉 TC11 PASSED — Full profile verified!");
        takeScreenshot("TC11_full_profile");
    }
}
