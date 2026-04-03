package com.go4whatsup.pages;

import com.go4whatsup.utils.WaitUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.*;
import org.openqa.selenium.support.PageFactory;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

/**
 * BasePage — Parent for all Page Objects
 *
 * PAGE FACTORY PATTERN:
 *   - Each child class declares WebElement fields annotated with @FindBy
 *   - Call PageFactory.initElements(driver, this) in the constructor
 *   - Elements are lazy-loaded on first access — no manual findElement() needed
 *
 * Usage in child class:
 *   @FindBy(css = "input#phone")
 *   private WebElement mobileInput;
 *
 *   @FindBy(xpath = "//button[contains(@class,'btn_theme')]")
 *   private WebElement sendOtpBtn;
 */
public abstract class BasePage {

    protected final WebDriver driver;
    protected final Logger    log;

    public BasePage(WebDriver driver) {
        this.driver = driver;
        this.log    = LogManager.getLogger(this.getClass());

        // Initialise all @FindBy fields in the child class
        PageFactory.initElements(driver, this);
    }

    // ─── Wait helpers ─────────────────────────────────────────────────────

    protected WebElement waitForVisible(WebElement element) {
        return WaitUtils.waitForVisibleElement(driver, element);
    }

    protected WebElement waitForClickable(WebElement element) {
        return WaitUtils.waitForClickable(driver, element);
    }

    // ─── Action helpers ───────────────────────────────────────────────────

    protected void click(WebElement element) {
        waitForClickable(element).click();
    }

    protected void type(WebElement element, String text) {
        waitForVisible(element).clear();
        element.sendKeys(text);
    }

    protected void typeChar(WebElement element, char c) {
        waitForVisible(element).sendKeys(String.valueOf(c));
    }

    protected String getText(WebElement element) {
        return waitForVisible(element).getText().trim();
    }

    protected boolean isDisplayed(WebElement element) {
        try {
            return element.isDisplayed();
        } catch (NoSuchElementException | StaleElementReferenceException e) {
            return false;
        }
    }

    // ─── By-locator helpers (for dynamic lookups not in @FindBy) ──────────

    protected WebElement findByCss(String css) {
        return WaitUtils.waitForVisible(driver, By.cssSelector(css));
    }

    protected WebElement findByXPath(String xpath) {
        return WaitUtils.waitForVisible(driver, By.xpath(xpath));
    }

    // ─── Navigation ───────────────────────────────────────────────────────

    protected void navigateTo(String url) {
        log.info("🌐 Navigating to: {}", url);
        driver.get(url);
    }

    public String getCurrentUrl() {
        return driver.getCurrentUrl();
    }

    public String getPageTitle() {
        return driver.getTitle();
    }

    // ─── JavaScript ───────────────────────────────────────────────────────

    protected void jsClick(WebElement element) {
        ((JavascriptExecutor) driver).executeScript("arguments[0].click();", element);
    }

    protected void scrollIntoView(WebElement element) {
        ((JavascriptExecutor) driver).executeScript(
                "arguments[0].scrollIntoView(true);", element);
    }
}
