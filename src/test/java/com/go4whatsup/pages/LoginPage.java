package com.go4whatsup.pages;

import com.go4whatsup.config.ConfigReader;
import com.go4whatsup.config.Selectors;
import com.go4whatsup.utils.WaitUtils;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;

/**
 * LoginPage — Page Factory
 * URL: https://stageapp.go4whatsup.com
 */
public class LoginPage extends BasePage {

    private final String appUrl = ConfigReader.get("app.url");

    // ── CSS @FindBy ───────────────────────────────────────────────────────
    @FindBy(css = "input#phone")
    private WebElement mobileInput;

    @FindBy(css = "button.btn_theme")
    private WebElement sendOtpBtn;

    @FindBy(css = "input#otpInput1")
    private WebElement otpBox1;

    @FindBy(css = "input#otpInput2")
    private WebElement otpBox2;

    @FindBy(css = "input#otpInput3")
    private WebElement otpBox3;

    @FindBy(css = "input#otpInput4")
    private WebElement otpBox4;

    @FindBy(css = "a#loginBtn")
    private WebElement loginBtn;

    // ── XPath @FindBy ─────────────────────────────────────────────────────
    @FindBy(xpath = "//input[@id='phone']")
    private WebElement mobileInputXPath;

    @FindBy(xpath = "//button[contains(@class,'btn_theme') and contains(text(),'Send OTP')]")
    private WebElement sendOtpBtnXPath;

    @FindBy(xpath = "//a[@id='loginBtn']")
    private WebElement loginBtnXPath;

    // ── Constructor ───────────────────────────────────────────────────────
    public LoginPage(WebDriver driver) {
        super(driver);
    }

    // ── Actions ───────────────────────────────────────────────────────────

    public LoginPage open() {
        log.info("📍 Opening login page: {}", appUrl);
        navigateTo(appUrl);
        WaitUtils.waitForVisibleElement(driver, mobileInput);
        log.info("✅ Login page loaded");
        return this;
    }

    public LoginPage enterMobileNumber(String mobileNumber) {
        String digits = mobileNumber.replaceAll("^\\+?91", "");
        log.info("📱 Entering mobile: {} (91 pre-filled)", digits);
        type(mobileInput, digits);
        return this;
    }

    public LoginPage clickSendOTP() {
        log.info("🔘 Clicking Send OTP");
        click(sendOtpBtn);
        return this;
    }

    public LoginPage enterOTP(String otp) {
        log.info("🔑 Entering OTP: {}", otp);
        WaitUtils.waitForVisibleElement(driver, otpBox1, 25);

        WebElement[] boxes = { otpBox1, otpBox2, otpBox3, otpBox4 };
        char[] digits = otp.toCharArray();
        for (int i = 0; i < digits.length && i < boxes.length; i++) {
            waitForClickable(boxes[i]).click();
            boxes[i].sendKeys(String.valueOf(digits[i]));
        }
        log.info("✅ OTP entered");
        return this;
    }

    public LoginPage clickLogin() {
        log.info("🚀 Clicking Login");
        click(loginBtn);
        return this;
    }

    // ── State checks ──────────────────────────────────────────────────────
    public boolean isMobileInputDisplayed()   { return isDisplayed(mobileInput); }
    public boolean isSendOTPButtonDisplayed() { return isDisplayed(sendOtpBtn);  }
    public boolean isOTPScreenDisplayed()     { return isDisplayed(otpBox1);     }
    public boolean isLoginButtonDisplayed()   { return isDisplayed(loginBtn);    }

    public String getMobileInputValue() {
        return mobileInput.getAttribute("value");
    }
}
