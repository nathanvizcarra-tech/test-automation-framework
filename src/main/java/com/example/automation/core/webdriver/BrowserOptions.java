package com.example.automation.core.webdriver;

import com.example.automation.core.helper.Constants;
import org.openqa.selenium.Capabilities;
import org.openqa.selenium.UnexpectedAlertBehaviour;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.edge.EdgeOptions;
import org.openqa.selenium.firefox.FirefoxOptions;
import org.openqa.selenium.firefox.FirefoxProfile;
import org.openqa.selenium.ie.InternetExplorerOptions;
import org.openqa.selenium.safari.SafariOptions;

import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Supplier;

/**
 * Browser configurations, looked up by the {@code browserName} parameter.
 * Projects can add or override entries with {@link #register(String, Supplier)}.
 */
public final class BrowserOptions {

    public static final String CHROME = "chrome";
    public static final String CHROME_HEADLESS = "chrome (headless)";
    public static final String FIREFOX = "firefox";
    public static final String FIREFOX_HEADLESS = "firefox (headless)";
    public static final String EDGE = "edge";
    public static final String SAFARI = "safari";
    public static final String INTERNET_EXPLORER = "internet_explorer";

    private static final String WINDOW_SIZE = "--window-size=1440,900";

    private static final Map<String, Supplier<Capabilities>> REGISTRY = new ConcurrentHashMap<>(Map.of(
            CHROME, () -> chrome(false),
            CHROME_HEADLESS, () -> chrome(true),
            FIREFOX, () -> firefox(false),
            FIREFOX_HEADLESS, () -> firefox(true),
            EDGE, EdgeOptions::new,
            SAFARI, SafariOptions::new,
            INTERNET_EXPLORER, () -> new InternetExplorerOptions().destructivelyEnsureCleanSession()
    ));

    private BrowserOptions() {
    }

    public static void register(String browserName, Supplier<Capabilities> options) {
        REGISTRY.put(browserName, options);
    }

    public static Set<String> names() {
        return REGISTRY.keySet();
    }

    public static Capabilities forBrowser(String browserName) {
        Supplier<Capabilities> options = REGISTRY.get(browserName);
        if (options == null) {
            throw new IllegalArgumentException("Unknown browserName '" + browserName + "'. Known: " + names());
        }
        return options.get();
    }

    private static ChromeOptions chrome(boolean headless) {
        ChromeOptions options = new ChromeOptions().addArguments(WINDOW_SIZE, "--disable-gpu");
        if (headless) {
            options.addArguments("--headless=new", "--no-sandbox", "--disable-dev-shm-usage");
        }
        options.setExperimentalOption("prefs", Map.of(
                "download.default_directory", Constants.DOWNLOAD_FOLDER_PATH,
                "download.prompt_for_download", false,
                "profile.default_content_settings.popups", 0,
                // Suppress Chrome's "change your password" breach warning, which covers the page
                "profile.password_manager_leak_detection", false));
        return options;
    }

    private static FirefoxOptions firefox(boolean headless) {
        FirefoxProfile profile = new FirefoxProfile();
        // Grant geolocation without a permission prompt
        profile.setPreference("geo.enabled", true);
        profile.setPreference("geo.prompt.testing", true);
        profile.setPreference("geo.prompt.testing.allow", true);

        FirefoxOptions options = new FirefoxOptions()
                .setProfile(profile)
                .setUnhandledPromptBehaviour(UnexpectedAlertBehaviour.DISMISS);
        if (headless) {
            options.addArguments("-headless", "-width", "1920", "-height", "1080");
        }
        return options;
    }
}
