package com.neotech.aist.smoke;

import org.testng.Assert;
import org.testng.annotations.Test;

import com.neotech.aist.core.BaseTest;

public class BootstrapTest extends BaseTest {

    @Test(description = "Verifies that the framework can load the HRM login page")
    public void shouldLoadLoginPage() {
        String expectedUrlStart = config.getBaseUrl();
        String currentUrl = driver.getCurrentUrl();
        Assert.assertTrue(currentUrl.startsWith(expectedUrlStart),
                "Current URL %s does not start with configured base URL %s".formatted(currentUrl, expectedUrlStart));
    }
}
