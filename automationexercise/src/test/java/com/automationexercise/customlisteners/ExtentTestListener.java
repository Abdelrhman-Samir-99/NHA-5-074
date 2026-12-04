package com.automationexercise.customlisteners;

import com.automationexercise.basetest.BaseTest;
import com.automationexercise.reports.ExtentReportManager;
import com.automationexercise.utils.ScreenshotUtil;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.MediaEntityBuilder;
import com.aventstack.extentreports.Status;
import org.openqa.selenium.WebDriver;
import org.testng.ISuite;
import org.testng.ISuiteListener;
import org.testng.ITestListener;
import org.testng.ITestResult;

public class ExtentTestListener implements ITestListener, ISuiteListener {

    @Override
    public void onStart(ISuite suite) {
        ExtentReportManager.getExtentReports();
    }

    @Override
    public void onFinish(ISuite suite) {
        ExtentReportManager.flushReports();
    }

    @Override
    public void onTestStart(ITestResult result) {
        String className = result.getTestClass().getRealClass().getSimpleName();
        String testName = className + " :: " + result.getMethod().getMethodName();
        ExtentTest test = ExtentReportManager.createTest(
                testName,
                result.getMethod().getDescription(),
                result.getMethod().getGroups()
        );
        test.log(Status.INFO, "Test execution started.");
    }

    @Override
    public void onTestSuccess(ITestResult result) {
        ExtentTest test = ExtentReportManager.getTest();
        if (test != null) {
            test.log(Status.PASS, "Test passed in " + durationMillis(result) + " ms.");
        }
        ExtentReportManager.removeTest();
    }

    @Override
    public void onTestFailure(ITestResult result) {
        ExtentTest test = ExtentReportManager.getTest();
        if (test == null) {
            ExtentReportManager.removeTest();
            return;
        }

        test.log(Status.FAIL, "Test failed in " + durationMillis(result) + " ms.");
        if (result.getThrowable() != null) {
            test.log(Status.FAIL, result.getThrowable());
        }

        Object instance = result.getInstance();
        WebDriver driver = instance instanceof BaseTest ? ((BaseTest) instance).getDriver() : null;
        if (driver != null) {
            try {
                test.log(Status.INFO, "Current URL: " + driver.getCurrentUrl());
            } catch (RuntimeException e) {
                test.log(Status.INFO, "Current URL could not be retrieved: " + e.getMessage());
            }

            String screenshotPath = null;
            try {
                screenshotPath = ScreenshotUtil.captureScreenshot(driver, result.getName());
            } catch (RuntimeException e) {
                test.log(Status.WARNING, "Screenshot file could not be saved: " + e.getMessage());
            }

            String base64Screenshot = ScreenshotUtil.captureBase64(driver);
            if (base64Screenshot != null) {
                try {
                    test.fail(
                            "Failure screenshot",
                            MediaEntityBuilder.createScreenCaptureFromBase64String(base64Screenshot).build()
                    );
                    screenshotPath = null;
                } catch (RuntimeException e) {
                    test.log(Status.WARNING, "Base64 screenshot could not be attached: " + e.getMessage());
                }
            }
            if (screenshotPath != null) {
                try {
                    test.fail(
                            "Failure screenshot",
                            MediaEntityBuilder.createScreenCaptureFromPath(screenshotPath).build()
                    );
                } catch (RuntimeException e) {
                    test.log(Status.WARNING, "Screenshot could not be attached: " + e.getMessage());
                }
            }
        }
        ExtentReportManager.removeTest();
    }

    @Override
    public void onTestSkipped(ITestResult result) {
        ExtentTest test = ExtentReportManager.getTest();
        if (test != null) {
            test.log(Status.SKIP, "Test skipped.");
            if (result.getThrowable() != null) {
                test.log(Status.SKIP, result.getThrowable());
            }
        }
        ExtentReportManager.removeTest();
    }

    private long durationMillis(ITestResult result) {
        return result.getEndMillis() - result.getStartMillis();
    }
}
