package com.neotech.aist.core;

import org.openqa.selenium.WebDriver;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Listeners;
import org.testng.annotations.Optional;
import org.testng.annotations.Parameters;

import com.neotech.aist.config.ConfigLoader;
import com.neotech.aist.config.DriverType;

/**
 * Common setup and teardown logic for UI tests.
 */
@Listeners(TestListeners.class)
public abstract class BaseTest {

    protected WebDriver driver;
    protected final ConfigLoader config = ConfigLoader.getInstance();

    @Parameters({"browser"})
    @BeforeMethod(alwaysRun = true)
    public void setUp(@Optional String browser) {
        DriverType override = browser == null || browser.isBlank() ? null : DriverType.from(browser);
        DriverManager.createDriver(override);
        driver = DriverManager.getDriver();
        driver.manage().deleteAllCookies();
        driver.get(config.getBaseUrl());
    }

    @AfterMethod(alwaysRun = true)
    public void tearDown() {
        DriverManager.quitDriver();
    }
}
