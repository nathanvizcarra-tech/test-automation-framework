package com.example.automation.core.page;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableMap;
import com.example.automation.core.common.CommonActions;
import com.example.automation.core.helper.Constants;
import com.example.automation.core.helper.LogHelper;
import com.example.automation.core.helper.StringUtils;
import io.appium.java_client.*;
import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.android.connection.ConnectionState;
import io.appium.java_client.android.connection.ConnectionStateBuilder;
import io.appium.java_client.android.nativekey.AndroidKey;
import io.appium.java_client.android.nativekey.KeyEvent;
import org.openqa.selenium.support.ui.ExpectedCondition;
import io.appium.java_client.pagefactory.AppiumFieldDecorator;
import io.appium.java_client.remote.SupportsContextSwitching;
import org.openqa.selenium.Dimension;
import org.openqa.selenium.NoSuchElementException;
import org.openqa.selenium.*;
import org.openqa.selenium.Point;
import org.openqa.selenium.Rectangle;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.interactions.PointerInput;
import org.openqa.selenium.interactions.Sequence;
import org.openqa.selenium.remote.RemoteWebElement;
import org.openqa.selenium.support.PageFactory;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.asserts.SoftAssert;

import java.time.Duration;
import java.util.*;
import java.util.List;
import java.util.stream.Collectors;

public class NativeBasePage {
    public static final int DEFAULT_TIMEOUT = 60;
    protected static final LogHelper logger = LogHelper.getInstance();
    protected AppiumDriver driver;
    protected String platformName;
    protected InteractsWithApps interactsWithApps;
    protected SupportsContextSwitching contextSwitching;

    private static final String DIRECTION = "direction";
    private static final String ELEMENT = "element";
    private static final String WEBVIEW = "WEBVIEW";
    private static final String NATIVE_APP = "NATIVE_APP";
    private static final String IOS_LOADING_ICON = "//XCUIElementTypeOther[@name=\"SVProgressHUD\"]";
    private static final String MOBILE_SWIPE = "mobile: swipe";
    public static final String IOS_TEXT_ATTRIBUTE = "label";
    public static final String ANDROID_TEXT_ATTRIBUTE = "text";
    public static final String IOS_FMT_CONTAINS_TEXT = "//XCUIElementTypeStaticText[contains(@%s,\"%s\")]";
    public static final String ANDROID_FMT_TEXT = "//android.widget.TextView[@%s=\"%s\"]";
    public static final String ANDROID_FMT_CONTAINS_TEXT = "//*[contains(normalize-space(@text), \"%s\")]";
    private  static final int DEFAULT_DURATION = 500;
    private static final String DEFAULT_POINTER_INPUT = "finger";
    private static final String TRANS_KEY = "{trans_key:%s}";
    private static final int MAX_RETRY_SWIPE = 25;


    public enum DIRECTIONS {
        UP, DOWN, LEFT, RIGHT
    }

    public enum ETYPE {
        BUTTON, STEXT
    }

    public enum ATTRIBUTE {
        NAME, VALUE, TEXT
    }

    public void init(AppiumDriver driver) {
        logger.info("Initializing Page: {}", this.getClass().getName());
        this.driver = driver;
        initElements(driver);
        platformName = getPlatformName();
        contextSwitching = (SupportsContextSwitching) driver;
        interactsWithApps = (InteractsWithApps) driver;
    }

    public String getPlatformName() {
        return driver.getCapabilities().getCapability("platformName").toString();
    }

    public void initElements(AppiumDriver driver) {
        PageFactory.initElements(new AppiumFieldDecorator(driver), this);
    }

    public void tapOutsideElementWithCoordinate(WebElement e) {
        waitForElementVisible(e);
        Point location = e.getLocation();
        int x = location.getX() - 10;
        int y = location.getY() - 10;

        logger.info("Tap on {}, {}", x, y);
        PointerInput finger = new PointerInput(PointerInput.Kind.TOUCH, DEFAULT_POINTER_INPUT);
        Sequence tap = new Sequence(finger, 1);
        tap.addAction(finger.createPointerMove(Duration.ZERO, PointerInput.Origin.viewport(), x, y));
        tap.addAction(finger.createPointerDown(0));
        tap.addAction(finger.createPointerUp(0));
        driver.perform(Collections.singletonList(tap));
    }

