package com.example.automation.core.test.listener;

import com.example.automation.core.helper.LogHelper;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.events.WebDriverListener;

/**
 * Example WebDriver event listener: logs navigation and clicks at debug level.
 * Registered for every new driver by {@link EventListener}.
 */
public class WebDriverEventListener implements WebDriverListener {

	private static final LogHelper logger = LogHelper.getInstance();

	@Override
	public void beforeGet(WebDriver driver, String url) {
		logger.debug("Navigating to {}", url);
	}

	@Override
	public void beforeClick(WebElement element) {
		logger.debug("Clicking {}", element);
	}
}
