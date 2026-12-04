package com.example.automation.core.page;

import com.example.automation.core.common.CommonActions;
import com.example.automation.core.helper.Constants;
import io.appium.java_client.AppiumDriver;
import io.appium.java_client.remote.SupportsContextSwitching;
import org.apache.commons.lang3.exception.ExceptionUtils;
import org.openqa.selenium.NoSuchElementException;
import org.openqa.selenium.*;
import org.openqa.selenium.interactions.PointerInput;
import org.openqa.selenium.interactions.Sequence;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;

import java.time.Duration;
import java.util.*;

public class MobileBasePage extends AbstractBasePage {

    private static final String WEBVIEW = "WEBVIEW";
    private static final String SAFARI_CLOSE_ALL_TABS_BUTTON_XPATH = "(//XCUIElementTypeButton[contains(@name,'Close All')] " +
            "| //XCUIElementTypeButton[contains(@name,'Close Both')] " +
            "| //XCUIElementTypeButton[contains(@name,'Close This')])";
    private static final String BTN_SAVE_CARD_NO_THANKS_CHROME_ID = "com.android.chrome:id/autofill_save_card_cancel_button";
    private final String unsupportedText = " is unsupported";
    protected AppiumDriver appiumDriver;
    @FindBy(xpath = "//XCUIElementTypeButton[@name='TabOverviewButton']")
    private WebElement btnTabSafari;
    @FindBy(xpath = "(//XCUIElementTypeButton[contains(@name,'Close All')] " +
            "| //XCUIElementTypeButton[contains(@name,'Close Both')] " +
            "| //XCUIElementTypeButton[contains(@name,'Close This')])")
    private WebElement btnCloseAllTabsSafari;
    @FindBy(xpath = "//XCUIElementTypeButton[contains(@name,'Close')]")
    private WebElement btnConfirmCloseTabsSafari;
    @FindBy(xpath = "//XCUIElementTypeButton[contains(@name,'New Private')]")
    private WebElement btnNewPrivateTabSafari;

    @FindBy(id = BTN_SAVE_CARD_NO_THANKS_CHROME_ID)
    private WebElement btnSaveCardNoThanksChrome;
    @FindBy(id = "com.android.chrome:id/menu_button")
    private WebElement btnMoreOptionsChrome;
    @FindBy(xpath = "//android.widget.TextView[@text='History']")
    private WebElement btnHistoryChrome;
    @FindBy(id = "com.android.chrome:id/clear_browsing_data_button")
    private WebElement btnClearBrowsingDataChrome;
    @FindBy(xpath = "//android.widget.Button[@text='Clear data']")
    private WebElement btnClearDataChrome;
    @FindBy(id = "com.android.chrome:id/close_menu_id")
    private WebElement btnCloseChrome;

    private static boolean isWebContext(String context) {
        return context.startsWith(WEBVIEW) || context.equals("CHROMIUM");
    }

    public static void switchToLastContextWeb(AppiumDriver driver) {
        SupportsContextSwitching contextSwitching = (SupportsContextSwitching) driver;
        Set<String> allContext = contextSwitching.getContextHandles();
        ArrayList<String> contexts = new ArrayList<>(allContext);
        logger.info("@@@ contexts " + contexts);

        if (isWebContext(contexts.get(contexts.size() - 1))) {
            logger.info("@@@ switch to context " + contexts.get(contexts.size() - 1));
            contextSwitching.context(contexts.get(contexts.size() - 1));
        } else {
            throw new java.util.NoSuchElementException("No WEBVIEW context to switch to");
        }
    }

    public static void changeDriverContextToWeb(AppiumDriver driver) {
        SupportsContextSwitching contextSwitching = (SupportsContextSwitching) driver;
        Set<String> allContext = contextSwitching.getContextHandles();
        for (String context : allContext) {
            if (isWebContext(context))
                contextSwitching.context(context);
        }
    }

