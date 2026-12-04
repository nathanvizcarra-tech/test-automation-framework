package com.example.automation.core.mobiledriver;

import com.google.common.collect.ImmutableMap;
import com.example.automation.core.entity.DeviceInfo;
import com.example.automation.core.helper.Constants;
import com.example.automation.core.helper.LogHelper;
import org.openqa.selenium.remote.CapabilityType;
import org.openqa.selenium.remote.DesiredCapabilities;

import java.nio.file.Path;
import java.nio.file.Paths;

public class MobileCapabilities {

    public static String startAppActivity = Constants.getInstance().getStartApp().equals(Constants.MAIN_APP) ? Constants.G_A_APP_ACTIVITY : Constants.G_A_TRAINING_APP_ACTIVITY;
    private static String platformName = Constants.G_PLATFORM_NAME;
    private static String platformVersion = Constants.G_PLATFORM_VERSION;
    private static String udid = Constants.G_UDID;
    private static String deviceName = Constants.G_DEVICE_NAME;
    private static String runMode = Constants.getInstance().getRunmode();
    private static String using = "Using: {}";
    private static String groupId = "groupId";
    private static String deviceGroup = "deviceGroup";
    private static String portrait = "portrait";
    private static String deviceOrientation = "appium:deviceOrientation";
    private static String captureScreenshots = "appium:captureScreenshots";
    private static String chromeOptions = "appium:chromeOptions";
    private static String kobitonRuntime = "kobiton:runtime";
    private static String appiumAutomationName = "appium:automationName";
    private static String appiumNoReset = "appium:noReset";
    private static String appiumFullReset = "appium:fullReset";
    private static String appiumNewCommandTimeout = "appium:newCommandTimeout";
    private static String appiumEnableMultiWindows = "appium:enableMultiWindows";
    private static String startMainApp = Constants.getInstance().getRunType().equals(MobileDriverPool.NATIVE_ANDROID) ? Constants.G_A_APP_PACKAGE : Constants.G_BUNDLE_ID;
    private static String startSecondaryApp = Constants.getInstance().getStartApp().equals(MobileDriverPool.NATIVE_ANDROID) ? Constants.G_A_TRAINING_APP_PACKAGE : Constants.G_TRAINING_BUNDLE_ID;
    public static String startApp = Constants.getInstance().getStartApp().equals(Constants.MAIN_APP) ? startMainApp : startSecondaryApp;

    private MobileCapabilities() {
    }


    public static DesiredCapabilities setIOSNativeAppCap() {
        DesiredCapabilities capabilities = new DesiredCapabilities();
        Kobiton kobiton = new Kobiton();
        if (runMode != null && runMode.equalsIgnoreCase(Constants.KOBITON)) {
            DeviceInfo appleDevice = kobiton.getKobitonDeviceInfo(Constants.IOS);
            //capabilities.setCapability(AppiumCapabilities.DEVICE_NAME, appleDevice.getDeviceName())
            //capabilities.setCapability(CapabilityType.PLATFORM_NAME, appleDevice.getPlatformName())
            //capabilities.setCapability(AppiumCapabilities.PLATFORM_VERSION, appleDevice.getPlatformVersion())
            LogHelper.getInstance().info(using, appleDevice.getDeviceName());
            capabilities.setCapability(AppiumCapabilities.START_IWDP, "true");
            //capabilities.setCapability(groupId, Constants.GROUPID)
            if (Boolean.TRUE.equals(appleDevice.getMyOrg())) {
                capabilities.setCapability(deviceGroup, Constants.ORGANIZATION);
                capabilities.setCapability(AppiumCapabilities.UDID, appleDevice.getUdid());
            } else {
                capabilities.setCapability(deviceGroup, Constants.KOBITON);
            }

            capabilities.setCapability(kobitonRuntime, Constants.KOBITON_RUNTIME_APPIUM);
            capabilities.setCapability(appiumAutomationName, Constants.XCUITEST);
            capabilities.setCapability("appium:bundleId", startApp);
            capabilities.setCapability(appiumNoReset, true);
            capabilities.setCapability(appiumFullReset, false);
            capabilities.setCapability(appiumNewCommandTimeout, "3600");
            capabilities.setCapability("appium:autoWebview", false);
            capabilities.setCapability("appium:waitForAppScript", "true");
            capabilities.setCapability("appium:autoAcceptAlerts", false);
            capabilities.setCapability("appium:iosInstallPause", "2000");
            capabilities.setCapability("appium:wdaStartupRetries", "5");
            capabilities.setCapability("appium:useNewWDA", false);
        } else {
            capabilities.setCapability(AppiumCapabilities.DEVICE_NAME, deviceName);
            capabilities.setCapability(AppiumCapabilities.UDID, udid);
            capabilities.setCapability(CapabilityType.PLATFORM_NAME, platformName);
            capabilities.setCapability(AppiumCapabilities.PLATFORM_VERSION, platformVersion);
            capabilities.setCapability(AppiumCapabilities.START_IWDP, "true");
            capabilities.setCapability("xcodeOrgId", Constants.G_XCODE_ORG_ID);
            capabilities.setCapability("xcodeSigningId", Constants.G_XCODE_SIGNING_ID);

            capabilities.setCapability(AppiumCapabilities.BUNDLE_ID, startApp);
            capabilities.setCapability(AppiumCapabilities.AUTOMATION_NAME, Constants.XCUITEST);
            capabilities.setCapability(AppiumCapabilities.NO_RESET, true);
            capabilities.setCapability(AppiumCapabilities.FULL_RESET, false);
            capabilities.setCapability(AppiumCapabilities.NEW_COMMAND_TIMEOUT, "3600");
            capabilities.setCapability(AppiumCapabilities.AUTO_WEBVIEW, false);
            capabilities.setCapability(AppiumCapabilities.WAIT_FOR_APP_SCRIPT, "true");
            capabilities.setCapability(AppiumCapabilities.AUTO_ACCEPT_ALERTS, false);
            capabilities.setCapability(AppiumCapabilities.IOS_INSTALL_PAUSE, "2000");
            capabilities.setCapability(AppiumCapabilities.WDA_STARTUP_RETRIES, "5");
            capabilities.setCapability(AppiumCapabilities.USE_NEW_WDA, false);
            // capabilities.setCapability("fullContextList", "true")
            // capabilities.setCapability(deviceOrientation, portrait)
        }


        return capabilities;
    }

