package com.example.automation.core.test.pageobjects.web.sample;

import com.example.automation.core.page.BasePage;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.testng.Assert;

/**
 * Sample page object. Replace the locators and methods with the ones of your own application.
 * <p>
 * Page objects extend {@link BasePage}; fields annotated with {@link FindBy} are initialised
 * automatically when the page is declared as a field of a test class extending BaseTest.
 */
public class ExampleHomePage extends BasePage {

    @FindBy(css = "h1")
    private WebElement lblHeading;

    public void verifyPageTitle(String expectedTitle) {
        waitForPageLoaded();
        Assert.assertEquals(driver.getTitle(), expectedTitle, "Page title is not correct");
    }

    public void verifyHeadingText(String expectedHeading) {
        waitForElementVisible(lblHeading);
        Assert.assertEquals(lblHeading.getText().trim(), expectedHeading, "Page heading is not correct");
    }
}
