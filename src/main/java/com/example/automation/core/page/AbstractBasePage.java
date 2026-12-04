package com.example.automation.core.page;

import com.example.automation.core.common.CommonActions;
import com.example.automation.core.helper.Constants;
import com.example.automation.core.helper.HttpHelper;
import com.example.automation.core.helper.LogHelper;
import io.appium.java_client.remote.SupportsContextSwitching;
import org.apache.commons.lang3.StringUtils;
import org.openqa.selenium.*;
import org.openqa.selenium.NoSuchElementException;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.remote.Browser;
import org.openqa.selenium.remote.RemoteWebDriver;
import org.openqa.selenium.support.PageFactory;
import org.openqa.selenium.support.ui.ExpectedCondition;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.asserts.SoftAssert;

import java.io.UnsupportedEncodingException;
import java.net.URLDecoder;
import java.time.Duration;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

public class AbstractBasePage {
    public static final int SMALL_TIMEOUT = 3;
    public static final int MEDIUM_TIMEOUT = 15;
    public static final int DEFAULT_TIMEOUT = 60;
    protected static final int DEFAULT_RETRY_COUNT = 5;
    protected static final int MAX_RETRY_COUNT = 10;
    protected static final LogHelper logger = LogHelper.getInstance();
    private static final String TIME_OUT_EXCEPTION = "Timeout exception {}";
    private static final String INNER_HTML = "innerHTML";
    public static final String VALUE_ATTR = "value";
    protected static final String WEB_FMT_TEXT = "//*[text()=\"%s\"]";
    private static final String INNER_TEXT = "innerText";
    protected static final String ASSERTION_TEXT = "Actual: %s, Expected: %s";
    private static final int INTERVAL = 500;
    @SuppressWarnings("java:S2245")
    private static final Random RANDOM = new Random();

    @SuppressWarnings("java:S2479")
    //Web text has redundant space
    protected static final String WEB_NORMALIZED_TEXT = "//*[normalize-space(translate(., ' ', ' ')) = \"%s\"]";
    //Link text has redundant space
    @SuppressWarnings("java:S2479")
    protected static final String LINK_TEXT = "//a[normalize-space(translate(., ' ', ' ')) = \"%s\"]";
    protected static final String BTN_X_XPATH = "//div[contains(@class, 'search__clear') or contains(@class, 'input__clear')]";

    protected RemoteWebDriver driver;

    protected SupportsContextSwitching contextSwitching;

    public void initElements(RemoteWebDriver driver) {
        PageFactory.initElements(driver, this);
    }

    /** Waits up to {@code timeoutSeconds} for {@code condition} to return true or a non-null value, and returns it. */
    protected <T> T waitFor(Function<? super WebDriver, T> condition, int timeoutSeconds) {
        return new WebDriverWait(driver, Duration.ofSeconds(timeoutSeconds)).until(condition);
    }

