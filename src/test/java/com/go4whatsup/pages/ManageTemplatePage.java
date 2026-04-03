package com.go4whatsup.pages;

import com.go4whatsup.config.Selectors;
import com.go4whatsup.pojo.TemplatePOJO;
import com.go4whatsup.pojo.TemplatePOJO.TemplateStatus;
import com.go4whatsup.utils.WaitUtils;
import org.openqa.selenium.*;
import org.openqa.selenium.support.FindBy;

import java.util.List;

/**
 * ManageTemplatePage — Page Factory
 * URL: https://app.go4whatsup.com/manage-template
 *
 * Confirmed selectors from Cypress code:
 *   input#searchCampaign                    → search input
 *   button.btn_theme i.uil-search (parent)  → search button
 *   a.btn-secondary.btn-sm.no_wrap          → Test button per row
 *   span.taggg1                             → APPROVED status badge
 *   input#phone[type="tel"]                 → phone in test panel
 *   button.btn_theme.btn-block.mt-3         → Submit in test panel
 */
public class ManageTemplatePage extends BasePage {

    private final String url;

    // ── @FindBy CSS ───────────────────────────────────────────────────────

    @FindBy(css = "input#searchCampaign")
    private WebElement searchInput;

    // Test button — first on the page
    @FindBy(css = "a.btn-secondary.btn-sm.no_wrap")
    private WebElement testBtn;

    // All test buttons (for getting first)
    @FindBy(css = "a.btn-secondary.btn-sm.no_wrap")
    private List<WebElement> allTestBtns;

    // Status badge — APPROVED
    @FindBy(css = "span.taggg1")
    private WebElement statusApprovedBadge;

    // All status badges
    @FindBy(css = "span.taggg1, span.badge, span[class*='status']")
    private List<WebElement> allStatusBadges;

    // Test panel
    @FindBy(css = "input#phone[type='tel']")
    private WebElement testPhoneInput;

    @FindBy(css = "button.btn_theme.btn-block.mt-3")
    private WebElement testSubmitBtn;

    // ── @FindBy XPath ─────────────────────────────────────────────────────

    @FindBy(xpath = "//input[@id='searchCampaign']")
    private WebElement searchInputXPath;

    @FindBy(xpath = "//button[contains(@class,'btn_theme')]//i[contains(@class,'uil-search')]/parent::button")
    private WebElement searchBtnXPath;

    @FindBy(xpath = "//a[contains(@class,'btn-secondary') and contains(@class,'btn-sm') and normalize-space()='Test']")
    private WebElement testBtnXPath;

    @FindBy(xpath = "//span[contains(@class,'taggg1') and contains(normalize-space(),'APPROVED')]")
    private WebElement approvedStatusXPath;

    @FindBy(xpath = "//input[@id='phone' and @type='tel']")
    private WebElement testPhoneInputXPath;

    @FindBy(xpath = "//button[contains(@class,'btn_theme') and contains(@class,'btn-block') and contains(@class,'mt-3')]")
    private WebElement testSubmitBtnXPath;

    // ── Constructor ───────────────────────────────────────────────────────

    public ManageTemplatePage(WebDriver driver) {
        super(driver);
        this.url = com.go4whatsup.config.ConfigReader.get("app.url") + "/manage-template";
    }

    // ── Navigation ────────────────────────────────────────────────────────

    public ManageTemplatePage open() {
        log.info("📍 Navigating to /manage-template");
        navigateTo(url);
        waitForVisible(searchInput);
        log.info("✅ Manage Template page loaded");
        return this;
    }

    // ── Search ────────────────────────────────────────────────────────────

    public ManageTemplatePage searchTemplate(String keyword) {
        log.info("🔍 Searching for: {}", keyword);
        type(searchInput, keyword);

        // Click search button — find via XPath (button contains i.uil-search)
        try {
            click(searchBtnXPath);
        } catch (Exception e) {
            // Fallback: press Enter
            log.warn("Search button click failed, trying Enter key");
            searchInput.sendKeys(Keys.ENTER);
        }

        // Wait for results to load
        try { Thread.sleep(2000); } catch (InterruptedException ex) { Thread.currentThread().interrupt(); }
        log.info("✅ Search done");
        return this;
    }