    public void init(AppiumDriver driver) {
        logger.info("Initializing Page: {}", this.getClass().getName());
        this.appiumDriver = driver;
        super.driver = driver;
        initElements(driver);
        contextSwitching = (SupportsContextSwitching) driver;
    }

    public void initElements(AppiumDriver driver) {
        PageFactory.initElements(driver, this);
    }

    public void openBrowser(String webUrl) {
        appiumDriver.navigate().to(webUrl);
        this.waitForPageLoaded();
    }

    public boolean isElementVisible(WebElement element, int timeout) {
        try {
            waitForElementVisible(element, timeout);
            return true;
        } catch (NoSuchElementException | TimeoutException e) {
            return false;
        }
    }

    public boolean isElementVisible(WebElement element) {
        return isElementVisible(element, DEFAULT_TIMEOUT);
    }

    public boolean waitForTextToBePresentInElementValue(WebElement element, String text) {
        WebDriverWait wait = new WebDriverWait(appiumDriver, Duration.ofSeconds(DEFAULT_TIMEOUT));
        return wait.until(ExpectedConditions.textToBePresentInElement(element, text));
    }

    public void acceptAlert() {
        Alert alert = appiumDriver.switchTo().alert();
        alert.accept();
    }

    public void dimissAlert() {
        Alert alert = appiumDriver.switchTo().alert();
        alert.dismiss();
    }

    public void nativeWebTapOnElement(WebElement element) {
        tapOnElement(element);
    }

    public void verifyElementNotClickable(WebElement element, int timeout) {
        Assert.assertFalse(isElementClickable(element, timeout));
    }

    public void verifyElementVisible(WebElement element, String message, int timeout) {
        Assert.assertTrue(isElementVisible(element, timeout), message);
    }

    public void verifyElementVisible(WebElement element, String message) {
        verifyElementVisible(element, message, DEFAULT_TIMEOUT);
    }

    public void verifyElementNotClickable(WebElement element) {
        Assert.assertFalse(isElementClickable(element, DEFAULT_TIMEOUT));
    }

    public boolean isElementClickable(WebElement element, int timeout) {
        try {
            waitForElementClickable(element, timeout);
            return true;
        } catch (NoSuchElementException | TimeoutException e) {
            return false;
        }
    }

    @Override
    public boolean isElementClickable(WebElement element) {
        return isElementClickable(element, DEFAULT_TIMEOUT);
    }

    @Override
    public boolean isElementPresent(By element) {
        try {
            CommonActions.holdOn(Constants.TIMEOUT_3S);
            appiumDriver.findElement(element);
            return true;
        } catch (NoSuchElementException e) {
            return false;
        }
    }

    public boolean isIOS() {
        return Constants.getInstance().getRunType().contains("safari");
    }

    public void changeDriverContextToNative(AppiumDriver appiumDriver) {
        SupportsContextSwitching contextSwitching = (SupportsContextSwitching) appiumDriver;
        Set<String> allContext = contextSwitching.getContextHandles();
        for (String context : allContext) {
            if (context.contains("NATIVE"))
                contextSwitching.context(context);
        }
    }

    public void acceptSafariAlert(int timeout) {
        changeDriverContextToNative(appiumDriver);
        String platformName = this.getPlatformName();
        try {
            if (platformName.equalsIgnoreCase(Constants.IOS)) {
                appiumDriver.findElement(By.name("Allow")).click();
            } else if (platformName.equalsIgnoreCase(Constants.ANDROID)) {
                appiumDriver.findElement(By.id("android:id/button1")).click();
            } else {
                logger.info("acceptSafariAlert - Only support IOS and Android");
            }
        } catch (NoSuchElementException e) {
            logger.info("Alert is not displayed!");
        }
        CommonActions.holdOn(timeout);
        switchToLastContextWeb(appiumDriver);
    }

    public void acceptSafariAlert() {
        acceptSafariAlert(Constants.TIMEOUT_5S);
    }

