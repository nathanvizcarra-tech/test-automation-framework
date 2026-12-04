package com.example.automation.core.helper;

import com.example.automation.core.mobiledriver.MobileDriverPool;

import java.io.File;

import static com.example.automation.core.webdriver.WebDriverPool.CHROME;

public class Constants {

    private static Constants instance = null;

    private Constants() {
        // Do nothing
    }

    public static Constants getInstance() {
        if (instance == null) {
            instance = new Constants();
        }
        return instance;
    }

    // parameter keys
    public static final String BROWSER_NAME_PARAMETER = "browserName";
    public static final String SELENIUM_SERVER_PARAMETER = "seleniumServer";
    public static final String EXECUTION_PROFILE = "profile";
    public static final String MOBILE_PARAMETER = "mobileRunType";
    public static final String MOBILE_RUNMODE_PARAMETER = "mobileRunMode";
    public static final String MOBILE_START_APP_PARAMETER = "mobileStartApp";
    public static final String MOBILE_APP_LANGUAGE = "mobileAppLanguage";
    public static final String WEBSITE_LANGUAGE = "websiteLanguage";
    public static final String IS_API_TEST = "isAPITest";

    // Profile property keys (see src/test/resources/profiles/*.properties)
    public static final String BASE_URL = "BASE_URL";
    public static final String API_BASE_URL = "API_BASE_URL";


    // default value

    public static final String DEFAULT_BROWSER = CHROME;
    public static final String DEFAULT_MOBILE_BROWSER = MobileDriverPool.CHROME_ANDROID;
    /** Value of {@code seleniumServer} that starts the browser locally instead of on a Selenium Grid. */
    public static final String LOCAL_SELENIUM_SERVER = "local";
    public static final String DEFAULT_SELENIUM_SERVER = LOCAL_SELENIUM_SERVER;
    public static final String DEFAULT_PARAMETERS_FILE = "default.properties";
    public static final String DEFAULT_EXECUTION_PROFILE_PATH = "profiles" + File.separator;

    private static final String USERDIR = "user.dir";
    private static final String RESOURCES_DIR = System.getProperty(USERDIR) + File.separator + "src" + File.separator + "test" + File.separator + "resources";
    public static final String DOWNLOAD_FOLDER_PATH = RESOURCES_DIR + File.separator + "download";
    public static final String DEFAULT_TESTDATA_FOLDER = RESOURCES_DIR + File.separator + "testdata";
    public static final String NEW_TESTDATA_FOLDER = RESOURCES_DIR + File.separator + "testdatanew";
    public static final String DEFAULT_TESTDATA_PATH = RESOURCES_DIR + File.separator + "data" + File.separator + "TestDataNew.json";
    public static final String API_TESTDATA_PATH = RESOURCES_DIR + File.separator + "data" + File.separator + "TestDataAPI.json";
    public static final String GOOGLE_SHEET_CREDENTIALS_PATH = "data" + File.separator + "google-sheet-credentials.json";
    public static final String GOOGLE_SHEET_TOKENS_PATH = RESOURCES_DIR + File.separator + "data";
    public static final String DEFAULT_TESTOUTPUT_PATH = System.getProperty(USERDIR) + File.separator + "test-output" + File.separator + "snapshots";
    public static final String DEFAULT_JSON_OUTPUT_PATH = System.getProperty(USERDIR) + File.separator + "test-output" + File.separator + "json";
    public static final String DEFAULT_SELENIUM_SERVER_URI = "";
    public static final String DEFAULT_KOBITON_CREDENTIAL_PATH = RESOURCES_DIR + File.separator + "kobiton" + File.separator + "Credential.json";


    public static final String DEFAULT_APPIUM_SERVER_URI = "/";
    public static final String DEFAULT_APPIUM_SERVER = "127.0.0.1";
    public static final int DEFAULT_APPIUM_PORT = 3434;

