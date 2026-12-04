package com.example.automation.core.testng;

import com.epam.reportportal.listeners.ListenerParameters;
import com.epam.reportportal.service.Launch;
import com.example.automation.core.helper.*;
import com.example.automation.core.mobiledriver.AppiumServer;
import com.example.automation.core.page.BasePage;
import io.appium.java_client.AppiumDriver;
import org.json.simple.JSONObject;
import org.json.simple.parser.JSONParser;
import org.json.simple.parser.ParseException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebDriverException;
import org.openqa.selenium.remote.RemoteWebDriver;
import org.testng.ISuite;
import org.testng.ITestContext;
import org.testng.ITestResult;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.asserts.SoftAssert;
import org.testng.util.Strings;
import org.testng.xml.XmlClass;

import java.io.FileReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.Reader;
import java.lang.reflect.Field;
import java.util.*;
import java.util.function.Consumer;

public abstract class AbstractBaseTest {

    protected static final LogHelper logger = LogHelper.getInstance();

    protected static final Properties profileProperties = ParameterHelper.getProperties();
    protected Map<String, String> parametersSuite;
    protected Map<String, String> parametersTest;

    public static final String DESKTOP = "desktop";
    public static final String MOBILE = "mobile";

    public String website_language = "";
    private Map<String, Object> translationsMap;
    private Map<String, String> translationsString;
    private String websiteTranslationsFilePath = "";

    protected RemoteWebDriver remoteWebDriver;

    protected String runType;
    protected String appiumServerName;

    protected String isAPITestString;


    public void assertAll(SoftAssert softAssert) {
        softAssert.assertAll();
    }

    protected void initMobileTest(ISuite suite) {
        getProfileProperties(suite);
        Constants.getInstance().setRunmode(getMobileRunMode());
        Constants.getInstance().setRunType(getMobileRunType());
        Constants.getInstance().setStartApp(getMobileStartApp());
        Constants.getInstance().setAppLanguage(getAppLanguage());
        if (Constants.getInstance().getRunmode().equals("Local")) {
            AppiumServer.startAppiumLocalService();
        }
    }

    protected void initBeforeTest(AppiumDriver driver) {
        try {
            logger.info("Initializing parameters.");
            setMobileParameter();
            setWebsiteLanguage();
            logger.info("Initializing MobileDriver {} in {}: {}", this.runType, Constants.getInstance().getRunmode(), appiumServerName);
            remoteWebDriver = driver;
            logger.info("Initializing Pages.");

        } catch (ArrayIndexOutOfBoundsException e) {
            logger.error("The format of the testcase is not correct. Please help to check.");
            throw CustomException.wrap(e);
        } catch (Exception e) {
            throw CustomException.wrap(e);
        }
    }

    public void getProfileProperties(ITestContext context) {
        getProfileProperties(context.getSuite());
    }

    /**
     * Loads the environment profile named by the suite's {@code profile} parameter (or, failing that, by
     * {@code profile} in default.properties) on top of the run-wide properties.
     */
    public void getProfileProperties(ISuite suite) {
        parametersSuite = suite.getXmlSuite().getAllParameters();
        String profile = parametersSuite.get(Constants.EXECUTION_PROFILE);
        if (Strings.isNullOrEmpty(profile)) {
            profile = profileProperties.getProperty(Constants.EXECUTION_PROFILE);
        }
        if (Strings.isNullOrEmpty(profile)) {
            logger.info("Suite '{}' sets no profile; using {} only", suite.getName(), Constants.DEFAULT_PARAMETERS_FILE);
            return;
        }
        logger.info("Using profile {}", profile);
        loadProfileFile(profile);
    }

    /** Merges {@code profiles/<fileName>} from the classpath into the profile properties. */
    private static void loadProfileFile(String fileName) {
        String resource = Constants.DEFAULT_EXECUTION_PROFILE_PATH + fileName.trim();
        try (InputStream in = AbstractBaseTest.class.getClassLoader().getResourceAsStream(resource)) {
            if (in == null) {
                logger.fail("Profile not found on the classpath: " + resource);
                return;
            }
            profileProperties.load(in);
        } catch (IOException e) {
            logger.fail("Cannot read profile " + resource + ": " + e.getMessage());
        }
    }