    public void switchToLastWindowByTitle(String windowTilte) {
        Set<String> tabs = appiumDriver.getWindowHandles();
        for (String tab : tabs) {
            appiumDriver.switchTo().window(tab);
            logger.info("Switching to windows title: " + appiumDriver.getTitle());
            if (appiumDriver.getTitle().contains(windowTilte)) {
                break;
            }
            appiumDriver.close();
        }
    }

    @Override
    public boolean isVisible(WebElement element) {
        CommonActions.holdOn(Constants.TIMEOUT_3S);
        try {
            return element.isDisplayed();
        } catch (NoSuchElementException e) {
            logger.info(ExceptionUtils.getStackTrace(e));
            return false;
        }
    }

    @Override
    public boolean isVisible(WebElement element, int timeout) {
        try {
            waitForElementVisible(element, timeout);
            return true;
        } catch (NoSuchElementException | TimeoutException e) {
            return false;
        }
    }

    public void switchToWindowByTitle(String windowTitle) {
        Set<String> contextNames = appiumDriver.getWindowHandles();
        for (String name : contextNames) {
            appiumDriver.switchTo().window(name);
            logger.info(appiumDriver.getCurrentUrl());
            if (appiumDriver.getTitle().contains(windowTitle)) {
                break;
            }
        }
    }

    public void acceptAlertAndSwitchToNewTab(int currentWindowIndex) {
        String platformName = this.getPlatformName();
        if (platformName.equalsIgnoreCase(Constants.IOS)) {
            acceptSafariAlert();
        } else if (platformName.equalsIgnoreCase(Constants.ANDROID)) {
            waitNumberOfWindow(currentWindowIndex + 1);
            switchToWindowByIndex(currentWindowIndex + 1);
        } else {
            logger.info("acceptAlertAndSwitchToNewTab - Only support iOS and Android. "
                    + platformName + unsupportedText);
        }
    }

    public void acceptAlertAndSwitchToNewTab() {
        acceptAlertAndSwitchToNewTab(0);
    }

    public void scrollDownToBottom() {
        JavascriptExecutor js = appiumDriver;
        js.executeScript("window.scrollTo(0, document.body.scrollHeight)");
    }

    @Override
    public void closeCurrentTab() {
        int currentWindowIndex = getCurrentWindowIndex();
        try {
            appiumDriver.close();
        } catch (ClassCastException ignored) {
            logger.error("Exception from RemoteWebDriver");
        }
        CommonActions.holdOn(Constants.TIMEOUT_3S);
        switchToWindowByIndex(currentWindowIndex - 1);
    }

    public void closeAllTabsSafari() {
        changeDriverContextToNative(appiumDriver);
        tapAndHoldOnElement(btnTabSafari);
        List<WebElement> elements = appiumDriver.findElements(By.xpath(SAFARI_CLOSE_ALL_TABS_BUTTON_XPATH));
        btnCloseAllTabsSafari.click();
        if (elements.size() > 1) {
            btnConfirmCloseTabsSafari.click();
        }
    }

    public void switchToPrivateModeOnIos() {
        logger.info("SWITCHING TO PRIVATE");
        changeDriverContextToNative(appiumDriver);
        if (isElementPresent(By.xpath("//XCUIElementTypeOther[contains(@name, 'IsPrivate=true')]"), Constants.TIMEOUT_5S)) {
            logger.info("PRIVATE MODE IS DEFAULT");
        } else {
            logger.info("SWITCHING TO PRIVATE MODE");
            tapAndHoldOnElement(btnTabSafari);
            btnNewPrivateTabSafari.click();
        }
    }

    public void clearBrowsingDataOnAndroid() {
        try {
            logger.info("CLEARING BROWSING DATA");
            changeDriverContextToNative(appiumDriver);
            if (isElementPresent(By.id(BTN_SAVE_CARD_NO_THANKS_CHROME_ID), Constants.TIMEOUT_5S)) {
                btnSaveCardNoThanksChrome.click();
            }
            btnMoreOptionsChrome.click();
            btnHistoryChrome.click();
            btnClearBrowsingDataChrome.click();
            btnClearDataChrome.click();
            btnCloseChrome.click();
        } catch (Exception exception) {
            logger.info("CLEARING BROWSING DATA EXCEPTION {}", exception.toString());
        }
    }

