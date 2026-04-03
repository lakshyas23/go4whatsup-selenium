package com.go4whatsup.tests;

import com.go4whatsup.config.ConfigReader;
import com.go4whatsup.pages.CreateTemplatePage;
import com.go4whatsup.pages.LoginPage;
import com.go4whatsup.pages.ManageTemplatePage;
import com.go4whatsup.pages.NewDashboardPage;
import com.go4whatsup.pojo.TemplatePOJO;
import com.go4whatsup.pojo.TemplatePOJO.TemplateStatus;
import com.go4whatsup.utils.MailinatorOTPHelper;
import com.go4whatsup.utils.WaitUtils;
import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

/**
 * TemplateTest — TestNG
 * TC01 — Full create template flow
 * TC02 — Create then poll until APPROVED/REJECTED (5 min max)
 * TC03 — Direct manage-template → search → Test → Submit
 */
public class TemplateTest extends BaseTest {

    private String    mobileNumber;
    private LoginPage loginPage;

    @BeforeMethod
    public void initPages() {
        mobileNumber = ConfigReader.get("mobile.number");
        loginPage    = new LoginPage(getDriver());
    }

    // ── Login helper ──────────────────────────────────────────────────────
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
        Assert.assertTrue(WaitUtils.waitForUrlContains(getDriver(), "/dashboard", 25),
                "Must reach dashboard");
        log.info("✅ Login complete");
    }

    // ═══════════════════════════════════════════════════════════════════
    // TC01 — Full create template end-to-end
    // ═══════════════════════════════════════════════════════════════════
    @Test(priority = 1,
          description = "TC01 — Login → /new-dashboard → Use Sample Template → fill → submit → search → Test → Submit")
    public void tc01_createTemplateEndToEnd() {

        TemplatePOJO template = new TemplatePOJO.Builder()
                .name("AutoTest_" + System.currentTimeMillis())
                .headerType(TemplatePOJO.HeaderType.NONE)
                .mobileNumber(mobileNumber)
                .build();

        log.info("▶ TC01: Create Template — {}", template.getName());

        performLogin();
        takeScreenshot("TC01_00_logged_in");

        // Navigate to /new-dashboard
        NewDashboardPage newDashboard = new NewDashboardPage(getDriver());
        newDashboard.open();
        Assert.assertTrue(newDashboard.isPageLoaded(), "New dashboard should load");
        takeScreenshot("TC01_01_new_dashboard");

        // Click Use Sample Template
        newDashboard.clickUseTemplate();
        takeScreenshot("TC01_02_clicked_template");

        // Fill and submit form
        CreateTemplatePage createPage = new CreateTemplatePage(getDriver());
        createPage.verifyPageLoaded();
        createPage.enterTemplateName(template.getName());
        createPage.selectHeaderType(template.getHeaderType().getValue());
        takeScreenshot("TC01_03_form_filled");

        createPage.clickSubmit();
        createPage.verifySuccessModal();
        takeScreenshot("TC01_04_success_modal");
        createPage.clickOk();

        // Verify redirect to /manage-template
        ManageTemplatePage managePage = new ManageTemplatePage(getDriver());
        Assert.assertTrue(managePage.isPageLoaded(), "Should redirect to /manage-template");
        takeScreenshot("TC01_05_manage_template");

        // Search for template
        managePage.searchTemplate(template.getName());
        takeScreenshot("TC01_06_search_results");

        // Click Test button
        managePage.clickTestButton();
        takeScreenshot("TC01_07_test_panel");

        // Enter mobile and submit
        managePage.enterTestMobileNumber(mobileNumber);
        takeScreenshot("TC01_08_mobile_entered");

        Assert.assertTrue(managePage.isTestSubmitEnabled(),
                "Submit should be enabled after entering mobile");

        managePage.clickTestSubmit();
        takeScreenshot("TC01_09_submitted");

        log.info("🎉 TC01 PASSED");
    }

    // ═══════════════════════════════════════════════════════════════════
    // TC02 — Create template then poll for APPROVED status (max 5 min)
    // ═══════════════════════════════════════════════════════════════════
    @Test(priority = 2,
          description = "TC02 — Create template then poll status every 30s until APPROVED/REJECTED")
    public void tc02_createTemplateAndPollStatus() throws InterruptedException {

        TemplatePOJO template = new TemplatePOJO.Builder()
                .name("StatusTest_" + System.currentTimeMillis())
                .headerType(TemplatePOJO.HeaderType.NONE)
                .build();

        log.info("▶ TC02: Status polling — {}", template.getName());

        performLogin();
        takeScreenshot("TC02_00_logged_in");

        // Navigate + Use Sample Template
        new NewDashboardPage(getDriver()).open().clickUseTemplate();

        // Fill + Submit
        CreateTemplatePage createPage = new CreateTemplatePage(getDriver());
        createPage.submitAndConfirm(template);
        takeScreenshot("TC02_01_created");

        // Search
        ManageTemplatePage managePage = new ManageTemplatePage(getDriver());
        Assert.assertTrue(managePage.isPageLoaded(), "Should be on /manage-template");
        managePage.searchTemplate(template.getName());
        takeScreenshot("TC02_02_search_results");

        // Poll for final status (30s intervals, 10 attempts = 5 min)
        log.info("⏳ Polling for APPROVED/REJECTED (max 5 minutes)");
        TemplateStatus status = managePage.pollForFinalStatus(template.getName(), 10);
        takeScreenshot("TC02_03_status_" + status.name());

        Assert.assertNotEquals(status, TemplateStatus.UNKNOWN,
                "Status should be determined");
        log.info("✅ TC02 PASSED — Final status: {}", status);
    }

    // ═══════════════════════════════════════════════════════════════════
    // TC03 — Direct: manage-template → search "Sdfsd" → Test → Submit
    // ═══════════════════════════════════════════════════════════════════
    @Test(priority = 3,
          description = "TC03 — Direct /manage-template → search 'Sdfsd' → Test → enter mobile → Submit")
    public void tc03_directManageTemplateTestFlow() {

        TemplatePOJO searchTemplate = new TemplatePOJO.Builder()
                .searchKeyword("Sdfsd")
                .mobileNumber(mobileNumber)
                .build();

        log.info("▶ TC03: Direct manage-template — searching '{}'",
                searchTemplate.getSearchKeyword());

        performLogin();
        takeScreenshot("TC03_00_logged_in");

        ManageTemplatePage managePage = new ManageTemplatePage(getDriver());
        managePage.open();
        Assert.assertTrue(managePage.isPageLoaded(), "Manage template should load");
        takeScreenshot("TC03_01_manage_template");

        managePage.searchTemplate(searchTemplate);
        takeScreenshot("TC03_02_search_results");

        managePage.clickTestButton();
        takeScreenshot("TC03_03_test_panel");

        managePage.enterTestMobileNumber(searchTemplate.getMobileNumber());
        takeScreenshot("TC03_04_mobile_entered");

        Assert.assertTrue(managePage.isTestSubmitEnabled(),
                "Submit should be enabled");
        takeScreenshot("TC03_05_submit_highlighted");

        managePage.clickTestSubmit();
        takeScreenshot("TC03_06_submitted");

        log.info("🎉 TC03 PASSED");
    }
}