    public static final String IOS = "iOS";
    public static final String ANDROID = "Android";
    public static final String SAFARI = "Safari";
    public static final String XCUITEST = "XCUITest";
    public static final String UIAUTOMATOR2 = "uiautomator2";
    public static final String KOBITON = "KOBITON";
    public static final String ORGANIZATION = "ORGANIZATION";
    // Kobiton device group id - provide via environment variable
    public static final String GROUPID = System.getenv().getOrDefault("KOBITON_GROUP_ID", "<KOBITON_GROUP_ID>");
    public static final int TIMEOUT_1S = 1;
    public static final int TIMEOUT_2S = 2;
    public static final int TIMEOUT_3S = 3;
    public static final int TIMEOUT_5S = 5;
    public static final int TIMEOUT_10S = 10;
    public static final int TIMEOUT_20S = 20;
    public static final int TIMEOUT_30S = 30;
    public static final int TIMEOUT_60S = 60;
    public static final int TIMEOUT_120S = 120;
    public static final int TIMEOUT_180S = 180;
    public static final int TIMEOUT_300S = 300;
    public static final int TIMEOUT_EMAIL_1800S = 1800;
    public static final int TIMEOUT_500MS = 500;
    public static final int TIMEOUT_100MS = 100;

    // Substring used to identify your app's WebView context (e.g. "WEBVIEW_com.example.mainapp")
    public static final String APP_WEBVIEW_CONTEXT_KEYWORD = "com.example";
    public static final String IPHONE = "iPhone";
    public static final String IPAD = "iPad";

    public static final String SCREENSHOT_COMPARISON_DIR = "Screenshot/Comparison";
    public static final String BASELINE_DIR = "Screenshot/Baseline";
    public static final String COMPARE_DIR = "Screenshot/Compare";
    public static final int SCREENSHOT_SCALE_8_PERCENT = 8;
    public static final int SCREENSHOT_SCALE_9_PERCENT = 9;
    // Logical names of the native apps under test (value of the mobileStartApp parameter)
    public static final String MAIN_APP = "MainApp";
    public static final String SECONDARY_APP = "SecondaryApp";

    // Language codes
    public static final String DEFAULT_LANGUAGE = "en-US";

    public static final String LANGUAGE_EN_US = "en-US";
    public static final String LANGUAGE_FR_FR = "fr-FR";

    public static final String G_SAFARI_BUNDLE_ID = "com.apple.mobilesafari";
    public static final String G_BUNDLE_ID = "com.example.mainapp";
    public static final String G_TRAINING_BUNDLE_ID = "com.example.secondaryapp";
    public static final String G_PLATFORM_NAME = "iOS";
    public static final String G_XCODE_ORG_ID = System.getenv().getOrDefault("XCODE_ORG_ID", "<XCODE_ORG_ID>");
    public static final String G_XCODE_SIGNING_ID = "iPhone Developer";

    /**
     * iOS
     */
    public static final String G_PLATFORM_VERSION = "16.7.2";
    public static final String G_UDID = System.getenv().getOrDefault("IOS_DEVICE_UDID", "<IOS_DEVICE_UDID>");
    public static final String G_DEVICE_NAME = "iPhone 11";
    public static final String IOS_SKIP_MESSAGE = "Skip verify because this feature is not available in the iOS app";


    /**
     * Android
     */
    public static final String G_A_PLATFORM_NAME = "Android";
    public static final String G_A_APP_PACKAGE = "com.example.mainapp";
    public static final String G_A_TRAINING_APP_PACKAGE = "com.example.secondaryapp";
    public static final String G_A_APP_ACTIVITY = "com.example.mainapp.MainActivity";
    public static final String G_A_TRAINING_APP_ACTIVITY = "com.example.secondaryapp.SplashActivity";
    public static final String G_A_APP_WAIT_ACTIVITY = "*";
    public static final String G_A_PLATFORM_VERSION = "11";
    public static final String G_A_UDID = System.getenv().getOrDefault("ANDROID_DEVICE_UDID", "<ANDROID_DEVICE_UDID>");
    public static final String G_A_DEVICE_NAME = System.getenv().getOrDefault("ANDROID_DEVICE_NAME", "<ANDROID_DEVICE_NAME>");