    public static DesiredCapabilities setAndroidNativeAppCap() {
        DesiredCapabilities capabilities = new DesiredCapabilities();
        Kobiton kobiton = new Kobiton();
        if (runMode != null && runMode.equalsIgnoreCase(Constants.KOBITON)) {
            DeviceInfo androidDevice = kobiton.getKobitonDeviceInfo(Constants.ANDROID);
            capabilities.setCapability(CapabilityType.PLATFORM_NAME, androidDevice.getPlatformName());
            capabilities.setCapability(AppiumCapabilities.PLATFORM_VERSION, androidDevice.getPlatformVersion());
            capabilities.setCapability(AppiumCapabilities.DEVICE_NAME, androidDevice.getDeviceName());
            LogHelper.getInstance().info(using, androidDevice.getDeviceName());
            capabilities.setCapability(groupId, Constants.GROUPID);
            if (Boolean.TRUE.equals(androidDevice.getMyOrg())) {
                capabilities.setCapability(deviceGroup, Constants.ORGANIZATION);
                capabilities.setCapability(AppiumCapabilities.UDID, androidDevice.getUdid());
            } else {
                capabilities.setCapability(deviceGroup, Constants.KOBITON);
            }

            capabilities.setCapability(kobitonRuntime, Constants.KOBITON_RUNTIME_APPIUM);
            capabilities.setCapability(appiumAutomationName, "UIAutomator2");
            capabilities.setCapability("appium:appPackage", startApp);
            capabilities.setCapability("appium:appActivity", startAppActivity);
            capabilities.setCapability(appiumNoReset, true);
            capabilities.setCapability(appiumFullReset, false);
            capabilities.setCapability(appiumNewCommandTimeout, "3600");
            capabilities.setCapability("appium:autoWebview", false);
            capabilities.setCapability("appium:disableAndroidWatchers", "true");
            capabilities.setCapability("appium:autoGrantPermissions", "true");
            capabilities.setCapability("appium:recreateChromeDriverSessions", true);
            capabilities.setCapability("appium:appWaitActivity", Constants.G_A_APP_WAIT_ACTIVITY);
            capabilities.setCapability("appium:captureScreenshots", true);
            capabilities.setCapability(appiumEnableMultiWindows, true);
            //capabilities.setCapability("enableMultiWindows", true)
            capabilities.setCapability("appium:chromeOptions", ImmutableMap.of("w3c", false));
        } else {
            capabilities.setCapability(CapabilityType.PLATFORM_NAME, Constants.G_A_PLATFORM_NAME);
            capabilities.setCapability(AppiumCapabilities.PLATFORM_VERSION, Constants.G_A_PLATFORM_VERSION);
            capabilities.setCapability(AppiumCapabilities.DEVICE_NAME, Constants.G_A_DEVICE_NAME);
            capabilities.setCapability(AppiumCapabilities.UDID, Constants.G_A_UDID);
            capabilities.setCapability(AppiumCapabilities.APP_PACKAGE, startApp);
            capabilities.setCapability(AppiumCapabilities.APP_ACTIVITY, startAppActivity);
            capabilities.setCapability(AppiumCapabilities.AUTOMATION_NAME, Constants.UIAUTOMATOR2);
            capabilities.setCapability(AppiumCapabilities.NO_RESET, true);
            capabilities.setCapability(AppiumCapabilities.FULL_RESET, false);
            capabilities.setCapability(AppiumCapabilities.NEW_COMMAND_TIMEOUT, "3600");
            capabilities.setCapability(AppiumCapabilities.AUTO_WEBVIEW, false);
            capabilities.setCapability(AppiumCapabilities.DISABLE_ANDROID_WATCHERS, "true");
            capabilities.setCapability(AppiumCapabilities.AUTO_GRANT_PERMISSIONS, "true");
            capabilities.setCapability(AppiumCapabilities.RECREATE_CHROME_DRIVER_SESSIONS, true);
            capabilities.setCapability(AppiumCapabilities.APP_WAIT_ACTIVITY, Constants.G_A_APP_WAIT_ACTIVITY);
            capabilities.setCapability(captureScreenshots, true);
            capabilities.setCapability(appiumEnableMultiWindows, true);
            //capabilities.setCapability("enableMultiWindows", true)
            capabilities.setCapability(chromeOptions, ImmutableMap.of("w3c", false));
        }

        return capabilities;
    }

