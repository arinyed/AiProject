package com.neotech.aist.ui.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/**
 * Represents the retry login page that appears after repeated invalid attempts.
 */
public class RetryLoginPage extends BasePage {

    private static final By RETRY_FORM = By.id("frmRetryLogin");
    private static final By RETRY_TITLE = By.cssSelector(".dashboardCard-title-for-card");
    private static final By ERROR_MESSAGE = By.cssSelector(".message.error");
    private static final By INSTRUCTIONS_SECTION = By.id("loginInfo");

    public RetryLoginPage(WebDriver driver) {
        super(driver);
        waitForVisible(RETRY_FORM);
    }

    public boolean isRetryTitleDisplayed() {
        return isDisplayed(RETRY_TITLE);
    }

    public boolean isInstructionsVisible() {
        return isDisplayed(INSTRUCTIONS_SECTION);
    }

    public boolean hasErrorMessageContaining(String keyword) {
        try {
            String text = waitForVisible(ERROR_MESSAGE).getText().toLowerCase();
            return text.contains(keyword.toLowerCase());
        } catch (Exception ex) {
            return false;
        }
    }
}
