package com.example.automation.core.controls;

import com.example.automation.core.page.BasePage;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.remote.RemoteWebDriver;

public class DropDownBase extends BasePage {

    public DropDownBase(RemoteWebDriver webDriver) {
        super.driver = webDriver;
    }

    public DropDownBase(RemoteWebDriver webDriver, String optionXpath) {
        super.driver = webDriver;
        this.optionXpath = optionXpath;
    }

    private String optionXpath;

    private String getOptionXpath() {
        return optionXpath;
    }

    public void setOptionXpath(String optionXpath) {
        this.optionXpath = optionXpath;
    }

    private WebElement getOption(String option) {
        String elementXpath = String.format(getOptionXpath(), option);
        return waitForElementPresentByXpath(elementXpath);
    }

    public void selectOptionInDropDown(WebElement ddlToSelect, String option) {
        clickOnVisibleElement(ddlToSelect);
        WebElement elementToSelect = this.getOption(option);
        scrollToElementByJavaScript(elementToSelect);
        clickOnVisibleElement(elementToSelect);
    }
}