    /**
     * Android and iOS app path on Kobiton
     */
    public static final String G_KOBITON_IOS_APP_PATH = "kobiton-store:<IOS_APP_ID>";
    public static final String G_KOBITON_ANDROID_OLD_APP_PATH = "kobiton-store:<ANDROID_APP_VERSION_ID>";
    public static final String G_KOBITON_ANDROID_APP_PATH = "kobiton-store:<ANDROID_APP_ID>";
    public static final String KOBITON_RUNTIME_APPIUM = "appium";

    /**
     * Android and iOS app path on Local
     */
    public static final String G_ANDROID_APP_PATH = "src/test/resources/app/app-under-test.apk";

    // S3 info - credentials are read from the environment, never hard-coded
    public static final String ACCESS_KEY = System.getenv("AWS_ACCESS_KEY_ID");
    public static final String SECRET_KEY = System.getenv("AWS_SECRET_ACCESS_KEY");
    public static final String BUCKET_NAME = System.getenv().getOrDefault("AWS_S3_BUCKET", "<YOUR_S3_BUCKET>");
    public static final String PRODUCTION = "production";
    public static final String STAGING = "staging";

    // WS info
    public static final int STATUS_CODE_OK = 200;
    public static final int STATUS_CODE_NO_CONTENT = 204;

    public static final int MAX_RETRY_COUNT = 10;

    // Date time patterns
    public static final String UI_DATETIME_FORMAT = "dd MMM yyyy";
    public static final String UI_FULL_DATETIME_FORMAT = "dd MMMM yyyy";

    // Test data
    public static final String TC_NOTE ="note";

    // WebElemnt attributes
    public static final String ELEMENT_VALUE ="value";
    public static final String ELEMENT_TEXT ="text";
    public static final String ELEMENT_DISABLED ="disabled";
    public static final String ELEMENT_ENABLED ="enabled";
    public static final String ELEMENT_SELECTED ="selected";
    public static final String ELEMENT_CLASS ="class";
    public static final String CSS_LOADING = "loading";


    /**
     * Non final variables
     */

    /**
     * Language of the content under visual comparison. Comparison PDFs are only generated/uploaded
     * when this differs from {@link #BASELINE_COMPARISON_LANGUAGE}.
     */
    public String getComparisonLanguage() {
        return comparisonLanguage;
    }

    public void setComparisonLanguage(String comparisonLanguage) {
        this.comparisonLanguage = comparisonLanguage;
    }

    public static final String BASELINE_COMPARISON_LANGUAGE = "English";

    private String comparisonLanguage = BASELINE_COMPARISON_LANGUAGE;

    public boolean isScreenshotEnable() {
        return screenshotEnable;
    }

    public void setScreenshotEnable(boolean screenshotEnable) {
        this.screenshotEnable = screenshotEnable;
    }

    private boolean screenshotEnable = false;


    public String getRunmode() {
        return runmode;
    }

    public void setRunmode(String runmode) {
        this.runmode = runmode;
    }

    private String runmode = "Local";

    public String getRunType() {
        return runType;
    }

    public void setRunType(String runType) {
        this.runType = runType;
    }

    private String runType = "safari_iOS";

    private String startApp = Constants.MAIN_APP;

    private String appLanguage = Constants.DEFAULT_LANGUAGE;

    public String getStartApp() {
        return startApp;
    }

    public void setStartApp(String startApp) {
        this.startApp = startApp;
    }

    public String getAppLanguage() { return appLanguage; }

    public void setAppLanguage(String appLanguage) {
        this.appLanguage = appLanguage;
    }

    private boolean isScreenShotComparison = false;

    public boolean isScreenShotComparison() {
        return isScreenShotComparison;
    }

    public void setScreenShotComparison(boolean screenShotComparison) {
        isScreenShotComparison = screenShotComparison;
    }

    private String screenShotComparisonDir = "";

    public String getScreenShotComparisonDir() {
        return screenShotComparisonDir;
    }

    public void setScreenShotComparisonDir(String screenShotComparisonDir) {
        this.screenShotComparisonDir = screenShotComparisonDir;
    }


}