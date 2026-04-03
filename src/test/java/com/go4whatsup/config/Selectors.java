package com.go4whatsup.config;

/**
 * ╔══════════════════════════════════════════════════════════════════╗
 * ║           CENTRAL SELECTORS FILE — Go4Whatsup                  ║
 * ║  All CSS and XPath selectors in one place.                     ║
 * ║  Never hardcode selectors in test or page files.               ║
 * ╚══════════════════════════════════════════════════════════════════╝
 */
public class Selectors {

    // ═══════════════════════════════════════════════════════════════════
    // LOGIN PAGE
    // ═══════════════════════════════════════════════════════════════════
    public static class Login {
        public static class CSS {
            public static final String MOBILE_INPUT  = "input#phone";
            public static final String SEND_OTP_BTN  = "button.btn_theme";
            public static final String OTP_BOX_1     = "input#otpInput1";
            public static final String OTP_BOX_2     = "input#otpInput2";
            public static final String OTP_BOX_3     = "input#otpInput3";
            public static final String OTP_BOX_4     = "input#otpInput4";
            public static final String LOGIN_BTN      = "a#loginBtn";
            public static final String ERROR_MSG      = ".alert-danger, .error-msg";
        }
        public static class XPATH {
            public static final String MOBILE_INPUT  = "//input[@id='phone']";
            public static final String SEND_OTP_BTN  = "//button[contains(@class,'btn_theme') and contains(text(),'Send OTP')]";
            public static final String OTP_BOX_1     = "//input[@id='otpInput1']";
            public static final String OTP_BOX_2     = "//input[@id='otpInput2']";
            public static final String OTP_BOX_3     = "//input[@id='otpInput3']";
            public static final String OTP_BOX_4     = "//input[@id='otpInput4']";
            public static final String LOGIN_BTN      = "//a[@id='loginBtn']";
        }
    }

    // ═══════════════════════════════════════════════════════════════════
    // DASHBOARD PAGE
    // ═══════════════════════════════════════════════════════════════════
    public static class Dashboard {
        public static class CSS {
            public static final String USER_NAME      = "h4[_ngcontent-ng-c268674071]";
            public static final String USER_PHONE     = "p[_ngcontent-ng-c268674071]";
            public static final String USER_NAME_ALT  = "h4";
            public static final String USER_PHONE_ALT = "p";
            public static final String MAIN_CONTENT   = "app-root";
        }
        public static class XPATH {
            public static final String USER_NAME      = "//h4[normalize-space()='Lakshya Shakya']";
            public static final String USER_PHONE     = "//p[normalize-space()='+919303163086']";
            public static final String USER_NAME_ALT  = "//h4[contains(text(),'Lakshya')]";
            public static final String USER_PHONE_ALT = "//p[contains(text(),'+91')]";
        }
    }

    // ═══════════════════════════════════════════════════════════════════
    // NEW DASHBOARD PAGE — /new-dashboard
    // Template gallery where user clicks "Use Sample Template"
    // ═══════════════════════════════════════════════════════════════════
    public static class NewDashboard {
        public static class CSS {
            // Template cards / use template buttons
            public static final String USE_TEMPLATE_BTN  = "a.useTemp, a.btn_theme3";
            public static final String TEMPLATE_GALLERY  = "div.box_gallery";
            // Any of above — used for presence check
            public static final String PAGE_READY        = "a.useTemp, a.btn_theme3, div.box_gallery";
        }
        public static class XPATH {
            public static final String USE_TEMPLATE_BTN  = "//a[contains(@class,'useTemp') or contains(@class,'btn_theme3')]";
            public static final String TEMPLATE_GALLERY  = "//div[contains(@class,'box_gallery')]";
        }
    }

    // ═══════════════════════════════════════════════════════════════════
    // CREATE TEMPLATE PAGE — /create-template/:id
    // ═══════════════════════════════════════════════════════════════════
    public static class CreateTemplate {
        public static class CSS {
            // Form fields
            public static final String NAME_INPUT        = "input[formcontrolname='name']";
            public static final String HEADER_TYPE_DDL   = "select#selectHeaderType";
            public static final String SUBMIT_BTN        = "button[type='submit'].btn_theme";

