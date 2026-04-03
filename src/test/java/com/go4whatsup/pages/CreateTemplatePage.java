package com.go4whatsup.pages;

import com.go4whatsup.config.Selectors;
import com.go4whatsup.pojo.TemplatePOJO;
import com.go4whatsup.utils.WaitUtils;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.ui.Select;

/**
 * CreateTemplatePage — Page Factory
 * URL: https://app.go4whatsup.com/create-template/:id
 *
 * Confirmed selectors from Cypress code:
 *   input[formcontrolname="name"]     → template name
 *   select#selectHeaderType           → header type dropdown
 *   button[type="submit"].btn_theme   → submit
 *   .swal2-popup.swal2-icon-success   → success modal
 *   #swal2-html-container             → success message
 *   button.swal2-confirm              → OK button
 */
public class CreateTemplatePage extends BasePage {

    // ── @FindBy CSS ───────────────────────────────────────────────────────

    @FindBy(css = "input[formcontrolname='name']")
    private WebElement nameInput;

    @FindBy(css = "select#selectHeaderType")
    private WebElement headerTypeDropdown;

    @FindBy(css = "button[type='submit'].btn_theme")
    private WebElement submitBtn;

    @FindBy(css = ".swal2-popup.swal2-icon-success")
    private WebElement successModal;

    @FindBy(css = "#swal2-html-container")
    private WebElement successMessage;

    @FindBy(css = "button.swal2-confirm")
    private WebElement okBtn;

    // ── @FindBy XPath ─────────────────────────────────────────────────────

    @FindBy(xpath = "//input[@formcontrolname='name']")
    private WebElement nameInputXPath;

    @FindBy(xpath = "//button[@type='submit' and contains(@class,'btn_theme')]")
    private WebElement submitBtnXPath;

    @FindBy(xpath = "//*[@id='swal2-html-container']")
    private WebElement successMessageXPath;

    // ── Constructor ───────────────────────────────────────────────────────

    public CreateTemplatePage(WebDriver driver) {
        super(driver);
    }

    // ── Actions ───────────────────────────────────────────────────────────

    public CreateTemplatePage verifyPageLoaded() {
        WaitUtils.waitForUrlContains(driver, "/create-template/", 15);
        waitForVisible(nameInput);
        log.info("✅ Create Template page loaded");
        return this;
    }

    public CreateTemplatePage enterTemplateName(String name) {
        log.info("📝 Entering template name: {}", name);
        type(nameInput, name);
        return this;
    }

    public CreateTemplatePage selectHeaderType(String value) {
        log.info("📋 Selecting header type: {}", value);
        waitForVisible(headerTypeDropdown);
        new Select(headerTypeDropdown).selectByValue(value);
        return this;
    }

    public CreateTemplatePage clickSubmit() {
        log.info("🚀 Clicking Submit");
        click(submitBtn);
        return this;
    }

    public CreateTemplatePage verifySuccessModal() {
        log.info("🎉 Verifying success modal...");
        waitForVisible(successModal);
        String text = getText(successMessage);
        if (!text.contains(Selectors.CreateTemplate.SUCCESS_TEXT)) {
            throw new AssertionError(
                "Expected success message: '" + Selectors.CreateTemplate.SUCCESS_TEXT +
                "' but got: '" + text + "'"
            );
        }
        log.info("✅ Success modal confirmed: {}", text);
        return this;
    }

    public CreateTemplatePage clickOk() {
        log.info("🆗 Clicking OK");
        click(okBtn);
        return this;
    }

    /**
     * Full form fill using POJO — single call fills all fields
     */
    public CreateTemplatePage fillForm(TemplatePOJO template) {
        log.info("📋 Filling form with: {}", template);
        verifyPageLoaded();
        enterTemplateName(template.getName());
        selectHeaderType(template.getHeaderType().getValue());
        return this;
    }

    /**
     * Full submit flow — fill + submit + verify + ok
     */
    public void submitAndConfirm(TemplatePOJO template) {
        fillForm(template);
        clickSubmit();
        verifySuccessModal();
        clickOk();
    }
}
