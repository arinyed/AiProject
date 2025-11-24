package com.neotech.aist.core;

import java.time.Duration;
import java.util.Objects;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.edge.EdgeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;

import com.neotech.aist.config.ConfigLoader;
import com.neotech.aist.config.DriverType;

import io.github.bonigarcia.wdm.WebDriverManager;

/**
 * Responsible for creating and managing WebDriver instances per thread.
 */
public final class DriverManager {

    private static final Logger LOGGER = LogManager.getLogger(DriverManager.class);
    private static final ThreadLocal<WebDriver> DRIVER = new ThreadLocal<>();
    private static final ConfigLoader CONFIG = ConfigLoader.getInstance();

    private DriverManager() {
    }

    public static void createDriver(DriverType overrideType) {
        if (DRIVER.get() != null) {
            return;
        }
        DriverType driverType = overrideType == null ? CONFIG.getBrowser() : overrideType;
        LOGGER.info("Initializing WebDriver for {}", driverType);
        WebDriver webDriver = switch (driverType) {
            case FIREFOX -> buildFirefoxDriver();
            case EDGE -> buildEdgeDriver();
            default -> buildChromeDriver();
        };

        int implicitWait = CONFIG.getInt("implicitWaitSeconds", 5);
        int pageLoadTimeout = CONFIG.getInt("pageLoadTimeoutSeconds", 30);
        webDriver.manage().timeouts().implicitlyWait(Duration.ofSeconds(implicitWait));
        webDriver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(pageLoadTimeout));
        webDriver.manage().window().maximize();
        DRIVER.set(webDriver);
    }

    public static WebDriver getDriver() {
        return Objects.requireNonNull(DRIVER.get(), "Driver has not been initialized for this thread");
    }

    public static boolean isDriverActive() {
        return DRIVER.get() != null;
    }

    public static void quitDriver() {
        WebDriver driver = DRIVER.get();
        if (driver != null) {
            LOGGER.info("Quitting WebDriver session");
            driver.quit();
            DRIVER.remove();
        }
    }

    private static WebDriver buildChromeDriver() {
        WebDriverManager.chromedriver().setup();
        ChromeOptions options = new ChromeOptions();
        if (CONFIG.getBoolean("headless", false)) {
            options.addArguments("--headless=new");
        }
        options.addArguments("--disable-gpu");
        options.addArguments("--remote-allow-origins=*");
        return new ChromeDriver(options);
    }

    private static WebDriver buildFirefoxDriver() {
        WebDriverManager.firefoxdriver().setup();
        FirefoxOptions options = new FirefoxOptions();
        if (CONFIG.getBoolean("headless", false)) {
            options.addArguments("-headless");
        }
        return new FirefoxDriver(options);
    }

    private static WebDriver buildEdgeDriver() {
        WebDriverManager.edgedriver().setup();
        EdgeOptions options = new EdgeOptions();
        if (CONFIG.getBoolean("headless", false)) {
            options.addArguments("--headless=new");
        }
        return new EdgeDriver(options);
    }
}
