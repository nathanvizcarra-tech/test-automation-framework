package com.example.automation.core.mobiledriver;

/**
 * Appium capability names. The Java client no longer ships the old
 * {@code MobileCapabilityType} constants; these use the W3C {@code appium:} vendor prefix.
 */
final class AppiumCapabilities {

    private AppiumCapabilities() {
    }

    // Common
    static final String AUTOMATION_NAME = "appium:automationName";
    static final String DEVICE_NAME = "appium:deviceName";
    static final String PLATFORM_VERSION = "appium:platformVersion";
    static final String UDID = "appium:udid";
    static final String NO_RESET = "appium:noReset";
    static final String FULL_RESET = "appium:fullReset";
    static final String NEW_COMMAND_TIMEOUT = "appium:newCommandTimeout";
    static final String AUTO_WEBVIEW = "appium:autoWebview";

    // Android (UiAutomator2)
    static final String APP_PACKAGE = "appium:appPackage";
    static final String APP_ACTIVITY = "appium:appActivity";
    static final String APP_WAIT_ACTIVITY = "appium:appWaitActivity";
    static final String AUTO_GRANT_PERMISSIONS = "appium:autoGrantPermissions";
    static final String DISABLE_ANDROID_WATCHERS = "appium:disableAndroidWatchers";
    static final String RECREATE_CHROME_DRIVER_SESSIONS = "appium:recreateChromeDriverSessions";

    // iOS (XCUITest)
    static final String BUNDLE_ID = "appium:bundleId";
    static final String AUTO_ACCEPT_ALERTS = "appium:autoAcceptAlerts";
    static final String AUTO_DISMISS_ALERTS = "appium:autoDismissAlerts";
    static final String IOS_INSTALL_PAUSE = "appium:iosInstallPause";
    static final String NATIVE_WEB_TAP = "appium:nativeWebTap";
    static final String SAFARI_ALLOW_POPUPS = "appium:safariAllowPopups";
    static final String SAFARI_IGNORE_FRAUD_WARNING = "appium:safariIgnoreFraudWarning";
    static final String SAFARI_INITIAL_URL = "appium:safariInitialUrl";
    static final String SAFARI_OPEN_LINKS_IN_BACKGROUND = "appium:safariOpenLinksInBackground";
    static final String START_IWDP = "appium:startIWDP";
    static final String USE_NEW_WDA = "appium:useNewWDA";
    static final String WAIT_FOR_APP_SCRIPT = "appium:waitForAppScript";
    static final String WDA_STARTUP_RETRIES = "appium:wdaStartupRetries";
}