    public static DesiredCapabilities setIOSWebCap() {
        DesiredCapabilities capabilities = new DesiredCapabilities();
        Kobiton kobiton = new Kobiton();
        if (runMode != null && runMode.equalsIgnoreCase(Constants.KOBITON)) {
            DeviceInfo appleDevice = kobiton.getKobitonDeviceInfo(Constants.IOS);
            //capabilities.setCapability(AppiumCapabilities.DEVICE_NAME, appleDevice.getDeviceName())
            //capabilities.setCapability(CapabilityType.PLATFORM_NAME, appleDevice.getPlatformName())
            //capabilities.setCapability(AppiumCapabilities.PLATFORM_VERSION, appleDevice.getPlatformVersion())
            capabilities.setCapability(CapabilityType.BROWSER_NAME, appleDevice.getBrowserName());
            LogHelper.getInstance().info(using, appleDevice.getDeviceName());
            if (Boolean.TRUE.equals(appleDevice.getMyOrg())) {
                capabilities.setCapability(deviceGroup, Constants.ORGANIZATION);
                capabilities.setCapability(AppiumCapabilities.UDID, appleDevice.getUdid());
            } else {
                capabilities.setCapability(deviceGroup, Constants.KOBITON);
            }
            //capabilities.setCapability(groupId, Constants.GROUPID)
            capabilities.setCapability("appium:startIWDP", false);

            capabilities.setCapability(kobitonRuntime, Constants.KOBITON_RUNTIME_APPIUM);
            capabilities.setCapability(appiumAutomationName, Constants.XCUITEST);
            capabilities.setCapability("appium:autoAcceptAlerts", true);
            capabilities.setCapability(appiumFullReset, false);
            capabilities.setCapability(appiumNoReset, false);
            capabilities.setCapability("appium:safariAllowPopups", true);
            capabilities.setCapability("appium:safariOpenLinksInBackground", true);
            capabilities.setCapability("appium:safariIgnoreFraudWarning", true);
            capabilities.setCapability("appium:nativeWebTap", true);
        } else {
            capabilities.setCapability(AppiumCapabilities.DEVICE_NAME, deviceName);
            capabilities.setCapability(AppiumCapabilities.UDID, udid);
            capabilities.setCapability(CapabilityType.PLATFORM_NAME, Constants.IOS);
            capabilities.setCapability(AppiumCapabilities.PLATFORM_VERSION, platformVersion);
            capabilities.setCapability(CapabilityType.BROWSER_NAME, Constants.SAFARI);

            capabilities.setCapability(AppiumCapabilities.AUTOMATION_NAME, Constants.XCUITEST);
            // capabilities.setCapability(AppiumCapabilities.AUTO_DISMISS_ALERTS, true)
            // capabilities.setCapability(AppiumCapabilities.SAFARI_INITIAL_URL, "about:blank")
            capabilities.setCapability("fullReset", false);
            capabilities.setCapability("noReset", false);
            capabilities.setCapability(AppiumCapabilities.SAFARI_ALLOW_POPUPS, true);
            capabilities.setCapability(AppiumCapabilities.SAFARI_OPEN_LINKS_IN_BACKGROUND, true);
            capabilities.setCapability(AppiumCapabilities.SAFARI_IGNORE_FRAUD_WARNING, true);
            capabilities.setCapability(AppiumCapabilities.NATIVE_WEB_TAP, true);
            capabilities.setCapability(AppiumCapabilities.NEW_COMMAND_TIMEOUT, 300);
            capabilities.setCapability("appium:useNewWDA", true);
            capabilities.setCapability("appium:wdaStartupRetries", 4);
            capabilities.setCapability("appium:wdaStartupRetryInterval", 20000);
        }

        return capabilities;
    }