            // SweetAlert2 success popup
            public static final String SUCCESS_MODAL     = ".swal2-popup.swal2-icon-success";
            public static final String SUCCESS_MESSAGE   = "#swal2-html-container";
            public static final String OK_BTN            = "button.swal2-confirm";
        }
        public static class XPATH {
            public static final String NAME_INPUT        = "//input[@formcontrolname='name']";
            public static final String HEADER_TYPE_DDL   = "//select[@id='selectHeaderType']";
            public static final String SUBMIT_BTN        = "//button[@type='submit' and contains(@class,'btn_theme')]";
            public static final String SUCCESS_MODAL     = "//*[contains(@class,'swal2-popup') and contains(@class,'swal2-icon-success')]";
            public static final String SUCCESS_MESSAGE   = "//*[@id='swal2-html-container']";
            public static final String OK_BTN            = "//button[contains(@class,'swal2-confirm')]";
        }
        // Expected text
        public static final String SUCCESS_TEXT = "Template created successfully.";
    }

    // ═══════════════════════════════════════════════════════════════════
    // MANAGE TEMPLATE PAGE — /manage-template
    // ═══════════════════════════════════════════════════════════════════
    public static class ManageTemplate {
        public static class CSS {
            // Search
            public static final String SEARCH_INPUT     = "input#searchCampaign";
            public static final String SEARCH_BTN       = "button.btn_theme i.uil-search";

            // Template row actions
            public static final String TEST_BTN         = "a.btn-secondary.btn-sm.no_wrap";

            // Status badges
            public static final String STATUS_APPROVED  = "span.taggg1";
            public static final String STATUS_ANY       = "span.taggg1, span.badge, span[class*='status']";

            // Test panel — phone input & submit
            public static final String TEST_PHONE_INPUT = "input#phone[type='tel']";
            public static final String TEST_SUBMIT_BTN  = "button.btn_theme.btn-block.mt-3";
        }
        public static class XPATH {
            public static final String SEARCH_INPUT     = "//input[@id='searchCampaign']";
            public static final String SEARCH_BTN       = "//button[contains(@class,'btn_theme')]//i[contains(@class,'uil-search')]/parent::button";
            public static final String TEST_BTN         = "//a[contains(@class,'btn-secondary') and contains(@class,'btn-sm') and normalize-space()='Test']";
            public static final String STATUS_APPROVED  = "//span[contains(@class,'taggg1') and contains(normalize-space(),'APPROVED')]";
            public static final String STATUS_REJECTED  = "//span[contains(normalize-space(),'REJECTED')]";
            public static final String STATUS_PENDING   = "//span[contains(normalize-space(),'PENDING')]";
            public static final String TEST_PHONE_INPUT = "//input[@id='phone' and @type='tel']";
            public static final String TEST_SUBMIT_BTN  = "//button[contains(@class,'btn_theme') and contains(@class,'btn-block') and contains(@class,'mt-3')]";
        }
        // Status text constants
        public static final String STATUS_TEXT_APPROVED = "APPROVED";
        public static final String STATUS_TEXT_REJECTED = "REJECTED";
        public static final String STATUS_TEXT_PENDING  = "PENDING";
    }

    // ═══════════════════════════════════════════════════════════════════
    // COMMON — shared across all pages
    // ═══════════════════════════════════════════════════════════════════
    public static class Common {
        public static class CSS {
            public static final String LOADER        = "[class*='loader'], [class*='spinner']";
            public static final String TOAST_SUCCESS = "[class*='toast-success'], .alert-success";
            public static final String TOAST_ERROR   = "[class*='toast-error'], .alert-danger";
        }
        public static class XPATH {
            public static final String LOADER        = "//*[contains(@class,'loader') or contains(@class,'spinner')]";
            public static final String TOAST_SUCCESS = "//*[contains(@class,'toast-success')]";
            public static String buttonByText(String text) {
                return String.format("//button[normalize-space()='%s']", text);
            }
            public static String linkByText(String text) {
                return String.format("//a[normalize-space()='%s']", text);
            }
        }
    }
}
