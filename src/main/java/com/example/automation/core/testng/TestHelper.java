package com.example.automation.core.testng;

import com.example.automation.core.helper.Constants;
import com.example.automation.core.helper.DateTimeHelper;
import com.example.automation.core.helper.ImageUtils;
import com.example.automation.core.helper.LogHelper;
import com.example.automation.core.mobiledriver.MobileDriverPool;
import com.example.automation.core.webdriver.WebDriverPool;
import io.appium.java_client.AppiumDriver;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebDriverException;
import org.openqa.selenium.remote.RemoteWebDriver;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/** Entry points used by the base test classes to get drivers and capture evidence. */
public final class TestHelper {

    private static final LogHelper logger = LogHelper.getInstance();

    private TestHelper() {
    }

    public static WebDriver getDriver(String browserName, String seleniumServer) {
        return WebDriverPool.get().getDriver(browserName, seleniumServer);
    }

    public static RemoteWebDriver getRemoteDriver(String browserName, String seleniumServer) {
        return WebDriverPool.get().getRemoteDriver(browserName, seleniumServer);
    }

    public static AppiumDriver getMobileDriver(String runType, String appiumServer) {
        return MobileDriverPool.get().getDriver(runType, appiumServer);
    }

    /**
     * Saves a JPG screenshot named {@code <methodName>_<time>.jpg} in the test-output folder and attaches it to
     * the ReportPortal test item. Failures to capture are logged, never thrown, so they cannot hide the real
     * test failure.
     */
    public static void takeScreenShot(String methodName, RemoteWebDriver driver) {
        Path folder = Path.of(Constants.DEFAULT_TESTOUTPUT_PATH);
        String baseName = methodName + "_" + DateTimeHelper.getTimeStamp("HHmmss_MMddyy");
        Path png = folder.resolve(baseName + ".png");
        File jpg = folder.resolve(baseName + ".jpg").toFile();
        try {
            Files.createDirectories(folder);
            Files.write(png, driver.getScreenshotAs(OutputType.BYTES));
            ImageUtils.convertPNGToJPG(png.toFile(), jpg);
            logger.logFile(jpg, "Screenshot at failure");
        } catch (WebDriverException | IOException e) {
            logger.warn("Could not capture a screenshot for {}: {}", methodName, e.getMessage());
        } finally {
            try {
                Files.deleteIfExists(png);
            } catch (IOException ignored) {
                // a leftover temporary PNG is harmless
            }
        }
    }
}