    public void tapAndHoldOnPoint(Point point) {
        PointerInput finger = new PointerInput(PointerInput.Kind.TOUCH, "finger");
        Sequence actions = new Sequence(finger, 1);
        actions.addAction(finger.createPointerMove(Duration.ZERO, PointerInput.Origin.viewport(), point.x, point.y));
        actions.addAction(finger.createPointerDown(PointerInput.MouseButton.LEFT.asArg()));
        actions.addAction(finger.createPointerMove(Duration.ofSeconds(Constants.TIMEOUT_3S), PointerInput.Origin.viewport(), point.x, point.y));
        actions.addAction(finger.createPointerUp(PointerInput.MouseButton.LEFT.asArg()));
        appiumDriver.perform(Collections.singletonList(actions));
    }

    public void tapAndHoldOnElement(WebElement element) {
        Rectangle rec = element.getRect();
        int centerX = rec.getX() + (rec.getWidth() / 2);
        int centerY = rec.getY() + (rec.getHeight() / 2);
        Point elementLocation = new Point(centerX, centerY);
        tapAndHoldOnPoint(elementLocation);
    }

    public void closeCurrentTabAndSwitchToLastContextWeb() {
        closeCurrentTab();
        switchToLastContextWeb(appiumDriver);
        CommonActions.holdOn(Constants.TIMEOUT_3S);
    }

    @Override
    public void openUrlInNewTab(String url) {
        CommonActions.holdOn(Constants.TIMEOUT_10S);
        try {
            appiumDriver.executeScript("window.open();");
        } catch (Exception e) {
            logger.info("Could not open the new tab");
        }
        acceptSafariAlert();
        waitForPageLoaded();
        switchToWindowTitle("");
        appiumDriver.navigate().to(url);
    }

    public void tapOnElement(WebElement element) {
        Point target = getCenter(element);
        PointerInput finger = new PointerInput(PointerInput.Kind.TOUCH, "finger");
        Sequence actions = new Sequence(finger, 1);

        actions.addAction(finger.createPointerMove(Duration.ofMillis(0), PointerInput.Origin.viewport(), target.x, target.y));
        actions.addAction(finger.createPointerDown(PointerInput.MouseButton.LEFT.asArg()));
        actions.addAction(finger.createPointerMove(Duration.ofMillis(100), PointerInput.Origin.viewport(), target.x, target.y));
        actions.addAction(finger.createPointerUp(PointerInput.MouseButton.LEFT.asArg()));
        driver.perform(Collections.singletonList(actions));
    }

    public void switchToWindowByIndex(int index) {
        String platformName = this.getPlatformName();
        if (platformName.equalsIgnoreCase(Constants.IOS)) {
            Set<String> allContext = contextSwitching.getContextHandles();
            ArrayList<String> contexts = new ArrayList<>(allContext);
            contextSwitching.context(contexts.get(index - 1));

        } else if (platformName.equalsIgnoreCase(Constants.ANDROID)) {
            Set<String> contextNames = appiumDriver.getWindowHandles();
            List<String> list = new ArrayList<>(contextNames);
            appiumDriver.switchTo().window(list.get(index - 1));
        } else {
            logger.info("Only support iOS and Android. " + this.getPlatformName() + unsupportedText);
        }
    }

    public boolean waitForUrlContain(String text, int timeout) {
        WebDriverWait wait = new WebDriverWait(appiumDriver, Duration.ofSeconds(timeout));
        return wait.until(ExpectedConditions.urlContains(text));
    }

    public boolean waitForUrlContain(String text) {
        WebDriverWait wait = new WebDriverWait(appiumDriver, Duration.ofSeconds(DEFAULT_TIMEOUT));
        return wait.until(ExpectedConditions.urlContains(text));
    }

