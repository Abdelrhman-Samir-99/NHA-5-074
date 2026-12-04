package com.automationexercise.utils;

import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public final class ScreenshotUtil {

    private static final Path SCREENSHOT_DIRECTORY = Paths.get(
            "target", "extent-reports", "screenshots"
    );
    private static final DateTimeFormatter TIMESTAMP_FORMAT =
            DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss_SSS");

    private ScreenshotUtil() {
    }

    public static String captureScreenshot(WebDriver driver, String testName) {
        if (driver == null) {
            throw new IllegalArgumentException("WebDriver must not be null");
        }

        String sanitizedTestName = testName == null
                ? "test"
                : testName.replaceAll("[^A-Za-z0-9._-]", "_");
        if (sanitizedTestName.isBlank()) {
            sanitizedTestName = "test";
        }
        String fileName = sanitizedTestName + "_"
                + LocalDateTime.now().format(TIMESTAMP_FORMAT) + ".png";
        Path screenshotPath = SCREENSHOT_DIRECTORY.resolve(fileName);

        try {
            Files.createDirectories(SCREENSHOT_DIRECTORY);
            File screenshot = ((TakesScreenshot) driver).getScreenshotAs(OutputType.FILE);
            Files.copy(screenshot.toPath(), screenshotPath);
            return Paths.get("screenshots", fileName).toString().replace(File.separatorChar, '/');
        } catch (IOException | RuntimeException e) {
            throw new IllegalStateException("Unable to capture screenshot for " + sanitizedTestName, e);
        }
    }

    public static String captureBase64(WebDriver driver) {
        if (driver == null) {
            return null;
        }
        try {
            return ((TakesScreenshot) driver).getScreenshotAs(OutputType.BASE64);
        } catch (RuntimeException e) {
            return null;
        }
    }
}
