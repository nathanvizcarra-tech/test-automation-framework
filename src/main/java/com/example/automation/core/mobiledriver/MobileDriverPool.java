package com.example.automation.core.mobiledriver;

import com.example.automation.core.common.CommonActions;
import com.example.automation.core.helper.Constants;
import com.example.automation.core.helper.CustomException;
import com.example.automation.core.helper.LogHelper;
import io.appium.java_client.AppiumDriver;
import io.appium.java_client.InteractsWithApps;
import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.ios.IOSDriver;
import org.openqa.selenium.Capabilities;
import org.openqa.selenium.SessionNotCreatedException;
import org.openqa.selenium.WebDriverException;
import org.slf4j.Logger;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.MalformedURLException;
import java.net.URI;
import java.net.URL;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Supplier;

/**
 * Appium sessions, one per run type per thread (see {@link #NATIVE_ANDROID} etc.). Starting a session is retried
 * because emulators, real devices and device clouds often refuse the first attempt.
 */
public final class MobileDriverPool {

    public static final String NATIVE_IOS = "native_iOS";
    public static final String NATIVE_ANDROID = "native_Android";
    public static final String SAFARI_IOS = "safari_iOS";
    public static final String CHROME_ANDROID = "chrome_Android";

    private static final int LOCAL_ATTEMPTS = 2;
    private static final int DEVICE_CLOUD_ATTEMPTS = 12;
    private static final String UIAUTOMATOR_TEST_SERVER = "io.appium.uiautomator2.server.test";

    private static final Logger logger = LogHelper.getLogger();
    private static final MobileDriverPool INSTANCE = new MobileDriverPool();

    private final Map<String, Supplier<Capabilities>> capabilitiesByRunType = Map.of(
            NATIVE_IOS, MobileCapabilities::setIOSNativeAppCap,
            NATIVE_ANDROID, MobileCapabilities::setAndroidNativeAppCap,
            CHROME_ANDROID, MobileCapabilities::setAndroidWebCap,
            SAFARI_IOS, MobileCapabilities::setIOSWebCap);

    private final ThreadLocal<Map<String, AppiumDriver>> sessionsOfThread = ThreadLocal.withInitial(HashMap::new);
    private final List<AppiumDriver> openSessions = new CopyOnWriteArrayList<>();

    private MobileDriverPool() {
    }

    public static MobileDriverPool get() {
        return INSTANCE;
    }

    /** Returns this thread's session for {@code runType}, starting one on {@code appiumServer} when needed. */
    public AppiumDriver getDriver(String runType, String appiumServer) {
        Map<String, AppiumDriver> mine = sessionsOfThread.get();
        AppiumDriver current = mine.get(runType);
        if (current != null && current.getSessionId() != null) {
            return current;
        }
        if (current != null) {
            openSessions.remove(current);
        }
        Supplier<Capabilities> capabilities = capabilitiesByRunType.get(runType);
        if (capabilities == null) {
            throw new IllegalArgumentException("Unknown mobileRunType '" + runType + "'. Known: " + capabilitiesByRunType.keySet());
        }
        boolean android = runType.contains(Constants.ANDROID);
        AppiumDriver started = startWithRetries(android, capabilities.get(), appiumServer);
        mine.put(runType, started);
        openSessions.add(started);
        return started;
    }

    private AppiumDriver startWithRetries(boolean android, Capabilities capabilities, String appiumServer) {
        URL server = toUrl(appiumServer);
        int attempts = appiumServer.contains("kobiton") ? DEVICE_CLOUD_ATTEMPTS : LOCAL_ATTEMPTS;
        RuntimeException lastError = null;
        for (int attempt = 1; attempt <= attempts; attempt++) {
            try {
                if (android) {
                    // Opening a blank Chrome tab first avoids a stale-WebView start-up failure on some devices.
                    executeADBCommand("adb shell am start -a android.intent.action.VIEW -d about:blank com.android.chrome");
                    return new AndroidDriver(server, capabilities);
                }
                return new IOSDriver(server, capabilities);
            } catch (SessionNotCreatedException | IllegalStateException e) {
                if (String.valueOf(e.getMessage()).contains("html")) {
                    // The device cloud answered with an HTML error page: retrying will not help.
                    logger.error("Device cloud rejected the session; check the cloud's session log");
                    throw e;
                }
                lastError = e;
                logger.warn("{} session attempt {}/{} failed: {}", android ? "Android" : "iOS", attempt, attempts, e.getMessage());
                recoverBeforeRetry(android);
            }
        }
        throw new IllegalStateException("Could not start a " + (android ? "Android" : "iOS") + " session after "
                + attempts + " attempts", lastError);
    }

    private void recoverBeforeRetry(boolean android) {
        if (android) {
            try {
                // A half-installed UiAutomator2 test server is the usual cause of repeated failures.
                executeADBCommand("adb uninstall " + UIAUTOMATOR_TEST_SERVER);
            } catch (RuntimeException e) {
                logger.warn("Could not uninstall {}: {}", UIAUTOMATOR_TEST_SERVER, e.getMessage());
            }
            CommonActions.holdOn(Constants.TIMEOUT_3S);
        } else {
            CommonActions.holdOn(Constants.TIMEOUT_10S);
        }
    }

    private static URL toUrl(String appiumServer) {
        try {
            return URI.create(appiumServer).toURL();
        } catch (MalformedURLException | IllegalArgumentException e) {
            throw new IllegalArgumentException("Invalid Appium server URL: " + appiumServer, e);
        }
    }

    /** Sessions started so far by any thread, oldest first. */
    public List<AppiumDriver> getAllDrivers() {
        return List.copyOf(openSessions);
    }

    /** Closes the app under test (not mobile browsers) and ends every session. */
    public void quitAll() {
        for (AppiumDriver driver : openSessions) {
            String description = driver.toString().toLowerCase();
            boolean browserSession = description.contains("chrome") || description.contains("safari");
            if (!browserSession) {
                terminateApp(driver);
            } else {
                quietly(driver);
            }
        }
        openSessions.clear();
        destroy();
    }

    public void terminateApp(AppiumDriver driver) {
        try {
            ((InteractsWithApps) driver).terminateApp(MobileCapabilities.startApp);
        } catch (WebDriverException e) {
            logger.info("App was already closed");
        }
        quietly(driver);
    }

    private static void quietly(AppiumDriver driver) {
        try {
            driver.quit();
        } catch (WebDriverException e) {
            logger.warn("Ignoring error while ending a device session: {}", e.getMessage());
        }
    }

    public String getPlatformName(AppiumDriver driver) {
        return String.valueOf(driver.getCapabilities().getPlatformName());
    }

    /** Forgets this thread's sessions without closing them. */
    public void destroy() {
        sessionsOfThread.remove();
    }

    /** Runs an {@code adb} (or other) command and logs its output. */
    public void executeADBCommand(String command) {
        try {
            Process process = new ProcessBuilder(command.split(" ")).redirectErrorStream(true).start();
            try (BufferedReader output = new BufferedReader(new InputStreamReader(process.getInputStream()))) {
                output.lines().forEach(line -> logger.info("[adb] {}", line));
            }
            int exitCode = process.waitFor();
            if (exitCode != 0) {
                logger.warn("'{}' exited with code {}", command, exitCode);
            }
        } catch (IOException e) {
            throw CustomException.wrap(e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw CustomException.wrap(e);
        }
    }
}
