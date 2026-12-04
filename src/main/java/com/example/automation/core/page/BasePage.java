package com.example.automation.core.page;

import com.example.automation.core.helper.Constants;
import org.openqa.selenium.*;
import org.openqa.selenium.remote.RemoteWebDriver;

import java.util.HashMap;
import java.util.Map;

public class BasePage extends AbstractBasePage {
    protected Map<String, String> translations = new HashMap<>();
    protected Map<String, Object> translationsObject = new HashMap<>();


	/** Binds this page to the test's browser and resolves its {@code @FindBy} fields. Called by the base test. */
	public void init(WebDriver driver) {
		if (!(driver instanceof RemoteWebDriver remote)) {
			throw new IllegalArgumentException("Pages need a RemoteWebDriver, got " + driver.getClass().getName());
		}
		this.driver = remote;
		initElements(remote);
		logger.debug("{} ready", getClass().getSimpleName());
	}

	public void refreshPage() {
		logger.info("Refresh page if having slow connectivity");
		driver.navigate().refresh();
		waitForPageLoaded();
	}

	/**
	 * Waits for an element to become visible with retry mechanism.
	 * If the element is not visible within the specified timeout, it retries by refreshing the page.
	 *
	 * @param element The WebElement to wait for visibility.
	 */
	public void waitForElementVisibleWithRetry(WebElement element) {
		int retryCount = 0;

		while (retryCount < DEFAULT_RETRY_COUNT) {
			try {
				waitForElementVisible(element, Constants.TIMEOUT_30S);
				return;
			} catch (TimeoutException | StaleElementReferenceException e) {
				// Retry by refreshing the page
				logger.error("Element is not shown. Retry refreshing the page to check.");
				refreshPage();
				retryCount++;
			}
		}
	}

	/**
	 Ensures that the page is completely loaded by refreshing the page if the specified element is invisible.
	 If the element is still invisible after the page refresh, waits for the element to become visible.
	 @param element The WebElement used to check the page load status.
	 */
	public void makeSurePageLoadCompletely(WebElement element) {
		waitForElementVisibleWithRetry(element);
	}


    /**
     *
     * @return Map of website translations with String values
     */
    public Map<String, String> getWebsiteTranslationsAsString() {
        return translations;
    }

    /**
     * Sets the website translations with String values.
     * @param websiteTranslationsAsString Map of website translations with String values
     */
    public void setWebsiteTranslationsAsString(Map<String, String> websiteTranslationsAsString) {
        this.translations = websiteTranslationsAsString;
    }

    /**
     *
     * @return Map of website translations with Object values
     */
    public Map<String, Object> getTranslationsObject() {
        return translationsObject;
    }

    /**
     * Sets the website translations with Object values.
     * @param translationsObject Map of website translations with Object values
     */
    public void setTranslationsObject(Map<String, Object> translationsObject) {
        this.translationsObject = translationsObject;
    }

}