    protected JSONObject getTestData() throws IOException, ParseException {
        List<String> testDataPaths = Arrays.asList(Constants.DEFAULT_TESTDATA_PATH, Constants.API_TESTDATA_PATH);
        JSONParser parser = new JSONParser();
        JSONObject result = null;

        for (String testDataPath : testDataPaths) {
            Reader reader = new FileReader(testDataPath);
            if (result == null) {
                result = (JSONObject) parser.parse(reader);
            } else {
                result.putAll((JSONObject) parser.parse(reader));
            }
        }

        if (result == null) {
            logger.error("testData is null!!!");
        }

        return result;
    }

    protected JSONObject getTestDataOld() throws IOException, ParseException {
        Reader reader = new FileReader(Constants.DEFAULT_TESTDATA_PATH);
        JSONParser parser = new JSONParser();
        JSONObject result = (JSONObject) parser.parse(reader);
        if (result == null) {
            logger.error("testData is null!!!");
        }
        return result;
    }

    protected String getMobileRunType() {
        String key = Constants.MOBILE_PARAMETER;
        String value = parametersSuite.get(key);

        if (Strings.isNullOrEmpty(value)) {
            return profileProperties.getProperty(Constants.MOBILE_PARAMETER);
        } else {
            return value;
        }
    }

    protected String getMobileRunMode() {
        String key = Constants.MOBILE_RUNMODE_PARAMETER;
        String value = parametersSuite.get(key);

        if (Strings.isNullOrEmpty(value)) {
            return profileProperties.getProperty(Constants.MOBILE_RUNMODE_PARAMETER);
        } else {
            return value;
        }
    }

    protected String getMobileStartApp() {
        String key = Constants.MOBILE_START_APP_PARAMETER;
        String value = parametersSuite.get(key);

        if (Strings.isNullOrEmpty(value)) {
            return profileProperties.getProperty(Constants.MOBILE_START_APP_PARAMETER);
        } else {
            return value;
        }
    }

    protected String getAppLanguage() {
        String key = Constants.MOBILE_APP_LANGUAGE;
        String value = "";
        if (parametersSuite != null) {
            value = parametersSuite.get(key);
        }

        if (Strings.isNullOrEmpty(value)) {
            return profileProperties.getProperty(Constants.MOBILE_APP_LANGUAGE);
        } else {
            return value;
        }
    }

    private void setWebsiteLanguage() {
        website_language = getWebsiteLanguage();
    }

    protected String getWebsiteLanguage() {
        String key = Constants.WEBSITE_LANGUAGE;
        String value = "";
        if (parametersSuite != null) {
            value = parametersSuite.get(key);
        }

        if (Strings.isNullOrEmpty(value)) {
            return profileProperties.getProperty(Constants.WEBSITE_LANGUAGE);
        } else {
            return value;
        }
    }


    public void initWebsiteTranslation(String websiteSourcePath){
        setWebsiteLanguage();
        this.websiteTranslationsFilePath = websiteSourcePath;
        this.translationsString = LanguageHelper.getTranslationsAsString(websiteSourcePath, this.website_language);
        this.translationsMap = LanguageHelper.getTranslationsAsMap(websiteSourcePath, this.website_language);
        logger.info("[Base] Language set to: {}", this.website_language);
    }

    public Map<String, String> getTranslationsString(){
        return this.translationsString;
    }

    public String getTranslationStringBy(String key){
        return  getTranslationStringBy(key, this.website_language);
    }

    public String getTranslationStringBy(String key, String language){
        return  LanguageHelper.getTranslationStringValue(websiteTranslationsFilePath, language, key);
    }

    public Map<String, Object> getTranslationsMap(){
        return translationsMap;
    }

    public Object getTranslationObjectBy(String key, String language){
        return  LanguageHelper.getTranslationsAsMap(websiteTranslationsFilePath, language).get(key);
    }

    protected boolean isAPITest() {
        return Boolean.parseBoolean(getIsAPITest());
    }

    protected String getIsAPITest() {
        return isAPITestString;
    }

    protected void setIsAPITest(String isAPITest) {
        this.isAPITestString = isAPITest;
    }

    protected void getIsAPITestFromProperty() {
        String value = System.getProperty(Constants.IS_API_TEST);
        if (Strings.isNullOrEmpty(value) && parametersTest != null) {
            value = parametersTest.get(Constants.IS_API_TEST);
        }
        if (Strings.isNullOrEmpty(value)) {
            value =  profileProperties.getProperty(Constants.IS_API_TEST);
        }
        setIsAPITest(value);
    }

