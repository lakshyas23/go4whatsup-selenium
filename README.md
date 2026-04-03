# Go4Whatsup — Selenium + Java + Maven + TestNG

End-to-end automation for [app.go4whatsup.com](https://app.go4whatsup.com)

**Stack:** Selenium 4 · Java 11 · Maven · TestNG · ExtentReports · Gmail OAuth2

---

## 📁 Project Structure

```
go4whatsup-selenium/
│
├── pom.xml                                         ← Maven dependencies
├── src/
│   └── test/
│       ├── java/com/go4whatsup/
│       │   ├── config/
│       │   │   ├── ConfigReader.java               ← Reads config.properties
│       │   │   └── Selectors.java                  ← ⭐ ALL CSS + XPath selectors
│       │   ├── pages/
│       │   │   ├── BasePage.java                   ← Parent page object
│       │   │   ├── LoginPage.java                  ← Login page actions
│       │   │   └── DashboardPage.java              ← Dashboard assertions
│       │   ├── tests/
│       │   │   ├── BaseTest.java                   ← Driver init/teardown
│       │   │   ├── LoginTest.java                  ← TC01–TC04
│       │   │   └── DashboardTest.java              ← TC05–TC11
│       │   ├── utils/
│       │   │   ├── DriverManager.java              ← Chrome/Firefox/Edge setup
│       │   │   ├── WaitUtils.java                  ← Explicit waits
│       │   │   ├── GmailOTPHelper.java             ← Gmail API OTP fetcher
│       │   │   └── ScreenshotUtils.java            ← Auto screenshots
│       │   └── listeners/
│       │       ├── ExtentReportListener.java       ← HTML reports
│       │       └── TestListener.java               ← Console output
│       └── resources/
│           ├── config.properties                   ← All config + credentials
│           ├── testng.xml                          ← Test suite definition
│           └── log4j2.xml                          ← Logging config
│
├── reports/                                        ← ExtentReports HTML (auto-created)
├── screenshots/                                    ← Auto-created on failure
└── logs/                                           ← Log files (auto-created)
```

---

## ✅ Prerequisites

| Tool | Version | Download |
|---|---|---|
| Java JDK | 11+ | https://adoptium.net |
| Maven | 3.8+ | https://maven.apache.org/download.cgi |
| Chrome | Latest | Already installed |
| IDE | IntelliJ IDEA (recommended) | https://www.jetbrains.com/idea/ |

### Verify installations
```bash
java -version
mvn -version
```

---

## 🚀 Setup

### Step 1 — Install Java 11
Download from https://adoptium.net → install → set JAVA_HOME:

**Windows:**
```
System Properties → Environment Variables → New
  Variable: JAVA_HOME
  Value:    C:\Program Files\Eclipse Adoptium\jdk-11.x.x.x-hotspot

Add to PATH: %JAVA_HOME%\bin
```

### Step 2 — Install Maven
Download from https://maven.apache.org/download.cgi → extract → set M2_HOME:

**Windows:**
```
Variable: M2_HOME
Value:    C:\apache-maven-3.9.x

Add to PATH: %M2_HOME%\bin
```

### Step 3 — Extract project
```
Extract go4whatsup-selenium.zip anywhere
e.g. C:\Users\Lakshya\Documents\go4whatsup-selenium
```

### Step 4 — Install dependencies
```bash
cd go4whatsup-selenium
mvn clean install -DskipTests
```

---

## ▶️ Run Commands

```bash
# Run all tests
mvn test

# Run only login tests
mvn test -Dtest=LoginTest

# Run only dashboard tests
mvn test -Dtest=DashboardTest

# Run smoke tests only
mvn test -Dgroups=smoke

# Run regression tests
mvn test -Dgroups=regression

# Run headless (no browser window)
# Edit config.properties: headless=true
mvn test

# Run specific test method
mvn test -Dtest=LoginTest#tc04_fullOTPLoginFlow
```

---

## 🧪 Test Cases

| ID    | Class          | Description |
|-------|----------------|-------------|
| TC01  | LoginTest      | Login page loads — mobile input + Send OTP visible |
| TC02  | LoginTest      | Mobile number entry works |
| TC03  | LoginTest      | OTP boxes appear after Send OTP |
| TC04  | LoginTest      | Full flow: number → Gmail OTP → enter → Login → /dashboard |
| TC05  | DashboardTest  | URL is /dashboard after login |
| TC06  | DashboardTest  | Login form is dismissed |
| TC07  | DashboardTest  | User name "Lakshya Shakya" via CSS |
| TC08  | DashboardTest  | User name "Lakshya Shakya" via XPath |
| TC09  | DashboardTest  | Phone "+919303163086" via CSS |
| TC10  | DashboardTest  | Phone "+919303163086" via XPath |
| TC11  | DashboardTest  | Full profile assertion (name + phone + URL) |

---

## ⭐ Selectors File

All selectors in `Selectors.java` — never hardcode in tests:

```java
// CSS
By.cssSelector(Selectors.Login.CSS.MOBILE_INPUT)    // "input#phone"
By.cssSelector(Selectors.Dashboard.CSS.USER_NAME)   // "h4[_ngcontent...]"

// XPath
By.xpath(Selectors.Login.XPATH.SEND_OTP_BTN)        // "//button[contains...]"
By.xpath(Selectors.Dashboard.XPATH.USER_NAME)       // "//h4[normalize-space()='Lakshya Shakya']"

// Dynamic XPath helpers
By.xpath(Selectors.Common.XPATH.buttonByText("Submit"))
By.xpath(Selectors.Common.XPATH.linkByText("Logout"))
```

---

## 📊 Reports

After every run, open the HTML report:
```
reports/Go4Whatsup_Report_YYYYMMDD_HHmmss.html
```
Dark-themed dashboard with pass/fail stats, screenshots, timeline.

---

## 🐛 Troubleshooting

| Error | Fix |
|---|---|
| `java: command not found` | Install Java 11, set JAVA_HOME |
| `mvn: command not found` | Install Maven, set M2_HOME |
| `ChromeDriver version mismatch` | WebDriverManager auto-fixes this — just run again |
| `invalid_grant` from Gmail | Refresh token expired — get new one from OAuth2 Playground |
| `Element not found` | Angular app slow — increase `explicit.wait` in config.properties |
| OTP not found | Increase `otp.wait.seconds` in config.properties |
