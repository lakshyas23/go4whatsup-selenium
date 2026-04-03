package com.go4whatsup.pages;

import com.go4whatsup.config.ConfigReader;
import com.go4whatsup.config.Selectors;
import com.go4whatsup.utils.WaitUtils;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;

/**
 * NewDashboardPage — Page Factory
 * URL: https://app.go4whatsup.com/new-dashboard
 *
 * The template gallery page. User clicks "Use Sample Template"
 * to navigate to /create-template/:id
 */
public class NewDashboardPage extends BasePage {

    private final String url = ConfigReader.get("app.url") + "/new-dashboard";

    // ── @FindBy CSS ───────────────────────────────────────────────────────

    @FindBy(css = "a.useTemp, a.btn_theme3")
    private WebElement useTemplateBtn;

    @FindBy(css = "div.box_gallery")
    private WebElement templateGallery;

    // ── @FindBy XPath ─────────────────────────────────────────────────────

    @FindBy(xpath = "//a[contains(@class,'useTemp') or contains(@class,'btn_theme3')]")
    private WebElement useTemplateBtnXPath;

    // ── Constructor ───────────────────────────────────────────────────────

    public NewDashboardPage(WebDriver driver) {
        super(driver);
    }

    // ── Actions ───────────────────────────────────────────────────────────

    public NewDashboardPage open() {
        log.info("📍 Navigating to /new-dashboard");
        navigateTo(url);
        waitForPageReady();
        return this;
    }

    /**
     * Wait for Angular to render the template gallery.
     * Uses a longer timeout — Angular lazy-loads the gallery.
     */
    public NewDashboardPage waitForPageReady() {
        log.info("⏳ Waiting for template gallery to load...");
        WaitUtils.waitForVisible(driver,
            By.cssSelector(Selectors.NewDashboard.CSS.PAGE_READY), 30);
        log.info("✅ New dashboard ready");
        return this;
    }

    public void clickUseTemplate() {
        log.info("🖱️ Clicking Use Sample Template");
        waitForClickable(useTemplateBtn).click();
    }

    // ── State ─────────────────────────────────────────────────────────────

    public boolean isPageLoaded() {
        return WaitUtils.waitForUrlContains(driver, "/new-dashboard", 15)
                && isDisplayed(useTemplateBtn);
    }
}
