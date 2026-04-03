package com.go4whatsup.utils;

import com.go4whatsup.config.ConfigReader;
import io.github.bonigarcia.wdm.WebDriverManager;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.edge.EdgeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;

import java.time.Duration;

/**
 * DriverManager — ThreadLocal WebDriver
 * Supports: Chrome, Firefox, Edge
 * Auto-downloads browser driver via WebDriverManager
 *
 * Usage:
 *   DriverManager.initDriver();
 *   WebDriver driver = DriverManager.getDriver();
 *   DriverManager.quitDriver();
 */
public class DriverManager {

    private static final Logger log = LogManager.getLogger(DriverManager.class);

    // ThreadLocal for parallel test safety
    private static final ThreadLocal<WebDriver> driverThread = new ThreadLocal<>();

    private DriverManager() {}

    /**
     * Initialize WebDriver based on config.properties browser value
     */
    public static void initDriver() {
        String browser  = ConfigReader.getOrDefault("browser", "chrome").toLowerCase();
        boolean headless = ConfigReader.getBool("headless");

        log.info("🌐 Initializing browser: {} | Headless: {}", browser, headless);

        WebDriver driver;

        switch (browser) {
            case "firefox":
                WebDriverManager.firefoxdriver().setup();
                FirefoxOptions firefoxOpts = new FirefoxOptions();
                if (headless) firefoxOpts.addArguments("--headless");
                driver = new FirefoxDriver(firefoxOpts);
                break;

            case "edge":
                WebDriverManager.edgedriver().setup();
                EdgeOptions edgeOpts = new EdgeOptions();
                if (headless) edgeOpts.addArguments("--headless");
                driver = new EdgeDriver(edgeOpts);
                break;

            case "chrome":
            default:
                WebDriverManager.chromedriver().setup();
                ChromeOptions chromeOpts = new ChromeOptions();
                chromeOpts.addArguments("--start-maximized");
                chromeOpts.addArguments("--disable-notifications");
                chromeOpts.addArguments("--disable-popup-blocking");
                chromeOpts.addArguments("--no-sandbox");
                chromeOpts.addArguments("--disable-dev-shm-usage");
                if (headless) {
                    chromeOpts.addArguments("--headless=new");
                    chromeOpts.addArguments("--window-size=1280,800");
                }
                driver = new ChromeDriver(chromeOpts);
                break;
        }

        // Timeouts
        int pageLoad = ConfigReader.getInt("page.load.timeout");
        int implicit = ConfigReader.getInt("implicit.wait");
        driver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(pageLoad));
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(implicit));
        driver.manage().window().maximize();

        driverThread.set(driver);
        log.info("✅ WebDriver initialized: {}", driver.getClass().getSimpleName());
    }

    /**
     * Get the current thread's WebDriver instance
     */
    public static WebDriver getDriver() {
        WebDriver driver = driverThread.get();
        if (driver == null) {
            throw new IllegalStateException("Driver not initialized. Call DriverManager.initDriver() first.");
        }
        return driver;
    }

    /**
     * Quit browser and clean up
     */
    public static void quitDriver() {
        WebDriver driver = driverThread.get();
        if (driver != null) {
            driver.quit();
            driverThread.remove();
            log.info("🔴 WebDriver closed");
        }
    }
}
