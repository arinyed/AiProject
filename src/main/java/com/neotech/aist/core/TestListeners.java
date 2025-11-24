package com.neotech.aist.core;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.testng.ITestContext;
import org.testng.ITestListener;
import org.testng.ITestResult;

import io.qameta.allure.Allure;

/**
 * Hooks for reporting and logging around TestNG test execution.
 */
public class TestListeners implements ITestListener {

    private static final Logger LOGGER = LogManager.getLogger(TestListeners.class);

    @Override
    public void onTestStart(ITestResult result) {
        LOGGER.info("Starting test: {}", result.getMethod().getMethodName());
    }

    @Override
    public void onTestSuccess(ITestResult result) {
        LOGGER.info("Test passed: {}", result.getMethod().getMethodName());
    }

    @Override
    public void onTestFailure(ITestResult result) {
        LOGGER.error("Test failed: {}", result.getMethod().getMethodName(), result.getThrowable());
        attachFailureDetails(result);
    }

    private void attachFailureDetails(ITestResult result) {
        String details = String.format("Test %s failed: %s", result.getMethod().getMethodName(),
                result.getThrowable() == null ? "Unknown" : result.getThrowable().getMessage());
        Allure.addAttachment("Failure Details", new ByteArrayInputStream(details.getBytes(StandardCharsets.UTF_8)));
        if (DriverManager.isDriverActive()) {
            WebDriver driver = DriverManager.getDriver();
            if (driver instanceof TakesScreenshot screenshot) {
                byte[] bytes = screenshot.getScreenshotAs(OutputType.BYTES);
                Allure.addAttachment("Screenshot", new ByteArrayInputStream(bytes));
                persistScreenshot(result, bytes);
            }
        }
    }

    private void persistScreenshot(ITestResult result, byte[] screenshotBytes) {
        try {
            Path screenshotsDir = Paths.get("target", "screenshots");
            Files.createDirectories(screenshotsDir);
            String methodName = result.getMethod().getMethodName();
            String timestamp = DateTimeFormatter.ofPattern("yyyyMMddHHmmssSSS")
                    .format(LocalDateTime.now());
            String fileName = methodName + "-" + timestamp + ".png";
            Path screenshotPath = screenshotsDir.resolve(fileName);
            Files.write(screenshotPath, screenshotBytes);
            LOGGER.info("Saved screenshot for failed test {} at {}", methodName,
                    screenshotPath.toAbsolutePath());
        } catch (IOException e) {
            LOGGER.error("Unable to persist screenshot for {}", result.getMethod().getMethodName(), e);
        }
    }

    @Override
    public void onTestSkipped(ITestResult result) {
        LOGGER.warn("Test skipped: {}", result.getMethod().getMethodName());
    }

    @Override
    public void onTestFailedButWithinSuccessPercentage(ITestResult result) {
        // no-op
    }

    @Override
    public void onTestFailedWithTimeout(ITestResult result) {
        onTestFailure(result);
    }

    @Override
    public void onStart(ITestContext context) {
        LOGGER.info("Starting TestNG context: {}", context.getName());
    }

    @Override
    public void onFinish(ITestContext context) {
        LOGGER.info("Finished TestNG context: {}", context.getName());
    }
}