    public void waitForPageLoaded(long timeout) {
        ExpectedCondition<Boolean> expectation = driverWait -> {
            assert driverWait != null;
            return ((JavascriptExecutor) driverWait).executeScript("return document.readyState").toString().equalsIgnoreCase("complete");
        };
        try {
            WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(timeout));
            wait.until(expectation);
        } catch (WebDriverException e) {
            if (!e.getMessage().contains("target frame detached")) {
                throw e;
            }
        }
    }

    public void waitForPageLoaded() {
        logger.info("Wait for page load");
        waitForPageLoaded(DEFAULT_TIMEOUT);
    }

    public WebElement waitForElementVisible(WebElement webElement, int timeout) {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(timeout));
        return wait.until(ExpectedConditions.visibilityOf(webElement));
    }

    public WebElement waitForElementVisible(WebElement webElement) {
        return waitForElementVisible(webElement, DEFAULT_TIMEOUT);
    }

    public WebElement waitForElementVisible(String dynamicXpath, int timeout) {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(timeout));
        return wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath(dynamicXpath)));
    }

    public WebElement waitForElementVisible(String dynamicXpath) {
        return this.waitForElementVisible(dynamicXpath, DEFAULT_TIMEOUT);
    }

    public WebElement waitForElementVisible(By locator, int timeout) {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(timeout));
        return wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
    }

    public WebElement waitForElementVisible(By locator) {
        return this.waitForElementVisible(locator, DEFAULT_TIMEOUT);
    }

    public WebElement waitForOneOfElementsVisible(String dynamicXpath) {
        return waitForOneOfElementsVisible(By.xpath(dynamicXpath));
    }

    public WebElement waitForOneOfElementsVisible(By locator) {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(DEFAULT_TIMEOUT));
        ExpectedCondition<WebElement> expectedCondition = driverWait -> {
            assert driver != null;
            return driver.findElements(locator).stream().filter(WebElement::isDisplayed).findAny().orElse(null);
        };
        return wait.until(expectedCondition);
    }

    public List<WebElement> waitForNestedElementsVisible(WebElement webElement, String childXpath) {
        return waitForNestedElementsVisible(webElement, By.xpath(childXpath));
    }

    public List<WebElement> waitForNestedElementsVisible(WebElement webElement, By locator) {
        return waitForNestedElementsVisible(webElement, locator, DEFAULT_TIMEOUT);
    }

    public List<WebElement> waitForNestedElementsVisible(WebElement webElement, By locator, int timeout) {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(timeout));
        return wait.until(ExpectedConditions.visibilityOfNestedElementsLocatedBy(webElement, locator));
    }

    public WebElement waitForNestedElementsPresent(WebElement webElement, By locator, int timeout) {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(timeout));
        return wait.until(ExpectedConditions.presenceOfNestedElementLocatedBy(webElement, locator));
    }

    public WebElement waitForNestedElementsPresent(WebElement webElement, String childXpath) {
        return waitForNestedElementsPresent(webElement, By.xpath(childXpath), DEFAULT_TIMEOUT);
    }

    public WebElement waitForFirstNestedElementsVisible(WebElement webElement, String childXpath) {
        return waitForElementVisible(waitForNestedElementsPresent(webElement, childXpath));
    }

    public WebElement waitForElementClickable(String locator) {
        return waitForElementClickable(waitForElementVisible(locator), DEFAULT_TIMEOUT);
    }

    public WebElement waitForElementClickable(WebElement webElement) {
        return waitForElementClickable(webElement, DEFAULT_TIMEOUT);
    }

    public WebElement waitForElementClickable(WebElement webElement, int timeout) {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(timeout));
        return wait.until(ExpectedConditions.elementToBeClickable(webElement));
    }

    public WebElement waitForElementClickable(String webElementXpath, int timeout) {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(timeout));
        WebElement element = driver.findElement(By.xpath(webElementXpath));
        return wait.until(ExpectedConditions.elementToBeClickable(element));
    }

    // This just CommonActions.holdOn but with a better naming convention
    public void waitForBrowserUpdateView() {
        waitForBrowserUpdateView(Constants.TIMEOUT_2S);
    }

    public void waitForBrowserUpdateView(int timeout) {
        CommonActions.holdOn(timeout);
    }


    public String getLocalStorageByKey(String key) {
        return (String) driver.executeScript(String.format(
                "return window.localStorage.getItem('%s');", key));
    }

    public Object getLocalStorage() {
        return driver.executeScript("return window.localStorage;");
    }

    public void clickOnVisibleElement(WebElement element, int timeout) {
        waitForElementVisible(element, timeout).click();
    }

    public void clickOnVisibleElement(WebElement element) {
        clickOnElement(waitForElementVisible(element, DEFAULT_TIMEOUT));
    }

    private void tryToClick(WebElement element, int timeout) {
        try {
            waitForElementClickable(element).click();
        } catch (StaleElementReferenceException e) {
            boolean isClicked = false;
            int loop = 3;
            while (loop > 0 && !isClicked) {
                try {
                    waitForElementRefreshedAndVisible(element, timeout);
                    waitForElementClickable(element, timeout).click();
                    isClicked = true;
                } catch (StaleElementReferenceException | TimeoutException ignored) {
                    logger.info("Attempting to click on element");
                    loop--;
                }
            }
            if (!isClicked) {
                logger.fail("Click on element {} as failed", element);
            }
        } catch (ElementClickInterceptedException e2) {
            clickWithJavascript(element);
        }
    }

    public void clickOnElement(WebElement webElement, int timeout) {
        if (isSafariBrowser()) {
            waitForElementClickable(webElement, timeout);
            clickWithJavascript(webElement);
        } else {
            tryToClick(webElement, timeout);
        }
    }

    public void clickOnElement(WebElement webElement) {
        clickOnElement(webElement, MEDIUM_TIMEOUT);
    }

    public void clickOnElement(String elementXpath) {
        clickOnElement(waitForElementPresentByXpath(elementXpath), MEDIUM_TIMEOUT);
    }

    public void scrollToElement(WebElement element) {
        scrollToElementByJavaScript(element);
        int headerVerticalSize = 0;
        Actions actions = new Actions(driver);
        actions.moveToElement(element, 0, -1 * headerVerticalSize).build().perform();
    }

    public void scrollToTop() {
        driver.executeScript("window.scrollTo(0,0)");
    }

    public void scrollToBottom() {
        driver.executeScript("window.scrollBy(0,document.body.scrollHeight)");
    }

    public void scrollToElementByJavaScript(WebElement element) {
        try {
            driver.executeScript("arguments[0].scrollIntoView(true);", element);
        } catch (JavascriptException ex) {
            logger.error("Error when scrolling using JavaScript! Try to use Action to scroll!");
            scrollToElementByAction(element);
        }
    }

    public void scrollToElementByAction(WebElement element) {
        new Actions(driver).scrollToElement(element).perform();
    }

    public void hoverElement(WebElement element) {
        Actions actionHover = new Actions(driver);
        actionHover.moveToElement(element).build().perform();
    }

    public void clickWithJavascript(WebElement webElement) {
        JavascriptExecutor jsExecutor = driver;
        String script = "arguments[0].focus(); arguments[0].click();";
        try {
            jsExecutor.executeScript(script, webElement);
        } catch (StaleElementReferenceException se) {
            waitForElementRefreshedAndVisible(webElement);
            jsExecutor.executeScript(script, webElement);
        } catch (WebDriverException e) {
            logger.fail(e.getMessage());
        }
    }

    public void clickOnVisibleElementJS(WebElement webElement, int timeout) {
        try {
            waitForElementClickable(webElement, timeout);
        } catch (StaleElementReferenceException stale) {
            waitForElementRefreshedAndVisible(webElement, timeout);
            waitForElementClickable(webElement, timeout);
        }
        clickWithJavascript(webElement, timeout);
    }

    public void clickOnVisibleElementJS(WebElement webElement) {
        clickOnVisibleElementJS(webElement, MEDIUM_TIMEOUT);
    }

    public boolean isVisible(WebElement element, int timeout) {
        boolean isVisible = false;
        try {
            waitForElementVisible(element, timeout);
            isVisible = true;
        } catch (StaleElementReferenceException | NoSuchElementException | TimeoutException ignored) {
            //ignored
        }
        return isVisible;
    }

    public boolean isVisible(WebElement element) {
        return isVisible(element, DEFAULT_TIMEOUT);
    }

    public boolean isVisible(String dynamicXpath, int timeout) {
        boolean isVisible = false;
        try {
            waitForElementVisible(dynamicXpath, timeout);
            isVisible = true;
        } catch (StaleElementReferenceException | NoSuchElementException | TimeoutException ignored) {
            //ignored
        }
        return isVisible;
    }

    public boolean isVisible(String dynamicXpath) {
        return isVisible(dynamicXpath, DEFAULT_TIMEOUT);
    }

    public boolean isEnabled(String dynamicXpath) {
        return isEnabled(dynamicXpath, DEFAULT_TIMEOUT);
    }

    public boolean isEnabled(String dynamicXpath, int timeout) {
        WebElement element = waitForElementVisible(dynamicXpath, timeout);
        return isEnabled(element, timeout);
    }

    public void waitForElementIsDisabled(String elementXpath, int timeout) {
        waitForElementIsDisabled(waitForElementVisible(elementXpath, timeout), timeout);
    }

    public void waitForElementIsDisabled(WebElement element, int timeout) {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(timeout));

        ExpectedCondition<Boolean> elementIsDisabled = driverWait -> {
            boolean isDisabled = false;
            try {
                isDisabled = !element.isEnabled();
            } catch (StaleElementReferenceException | NoSuchElementException ignored) {
                //ignored
            }
            return isDisabled;
        };
        try {
            wait.until(elementIsDisabled);
        } catch (TimeoutException e) {
            logger.fail("Element should be disabled");
        }
    }

    public void waitForElementIsEnabled(String elementXpath) {
        waitForElementIsEnabled(elementXpath,Constants.TIMEOUT_30S);
    }

    public void waitForElementIsEnabled(String elementXpath, int timeout) {
        WebElement element = waitForElementVisible(elementXpath, timeout);
        waitForElementIsEnabled(element, timeout);
    }

    public void waitForElementIsEnabled(WebElement dynamicElement) {
        waitForElementIsEnabled(dynamicElement, Constants.TIMEOUT_30S);
    }

    public void waitForElementIsEnabled(WebElement dynamicElement, int timeout) {
        long endTime = System.currentTimeMillis() + timeout * 1000L;
        while (System.currentTimeMillis() < endTime) {
            try {
                if (isEnabled(dynamicElement, timeout)) {
                    return;
                }
            } catch (WebDriverException e) {
                // Element is stale or not there yet; keep polling until the timeout.
            }
            try {
                Thread.sleep(INTERVAL);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }
        }
        logger.fail("Element is not enabled after timeout");
    }

    public boolean isEnabled(WebElement dynamicElement, int timeout) {
        boolean isEnabled = false;
        try {
            WebElement expectElement = waitForElementVisible(dynamicElement, timeout);
            boolean hasDisabledAttribute = expectElement.getAttribute(Constants.ELEMENT_DISABLED) != null;
            String cssClass = expectElement.getAttribute(Constants.ELEMENT_CLASS);
            boolean hasDisabledClass = cssClass != null && cssClass.contains(Constants.ELEMENT_DISABLED);

            isEnabled = !hasDisabledAttribute && !hasDisabledClass;
        } catch (WebDriverException e) {
            // Not visible within the timeout: treat as not enabled.
        }
        return isEnabled;
    }

    public boolean isEnabled(WebElement dynamicElement) {
        return isEnabled(dynamicElement, DEFAULT_TIMEOUT);
    }

    public boolean isElementPresent(By element, int timeout) {
        boolean isPresent = false;
        try {
            waitForElementPresent(element, timeout);
            isPresent = true;
        } catch (NoSuchElementException | TimeoutException e) {
            logger.error("TimeoutException occurred while waiting for element to be present: ", e);
        }
        return isPresent;
    }

    public boolean isElementPresent(By element) {
        return isElementPresent(element, DEFAULT_TIMEOUT);
    }

    public boolean isElementPresent(String xpath) {
        return isElementPresent(By.xpath(xpath), DEFAULT_TIMEOUT);
    }

    public boolean isElementClickable(WebElement element) {
        try {
            waitForElementClickable(element, MEDIUM_TIMEOUT);
            return true;
        } catch (StaleElementReferenceException e) {
            logger.error("StaleElementReferenceException occurred while waiting for element to be clickable: ", e);
        } catch (NoSuchElementException e) {
            logger.error("NoSuchElementException occurred while waiting for element to be clickable: ", e);
        } catch (TimeoutException e) {
            logger.error("TimeoutException occurred while waiting for element to be clickable: ", e);
        }
        return false;
    }

    public void selectOptionByLabel(WebElement element, String label) {
        Select select = new Select(element);
        select.selectByVisibleText(label);
    }

    public void selectOptionByIndex(WebElement element, int index) {
        Select select = new Select(element);
        select.selectByIndex(index - 1);
    }

    public void selectOptionByValue(WebElement element, String value) {
        Select select = new Select(element);
        List<WebElement> opts = select.getOptions();
        int tryTime = 3;
        while (opts.isEmpty() && tryTime > 0) {
            logger.debug("Wait for loading list select option");
            opts = select.getOptions();
            tryTime--;
        }
        select.selectByVisibleText(value);
        waitForPageLoaded();
    }

    public void  sendKeyOnElementByXpath(String xpath, String keys) {
        WebElement webElement = waitForElementVisible(xpath);
        webElement.clear();
        webElement.sendKeys(keys);
    }

    public void sendKeysOnVisibleElement(WebElement webElement, String keys) {
        waitForElementVisible(webElement).clear();
        webElement.sendKeys(keys);
    }

    public void sendKeysOnVisibleElement(WebElement webElement, String keys, int timeout) {
        waitForElementVisible(webElement, timeout).clear();
        webElement.sendKeys(keys);
    }

    public void sendKeys(WebElement element, String keysToSend) {
        waitForElementVisible(element);
        waitForElementClickable(element).clear();
        element.sendKeys(keysToSend);
    }

    public void clearByBackspace(WebElement element) {
        waitForElementVisible(element);
        while (!element.getAttribute(VALUE_ATTR).isEmpty()) {
            element.sendKeys(Keys.BACK_SPACE);
            element.sendKeys(Keys.DELETE);
        }
    }

    public void waitNumberOfWindow(int numberOfWindow, int timeout) {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(timeout));
        wait.until(ExpectedConditions.numberOfWindowsToBe(numberOfWindow));
    }

    public void waitNumberOfWindow(int numberOfWindow) {
        waitNumberOfWindow(numberOfWindow, DEFAULT_TIMEOUT);
    }

    public boolean isNumberOfWindowToBe(int numberOfWindow, int timeout) {
        boolean ret = false;
        try {
            waitNumberOfWindow(numberOfWindow, timeout);
            ret = true;
        } catch (TimeoutException e) {
            logger.info(TIME_OUT_EXCEPTION, e.getMessage());
        }
        return ret;
    }


    public int getNumberOfWindow() {
        return driver.getWindowHandles().size();
    }

    public String getCurrentWindowHandle() {
        return driver.getWindowHandle();
    }

    public void waitForWindowTitle(String windowTitle) {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(DEFAULT_TIMEOUT));
        wait.until(ExpectedConditions.titleContains(windowTitle));
    }

    public void waitForElementNotPresent(By element) {
        try {
            waitForElementNotPresent(element, DEFAULT_TIMEOUT);
        } catch (TimeoutException e) {
            logger.info("Element {} is still present after {}s", element, DEFAULT_TIMEOUT);
        }
    }

    public void waitFormElementVisibleThenInvisible(By element) {
        waitFormElementVisibleThenInvisible(element, DEFAULT_TIMEOUT);
    }

    public void waitFormElementVisibleThenInvisible(By element, int timeout) {
        try {
            waitForElementVisible(element, Constants.TIMEOUT_2S);
        } catch (TimeoutException e) {
            // The element may already have come and gone; fall through to the "not present" wait.
        }
        waitForElementNotPresent(element, timeout);
    }

    public void waitForElementLoaded(String xpath) {
        waitForElementLoaded(xpath, DEFAULT_TIMEOUT);
    }

    public void waitForElementLoaded(String xpath, int timeout) {
        String loadingIconXpath = xpath + "//*[contains(@class, 'loading')]";
        waitFormElementVisibleThenInvisible(By.xpath(loadingIconXpath), timeout);
    }

    public void waitForElementNotPresent(By element, int timeout) {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(timeout));
        wait.until(ExpectedConditions.invisibilityOfElementLocated(element));
    }

    public boolean waitForElementAttributeContains(WebElement element, String attribute, String value) {
        return waitForElementAttributeContains(element, attribute, value, DEFAULT_TIMEOUT);
    }

    public boolean waitForElementAttributeContains(WebElement element, String attribute, String value, int timeout) {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(timeout));
        return wait.until(ExpectedConditions.attributeContains(element, attribute, value));
    }

    public void waitForElementAttributeContains(By element, String attribute, String value, int timeout) {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(timeout));
        wait.until(ExpectedConditions.attributeContains(element, attribute, value));
    }

    public void waitForElementAttributeContains(By element, String attribute, String value) {
        waitForElementAttributeContains(element, attribute, value, DEFAULT_TIMEOUT);
    }

    public boolean waitForElementAttributeToBe(WebElement element, String attribute, String value, int timeout) {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(timeout));
        return wait.until(ExpectedConditions.attributeToBe(element, attribute, value));
    }

    public boolean waitForElementAttributeToBe(WebElement element, String attribute, String value) {
        return waitForElementAttributeToBe(element, attribute, value, DEFAULT_TIMEOUT);
    }

    public void waitForElementAttributeNotContains(WebElement element, String attribute, String value, int timeout) {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(timeout));
        ExpectedCondition<Boolean> expectedCondition = driverWait -> {
            String currentValue = element.getAttribute(attribute);
            if (currentValue == null) {
                currentValue = element.getCssValue(attribute);
            }
            return !currentValue.contains(value);
        };
        wait.until(expectedCondition);
    }

    public void waitForElementAttributeNotContains(WebElement element, String attribute, String value) {
        waitForElementAttributeNotContains(element, attribute, value, DEFAULT_TIMEOUT);
    }

    public void waitForElementAttributeNotContains(String elementXpath, String attribute, String value) {
        waitForElementAttributeNotContains(elementXpath, attribute, value, DEFAULT_TIMEOUT);
    }

    public void waitForElementAttributeNotContains(String elementXpath, String attribute, String value, int timeout) {
        WebElement element = waitForElementPresentByXpath(elementXpath, timeout);
        waitForElementAttributeNotContains(element, attribute, value, timeout);
    }

    public void waitForElementIsNotDisplayed(WebElement webElement) {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(DEFAULT_TIMEOUT));
        ExpectedCondition<Boolean> elementIsNotDisplayed = driverWait -> {
            try {
                webElement.isDisplayed();
                return false;
            } catch (NoSuchElementException | StaleElementReferenceException e) {
                return true;
            }
        };
        wait.until(elementIsNotDisplayed);
    }

    public boolean isElementEnable(WebElement webElement) {
        return webElement.isEnabled();
    }

    public void waitForElementHasText(WebElement webElement) {
        waitForElementHasText(webElement, DEFAULT_TIMEOUT);
    }

    public void waitForElementHasText(WebElement element, int timeout) {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(timeout));
        ExpectedCondition<Boolean> hasText = driverWait -> {
            String value = element.getText();
            if (null == value || value.isEmpty()) {
                value = element.getAttribute(VALUE_ATTR);
            }

            if (null == value || value.isEmpty()) {
                value = element.getAttribute(INNER_TEXT);
            }

            return value != null && !value.isEmpty();
        };
        wait.until(hasText);
    }

    public void waitForElementHasText(WebElement webElement, String text) {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(DEFAULT_TIMEOUT));
        wait.until(ExpectedConditions.attributeToBe(webElement, INNER_HTML, text));
    }

    public void waitForTextToBePresentInElementLocated(By webElement, String text) {
        waitForTextToBePresentInElementLocated(waitForElementPresent(webElement), text);
    }

    public void waitForTextToBePresentInElementLocated(WebElement element, String text, int timeout) {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(timeout));
        wait.until(ExpectedConditions.visibilityOf(element));
        ExpectedCondition<Boolean> textToBePresent = driverWait -> {
            String value = element.getText();
            if (null == value || !value.contains(text)) {
                value = element.getAttribute(VALUE_ATTR);
            }

            if (null == value || !value.contains(text)) {
                value = element.getAttribute(INNER_TEXT);
            }

            return value != null && value.contains(text);
        };
        wait.until(textToBePresent);
    }

    public void waitForTextToBePresentInElementLocated(WebElement element, String text) {
        waitForTextToBePresentInElementLocated(element, text, DEFAULT_TIMEOUT);
    }

    public void waitForNormalizedSpaceTextToBePresent(WebElement element, String text, int timeout) {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(timeout));
        wait.until(ExpectedConditions.visibilityOf(element));
        ExpectedCondition<Boolean> textToBePresentInElement = driverWait -> {
            try {
                String elementText = StringUtils.normalizeSpace(element.getText());
                return elementText.contains(StringUtils.normalizeSpace(text));
            } catch (StaleElementReferenceException e) {
                return null;
            }
        };
        wait.until(textToBePresentInElement);
    }

    public void waitForTextToBePresentInElementsLocated(List<WebElement> elements, String text, int timeout) {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(timeout));
        ExpectedCondition<Boolean> textToBePresentInElements = driverWait -> {
            boolean result = false;
            try {
                for (WebElement element : elements) {
                    String elementText = StringUtils.normalizeSpace(element.getText());
                    if (elementText.contains(text)) {
                        result = true;
                        break;
                    }
                }
                return result;
            } catch (StaleElementReferenceException e) {
                return null;
            }
        };
        wait.until(textToBePresentInElements);
    }

    public void switchToNextWindow() {
        String currentWindowHandle = driver.getWindowHandle();
        List<String> windowHandles = getWindowHandles();
        windowHandles.remove(currentWindowHandle);
        driver.switchTo().window(windowHandles.get(windowHandles.size() - 1));
    }

    public void switchToAnotherWindow(String parentWindow) {
        if (isSafariBrowser()) {
            List<String> windowHandles = getWindowHandles();
            for (String window : windowHandles) {
                if (!window.equalsIgnoreCase(parentWindow)) {
                    switchToWindow(window);
                    break;
                }
            }
        } else {
            switchToNextWindow();
        }
    }

    public void switchToNewWindow(List<String> currentWindowHandles) {
        waitNumberOfWindow(currentWindowHandles.size() + 1);
        List<String> windowHandles = getWindowHandles();
        windowHandles.removeAll(currentWindowHandles);
        switchToWindow(windowHandles.get(0));
        waitForPageLoaded();
    }

    public void switchToFrame(WebElement element) {
        waitForElementVisible(element);
        driver.switchTo().frame(element);
    }

    public void waitForElementInvisible(WebElement webElement) {
        waitForElementInvisible(webElement, DEFAULT_TIMEOUT);
    }

    public void waitForElementInvisible(WebElement webElement, int timeout) {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(timeout));

        ExpectedCondition<Boolean> invisibilityOfElement = driverWait -> {
            try {
                return !webElement.isDisplayed();
            } catch (StaleElementReferenceException | NoSuchElementException ignored) {
                return true;
            }
        };

        wait.until(invisibilityOfElement);
    }

    public void waitForElementInvisible(By locator, int timeout) {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(timeout));

        ExpectedCondition<Boolean> invisibilityOfElement = driverWait -> {
            try {
                return !driver.findElement(locator).isDisplayed();
            } catch (StaleElementReferenceException | NoSuchElementException ignored) {
                return true;
            }
        };

        wait.until(invisibilityOfElement);
    }

    public boolean isInvisible(By locator, int timeOut) {
        boolean result = false;
        try {
            waitForElementInvisible(locator, timeOut);
            result = true;
        } catch (TimeoutException ignored) {
            //ignored
        }
        return result;
    }

    public boolean isInvisible(WebElement element, int timeOut) {
        boolean result = false;
        try {
            waitForElementInvisible(element, timeOut);
            result = true;
        } catch (TimeoutException ignored) {
            //ignored
        }
        return result;
    }

    public boolean isInvisible(String xpath, int timeout) {
        return isInvisible(By.xpath(xpath), timeout);
    }

    public int getNumberOfSelectedOption(WebElement webElement) {
        return new Select(webElement).getAllSelectedOptions().size();
    }

    public List<WebElement> getAllOptionsOfSelect(WebElement webElement) {
        return new Select(webElement).getOptions();
    }

    public void verifyTextVisible(String expectedText, WebElement element, int timeout) {
        String actualText = waitForElementVisible(element, timeout).getText().trim();
        Assert.assertTrue(actualText.contains(expectedText),
                String.format(ASSERTION_TEXT, actualText, expectedText));
    }

    public void verifyTextVisible(String expectedText, WebElement element, String errorMessage) {
        String actualText = waitForElementVisible(element, DEFAULT_TIMEOUT).getText().trim();
        Assert.assertTrue(actualText.contains(expectedText), errorMessage);
    }

    public void verifyTextVisible(String expectedText, WebElement element) {
        verifyTextVisible(expectedText, element, DEFAULT_TIMEOUT);
    }

    public void verifyNormalizedSpaceTextVisible(WebElement element, String expectedText, int timeout) {
        waitForNormalizedSpaceTextToBePresent(element, expectedText, timeout);
    }

    public void verifyElementVisible(WebElement element) {
        Assert.assertTrue(isVisible(element, DEFAULT_TIMEOUT));
    }

    public void verifyElementInvisible(WebElement element) {
        Assert.assertTrue(isInvisible(element, DEFAULT_TIMEOUT));
    }

    public void verifyElementInvisible(WebElement element, int timeout) {
        Assert.assertTrue(isInvisible(element, timeout));
    }

    public void verifyElementVisible(WebElement element, SoftAssert softAssert) {
        softAssert.assertTrue(isVisible(element, DEFAULT_TIMEOUT));
    }

    public void verifyElementVisible(WebElement element, int timeout) {
        Assert.assertTrue(isVisible(element, timeout));
    }

    public void verifyElementVisible(WebElement element, int timeout, SoftAssert softAssert) {
        softAssert.assertTrue(isVisible(element, timeout));
    }

    public void verifyElementNotVisible(WebElement element) {
        Assert.assertFalse(isVisible(element, DEFAULT_TIMEOUT));
    }

    public void verifyElementNotVisible(WebElement element, int timeout) {
        Assert.assertFalse(isVisible(element, timeout));
    }

    public void switchToWindowTitle(String title) {
        String currentWindow = driver.getWindowHandle();  //will keep current window to switch back
        for (String winHandle : driver.getWindowHandles()) {
            if (driver.switchTo().window(winHandle).getTitle().equals(title)) {
                //This is the one you're looking for
                break;
            } else {
                driver.switchTo().window(currentWindow);
                logger.error("Could not found windows with title: " + title);
            }
        }
    }

    public List<WebElement> waitForAllElementsVisible(List<WebElement> webElements, int timeout) {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(timeout));
        return wait.until(ExpectedConditions.visibilityOfAllElements(webElements));
    }

    public List<WebElement> waitForAllElementsVisible(List<WebElement> webElements) {
        return waitForAllElementsVisible(webElements, DEFAULT_TIMEOUT);
    }

    public void waitForAllElementsInvisible(List<WebElement> webElements, int timeout) {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(timeout));
        wait.until(ExpectedConditions.invisibilityOfAllElements(webElements));
    }

    public void waitForAllElementsInvisible(List<WebElement> webElements) {
        waitForAllElementsInvisible(webElements, DEFAULT_TIMEOUT);
    }

    public  List<WebElement> getAllElementsByXpath(String xpath) {
        return driver.findElements(By.xpath(xpath));
    }

    private boolean waitForUrlContains(String url, int timeOutInSeconds, int sleepInMillis) {
        logger.info("Wait for url contains: " + url);
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(timeOutInSeconds), Duration.ofMillis(sleepInMillis));

        ExpectedCondition<Boolean> expectedCondition = driverWait -> {
            String currentUrl = "";
            try {
                currentUrl = URLDecoder.decode(getCurrentUrl(), "UTF-8");
            } catch (UnsupportedEncodingException e) {
                logger.info(e.getMessage());
            }

            if (currentUrl != null && currentUrl.contains(url)) {
                logger.info("Current url is: {}", currentUrl);
                return true;
            } else {
                return false;
            }
        };
        return wait.until(expectedCondition);
    }

    public boolean waitForUrlContains(String url, int timeOutInSeconds) {
        return waitForUrlContains(url, timeOutInSeconds, 500);
    }

    public boolean waitForUrlContains(String url) {
        try {
            return waitForUrlContains(url, DEFAULT_TIMEOUT);
        } catch (TimeoutException ignored) {
            if (getCurrentUrl().contains(url)) {
                return true;
            }
            Assert.fail(String.format("Timeout waiting url contains [%s]%n\tActual URL is [%s]",
                    url, getCurrentUrl()));
            return false;
        }
    }

    public void waitForUrlRedirectsContains(String url) {
        waitForUrlContains(url, DEFAULT_TIMEOUT, 50);
    }

    public List<String> getWindowHandles() {
        return new ArrayList<>(driver.getWindowHandles());
    }

    public void waitForUrlChange(String url, int timeOutInSeconds) {
        logger.info("Wait for url different from: {}", url);
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(timeOutInSeconds));

        ExpectedCondition<Boolean> expectedCondition = driverWait -> {
            String currentUrl = getCurrentUrl();

            if (!currentUrl.equals(url)) {
                logger.info("Current url is: {}", currentUrl);
                return true;
            } else {
                return false;
            }
        };
        wait.until(expectedCondition);
    }

    public void waitForUrlChange(String url) {
        waitForUrlChange(url, DEFAULT_TIMEOUT);
    }

    public int getCurrentWindowIndex() {
        String currentWindowHandle = driver.getWindowHandle();
        int index = 0;
        for (String winHandle : driver.getWindowHandles()) {
            index = index + 1;
            if (winHandle.equalsIgnoreCase(currentWindowHandle)) {
                break;
            }
        }
        return index;
    }

    public void switchToWindowIndex(int index) {
        String handle = (String) driver.getWindowHandles().toArray()[index - 1];
        driver.switchTo().window(handle);
    }

    public void switchToWindow(String windowHandle) {
        driver.switchTo().window(windowHandle);
    }

    public void openUrlInNewTab(String url) {
        driver.executeScript("window.open();");
        switchToWindowTitle("");
        this.navigateToUrl(url);
        waitForPageLoaded();
    }

    public WebElement waitForElementPresent(By element, int timeout) {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(timeout));
        return wait.until(ExpectedConditions.presenceOfElementLocated(element));
    }

    public WebElement waitForElementPresent(By element) {
        return waitForElementPresent(element, DEFAULT_TIMEOUT);
    }

    public WebElement waitForElementPresentByXpath(String dynamicXpath) {
        return waitForElementPresentByXpath(dynamicXpath, DEFAULT_TIMEOUT);
    }

    public WebElement waitForElementPresentByXpath(String dynamicXpath, int timeout) {
        return waitForElementPresent(By.xpath(dynamicXpath), timeout);
    }

    public void dragAndDropElement(WebElement elementFrom, WebElement elementTo) {
        Actions actions = new Actions(driver);
        actions.dragAndDrop(elementFrom, elementTo).build().perform();
    }

    public boolean isNestedElementVisible(WebElement parentElement, By locator, int timeout) {
        boolean isNested = false;
        try {
            waitForNestedElementsVisible(parentElement, locator, timeout);
            isNested = true;
        } catch (TimeoutException ignored) {
            //ignored
        }
        return isNested;
    }

    public boolean isNestedElementVisible(WebElement parentElement, String childXpath) {
        return isNestedElementVisible(parentElement, By.xpath(childXpath), DEFAULT_TIMEOUT);
    }

    public boolean isNestedElementPresent(WebElement parentElement, By locator, int timeout) {
        boolean isNested = false;
        try {
            waitForNestedElementsPresent(parentElement, locator, timeout);
            isNested = true;
        } catch (TimeoutException ignored) {
            //ignored
        }
        return isNested;
    }

    public void acceptBrowserAlert() {
        acceptBrowserAlert(DEFAULT_TIMEOUT);
    }

    public void acceptBrowserAlert(int timeout) {
        try {
            WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(timeout));
            wait.until(ExpectedConditions.alertIsPresent());
            driver.switchTo().alert().accept();
        } catch (TimeoutException e) {
            logger.info("The alert is not presented: " + e.getMessage());
        }
    }

    public void dismissBrowserAlert() {
        dismissBrowserAlert(DEFAULT_TIMEOUT);
    }

    public void dismissBrowserAlert(int timeout) {
        try {
            WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(timeout));
            wait.until(ExpectedConditions.alertIsPresent());
            driver.switchTo().alert().dismiss();
        } catch (TimeoutException e) {
            logger.info("The alert is not presented: " + e.getMessage());
        }
    }

    public void clickUsingActions(WebElement element) {
        Actions actions = new Actions(driver);
        waitForElementClickable(element);
        actions.moveToElement(element).click(element).perform();
    }

    public void clickUsingActionsAtOffset(WebElement element, int xOffset, int yOffset) {
        Actions actions = new Actions(driver);
        waitForElementClickable(element);
        actions.moveToElement(element, xOffset, yOffset).click().perform();
    }

    /**
     * Close the current tab
     */
    public void closeCurrentTab() {
        int currentWindowIndex = getCurrentWindowIndex();
        JavascriptExecutor executor = driver;
        executor.executeScript("window.close();");
        if (!isSafariBrowser()) {
            switchToWindowIndex(currentWindowIndex - 1);
        } else {
            switchToWindow(getWindowHandles().get(0));
        }
    }

    public void closeOtherTabs() {
        String currentWindowHandle = getCurrentWindowHandle();
        List<String> windowHandles = getWindowHandles();

        windowHandles.remove(currentWindowHandle);
        for (String windowHandle : windowHandles) {
            driver.switchTo().window(windowHandle);
            driver.close();
        }
        driver.switchTo().window(currentWindowHandle);
    }

    public void closeAllTabsInBrowser() {
        Set<String> windowHandles = driver.getWindowHandles();
        for (String window : windowHandles) {
            driver.switchTo().window(window);
            driver.close();
        }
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

    public WebElement getFirstSelectedOption(WebElement element) {
        return new Select(element).getFirstSelectedOption();
    }

    public String getElementText(String elementXpath) {
        return getElementText(waitForElementPresentByXpath(elementXpath));
    }

    public String getElementText(String elementXpath, int timeout) {
        return getElementText(waitForElementPresentByXpath(elementXpath), timeout);
    }

    public String getElementText(WebElement element) {
        return getElementText(element, Constants.TIMEOUT_20S);
    }

    public String getElementText(WebElement element, int timeout) {
        return waitForElementVisible(element, timeout).getText().trim();
    }

    public String getInputValue(String inputXpath) {
        return getInputValue(waitForElementPresentByXpath(inputXpath));
    }

    public String getInputValue(WebElement element){
        return getInputValue(element, Constants.TIMEOUT_20S);
    }

    public String getInputValue(WebElement element, int timeout){
        return waitForElementVisible(element, timeout).getAttribute(Constants.ELEMENT_VALUE);
    }

    public List<String> getInnerTextFromListElements(List<WebElement> listElements) {
        return listElements.stream().map(e -> e.getAttribute(INNER_TEXT).trim()).collect(Collectors.toList());
    }

    /**
     * Removes empty strings from the given list.
     *
     * @param list The List of Strings from which to remove empty strings.
     * @return A new List<String> without empty strings.
     */
    public List<String> removeEmptyStringFromList(List<String> list) {
        List<String> nonEmptyList = new ArrayList<>();

        for (String str : list) {
            if (str != null && !str.isEmpty()) {
                nonEmptyList.add(str);
            }
        }

        return nonEmptyList;
    }

    public List<String> getTextFromListElements(List<WebElement> listElements) {
        return listElements.stream().map(e -> e.getText().trim()).collect(Collectors.toList());
    }

    public List<String> getTextFromListElements(By locator) {
        return getTextFromListElements(driver.findElements(locator));
    }

    /*
     * Return link status by sending a request with different request method
     * First, try to use OPTIONs. It's fast but sometimes does not work with some resources
     * Then, try to use GET. It's slow but work most of time
     */

    public boolean isLinkActive(String txtUrl) {
        if (HttpHelper.isLinkActive(txtUrl, "OPTIONS")) {
            return true;
        } else return HttpHelper.isLinkActive(txtUrl, "GET");
    }

    public WebElement waitForElementRefreshedAndClickable(WebElement element) {
        return waitForElementRefreshedAndClickable(element, DEFAULT_TIMEOUT);
    }

    public WebElement waitForElementRefreshedAndClickable(WebElement element, int timeOut) {
        return new WebDriverWait(driver, Duration.ofSeconds(timeOut))
                .until(ExpectedConditions.refreshed(ExpectedConditions.elementToBeClickable(element)));
    }

    public WebElement waitForElementRefreshedAndVisible(WebElement element) {
        return waitForElementRefreshedAndVisible(element, DEFAULT_TIMEOUT);
    }

    public boolean waitForElementIsStale(WebElement element, int timeout) {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(timeout));
        try {
            wait.until(ExpectedConditions.stalenessOf(element));
            logger.info(ExpectedConditions.stalenessOf(element).toString());
            return true;
        } catch (TimeoutException e) {
            return false;
        }
    }

    public WebElement waitForElementRefreshedAndVisible(WebElement element, int timeOut) {
        return new WebDriverWait(driver, Duration.ofSeconds(timeOut))
                .until(ExpectedConditions.refreshed(ExpectedConditions.visibilityOf(element)));
    }

    public void setWindowSize(int width, int height) {
        driver.manage().window().setSize(new Dimension(width, height));
    }

    public List<WebElement> waitForAllElementsPresent(By locator, int timeout) {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(timeout));
        return wait.until(ExpectedConditions.presenceOfAllElementsLocatedBy(locator));
    }

    public List<WebElement> waitForAllElementsPresent(String dynamicXpath) {
        return waitForAllElementsPresent(By.xpath(dynamicXpath), DEFAULT_TIMEOUT);
    }

    public List<WebElement> waitForAllElementsPresent(By locator) {
        return waitForAllElementsPresent(locator, DEFAULT_TIMEOUT);
    }

    public void waitForAlert(int timeout) {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(timeout));
        wait.until(ExpectedConditions.alertIsPresent());
    }

    public void waitForAlert() {
        this.waitForAlert(DEFAULT_TIMEOUT);
    }

    public void navigateToUrl(String url) {
        driver.navigate().to(url);
    }

    public void navigateBack() {
        logger.info("Navigate back");
        if (isFirefoxBrowser())
            navigateBackFirefox();
        else
            driver.navigate().back();

        waitForPageLoaded();
    }

    public void navigateBackFirefox() {
        try {
            // Set page load timeout to 5 seconds
            driver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(Constants.TIMEOUT_5S));
            driver.navigate().back();
            // Reset page load timeout to default 300 seconds
            driver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(Constants.TIMEOUT_300S));
        } catch (TimeoutException ignored) {
            logger.error("Navigate back timed out");
            // Reset page load timeout to default 300 seconds
            driver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(Constants.TIMEOUT_300S));
        }
    }

    public void navigateForward() {
        logger.info("Navigate forward");
        driver.navigate().forward();
        waitForPageLoaded();
    }

    public void switchToWindowUrl(String url) {
        Set<String> windowUrls = driver.getWindowHandles();
        List<String> winUrls = new ArrayList<>(windowUrls);
        for (int i = 0; i <= windowUrls.size(); i++) {
            if (i == windowUrls.size()) {
                logger.info("Could not found windows with url: " + url);
            }
            if (driver.switchTo().window(winUrls.get(i)).getCurrentUrl().contains(url)) {
                logger.info("This is the one we're looking for");
                break;
            }
        }
    }

    public void verifyLinkOpenInNewTabWork(WebElement lnkToCheck, WebElement elmToCheckInOpenedPage) {
        String currentWindowHandle = getCurrentWindowHandle();
        List<String> windowHandles = getWindowHandles();
        clickOnElement(lnkToCheck);
        switchToNewWindow(windowHandles);
        waitForPageLoaded();
        verifyElementVisible(elmToCheckInOpenedPage);
        closeCurrentTab();
        switchToWindow(currentWindowHandle);
    }

    public void verifyLinkOpenInCurrentTabWork(WebElement lnkToCheck, WebElement elmToCheckInOpenedPage) {
        waitForElementVisible(lnkToCheck);
        String currentUrl = driver.getCurrentUrl();
        clickOnVisibleElement(lnkToCheck);
        waitForPageLoaded();
        verifyElementVisible(elmToCheckInOpenedPage);
        navigateToUrl(currentUrl);
    }

    public void verifyNestedElementVisible(WebElement element, String childXpath) {
        Assert.assertTrue(isNestedElementVisible(element, childXpath));
    }

    public void waitForJQueryToLoad(int timeout) {
        (new WebDriverWait(driver, Duration.ofSeconds(timeout))).until(driverWait -> {
            JavascriptExecutor js = (JavascriptExecutor) driverWait;
            return (Boolean) js.executeScript("return !!window.jQuery && window.jQuery.active == 0");
        });
    }

    public boolean isElementAttributeContains(WebElement element, String attribute, String value, int timeout) {
        boolean isContains = false;
        try {
            waitForElementAttributeContains(element, attribute, value, timeout);
            isContains = true;
        } catch (TimeoutException ignored) {
            //ignored
        }
        return isContains;
    }

    public boolean isElementAttributeContains(WebElement element, String attribute, String value) {
        return isElementAttributeContains(element, attribute, value, DEFAULT_TIMEOUT);
    }

    public String getCurrentUrl() {
        return driver.getCurrentUrl();
    }

    public String getUrlOriginByJs() {
        JavascriptExecutor jsExecutor = (JavascriptExecutor) driver;
        return (String) jsExecutor.executeScript("return window.location.origin");
    }

    public void sendKeysByAction(WebElement element, String value) {
        Actions actions = new Actions(driver);
        element.clear();
        actions.click(element).pause(1000).sendKeys(value).perform();
    }

    public void switchToDefaultContent() {
        driver.switchTo().defaultContent();
    }

    public void switchToFirstWindow() {
        List<String> listWindows = new ArrayList<>(driver.getWindowHandles());
        driver.switchTo().window(listWindows.get(0));
    }

    public void clickWithJavascript(WebElement webElement, int timeout) {
        JavascriptExecutor jsExecutor = (JavascriptExecutor) driver;
        jsExecutor.executeScript(String.format("var el=arguments[0]; setTimeout(function() { el.click(); }, %s);", timeout), webElement);
        try {
            Thread.sleep(200);
        } catch (InterruptedException ignored) {
            Thread.currentThread().interrupt();
        }
    }

    public void verifyCurrentURLIsCorrect(String url) {
        logger.info("Verify current URL is: {}", url);
        Assert.assertTrue(this.waitForUrlContains(url),
                String.format("Expected %s but found %s", url, driver.getCurrentUrl()));
    }

    public void verifyElementAttributeNotExist(String dynamicXpath, String attribute, int timeout) {
        Assert.assertNull(waitForElementVisible(dynamicXpath, timeout).getAttribute(attribute));
    }

    public String getElementAttribute(WebElement element, String attribute) {
        return element.getAttribute(attribute);
    }

    public void verifyElementAttributeNotExist(String dynamicXpath, String attribute) {
        verifyElementAttributeNotExist(dynamicXpath, attribute, DEFAULT_TIMEOUT);
    }

    public void waitForNumberOfElementToBe(By element, int number) {
        waitForNumberOfElementToBe(element, number, DEFAULT_TIMEOUT);
    }

    public void waitForNumberOfElementToBe(By element, int number, int timeout) {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(timeout));
        wait.until(ExpectedConditions.numberOfElementsToBe(element, number));
    }

    public String getBrowserName() {
        return driver.getCapabilities().getBrowserName().toLowerCase();
    }

    public boolean isSafariBrowser() {
        return getBrowserName().contains(Browser.SAFARI.browserName());
    }

    public boolean isChromeBrowser() {
        return getBrowserName().contains(Browser.CHROME.browserName());
    }

    public boolean isFirefoxBrowser() {
        return getBrowserName().contains(Browser.FIREFOX.browserName());
    }

    public void acceptAlert() {
        Actions action = new Actions(driver);
        action.sendKeys(Keys.ESCAPE).perform();
    }

    public void waitForPageToLoad() {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(DEFAULT_TIMEOUT));
        int retryCount = 0;

        while (retryCount < DEFAULT_RETRY_COUNT) {
            try {
                wait.until(ExpectedConditions.visibilityOfElementLocated(By.tagName("body")));
                return;
            } catch (StaleElementReferenceException e) {
                // Retry the wait
                retryCount++;
                logger.error("StaleElementReferenceException occurred. Retrying...");
            }
        }
        throw new PageLoadTimeoutException("Failed to wait for the page to load after multiple retries.");
    }

    public class PageLoadTimeoutException extends RuntimeException {
        public PageLoadTimeoutException(String message) {
            super(message);
        }
    }

    /**
     * Extracts the text between two delimiters from the given WebElement.
     *
     * @param delimiter1 The first delimiter used to split the text.
     * @param delimiter2 The second delimiter used to split the text.
     * @param element    The WebElement containing the text.
     * @return The extracted text between the delimiters, or an empty string if not found.
     */
    public String extractTextBetweenDelimiters(String delimiter1, String delimiter2, WebElement element) {
        String resultText = "";

        try {
            String membershipDetailsText = waitForElementVisible(element).getText();
            String[] parts = membershipDetailsText.split(delimiter1);

            if (parts.length > 1) {
                String expirationInfo = parts[1].trim();
                String[] infoParts = expirationInfo.split(delimiter2);

                if (infoParts.length > 0) {
                    resultText = infoParts[0].trim();
                }
            }
        } catch (NoSuchElementException e) {
            logger.error("Element not found while retrieving string", e);
        } catch (StaleElementReferenceException e) {
            logger.error("Stale element reference while retrieving string", e);
        } catch (Exception e) {
            logger.error("Error occurred while retrieving string", e);
        }

        return resultText;
    }

    public WebElement elementWithExpectedText(String expectedText) {
        return waitForElementVisible(String.format(WEB_FMT_TEXT, expectedText));
    }

    public boolean isTextNotDisplayedOnPage(String text) {
        List<WebElement> elementList = driver.findElements(By.xpath(String.format(WEB_FMT_TEXT, text)));
        return elementList.isEmpty();
    }

    public void verifyTextIsNotDisplayedOnPage(String textToVerify) {
        Assert.assertTrue(isTextNotDisplayedOnPage(textToVerify), String.format("The text \"%s\" is displayed", textToVerify));
    }

    public boolean clickElementByXPath(String xpath) {
        try {
            WebElement element = waitForElementPresent(By.xpath(xpath), Constants.TIMEOUT_5S);
            scrollToElementByJavaScript(element);
            clickOnElement(element);
            return true;
        } catch (WebDriverException e) {
            logger.info("Could not click element {}: {}", xpath, e.getMessage());
            return false;
        }
    }

    public String getPlatform() {
        return Objects.requireNonNull(driver.getCapabilities().getCapability("platformName")).toString();
    }

    public boolean isIOS() {
        return getPlatform().equalsIgnoreCase("ios");
    }

    public boolean isAndroid() {
        return getPlatform().equalsIgnoreCase("Android");
    }

    public void verifyInnerTextVisible(String expectedText, WebElement element) {
        String actualText = waitForElementVisible(element, DEFAULT_TIMEOUT).getAttribute(INNER_TEXT).trim();
        Assert.assertTrue(actualText.contains(expectedText),
                String.format(ASSERTION_TEXT, actualText, expectedText));
    }

    public void verifyElementSelected(WebElement element) {
        Assert.assertTrue(waitForElementVisible(element).isSelected(), String.format("Element [%s] is not selected",
                element.getText()));
    }

    public void verifyElementSelected(WebElement element, SoftAssert softAssert) {
        softAssert.assertTrue(waitForElementVisible(element).isSelected(), String.format("Element [%s] is not selected",
                element.getText()));
    }

    public void verifyElementEnabled(WebElement element) {
        Assert.assertTrue(isElementEnable(element), String.format("Element [%s] is disabled",
                element.getText()));
    }

    public void verifyElementEnabled(WebElement element, SoftAssert softAssert) {
        softAssert.assertTrue(isElementEnable(element), String.format("Element [%s] is disabled",
                element.getText()));
    }

    public void verifyElementDisabled(WebElement element) {
        Assert.assertEquals(element.getAttribute(Constants.ELEMENT_DISABLED), "true",
                "Expected element has attribute disabled with value disabled");
    }

    public void verifyElementDisabled(WebElement element, SoftAssert softAssert) {
        softAssert.assertEquals(element.getAttribute(Constants.ELEMENT_DISABLED), "true",
                "Expected element has attribute disabled with value disabled");
    }

    public WebElement getElementByExpectedNormalizedText(String expectedText) {
        String xpath = String.format(WEB_NORMALIZED_TEXT, expectedText);
        return waitForElementVisible(xpath);
    }

    public WebElement getElementByLinkText(String expectedText) {
        String xpath = String.format(LINK_TEXT, expectedText);
        return waitForElementVisible(xpath);
    }

    //region String Properties
    private Properties stringProperties;

    public Properties getStringProperties() {
        return stringProperties;
    }

    public void setStringProperties(Properties stringProperties) {
        this.stringProperties = stringProperties;
    }
    // endregion

    // region Common actions for form elements
    public String processParameter(String input) {
        return com.example.automation.core.helper.StringUtils.processParameter(input, getStringProperties());
    }

    public void clickOnInputThenPressTab(WebElement element) {
        waitForElementVisible(element);
        element.click();
        pressTabKey();
    }

    public void pressTabKey() {
        pressKey(Keys.TAB);
    }

    public void pressESCKey() {
        pressKey(Keys.ESCAPE);
    }

    public void pressKey(Keys key) {
        Actions actions = new Actions(driver);
        actions.sendKeys(key).perform();
    }

    public void clickOnInputThenPressTab(String elementXpath) {
        WebElement element = waitForElementVisible(elementXpath);
        clickOnInputThenPressTab(element);
    }

    /**
     * Wait until combo box enabled then select option
     * @param cboXpath     Combo box xpath
     * @param opt          Option name to be selected
     */
    public void selectComboBoxWhenEnabled(String cboXpath, String opt){
        waitForElementIsEnabled(cboXpath);
        selectComboBox(cboXpath, opt);
    }

    /**
     * Select for a combo box
     * @param dropdownXpath     Combo box xpath
     * @param optionValue       Option name to be selected
     */
    public void selectComboBox(String dropdownXpath, String optionValue) {
        selectComboBox(waitForElementPresentByXpath(dropdownXpath, Constants.TIMEOUT_20S), optionValue);
    }

    /**
     * Select for a dropdown list. And auto remove the previously selected option.
     * @param dropdownXpath     Dropdown list xpath
     * @param optionValue       Option name to be selected
     */
    public void selectDropdownList(String dropdownXpath, String optionValue) {
        clickClearDropDownList(dropdownXpath);
        selectDropdownList(
                waitForElementPresentByXpath(dropdownXpath, Constants.TIMEOUT_20S),
                optionValue
        );
    }

    /**
     * Select for a combo box
     * @param cboElement    Combo box element
     * @param optionValue   Option name to be selected
     */
    public void selectComboBox(WebElement cboElement, String optionValue) {
        waitForElementVisible(cboElement, Constants.TIMEOUT_20S).click();
        String optionXpath = String.format("//ul[contains(@class, 'select__options')]//*[normalize-space(.)='%s']", optionValue);
        clickOnElement(waitForElementPresentByXpath(optionXpath));
    }

    /**
     * Select for a dropdown list. You MUST BE REMOVED the previously selected option first.
     * @param dropdownXpath     Dropdown list xpath
     * @param optionValue       Option name to be selected
     */
    public void selectDropdownList(WebElement dropdownXpath, String optionValue) {
        waitForElementVisible(dropdownXpath, Constants.TIMEOUT_20S).click();
        String optXpath = String.format("//*[contains(@class, 'search-select')]//*[contains(@class, 'result-list')]//*[text()='%s']", optionValue);
        WebElement optionElement = waitForElementPresentByXpath(optXpath);
        clickOnElement(optionElement);
    }

    /**
     * Find and try click button X to clear data of given xpath of an input
     * If button X not found, this step will be skipped
     *
     * @param xpath     Input xpath
     */
    public void clickClearInputByXpath(String xpath) {
        String btnClearXpath = String.format("%s/../..%s", xpath, BTN_X_XPATH);
        if(isVisible(btnClearXpath, Constants.TIMEOUT_2S)) {
            WebElement btnClear = waitForElementVisible(btnClearXpath);
            btnClear.click();
        }
    }

    /**
     * Find and try click button X to clear data of given xpath of a dropdown list
     * If button X not found, this step will be skipped
     *
     * @param xpath     Dropdown xpath
     */
    public void clickClearDropDownList(String xpath) {
        String btnClearXpath = String.format("%s/..%s", xpath, BTN_X_XPATH);
        if(isVisible(btnClearXpath, Constants.TIMEOUT_2S)) {
            WebElement btnClear = waitForElementVisible(btnClearXpath);
            btnClear.click();
        }
    }

    /**
     * Clear existing text and enter new text to input element
     * @param inputXpath    Input element xpath
     * @param option        Text to be entered
     */
    public void enterToInput(String inputXpath, String option) {
        sendKeyOnElementByXpath(inputXpath, option);
    }

    public void enterSearchKeyForDropdownList(String ddlXpath, String key) {
        WebElement ddlElement = waitForElementVisible(ddlXpath, Constants.TIMEOUT_2S);
        clickOnElement(ddlXpath);
        ddlElement.clear();
        ddlElement.sendKeys(key);
    }


    public void selectRandomElement(List<WebElement> options){
        WebElement selectedItem = options.get(RANDOM.nextInt(options.size()));
        String selectedItemText = getElementText(selectedItem);
        logger.info("Random Selected: {}", selectedItemText);
        clickOnElement(selectedItem);
    }
    //endregion
}