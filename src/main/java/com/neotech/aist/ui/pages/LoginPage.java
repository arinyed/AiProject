package com.neotech.aist.ui.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/**
 * OrangeHRM login screen interactions.
 */
public class LoginPage extends BasePage {

    private static final By USERNAME_INPUT = By.id("txtUsername");
    private static final By PASSWORD_INPUT = By.id("txtPassword");
    private static final By LOGIN_BUTTON = By.cssSelector("button[type='submit']");
    private static final By LOGIN_FORM = By.cssSelector("form.form-body");

    public LoginPage(WebDriver driver) {
        super(driver);
        waitForVisible(LOGIN_FORM);
    }

    public LoginPage typeUsername(String username) {
        type(resolveLocator(USERNAME_INPUT), username);
        return this;
    }

    public LoginPage typePassword(String password) {
        type(resolveLocator(PASSWORD_INPUT), password);
        return this;
    }

    public DashboardPage clickLogin() {
        click(resolveLocator(LOGIN_BUTTON));
        return new DashboardPage(driver);
    }

    public DashboardPage loginAs(String username, String password) {
        return typeUsername(username)
                .typePassword(password)
                .clickLogin();
    }

    public RetryLoginPage loginExpectingFailure(String username, String password) {
        typeUsername(username)
                .typePassword(password)
                .click(resolveLocator(LOGIN_BUTTON));
        return new RetryLoginPage(driver);
    }
}
