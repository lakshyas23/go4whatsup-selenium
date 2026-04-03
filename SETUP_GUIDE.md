# ══════════════════════════════════════════════════════════════════
# Go4Whatsup Selenium — Fresh System Setup Guide
# ══════════════════════════════════════════════════════════════════

## What you need to install (in order)
1. Java JDK 11
2. Maven
3. Eclipse IDE
4. TestNG plugin for Eclipse
5. Google Chrome

---

## STEP 1 — Install Java JDK 11

1. Go to: https://adoptium.net/temurin/releases/
2. Select:
   - Version: 11
   - OS: Windows
   - Architecture: x64
   - Package: JDK
3. Download the `.msi` file and run it
4. During install — CHECK the boxes:
   ✅ Set JAVA_HOME variable
   ✅ Add to PATH
5. Verify in terminal (open new Command Prompt):
   java -version
   → Should show: openjdk version "11.x.x"

---

## STEP 2 — Install Maven

1. Go to: https://maven.apache.org/download.cgi
2. Download: apache-maven-3.9.x-bin.zip
3. Extract to: C:\apache-maven-3.9.x
4. Add environment variables:
   - Open: System Properties → Environment Variables
   - Under System Variables → New:
     Variable: M2_HOME
     Value:    C:\apache-maven-3.9.x
   - Find "Path" → Edit → New → add:
     C:\apache-maven-3.9.x\bin
5. Verify (open new Command Prompt):
   mvn -version
   → Should show: Apache Maven 3.9.x

---

## STEP 3 — Install Eclipse IDE

1. Go to: https://www.eclipse.org/downloads/
2. Click "Download x86_64"
3. Run installer → choose "Eclipse IDE for Java Developers"
4. Install to default location

---

## STEP 4 — Install TestNG Plugin in Eclipse

1. Open Eclipse
2. Go to: Help → Eclipse Marketplace
3. Search: TestNG
4. Install: "TestNG for Eclipse"
5. Restart Eclipse when prompted

---

## STEP 5 — Install Google Chrome

1. Go to: https://www.google.com/chrome/
2. Download and install
   (ChromeDriver is auto-downloaded by WebDriverManager — no manual install needed)

---

## STEP 6 — Import the Project

1. Extract go4whatsup-selenium.zip anywhere (e.g. C:\projects\)
2. Open Eclipse
3. File → Import → Maven → Existing Maven Projects
4. Browse to the extracted folder → Finish
5. Wait for Maven to download all dependencies (2-3 min, watch bottom status bar)
6. Right-click project → Maven → Update Project → OK

---

## STEP 7 — Run Tests

### Option A — Run all tests via testng.xml:
Right-click testng.xml → Run As → TestNG Suite

### Option B — Run specific test class:
Right-click LoginTest.java → Run As → TestNG Test

### Option C — Run via Maven (Command Prompt):
cd C:\projects\go4whatsup-selenium
mvn test

### Option D — Run only smoke tests:
mvn test -Dgroups=smoke

---

## STAGING DETAILS

URL:    https://stageapp.go4whatsup.com
Mobile: 9229225551
OTP:    Sent to stage01@mailinator.com (public inbox — no password needed)

Check OTP at: https://www.mailinator.com/v4/public/inboxes.jsp?to=stage01

---

## PROJECT STRUCTURE

go4whatsup-selenium/
├── pom.xml                          ← Maven dependencies
├── src/test/java/com/go4whatsup/
│   ├── config/
│   │   ├── ConfigReader.java        ← Reads config.properties
│   │   └── Selectors.java           ← ALL CSS + XPath selectors
│   ├── pages/
│   │   ├── BasePage.java            ← Parent page object (PageFactory)
│   │   ├── LoginPage.java
│   │   ├── DashboardPage.java
│   │   ├── NewDashboardPage.java
│   │   ├── CreateTemplatePage.java
│   │   └── ManageTemplatePage.java
│   ├── pojo/
│   │   └── TemplatePOJO.java        ← Template data model
│   ├── tests/
│   │   ├── BaseTest.java            ← Driver init/teardown
│   │   ├── LoginTest.java           ← TC01–TC04
│   │   ├── DashboardTest.java       ← TC05–TC11
│   │   └── TemplateTest.java        ← TC01–TC03 (template flow)
│   ├── utils/
│   │   ├── DriverManager.java
│   │   ├── WaitUtils.java
│   │   ├── GmailOTPHelper.java      ← For personal Gmail inbox
│   │   ├── MailinatorOTPHelper.java ← For stage01@mailinator.com
│   │   ├── ScreenshotUtils.java
│   │   └── TestGmailConnection.java
│   └── listeners/
│       ├── ExtentReportListener.java
│       └── TestListener.java
└── src/test/resources/
    ├── config.properties            ← All settings here
    ├── testng.xml                   ← Test suite
    └── log4j2.xml

---

## TROUBLESHOOTING

| Problem | Fix |
|---|---|
| java not recognized | Re-open Command Prompt after installing Java |
| mvn not recognized | Re-open Command Prompt after setting M2_HOME |
| Red errors in Eclipse | Right-click project → Maven → Update Project |
| TestNG not found | Install TestNG plugin from Eclipse Marketplace |
| OTP not found | Check https://www.mailinator.com/v4/public/inboxes.jsp?to=stage01 |
| Chrome version mismatch | WebDriverManager auto-fixes this, just run again |
