package com.neotech.aist.ui.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/**
 * Represents the landing dashboard after successful login.
 */
public class DashboardPage extends BasePage {

    private static final By DASHBOARD_MENU_ITEM = By.id("menu_dashboard_index");
    private static final By LEFT_NAVIGATION = By.id("left-menu");

    public DashboardPage(WebDriver driver) {
        super(driver);
        waitForVisible(DASHBOARD_MENU_ITEM);
    }

    public boolean isLoaded() {
        return isDisplayed(DASHBOARD_MENU_ITEM) && isDisplayed(LEFT_NAVIGATION);
    }
}