    protected String getConfigFromProperty(String key) {
        String value = System.getProperty(key);
        if (Strings.isNullOrEmpty(value)) {
            value =  profileProperties.getProperty(key);
        }
        return value;
    }

    @BeforeMethod
    public void beforeTest(ITestContext context, ITestResult result) {
    }

    /**
     * Builds this test's parameters: values from the {@code <test>}/{@code <suite>} XML win, and any key they
     * leave empty is filled from the run-wide defaults (default.properties, environment, -D options).
     */
    protected void loadTestParameters(ITestContext context) {
        Map<String, String> fromXml = context.getCurrentXmlTest().getAllParameters();
        for (String key : ParameterHelper.getParameterNames()) {
            if (Strings.isNullOrEmpty(fromXml.get(key))) {
                fromXml.put(key, ParameterHelper.getParameterDefaultValue(key));
            }
        }
        parametersTest = fromXml;
        this.runType = parametersTest.get(Constants.MOBILE_PARAMETER);
        appiumServerName = AppiumServer.getServerUrl();
    }

    /** Puts {@code fallback} under {@code key} when the test has no value for it. */
    private void defaultParameter(String key, String fallback) {
        parametersTest.merge(key, fallback, (current, unused) -> Strings.isNullOrEmpty(current) ? fallback : current);
    }

    protected void setTestBrowser() {
        defaultParameter(Constants.BROWSER_NAME_PARAMETER, Constants.DEFAULT_BROWSER);
    }

    protected void setSeleniumServer() {
        defaultParameter(Constants.SELENIUM_SERVER_PARAMETER, Constants.DEFAULT_SELENIUM_SERVER);
    }

    protected void setMobileParameter() {
        defaultParameter(Constants.MOBILE_PARAMETER, Constants.DEFAULT_MOBILE_BROWSER);
    }

    /**
     * Creates (when null) and initialises every page-object field of this test class and its superclasses,
     * so tests can simply declare {@code private final LoginPage loginPage = new LoginPage();}.
     */
    protected void initPages() {
        initPagesOfType(BasePage.class, page -> page.init(remoteWebDriver));
    }

    /**
     * Finds every field of type {@code pageType} on this test class and its superclasses, creates the page when
     * the field is null, and passes it to {@code init}. Lets tests simply declare
     * {@code private final LoginPage loginPage = new LoginPage();}.
     */
    @SuppressWarnings("java:S3011") // reflective access is the point of this method
    protected <P> void initPagesOfType(Class<P> pageType, Consumer<? super P> init) {
        for (Class<?> type = getClass(); type != null && type != Object.class; type = type.getSuperclass()) {
            Arrays.stream(type.getDeclaredFields())
                    .filter(field -> pageType.isAssignableFrom(field.getType()))
                    .map(field -> pageType.cast(pageIn(field)))
                    .forEach(init);
        }
    }