    public void waitForPageLoaded(long timeout) {
        ExpectedCondition<Boolean> expectation = waitDriver -> ((JavascriptExecutor) waitDriver).executeScript("return document.readyState").toString().equalsIgnoreCase("complete");
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(timeout));
        wait.until(expectation);
    }

    public void waitForLoadingIconDisappears() {
        logger.info("Wait until loading icon disappears");
        if (!isiOS()) {
            //Do nothing
            return;
        }
        waitForElementIsNotPresent(IOS_LOADING_ICON);
    }

    public void waitForPageLoaded() {
        waitForPageLoaded(DEFAULT_TIMEOUT);
    }

    public WebElement waitForElementPresent(By locator, int timeout) {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(timeout));
        return (WebElement) wait.until(ExpectedConditions.presenceOfElementLocated(locator));
    }

    public WebElement waitForElementPresent(String xpath, int timeout) {
        return waitForElementPresent(By.xpath(xpath), timeout);
    }

    public WebElement waitForElementPresent(String xpath) {
        return waitForElementPresent(xpath, DEFAULT_TIMEOUT);
    }

    // Wait for element present and dont throw exception if the element is not resent
    public void waitForElementPresent(String xpath, boolean isThrowException) {

        if (isThrowException) {
            waitForElementPresent(xpath);
        } else {
            try {
                waitForElementPresent(xpath, DEFAULT_TIMEOUT);
            } catch (TimeoutException e) {
                // Caller asked not to fail when the element does not appear.
            }
        }

    }

    public WebElement waitForElementPresent(By locator) {
        return waitForElementPresent(locator, DEFAULT_TIMEOUT);
    }

    public List<WebElement> waitForElementsPresent(By locator, int timeout) {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(timeout));
        return wait.until(ExpectedConditions.presenceOfAllElementsLocatedBy(locator))
                .stream()
                .map(WebElement.class::cast)
                .collect(Collectors.toList());
    }

    public List<WebElement> waitForElementsPresent(String xpath) {
        return waitForElementsPresent(By.xpath(xpath), DEFAULT_TIMEOUT);
    }

    public void waitForElementIsNotPresent(By locator, int timeout) {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(timeout));
        ExpectedCondition<Boolean> notPresent = driverWait -> driverWait.findElements(locator).size() == 0;
        wait.until(notPresent);
    }

    public void waitForElementIsNotPresent(String xpath) {
        waitForElementIsNotPresent(By.xpath(xpath), DEFAULT_TIMEOUT);
    }

    /***
     * Wait function use input timeout
     * @param WebElement, WebElement
     * @param timeout, time out
     * @return WebElement
     */
    public WebElement waitForElementVisible(WebElement WebElement, int timeout) {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(timeout));
        return (WebElement) wait.until(ExpectedConditions.visibilityOf(WebElement));
    }

    public WebElement waitForElementVisible(WebElement WebElement) {
        return waitForElementVisible(WebElement, DEFAULT_TIMEOUT);
    }

    public WebElement waitForElementVisible(By locator, int timeout) {
        WebElement element = waitForElementPresent(locator, timeout);
        return waitForElementVisible(element, timeout);
    }

    public WebElement waitForElementVisible(By locator) {
        return waitForElementVisible(locator, DEFAULT_TIMEOUT);
    }

    public WebElement waitForElementVisible(String xpath) {
        return waitForElementVisible(By.xpath(xpath), DEFAULT_TIMEOUT);
    }

    public WebElement waitForElementVisible(String xpath, int timeout) {
        return waitForElementVisible(By.xpath(xpath), timeout);
    }

    public List<WebElement> waitForAllElementsVisible(List<WebElement> elementList, int timeout) {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(timeout));
        List<WebElement> webElementList = elementList
                .stream()
                .map(WebElement.class::cast)
                .collect(Collectors.toList());

        return wait.until(ExpectedConditions.visibilityOfAllElements(webElementList))
                .stream()
                .map(WebElement.class::cast)
                .collect(Collectors.toList());
    }

    public List<WebElement> waitForAllElementsVisible(List<WebElement> elementList) {
        return waitForAllElementsVisible(elementList, DEFAULT_TIMEOUT);
    }

    public List<WebElement> waitForNestedElementsVisible(WebElement parentElement, int timeout) {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(timeout));
        List<WebElement> toBeReturned;
        if (platformName.equalsIgnoreCase(Constants.IOS)) {
            toBeReturned = wait
                    .until(ExpectedConditions.visibilityOfNestedElementsLocatedBy(parentElement, By.xpath(".//XCUIElementTypeCell")))
                    .stream()
                    .map(WebElement.class::cast)
                    .collect(Collectors.toList());
        } else {
            toBeReturned = wait
                    .until(ExpectedConditions.visibilityOfNestedElementsLocatedBy(parentElement, By.xpath(".//android.view.ViewGroup")))
                    .stream()
                    .map(WebElement.class::cast)
                    .collect(Collectors.toList());
        }
        return toBeReturned;
    }

    public List<WebElement> waitForNestedElementsVisible(WebElement parentElement) {
        return waitForNestedElementsVisible(parentElement, DEFAULT_TIMEOUT);
    }

    public void waitForAllElementsPresent(List<WebElement> elements, int timeout) {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(timeout));
        ExpectedCondition<Boolean> presenceOfElements = driverWait -> {
            try {
                return elements.size() > 0;
            } catch (StaleElementReferenceException | NoSuchElementException ignored) {
                return false;
            }
        };
        wait.until(presenceOfElements);
    }

    public void waitForAllElementsPresent(List<WebElement> elements) {
        waitForAllElementsPresent(elements, DEFAULT_TIMEOUT);
    }

    public WebElement waitForElementClickable(WebElement WebElement, int timeout) {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(timeout));
        return (WebElement) wait.until(ExpectedConditions.elementToBeClickable(WebElement));
    }

    public WebElement waitForElementClickable(WebElement WebElement) {
        return waitForElementClickable(WebElement, DEFAULT_TIMEOUT);
    }

    public List<WebElement> waitForNestedElementsVisible(String xpath, int timeout) {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(timeout));
        return wait.until(ExpectedConditions.visibilityOfAllElementsLocatedBy(By.xpath(xpath)))
                .stream().map(WebElement.class::cast).collect(Collectors.toList());
    }

    public List<WebElement> waitForNestedElementsVisible(String xpath) {
        return waitForNestedElementsVisible(xpath, DEFAULT_TIMEOUT);
    }

    public void waitForAllElementsInvisible(List<WebElement> elements, int timeout) {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(timeout));
        wait.until(ExpectedConditions.invisibilityOfAllElements(
                elements.stream().map(WebElement.class::cast).collect(Collectors.toList())));
    }

    public void waitForAllElementsInvisible(List<WebElement> elements) {
        waitForAllElementsInvisible(elements, DEFAULT_TIMEOUT);
    }

    public List<WebElement> waitForNestedElementsPresent(WebElement element, By childLocator, int timeout) {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(timeout));

        ExpectedCondition<List<WebElement>> expectedCondition = driverWait -> {
            List<WebElement> allChildren = element.findElements(childLocator);
            return !allChildren.isEmpty() ? allChildren : null;
        };

        return wait.until(expectedCondition);
    }

    public List<WebElement> waitForNestedElementsPresent(WebElement element, String childXpath) {
        return waitForNestedElementsPresent(element, By.xpath(childXpath), DEFAULT_TIMEOUT);
    }

    public WebElement waitForNestedElementPresent(WebElement element, String childXpath) {
        return waitForNestedElementsPresent(element, By.xpath(childXpath), DEFAULT_TIMEOUT).get(0);
    }

    public List<WebElement> waitForNestedElementsPresent(WebElement element, By by) {
        return waitForNestedElementsPresent(element, by, DEFAULT_TIMEOUT);
    }

    public WebElement waitForElementEnabled(WebElement element, int timeout) {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(timeout));
        ExpectedCondition<WebElement> enabled = driverWait -> {
            try {
                return element.isEnabled() ? element : null;
            } catch (StaleElementReferenceException | NoSuchElementException e) {
                return null;
            }
        };
        return wait.until(enabled);
    }

    public WebElement waitForElementEnabled(WebElement element) {
        return waitForElementEnabled(element, DEFAULT_TIMEOUT);
    }

    private WebElement waitForElementContainsText(WebElement element, String text, int timeout) {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(timeout));
        ExpectedCondition<WebElement> enabled = driverWait -> {
            try {
                return element.getText().contains(text) ? element : null;
            } catch (StaleElementReferenceException | NoSuchElementException | TimeoutException e) {
                return null;
            }
        };
        return wait.until(enabled);
    }

    public WebElement waitForElementContainsText(WebElement element, String text) {
        return waitForElementContainsText(element, text, DEFAULT_TIMEOUT);
    }

    public boolean waitForElementAttributeContains(WebElement element, String attribute, String value, int timeout) {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(timeout));
        return wait.until(ExpectedConditions.attributeContains(element, attribute, value));
    }

    public boolean waitForElementAttributeContains(WebElement element, String attribute, String value) {
        return waitForElementAttributeContains(element, attribute, value, DEFAULT_TIMEOUT);
    }

    public boolean waitForElementAttributeToBe(WebElement element, String attribute, String value, int timeout) {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(timeout));
        return wait.until(ExpectedConditions.attributeToBe(element, attribute, value));
    }

    public boolean waitForElementAttributeToBe(WebElement element, String attribute, String value) {
        return waitForElementAttributeToBe(element, attribute, value, DEFAULT_TIMEOUT);
    }

    public void clickOnVisibleElement(WebElement WebElement, int timeout) {
        waitForElementVisible(WebElement, timeout).click();
    }

    public void clickOnVisibleElement(WebElement WebElement) {
        clickOnVisibleElement(WebElement, DEFAULT_TIMEOUT);
    }


    private void clickOnElement(WebElement element, int timeout) {
        waitForElementEnabled(element, timeout).click();
    }

    private void clickOnElement(String xpath, int timeout) {
        WebElement element = waitForElementPresent(xpath);
        clickOnElement(element, timeout);
    }

    public void clickOnElement(WebElement element) {
        clickOnElement(element, DEFAULT_TIMEOUT);
    }

    public void clickOnElement(String xpath) {
        clickOnElement(xpath, DEFAULT_TIMEOUT);
    }

    /***
     * Set appiumDriver to Webview context
     */
    public void setContextToWebview() {
        Set<String> contextNames = contextSwitching.getContextHandles();
        for (String contextName : contextNames) {
            if (contextName.contains(WEBVIEW) && contextName.contains(Constants.APP_WEBVIEW_CONTEXT_KEYWORD)) {
                contextSwitching.context(contextName);
                logger.info("Switched to webview: " + driver.getTitle());
                break;
            }
        }
    }

    /***
     * Wait and Switch Driver To Available WebView with timeout (s)
     */

    public void switchToAvailableWebview(int timeout) {
        int firstNumOfContext = contextSwitching.getContextHandles().size();
        int curNumOfContext = firstNumOfContext;
        for (int i = 0; (curNumOfContext == firstNumOfContext) && (i <= timeout); i++) {
            CommonActions.holdOn(1);
            curNumOfContext = contextSwitching.getContextHandles().size();
        }
        setContextToWebview();
    }

    /***
     * Set context to WEBVIEW by Title for Android.
     */

    public void switchToWebViewByTitleAnroid(String title, int timeout) {
        for (int i = 0; i <= timeout; i++) {
            getWebviewByTitleAndroid(title);
            if (contextSwitching.getContext().contains("NATIVE")) {
                CommonActions.holdOn(1);
            } else if (driver.getTitle().equals(title)) {
                logger.info("Switch to webview with title " + title);
                break;
            } else {
                logger.info("No webview with title " + title);
                CommonActions.holdOn(1);
            }
        }
    }

    public void switchToWebViewByTitleAnroid(String title) {
        switchToWebViewByTitleAnroid(title, DEFAULT_TIMEOUT);
    }


    private void getWebviewByTitleAndroid(String title) {
        Set<String> contextNames = contextSwitching.getContextHandles();
        for (String contextName : contextNames) {
            if (checkWebviewTitle(contextName, title)) {
                break;
            }
        }
    }

    private boolean checkWebviewTitle(String contextName, String title) {
        if (contextName.contains(WEBVIEW) && contextName.contains(Constants.APP_WEBVIEW_CONTEXT_KEYWORD)) {
            contextSwitching.context(contextName);
            if (driver.getTitle().equals(title)) {
                return true;
            } else {
                logger.info("No webview with title " + title + ".Continue finding...");
            }
        }
        return false;
    }

    /***
     * Switch appiumDriver to Native context
     */
    public void switchToNative() {
        logger.info("Switch to Native App");
        contextSwitching.context(NATIVE_APP);
    }

    public void acceptAlert() {
        Alert alert = driver.switchTo().alert();
        alert.accept();
    }

    public void dimissAlert() {
        Alert alert = driver.switchTo().alert();
        alert.dismiss();
    }

    public void clickOnElementByJS(WebElement element) {
        JavascriptExecutor jsExecutor = driver;
        String script = "arguments[0].click();";
        try {
            jsExecutor.executeScript(script, element);
        } catch (StaleElementReferenceException se) {
            waitForElementRefreshedAndVisible(element);
            jsExecutor.executeScript(script, element);
        } catch (WebDriverException e) {
            logger.fail(e.getMessage());
        }
    }


    public void selectOptionByLabel(WebElement element, String label) {
        Select dropdown = new Select(element);
        dropdown.selectByVisibleText(label);
    }

    public void selectOptionByValue(WebElement element, String value) {
        Select dropdown = new Select(element);
        dropdown.selectByValue(value);
    }

    public void selectOptionByIndex(WebElement element, int index) {
        Select dropdown = new Select(element);
        dropdown.selectByIndex(index - 1);
    }

    public boolean isElementEnabled(WebElement element, int timeout) {
        boolean isEnabled = false;
        try {
            waitForElementEnabled(element, timeout);
            isEnabled = true;
        } catch (TimeoutException | StaleElementReferenceException ignored) {
            //ignored
        }
        return isEnabled;
    }

    public boolean isElementEnabled(WebElement element) {
        return isElementEnabled(element, DEFAULT_TIMEOUT);
    }

    public boolean isElementVisible(WebElement element, int timeout) {
        boolean isVisible = false;
        try {
            waitForElementVisible(element, timeout);
            isVisible = true;
        } catch (TimeoutException | StaleElementReferenceException ignored) {
            //ignored
        }
        return isVisible;
    }

    public boolean isElementVisible(WebElement element) {
        return isElementVisible(element, DEFAULT_TIMEOUT);
    }

    public boolean isElementVisible(By locator, int timeout) {
        boolean isVisible = false;
        try {
            waitForElementVisible(waitForElementPresent(locator, timeout), timeout);
            isVisible = true;
        } catch (TimeoutException ignored) {
            //ignored
        }
        return isVisible;
    }

    public boolean isElementVisible(String xpath, int timeout) {
        return isElementVisible(By.xpath(xpath), timeout);
    }

    public boolean isElementInvisible(WebElement element, int timeout) {
        boolean isVisible = false;
        try {
            waitForElementInvisible(element, timeout);
            isVisible = true;
        } catch (TimeoutException ignored) {
            //ignored
        }
        return isVisible;
    }

    public boolean isElementPresent(By locator, int timeout) {
        boolean isPresent = false;
        try {
            waitForElementPresent(locator, timeout);
            isPresent = true;
        } catch (TimeoutException ignored) {
            //ignored
        }
        return isPresent;
    }

    public boolean isElementPresent(String xpath) {
        return isElementPresent(By.xpath(xpath), DEFAULT_TIMEOUT);
    }

    public boolean isElementPresent(By locator) {
        return isElementPresent(locator, DEFAULT_TIMEOUT);
    }


    public void clickUsingActions(WebElement element) {
        new Actions(driver).click(element).perform();
    }


    public void tapOnElement(WebElement element) {
        Point target = getCenterPointOfElement(element);
        tapOnPoint(target);
    }

    public void tapOnElementByActionsAndroid(WebElement element) {
        waitForElementVisible(element);
        Actions action = new Actions(driver);
        action.moveToElement(element).click();
        action.build().perform();
    }

    // Direction could be: down, up, left, right
    public void swipeOnIOS(String direction) {
        JavascriptExecutor js = driver;
        HashMap<String, String> scrollObject = new HashMap<>();
        scrollObject.put(DIRECTION, direction);
        js.executeScript(MOBILE_SWIPE, scrollObject);
    }

    // Swipe inside an element. Direction could be: down, up, left, right
    public void swipeOnIOS(WebElement element, String direction) {
        JavascriptExecutor js = driver;
        HashMap<String, String> scrollObject = new HashMap<>();
        scrollObject.put(DIRECTION, direction);
        scrollObject.put(ELEMENT, ((RemoteWebElement)element).getId());
        js.executeScript(MOBILE_SWIPE, scrollObject);
    }

    public void swipeToBottomAndroid() {
        Dimension dimension = driver.manage().window().getSize();
        int height = dimension.getHeight();
        int width = dimension.getWidth();
        int x = width / 2;

        int topY = (int) (height * 0.20);
        int bottomY = (int) (height * 0.80);

        Point start = new Point(x, bottomY);
        Point end = new Point(x, topY);

        swipe(start, end);
    }

    public void swipeToTopAndroid() {
        Dimension dimension = driver.manage().window().getSize();
        int height = dimension.getHeight();
        int width = dimension.getWidth();
        int x = width / 2;

        int topY = (int) (height * 0.20);
        int bottomY = (int) (height * 0.80);

        Point start = new Point(x, bottomY);
        Point end = new Point(x, topY);

        swipe(start, end);
    }

    public void dragAndDropElement(WebElement elementFrom, WebElement elementTo) {
        Point from = getCenterPointOfElement(elementFrom);
        Point target = getCenterPointOfElement(elementTo);
        swipe(from, target);
    }

    public void scrollDownToBottom() {
        driver.executeScript("window.scrollTo(0, document.body.scrollHeight)");
    }

    public void switchToLastWindowHandle() {
        List<String> windowHandles = new ArrayList<>(driver.getWindowHandles());
        driver.switchTo().window(windowHandles.get(windowHandles.size() - 1));
    }

    public void sendKeys(WebElement element, String keysToSend) {
        if (null != keysToSend && !keysToSend.isEmpty()) {
            try {
                waitForElementEnabled(element).clear();
            } catch (WebDriverException e) {
                logger.info("workaround with Kobiton issue");
            }
            element.sendKeys(keysToSend);
        }
        hideKeyboard();
    }

    public void sendKeysTextAreaiOS(WebElement element, String keysToSend) {
        if (null != keysToSend && !keysToSend.isEmpty()) {
            try {
                waitForElementEnabled(element);
                clearTextAreaiOS(element);
            } catch (WebDriverException e) {
                logger.info("workaround with Kobiton issue");
            }
            element.sendKeys(keysToSend);
        }
        hideKeyboard();
    }

    public void clearTextAreaiOS(WebElement element) {
        int textCount = element.getText().length();
        if (!element.getTagName().equals("XCUIElementTypeTextView")) {
            textCount = element.findElement(By.xpath(".//XCUIElementTypeTextView")).getText().length();
        }
        if (textCount > 0) {
            for (int i = 0; i < textCount; i++) {
                element.sendKeys(Keys.BACK_SPACE);
            }
        }
    }

    public void sendKeysAndroidKobiton(WebElement element, String keysToSend) {
        waitForElementEnabled(element).clear();
        element.sendKeys(keysToSend);
        pressBackKeyAndroid();
    }

    public void sendKeysNoteiOSKobiton(WebElement element, String keysToSend) {
        waitForElementEnabled(element).click();
        element.clear();
        element.sendKeys(keysToSend);
        hideKeyboardIOS();
    }

    public boolean isiOS() {
        return Objects.requireNonNull(platformName).equalsIgnoreCase(Constants.IOS);
    }

    public WebElement waitForElementRefreshedAndVisible(WebElement element, int timeout) {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(timeout));
        return (WebElement) wait.until(ExpectedConditions.refreshed(ExpectedConditions.visibilityOf(element)));
    }

    public WebElement waitForElementRefreshedAndVisible(WebElement element) {
        return waitForElementRefreshedAndVisible(element, DEFAULT_TIMEOUT);
    }

    public void waitForElementNotStale(WebElement element) {
        waitForElementNotStale(element, DEFAULT_TIMEOUT);
    }

    public void waitForElementNotStale(WebElement element, int timeOut) {
        try {
            WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(timeOut));
            wait.until(ExpectedConditions.refreshed(ExpectedConditions.stalenessOf(element)));
        } catch (TimeoutException e) {
            logger.info("No Stale element");
        }
    }

    public void waitForElementInvisible(WebElement element, int timeout) {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(timeout));

        ExpectedCondition<Boolean> invisibilityOfElement = driverWait -> {
            try {
                return !element.isDisplayed();
            } catch (StaleElementReferenceException | NoSuchElementException ignored) {
                return true;
            }
        };
        wait.until(invisibilityOfElement);
    }

    public void waitForElementInvisible(WebElement element) {
        waitForElementInvisible(element, DEFAULT_TIMEOUT);
    }

    protected WebElement findElementByAndroidUIAutomator(String query) {
        logger.info("Find element with query: {}", query);
        WebElement element = null;
        boolean foundElement = false;
        for (int i=0; i<MAX_RETRY_SWIPE; i++) {
            foundElement = isElementVisible(AppiumBy.androidUIAutomator(query), Constants.TIMEOUT_3S);
            if (foundElement) {
                element = waitForElementVisible(AppiumBy.androidUIAutomator(query), Constants.TIMEOUT_3S);
                break;
            }
        }
        if (!foundElement) {
            logger.info("Element is not found {}", query);
        }
        return element;
    }

    public WebElement scrollToText(String text, boolean isExact) {
        String query = StringUtils.scrollToVisibleText(text, isExact);
        return findElementByAndroidUIAutomator(query);
    }

    public WebElement scrollToText(String text) {
        return scrollToText(text, true);
    }

    public WebElement scrollForward() {
        String query = StringUtils.scrollForward();
        return findElementByAndroidUIAutomator(query);
    }

    public WebElement scrollToId(String id) {
        String query = StringUtils.scrollToId(id);
        return findElementByAndroidUIAutomator(query);
    }

    public WebElement scrollToId(String id, String text) {
        String query = StringUtils.scrollToIdAndText(id, text);
        return findElementByAndroidUIAutomator(query);
    }

    public WebElement scrollToIdChildText(String id, String text) {
        String query = StringUtils.scrollToIdChildText(id, text);
        return findElementByAndroidUIAutomator(query);
    }

    public WebElement scrollToIdHorizontalChildText(String id, String text) {
        String query = StringUtils.scrollToIdHorizontalChildText(id, text);
        return findElementByAndroidUIAutomator(query);
    }


    public void hideKeyboard() {
        if ((isiOS())) {
            hideKeyboardIOS();
        } else {
            hideKeyboardAndroid();
        }
    }

    public void hideKeyboardIOS() {
        if (isiOS()) {
            String xpath = "//XCUIElementTypeToolbar[@name=\"Toolbar\"]//XCUIElementTypeButton[@name=\"Done\"] | //XCUIElementTypeKeyboard//XCUIElementTypeButton[@name=\"Search\"]";
            if (isElementPresent(xpath)) {
                clickOnElement(xpath);
            }
        }
    }

    public void hideKeyboardAndroid() {
        if (!isiOS()) {
            ((HidesKeyboard)driver).hideKeyboard();
        }
    }

    private void swipeAction(WebElement element, DIRECTIONS dir, int animationTime, int waitingTimeAfterAction, double offset) {
        logger.info("Swipe: {}", dir);
        Point pStart, pEnd;
        Point pTop, pBottom, pRight, pLeft;
        Rectangle rect;

        if (null != element) {
            rect = element.getRect();
        } else {
            Dimension dims = driver.manage().window().getSize();
            rect = new Rectangle(0, 0, dims.height, dims.width);
        }

        pTop = new Point(rect.x + rect.width / 2, rect.y + (int) (offset * rect.height));
        pBottom = new Point(rect.x + rect.width / 2, rect.y + (int) ((1 - offset) * rect.height));
        pRight = new Point(rect.x + (int) ((1 - offset) * rect.width), rect.y + rect.height / 2);
        pLeft = new Point(rect.x + (int) (offset * rect.width), rect.y + rect.height / 2);
        //for iOS
        final HashMap<String, String> scrollObject = new HashMap<>();

        switch (dir) {
            case DOWN: // from up to down
                pStart = pTop;
                pEnd = pBottom;
                //for iOS
                scrollObject.put(DIRECTION, "down");
                break;

            case UP: // from down to up
                pStart = pBottom;
                pEnd = pTop;
                //for iOS
                scrollObject.put(DIRECTION, "up");
                break;

            case LEFT: // from right to left
                pStart = pRight;
                pEnd = pLeft;
                //for iOS
                scrollObject.put(DIRECTION, "left");
                CommonActions.holdOn(Constants.TIMEOUT_3S);
                break;

            case RIGHT: // from left to right
                pStart = pLeft;
                pEnd = pRight;
                //for iOS
                scrollObject.put(DIRECTION, "right");
                CommonActions.holdOn(Constants.TIMEOUT_3S);
                break;

            default:
                throw new IllegalArgumentException(dir + " NOT supported");
        }
        try {
            logger.info("Swipe Action: {}", dir);
            swipe(pStart, pEnd, Duration.ofMillis(animationTime));
            CommonActions.holdOnMs(waitingTimeAfterAction);
        } catch (Exception e) {
            logger.error(e.getMessage());
        }
    }


    public void swipeElement(WebElement element, DIRECTIONS dir, int animationTime, int waitingTimeAfterAction, double offset) {
        swipeAction(element, dir, animationTime, waitingTimeAfterAction, offset);
    }

    public void swipeElement(WebElement element, DIRECTIONS dir) {
        swipeElement(element, dir, DEFAULT_DURATION, 200, 0.1);
    }

    public void swipeAction(DIRECTIONS dir, double offset) {
        swipeAction(null, dir, DEFAULT_DURATION, 200, offset);
    }

    public void swipeAction(DIRECTIONS dir) {
        swipeAction(dir, 0.1);
    }

    public void swipeFullAction(DIRECTIONS dir) {
        swipeAction(dir, 0.1);
    }

    /** Taps the screen at the given coordinates using W3C pointer actions. */
    public void touchOnPoint(Point point) {
        try {
            logger.info("Touch on Point: {}", point);
            PointerInput finger = new PointerInput(PointerInput.Kind.TOUCH, "finger");
            Sequence tap = new Sequence(finger, 1)
                    .addAction(finger.createPointerMove(Duration.ZERO, PointerInput.Origin.viewport(), point.getX(), point.getY()))
                    .addAction(finger.createPointerDown(PointerInput.MouseButton.LEFT.asArg()))
                    .addAction(finger.createPointerUp(PointerInput.MouseButton.LEFT.asArg()));
            driver.perform(Collections.singletonList(tap));
        } catch (WebDriverException e) {
            logger.error(e.getMessage());
        }
    }

    public void touchOnPoint(WebElement element) {
        Rectangle rect = element.getRect();
        touchOnPoint(new Point(rect.x + rect.width, rect.y + rect.height / 2));
    }

    public void selectPickerWheel(WebElement element, String order, double offset) {
        JavascriptExecutor js = driver;
        Map<String, Object> params = new HashMap<>();
        params.put("order", order);
        params.put("offset", offset);
        params.put(ELEMENT, ((RemoteWebElement)element).getId());
        js.executeScript("mobile: selectPickerWheelValue", params);
    }

    public void scrollToElementIOS(WebElement element) {
        if (isiOS()) {
            Map<String, Object> params = new HashMap<>();
            params.put(ELEMENT, ((RemoteWebElement)element).getId());
            params.put(DIRECTION, "down");
            params.put("toVisible", true);
            CommonActions.holdOn(Constants.TIMEOUT_5S);
            //Need to check on Kobiton
            try {
                driver.executeScript("mobile: scrollToElement", params);
            } catch (WebDriverException e) {
                logger.info("Element may be already displayed");
            }

            CommonActions.holdOn(Constants.TIMEOUT_5S);
        }
    }

    public void scrollToElementAndroidUIAutomator(WebElement element) {
        if (!isiOS()) {
            boolean foundElement = false;
            for (int i=0; i<MAX_RETRY_SWIPE; i++) {
                foundElement = isElementVisible(element);
                if (foundElement) {
                    break;
                }
            }
            if (!foundElement) {
                logger.info("Element is not found {}", element);
            }
        }
    }

    public void scrollToMobileElement(WebElement element) {
        if (isiOS()) {
            scrollToElementIOS(element);
        } else {
            scrollDownToElementByWebElement(element);
        }
    }

    public List<String> getTextFromListElements(List<WebElement> listElements) {
        return listElements.stream().map(e -> e.getText().trim()).collect(Collectors.toList());
    }

    public void pressBackKeyAndroid() {
        ((AndroidDriver) driver).pressKey(new KeyEvent().withKey(AndroidKey.BACK));
    }

    public List<String> getContextHandles() {
        Set<String> contextHandles = contextSwitching.getContextHandles();
        return new ArrayList<>(contextHandles);
    }

    public void switchToContextAndroid(String context, int timeout) {
        if (!isiOS()) {
            logger.info("Switch to context: '{}'", context);
            List<String> contextHandles = getContextHandles();
            WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(timeout));
            if (contextHandles.contains(context)) {
                ExpectedCondition<String> expectedCondition = driverWait -> {
                    for (String contextHandle : contextHandles) {
                        if (contextHandle.equalsIgnoreCase(context)) {
                            logger.info("Switching to context: '{}'", context);
                            contextSwitching.context(contextHandle);
                            return contextHandle;
                        }
                    }
                    return null;
                };
                wait.until(expectedCondition);
            }
        }
    }

    public void switchToContextAndroid(String context) {
        switchToContextAndroid(context, Constants.TIMEOUT_120S);
    }

    public void switchToWindowAndroid(String title) {
        if (!isiOS()) {
            logger.info("Switch to Web view by title: '{}'", title);
            WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(Constants.TIMEOUT_120S));
            ExpectedCondition<String> expectedCondition = driverWait -> {
                Set<String> windowHandles = driver.getWindowHandles();
                return windowHandles.stream()
                        .filter(w -> driver.switchTo().window(w).getTitle().equalsIgnoreCase(title))
                        .findAny().orElse(null);
            };
            wait.until(expectedCondition);
        }
    }

    public void switchToWebView(int timeout) {
        logger.info("Switch to Web View");
        if (isKobiton()) {
            Set<String> listWebView = contextSwitching.getContextHandles();
            String defaultWebView = listWebView.toArray()[1].toString();
            switchToContextAndroid(defaultWebView, timeout);
        } else {
            switchToContextAndroid("WEBVIEW_chrome", timeout);
            CommonActions.holdOn(Constants.TIMEOUT_3S);
        }
    }

    public void closeAllTabsInBrowser() {
        logger.info("Close all tabs in Browser");
        if (isKobiton()) {
            try {
                while (driver.getWindowHandles().size() > 0) {
                    driver.switchTo().window(driver.getWindowHandles().toArray()[0].toString());
                    driver.close();
                }
            } catch (NoSuchSessionException ignored) {
                logger.error("Error when close browser's tabs {}", ignored);
            }
        } else {
            Set<String> windowHandles = driver.getWindowHandles();
            for (String window : windowHandles) {
                driver.switchTo().window(window);
                driver.close();
            }
        }
    }

    public void turnAllConnectionsOffAndroid() {
        logger.info("Turn all connections off");
        ConnectionState state = ((AndroidDriver) driver).setConnection(new ConnectionStateBuilder().withWiFiDisabled().withDataDisabled().build());
        CommonActions.holdOn(Constants.TIMEOUT_1S);
        Assert.assertFalse(state.isWiFiEnabled(), "Wifi should be turned off");
        Assert.assertFalse(state.isDataEnabled(), "Cellular data should be turned off");
    }

    public void turnAllConnectionsOnAndroid() {
        logger.info("Turn all connections on");
        ConnectionState state = ((AndroidDriver) driver).setConnection(new ConnectionStateBuilder().withWiFiEnabled().withDataEnabled().build());
        CommonActions.holdOn(Constants.TIMEOUT_1S);
        Assert.assertTrue(state.isWiFiEnabled(), "Wifi should be turned on");
        Assert.assertTrue(state.isDataEnabled(), "Cellular data should be turned on");
    }

    public void setWiFi(boolean isEnabled) {
        logger.info("Turn WiFI {}", isEnabled ? "on" : "off");
        if (isiOS()) {
            String settingBundleID = "com.apple.Preferences";
            By btnBack = By.xpath("//XCUIElementTypeNavigationBar//XCUIElementTypeButton");
            launchAppJS(settingBundleID);
            while (isElementPresent(btnBack, Constants.TIMEOUT_1S)) {
                clickOnElement(waitForElementPresent(btnBack));
            }
            String switchWF = "//XCUIElementTypeSwitch[@name='Wi-Fi']";
            By imgWFCheck = By.xpath("//XCUIElementTypeImage[@name='UIPreferencesBlueCheck' or @name='selected']");
            By btnWF = By.xpath("//XCUIElementTypeCell[@name='Wi-Fi']");
            scrollToElementIOS(waitForElementPresent(btnWF));
            clickOnElement(waitForElementPresent(btnWF));
            waitForElementPresent(switchWF);
            boolean isConnected = isElementPresent(imgWFCheck, Constants.TIMEOUT_1S);
            if ((isConnected && !isEnabled) || (!isConnected && isEnabled)) {
                logger.info("Click on WiFi switch");
                clickOnElement(switchWF);
            }
            interactsWithApps.terminateApp(settingBundleID);
        } else {
            ConnectionStateBuilder csb = new ConnectionStateBuilder();
            ConnectionState state = isEnabled ? csb.withWiFiEnabled().build() : csb.withWiFiDisabled().build();
            state = ((AndroidDriver) driver).setConnection(state);
            CommonActions.holdOn(Constants.TIMEOUT_1S);
            Assert.assertEquals(state.isWiFiEnabled(), isEnabled);
        }
    }

    public void launchAppJS(String bundleId) {
        interactsWithApps.terminateApp(Constants.G_SAFARI_BUNDLE_ID);
        ImmutableMap<String, String> cmd = ImmutableMap.of("bundleId", bundleId);
        driver.executeScript("mobile: launchApp", cmd);
    }


    public void launchSafariJS() {
        logger.info("Launching Safari browser");
        launchAppJS(Constants.G_SAFARI_BUNDLE_ID);
    }

    public void launchSafari() {
        logger.info("Launching Safari browser");
        interactsWithApps.terminateApp(Constants.G_SAFARI_BUNDLE_ID);
        interactsWithApps.activateApp(Constants.G_SAFARI_BUNDLE_ID);
    }

    public void launchChrome() {
        logger.info("Launching Chrome browser");
        String pkg = "com.android.chrome";
        try {
            interactsWithApps.terminateApp(pkg);
        } catch (WebDriverException e) {
            logger.info("Try to terminate app: {}", pkg);
            interactsWithApps.terminateApp(pkg);
        }
        try {
            driver.executeScript("mobile: startActivity",
                    Map.of("intent", pkg + "/com.google.android.apps.chrome.Main"));
        } catch (WebDriverException e) {
            interactsWithApps.activateApp(pkg);
        }
    }

    public boolean isKobiton() {
        return Constants.getInstance().getRunmode().equalsIgnoreCase(Constants.KOBITON);
    }

    /**

     Checks if the specified text is present identified by element's attribute.
     @param elementAttribute The attribute used to identify the element.
     @param expectedText The text expected to be displayed in a page.
     @return True if the expected text is present in a page, false otherwise.
     */
    public boolean isElementTextPresent(String elementAttribute, String expectedText) {
        logger.info(String.format("Verify that text '%s' is displayed", expectedText));
        String xpath = "";
        if (isiOS()) {
            xpath = String.format(IOS_FMT_CONTAINS_TEXT, elementAttribute, expectedText);
            return isElementPresent(xpath);
        }
        else {
            xpath = String.format(ANDROID_FMT_CONTAINS_TEXT, expectedText);
            WebElement element;
            try {
                element = scrollDownToElementByXPath(xpath);
            } catch (NoSuchElementException ignored) {
                element = null;
            }
            return element == null ? false : true;
        }
    }

    /**
     Verifies that the specified text is present in a page.
     @param expectedText The text expected to be displayed in a page.
     */
    public void verifyTextPresent(String expectedText){
        String elementAttribute = isiOS() ? IOS_TEXT_ATTRIBUTE : ANDROID_TEXT_ATTRIBUTE;
        Assert.assertTrue(isElementTextPresent(elementAttribute, expectedText), String.format("Text '%s' is not displayed", expectedText));
    }

    public void verifyTextPresent(SoftAssert softAssert, String expectedText){
        String elementAttribute = isiOS() ? IOS_TEXT_ATTRIBUTE : ANDROID_TEXT_ATTRIBUTE;
        softAssert.assertTrue(isElementTextPresent(elementAttribute, expectedText), String.format("Text '%s' is not displayed", expectedText));
    }

    public Point getCenterPointOfElement(WebElement element) {
        Point location = element.getLocation();
        Dimension size = element.getSize();
        return new Point(location.x + size.getWidth() / 2, location.y + size.getHeight() / 2);
    }

    public void swipe(Point start, Point end, Duration duration) {
        logger.info("Swipe from Point start {} to Point end {}", start.toString(), end.toString());
        PointerInput input = new PointerInput(PointerInput.Kind.TOUCH, DEFAULT_POINTER_INPUT);
        Sequence swipe = new Sequence(input, 0);
        swipe.addAction(input.createPointerMove(Duration.ZERO, PointerInput.Origin.viewport(), start.x, start.y));
        swipe.addAction(input.createPointerDown(PointerInput.MouseButton.LEFT.asArg()));

        swipe.addAction(input.createPointerMove(duration, PointerInput.Origin.viewport(), end.x, end.y));
        swipe.addAction(input.createPointerUp(PointerInput.MouseButton.LEFT.asArg()));
        driver.perform(ImmutableList.of(swipe));
    }

    public void swipe(Point start, Point end) {
        swipe(start, end, Duration.ofMillis(DEFAULT_DURATION));
    }

    public void tapOnPoint(Point target) {
        logger.info("Tab on point: {}", target.toString());
        PointerInput finger = new PointerInput(PointerInput.Kind.TOUCH, DEFAULT_POINTER_INPUT);
        Sequence actions = new Sequence(finger, 2);

        actions.addAction(finger.createPointerMove(Duration.ZERO, PointerInput.Origin.viewport(), target.x, target.y));
        actions.addAction(finger.createPointerDown(PointerInput.MouseButton.LEFT.asArg()));
        actions.addAction(finger.createPointerMove(Duration.ofMillis(DEFAULT_DURATION), PointerInput.Origin.viewport(), target.x, target.y));
        actions.addAction(finger.createPointerUp(PointerInput.MouseButton.LEFT.asArg()));
        driver.perform(Collections.singletonList(actions));
    }

    public WebElement scrollDownToElementByXPath(String xpath) {
        return swipeToElementByXPath(xpath, DIRECTIONS.UP, 0.3);
    }

    public WebElement scrollDownToElementByXPath(String xpath, double offset) {
        return swipeToElementByXPath(xpath, DIRECTIONS.UP, offset);
    }

    public WebElement scrollUpToElementByXPath(String xpath) {
        return swipeToElementByXPath(xpath, DIRECTIONS.DOWN, 0.3);
    }

    public WebElement swipeToElementByXPath(String xpath, DIRECTIONS direction, double offset) {
        logger.info("Scroll to element by xPath: {}", xpath);
        boolean isElementVisible = isElementVisible(xpath, Constants.TIMEOUT_3S);
        boolean isEndOfPage;
        String prevPageSource;
        int retry = 0;
        while (!isElementVisible) {
            prevPageSource = driver.getPageSource();
            swipeAction(direction, offset);
            retry++;
            isElementVisible = isElementVisible(xpath, Constants.TIMEOUT_3S);
            isEndOfPage = isEndOfPage(prevPageSource);
            if (isEndOfPage || retry==MAX_RETRY_SWIPE) {
                break;
            }
        }

        if (isElementVisible) {
            return waitForElementVisible(xpath);
        } else {
            Assert.fail(String.format("Element with xpath %s is not visible on screen", xpath));
            return null;
        }
    }

    public WebElement swipeToElementByWebElement(WebElement element, DIRECTIONS direction, double offset) {
        logger.info("Scroll to element by WebElement: {}", element);
        boolean isElementVisible = isElementVisible(element, Constants.TIMEOUT_3S);
        boolean isEndOfPage;
        String prevPageSource;
        int retry = 0;
        while (!isElementVisible) {
            prevPageSource = driver.getPageSource();
            swipeAction(direction, offset);
            retry++;
            isElementVisible = isElementVisible(element, Constants.TIMEOUT_3S);
            isEndOfPage = isEndOfPage(prevPageSource);
            if (isEndOfPage || retry==MAX_RETRY_SWIPE) {
                break;
            }
        }

        if (isElementVisible) {
            return waitForElementVisible(element);
        } else {
            Assert.fail(String.format("Element {} is not visible on screen", element));
            return null;
        }
    }

    public void scrollDownToElementByWebElement(WebElement element) {
        swipeToElementByWebElement(element, DIRECTIONS.UP, 0.3);
    }

    public void scrollUpToElementByWebElement(WebElement element) {
        swipeToElementByWebElement(element, DIRECTIONS.DOWN, 0.3);
    }

    public void swipeToTopScreen() {
        logger.info("Scroll up to top screen");
        int MAX_SWIPE = 10;
        int swipeCount = 0;
        boolean isEndOfPage = false;

        while (!isEndOfPage && swipeCount < MAX_SWIPE) {
            String prevPageSource = driver.getPageSource();
            swipeAction(DIRECTIONS.DOWN);
            CommonActions.holdOn(Constants.TIMEOUT_1S);
            isEndOfPage = isEndOfPage(prevPageSource);
            swipeCount++;
        }
    }

    public void scrollToElementByAttributeIOS(String elementText) {
        if (isiOS()) {
            logger.info("Scroll to {}", elementText);
            Map<String, Object> params = new HashMap<>();
            params.put(DIRECTION, "down");
            params.put("predicateString", "value == '" + elementText + "'");
            params.put("toVisible", true);
            try {
                driver.executeScript("mobile: scroll", params);
            } catch (WebDriverException e) {
                logger.info(String.format("Element '%s' may be already displayed", elementText));
                Assert.assertTrue(false);
            }
            CommonActions.holdOn(Constants.TIMEOUT_5S);
        }
    }

    /**
     Verifies that the specified text is present in a page.
     @param expectedText The text expected to be displayed in a page.
     */
    public void verifyElementTextPresent(String expectedText){
        String elementAttribute = isiOS() ? IOS_TEXT_ATTRIBUTE : ANDROID_TEXT_ATTRIBUTE;
        Assert.assertTrue(isElementTextPresent(elementAttribute, expectedText));
    }

    public boolean isEndOfPage(String pageSource) {
        return pageSource.equals(driver.getPageSource());
    }

    //region String properties
    private Properties stringProperties;

    public Properties getStringProperties() {
        return stringProperties;
    }

    public void setStringProperties(Properties stringProperties) {
        this.stringProperties = stringProperties;
    }

    public String processParameter(String input) {
        return StringUtils.processParameter(input, getStringProperties());
    }

    public String processParameterWithUpperCaseValue(String input) {
        return StringUtils.processParameterWithUpperCaseValue(input, getStringProperties());
    }

    public List<String> processListParameters(List<String> listParameters) {
        List<String> listParametersValuesByLanguage = new ArrayList<>();
        listParameters.forEach(parameter -> {
            listParametersValuesByLanguage.add(processParameter(String.format(TRANS_KEY,parameter)));
        });

        return listParametersValuesByLanguage;
    }
    //endregion
}