    public void tapOnNativeAppByCoordinate(final double x, final double y) {
        JavascriptExecutor executor = appiumDriver;
        HashMap<String, Double> content = new HashMap<>();
        content.put("tapCount", (double) 1);
        content.put("touchCount", (double) 1);
        content.put("duration", 0.5);
        content.put("x", x);
        content.put("y", y);

        executor.executeScript("mobile: tap", content);
    }

    public Map<String, Double> getWebElementCoordinateOnNative(double coordinateX, double coordinateY) {
        JavascriptExecutor js = appiumDriver;
        long webviewWidth = ((long) js.executeScript("return window.innerWidth || document.body.clientWidth"));
        long webviewHeight = ((long) js.executeScript("return window.innerHeight || document.body.clientHeight"));

        changeDriverContextToNative(appiumDriver);
        double deviceScreenWidth = appiumDriver.manage().window().getSize().getWidth();
        double deviceScreenHeight = appiumDriver.manage().window().getSize().getHeight();

        double serviceUrlBar = 0;
        String deviceName = getDeviceName();
        if (deviceName.contains(Constants.IPAD)) {
            logger.info("tapOnWebViewByCoordinate - Go to Ipad device");
            serviceUrlBar = (deviceScreenHeight - webviewHeight);
        } else if (deviceName.contains(Constants.IPHONE)) {
            logger.info("tapOnWebViewByCoordinate - Go to iPhone device");
            serviceUrlBar = (deviceScreenHeight - webviewHeight) / 2 + 5;
        } else {
            logger.info(String.format("Not support %s", deviceName));
        }

        double ratioWidth = deviceScreenWidth / webviewWidth;
        double ratioHeight = (double) webviewHeight / webviewHeight;

        double elementCenterActualY = (coordinateY * ratioHeight) + serviceUrlBar;
        double elementCenterActualX = coordinateX * ratioWidth;
        HashMap<String, Double> tapObject = new HashMap<>();
        tapObject.put("x", elementCenterActualX);
        tapObject.put("y", elementCenterActualY);
        return tapObject;
    }

    public String getDeviceName() {
        return appiumDriver.getCapabilities().getCapability("deviceName").toString();
    }

    @Override
    public int getCurrentWindowIndex() {
        int index = 0;
        String currentContextHandle = null;
        Set<String> allContext = new HashSet<>();

        String platformName = this.getPlatformName();
        if (platformName.equalsIgnoreCase(Constants.IOS)) {
            currentContextHandle = contextSwitching.getContext();
            allContext = contextSwitching.getContextHandles();
        } else if (platformName.equalsIgnoreCase(Constants.ANDROID)) {
            currentContextHandle = appiumDriver.getWindowHandle();
            allContext = appiumDriver.getWindowHandles();
        } else {
            logger.info("getCurrentWindowIndex - Only support iOS and Android. "
                    + platformName + unsupportedText);
        }

        for (String winHandle : allContext) {
            index = index + 1;
            if (winHandle.equalsIgnoreCase(currentContextHandle))
                return index;
        }
        return -1;
    }

    @Override
    public void switchToNextWindow() {
        int currentWindowIndex = getCurrentWindowIndex();
        switchToWindowByIndex(currentWindowIndex + 1);
    }

    public WebElement getWebElementVisible(List<String> elementXpathList) {
        for (String element : elementXpathList) {
            waitForElementPresent(By.xpath(element));
            WebElement webElement = appiumDriver.findElement(By.xpath(element));
            if (webElement.isDisplayed()) {
                return webElement;
            }
        }
        return null;
    }

    @Override
    public void sendKeysOnVisibleElement(WebElement webElement, String keys) {
        waitForElementNotStale(webElement, Constants.TIMEOUT_3S);
        waitForElementVisible(webElement, DEFAULT_TIMEOUT).sendKeys(keys);
    }

    public String getPlatformName() {
        return appiumDriver.getCapabilities().getCapability("platformName").toString();
    }

    public Point getCenter(WebElement element) {
        Point location = element.getLocation();
        Dimension size = element.getSize();
        return new Point(location.x + size.getWidth() / 2, location.y + size.getHeight() / 2);
    }
}