    public static DesiredCapabilities setAndroidWebCap() {
        DesiredCapabilities capabilities = new DesiredCapabilities();
        Kobiton kobiton = new Kobiton();
        if (runMode != null && runMode.equalsIgnoreCase(Constants.KOBITON)) {
            DeviceInfo androidDevice = kobiton.getKobitonDeviceInfo(Constants.ANDROID);
            capabilities.setCapability(CapabilityType.PLATFORM_NAME, androidDevice.getPlatformName());
            capabilities.setCapability(AppiumCapabilities.PLATFORM_VERSION, androidDevice.getPlatformVersion());
            capabilities.setCapability(AppiumCapabilities.DEVICE_NAME, androidDevice.getDeviceName());
            capabilities.setCapability(CapabilityType.BROWSER_NAME, androidDevice.getBrowserName());
            LogHelper.getInstance().info(using, androidDevice.getDeviceName());
            capabilities.setCapability(groupId, Constants.GROUPID);
            if (Boolean.TRUE.equals(androidDevice.getMyOrg())) {
                capabilities.setCapability(deviceGroup, Constants.ORGANIZATION);
                capabilities.setCapability(AppiumCapabilities.UDID, androidDevice.getUdid());
            } else {
                capabilities.setCapability(deviceGroup, Constants.KOBITON);
            }

            capabilities.setCapability(kobitonRuntime, Constants.KOBITON_RUNTIME_APPIUM);
            capabilities.setCapability(appiumAutomationName, "UIAutomator2");
            capabilities.setCapability("appium:disableAndroidWatchers", "true");
            capabilities.setCapability("autoGrantPermissions", "true");
            capabilities.setCapability(captureScreenshots, true);
            capabilities.setCapability(deviceOrientation, portrait);
            capabilities.setCapability(appiumNewCommandTimeout, 300000);
            capabilities.setCapability(appiumEnableMultiWindows, true);
            capabilities.setCapability(chromeOptions, ImmutableMap.of("w3c", false));
            capabilities.setCapability("appium:autoDismissAlerts", true);
            capabilities.setCapability(appiumFullReset, false);
            capabilities.setCapability(appiumNoReset, false);
        } else {
            capabilities.setCapability(CapabilityType.PLATFORM_NAME, Constants.ANDROID);
            capabilities.setCapability(AppiumCapabilities.PLATFORM_VERSION, Constants.G_A_PLATFORM_VERSION);
            capabilities.setCapability(AppiumCapabilities.DEVICE_NAME, Constants.G_A_DEVICE_NAME);
            capabilities.setCapability(AppiumCapabilities.UDID, Constants.G_A_UDID);
            capabilities.setCapability(CapabilityType.BROWSER_NAME, Constants.DEFAULT_BROWSER);

            capabilities.setCapability(AppiumCapabilities.AUTOMATION_NAME, Constants.UIAUTOMATOR2);
            capabilities.setCapability(AppiumCapabilities.DISABLE_ANDROID_WATCHERS, "true");
            capabilities.setCapability(AppiumCapabilities.AUTO_GRANT_PERMISSIONS, "true");
            capabilities.setCapability(captureScreenshots, true);
            capabilities.setCapability(deviceOrientation, portrait);
            capabilities.setCapability(appiumNewCommandTimeout, 300000);
            capabilities.setCapability(appiumEnableMultiWindows, true);
            capabilities.setCapability(chromeOptions, ImmutableMap.of("w3c", false));
            capabilities.setCapability("autoDismissAlerts", true);
            capabilities.setCapability("fullReset", false);
            capabilities.setCapability("noReset", false);
        }

        return capabilities;
    }


    public static String convertRelativePathIntoAbsPath(String relativePath) {
        Path path = Paths.get(relativePath);
        LogHelper.getInstance().info("Absolute Path: ", path.toAbsolutePath());
        return path.toAbsolutePath().toString();
    }

}
