package com.automationexercise.reports;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;
import com.aventstack.extentreports.reporter.configuration.Theme;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

public final class ExtentReportManager {

    private static final Path REPORT_DIRECTORY = Paths.get("target", "extent-reports");
    private static final ThreadLocal<ExtentTest> TEST = new ThreadLocal<>();
    private static ExtentReports extentReports;

    private ExtentReportManager() {
    }

    public static synchronized ExtentReports getExtentReports() {
        if (extentReports == null) {
            try {
                Files.createDirectories(REPORT_DIRECTORY);
            } catch (IOException e) {
                throw new IllegalStateException("Unable to create ExtentReports directory", e);
            }

            ExtentSparkReporter sparkReporter =
                    new ExtentSparkReporter(REPORT_DIRECTORY.resolve("ExtentReport.html").toString());
            sparkReporter.config().setTheme(Theme.DARK);
            sparkReporter.config().setDocumentTitle("AutomationExercise Test Execution Report");
            sparkReporter.config().setReportName("AutomationExercise Selenium + TestNG Report");
            sparkReporter.config().setTimeStampFormat("yyyy-MM-dd HH:mm:ss");

            extentReports = new ExtentReports();
            extentReports.attachReporter(sparkReporter);
            extentReports.setSystemInfo("Application", "https://www.automationexercise.com");
            extentReports.setSystemInfo("Framework", "Selenium 4 + TestNG + Java");
            extentReports.setSystemInfo("Browser", "Microsoft Edge");
            extentReports.setSystemInfo("OS", System.getProperty("os.name"));
            extentReports.setSystemInfo("Java Version", System.getProperty("java.version"));
        }
        return extentReports;
    }

    public static ExtentTest createTest(String testName, String description, String[] groups) {
        ExtentTest test = getExtentReports().createTest(testName, description);
        if (groups != null) {
            for (String group : groups) {
                if (group != null && !group.isBlank()) {
                    test.assignCategory(group);
                }
            }
        }
        TEST.set(test);
        return test;
    }

    public static ExtentTest getTest() {
        return TEST.get();
    }

    public static void removeTest() {
        TEST.remove();
    }

    public static synchronized void flushReports() {
        if (extentReports != null) {
            extentReports.flush();
        }
    }
}