    public ManageTemplatePage searchTemplate(TemplatePOJO template) {
        return searchTemplate(template.getSearchKeyword().isEmpty()
                ? template.getName()
                : template.getSearchKeyword());
    }

    // ── Test button ───────────────────────────────────────────────────────

    public ManageTemplatePage clickTestButton() {
        log.info("🖱️ Clicking Test button on first result");
        try {
            waitForVisible(testBtnXPath);
            click(testBtnXPath);
        } catch (Exception e) {
            log.warn("XPath test btn failed, trying CSS");
            click(testBtn);
        }
        log.info("✅ Test panel opened");
        return this;
    }

    // ── Test panel ────────────────────────────────────────────────────────

    public ManageTemplatePage enterTestMobileNumber(String mobileNumber) {
        String digits = mobileNumber.replaceAll("^\\+?91", "");
        log.info("📱 Entering test mobile: {}", digits);
        waitForVisible(testPhoneInput);

        // Clear with JS then type
        ((JavascriptExecutor) driver).executeScript(
                "arguments[0].value = '';", testPhoneInput);
        testPhoneInput.click();
        testPhoneInput.sendKeys(digits);
        return this;
    }

    public ManageTemplatePage clickTestSubmit() {
        log.info("🚀 Clicking test Submit");
        waitForClickable(testSubmitBtn);
        click(testSubmitBtn);
        log.info("✅ Test submitted");
        return this;
    }

    // ── Status checks ─────────────────────────────────────────────────────

    /**
     * Get status of first visible template result.
     * Checks APPROVED → REJECTED → PENDING in that order.
     */
    public TemplateStatus getFirstTemplateStatus() {
        try {
            List<WebElement> elements = driver.findElements(
                By.cssSelector(Selectors.ManageTemplate.CSS.STATUS_ANY));
            for (WebElement el : elements) {
                String text = el.getText().trim().toUpperCase();
                if (text.contains("APPROVED")) return TemplateStatus.APPROVED;
                if (text.contains("REJECTED")) return TemplateStatus.REJECTED;
                if (text.contains("PENDING"))  return TemplateStatus.PENDING;
            }
        } catch (Exception e) {
            log.warn("Status check exception: {}", e.getMessage());
        }
        return TemplateStatus.UNKNOWN;
    }

    /**
     * Poll status every 30 seconds up to maxAttempts (default 10 = 5 minutes).
     * Refreshes search after each poll.
     * Returns final status found.
     */
    public TemplateStatus pollForFinalStatus(String templateName,
                                              int maxAttempts) throws InterruptedException {
        log.info("⏳ Polling for final status of '{}' (max {} attempts)...", templateName, maxAttempts);

        for (int attempt = 1; attempt <= maxAttempts; attempt++) {
            log.info("🔄 Status check {}/{}", attempt, maxAttempts);

            TemplateStatus status = getFirstTemplateStatus();
            log.info("   Status: {}", status);

            if (status == TemplateStatus.APPROVED || status == TemplateStatus.REJECTED) {
                log.info("✅ Final status found: {}", status);
                return status;
            }

            if (attempt < maxAttempts) {
                log.info("⏳ Still PENDING — waiting 30s before retry...");
                Thread.sleep(30000);

                // Refresh search
                searchTemplate(templateName);
            }
        }

        log.warn("⚠️ Status not determined after {} attempts", maxAttempts);
        return TemplateStatus.PENDING;
    }

    // ── State checks ──────────────────────────────────────────────────────

    public boolean isPageLoaded() {
        return WaitUtils.waitForUrlContains(driver, "/manage-template", 25)
                && isDisplayed(searchInput);
    }

    public boolean isTestSubmitEnabled() {
        return isDisplayed(testSubmitBtn) && testSubmitBtn.isEnabled();
    }

    // Private helper to click by XPath
    private void click(String xpath) {
        findByXPath(xpath).click();
    }

    private WebElement waitForVisible(String xpath) {
        return findByXPath(xpath);
    }
}
