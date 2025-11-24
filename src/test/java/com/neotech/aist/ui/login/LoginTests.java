package com.neotech.aist.ui.login;

import org.testng.Assert;
import org.testng.annotations.Test;

import com.neotech.aist.core.BaseTest;
import com.neotech.aist.ui.pages.DashboardPage;
import com.neotech.aist.ui.pages.LoginPage;
import com.neotech.aist.ui.pages.RetryLoginPage;

public class LoginTests extends BaseTest {

    @Test(description = "Logs in with default admin credentials and verifies dashboard loads")
    public void shouldLoginSuccessfully() {
        String username = config.getAdminUsername();
        String password = config.getAdminPassword();

        LoginPage loginPage = new LoginPage(driver);
        DashboardPage dashboardPage = loginPage.loginAs(username, password);

        Assert.assertTrue(dashboardPage.isLoaded(),
                "Dashboard was not detected after login. Verify that credentials are valid and UI locators are up to date.");
    }

    @Test(description = "Attempts login with invalid password and expects Retry Login page")
    public void shouldShowErrorForInvalidCredentials() {
        String username = config.getAdminUsername();
        String invalidPassword = "WrongPassword!";

        LoginPage loginPage = new LoginPage(driver);
        RetryLoginPage retryLoginPage = loginPage.loginExpectingFailure(username, invalidPassword);

        Assert.assertTrue(retryLoginPage.isRetryTitleDisplayed(),
                "Retry Login page title was not displayed. Verify invalid credential flow.");
        Assert.assertTrue(retryLoginPage.isInstructionsVisible(),
                "Retry Login instructions panel was not visible. Ensure the retry screen loads after invalid credentials.");
    }
}
