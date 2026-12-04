package com.example.automation.core.webdriver;

import com.example.automation.core.helper.Constants;
import org.openqa.selenium.Capabilities;
import org.openqa.selenium.SessionNotCreatedException;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.edge.EdgeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;
import org.openqa.selenium.ie.InternetExplorerDriver;
import org.openqa.selenium.ie.InternetExplorerOptions;
import org.openqa.selenium.remote.Browser;
import org.openqa.selenium.remote.RemoteWebDriver;
import org.openqa.selenium.safari.SafariDriver;
import org.openqa.selenium.safari.SafariOptions;

import java.net.MalformedURLException;
import java.net.URI;
import java.net.URL;

/**
 * Starts a browser session from {@link Capabilities}.
 * <p>
 * A blank server or {@value Constants#LOCAL_SELENIUM_SERVER} starts the browser on this machine (Selenium Manager
 * downloads the matching driver). Anything else is treated as a Selenium Grid URL.
 */
final class DriverLauncher {

    private DriverLauncher() {
    }

    static boolean isLocal(String seleniumServer) {
        return seleniumServer == null || seleniumServer.isBlank()
                || Constants.LOCAL_SELENIUM_SERVER.equalsIgnoreCase(seleniumServer.trim());
    }

    static RemoteWebDriver launch(Capabilities capabilities, String seleniumServer) {
        return isLocal(seleniumServer) ? launchLocal(capabilities) : launchOnGrid(capabilities, seleniumServer);
    }

    private static RemoteWebDriver launchLocal(Capabilities capabilities) {
        String browser = capabilities.getBrowserName();
        if (Browser.FIREFOX.is(browser)) {
            return new FirefoxDriver(new FirefoxOptions().merge(capabilities));
        }
        if (Browser.EDGE.is(browser)) {
            return new EdgeDriver(new EdgeOptions().merge(capabilities));
        }
        if (Browser.SAFARI.is(browser)) {
            return new SafariDriver(new SafariOptions().merge(capabilities));
        }
        if (Browser.IE.is(browser)) {
            return new InternetExplorerDriver(new InternetExplorerOptions().merge(capabilities));
        }
        return new ChromeDriver(new ChromeOptions().merge(capabilities));
    }

    private static RemoteWebDriver launchOnGrid(Capabilities capabilities, String seleniumServer) {
        URL grid = toUrl(seleniumServer + Constants.DEFAULT_SELENIUM_SERVER_URI);
        try {
            return new RemoteWebDriver(grid, capabilities);
        } catch (SessionNotCreatedException firstAttempt) {
            // Freshly started Grid nodes sometimes refuse the first session; one retry is enough in practice.
            return new RemoteWebDriver(grid, capabilities);
        }
    }

    private static URL toUrl(String value) {
        try {
            return URI.create(value).toURL();
        } catch (MalformedURLException | IllegalArgumentException e) {
            throw new IllegalArgumentException("seleniumServer is not a valid URL: " + value, e);
        }
    }
}