    private Object pageIn(Field field) {
        try {
            field.setAccessible(true);
            Object page = field.get(this);
            if (page == null) {
                page = field.getType().getDeclaredConstructor().newInstance();
                field.set(this, page);
            }
            return page;
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Cannot create page object field " + field.getName()
                    + "; page objects need a public no-argument constructor", e);
        }
    }

    public String profile(String key) {
        return profileProperties.getProperty(key);
    }

    public boolean isProductionEnv() {
        return profile("ENV").equals("Production");
    }

    public boolean isStagingEnv() {
        return profile("ENV").equals("Staging");
    }

    @AfterMethod
    public synchronized void afterMethod(ITestResult result) {
        try {
            if (!isAPITest()) {
                remoteWebDriver.quit();
            }
        } catch (WebDriverException ignored) {
            logger.error("Connection refused!");
        }
        remoteWebDriver = null;

        generateReportAndSaveLaunchURL();
    }

    private String getReportPortalLaunchURL() {
        Launch launch = Launch.currentLaunch();
        if (launch != null && launch != Launch.NOOP_LAUNCH) {
            ListenerParameters parameters = launch.getParameters();
            String launchUuid = launch.getLaunch().blockingGet();
            String baseUrl = parameters.getBaseUrl().replaceAll("/$", "");
            String projectName = parameters.getProjectName();

            String launchURL =  baseUrl + "/ui/#" + projectName + "/launches/all/" + launchUuid;
            logger.info("Launch URL: {}", launchURL);
            return launchURL;
        } else {
            logger.info("Cannot get ReportPortal launch URL");
            return "";
        }
    }

    public void generateReportAndSaveLaunchURL() {
        String rpLaunchURL = getReportPortalLaunchURL();

        String reportFile = FileUtils.combinePaths(System.getProperty("user.dir"), "report.txt");
        logger.info("File path is: " + reportFile);
        FileUtils.writeText(reportFile, rpLaunchURL, false);
    }

    public void takeScreenShot(String methodName) {
        TestHelper.takeScreenShot(methodName, remoteWebDriver);
    }

    public void loadUrl(String url) {
        logger.info("Go to url " + profile(url));
        remoteWebDriver.get(profile(url));
    }

    public void navigateToUrl(String url) {
        remoteWebDriver.navigate().to(url);
    }

    protected boolean isSuiteRunOnMobile(ITestContext context) {
        int numberOfDesktopTC = 0;
        int numberOfMobileTC = 0;
        List<XmlClass> classList = context.getCurrentXmlTest().getXmlClasses();

        for (XmlClass xmlClass : classList) {
            String classSimpleName = xmlClass.getSupportClass().getSuperclass().getSimpleName();
            if (classSimpleName.equals(("BaseTest"))) {
                numberOfDesktopTC++;
            } else {
                numberOfMobileTC++;
            }
        }
        return isAllTestCasesForMobile(numberOfDesktopTC, numberOfMobileTC);
    }

    private boolean isAllTestCasesForMobile(int numberOfDesktopTC, int numberOfMobileTC) {
        boolean result = false;
        if (numberOfDesktopTC > 0 && numberOfMobileTC > 0) {
            logger.fail("Error: The test suite has some desktop test cases and some mobile test cases! Please fix it.");
        } else if (numberOfDesktopTC > 0 && numberOfMobileTC == 0) {
            logger.info("This suite for desktop");
        } else if (numberOfDesktopTC == 0 && numberOfMobileTC > 0) {
            logger.info("This suite for mobile");
            result = true;
        } else {
            logger.fail("Error: Something wrong in test suite. Please double check!");
        }
        return result;
    }

    public RemoteWebDriver getRemoteWebDriver() {
        if (remoteWebDriver == null) {
            logger.info("The remoteWebDriver is not instantiated yet");
        }
        return remoteWebDriver;
    }

    public void fullScreenMode() {
        logger.info("Full screen mode");
        remoteWebDriver.manage().window().fullscreen();
    }

    public void changeProfile(String profile) {
        String fileName = profile.toLowerCase();
        fileName = fileName.endsWith(".properties") ? fileName : fileName + ".properties";
        String current = profileProperties.getProperty(Constants.EXECUTION_PROFILE, "");
        if (!current.equalsIgnoreCase(fileName)) {
            loadProfileFile(fileName);
            profileProperties.setProperty(Constants.EXECUTION_PROFILE, fileName);
        }
    }

    /**
     * Navigates to the URL based on the environment.
     *
     * @param urlProd    The URL for the production environment.
     * @param urlStaging The URL for the staging environment.
     * @param profile    The environment profile.
     */
    public void navigateToUrlByEnv(String urlProd, String urlStaging, String profile) {
        // Determine the appropriate URL based on the environment
        String getUrl = isProductionEnv() ? urlProd : urlStaging;

        // Construct the final URL by appending the profile to the base URL
        String url = profile + getUrl;

        // Navigate to the URL
        navigateToUrl(url);
    }

    /**
     * Sets the value of a field using the provided setter if the value is not null or empty.
     *
     * @param setter The setter method to set the field value.
     * @param value  The value to be set.
     */
    public void setSetterValueField(Consumer<String> setter, String value) {
        if (value != null && !value.isEmpty()) {
            setter.accept(value);
        } else {
            logger.info("No value provided.");
        }
    }

    public Properties loadStringsFile(String filePath) {
        Properties properties = new Properties();
        JSONObject jsonObject = FileUtils.readJsonFile(filePath);

        for (Object keyStr : jsonObject.keySet()) {
            properties.put(keyStr, jsonObject.get(keyStr));
        }

        return properties;
    }
}

