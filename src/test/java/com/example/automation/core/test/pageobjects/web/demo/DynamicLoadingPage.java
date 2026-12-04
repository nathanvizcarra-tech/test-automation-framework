package com.example.automation.core.test.pageobjects.web.demo;

import com.example.automation.core.page.BasePage;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;

/**
 * https://the-internet.herokuapp.com/dynamic_loading/1 and /2: content appears a few seconds
 * after clicking Start. Shows explicit waits instead of fixed sleeps.
 */
public class DynamicLoadingPage extends BasePage {

    private static final int LOADING_TIMEOUT_SECONDS = 15;

    @FindBy(css = "#start button")
    private WebElement btnStart;

    @FindBy(id = "finish")
    private WebElement lblFinish;

    public DynamicLoadingPage start() {
        clickOnElement(btnStart);
        return this;
    }

    public String waitForResultText() {
        return waitForElementVisible(lblFinish, LOADING_TIMEOUT_SECONDS).getText().trim();
    }
}
