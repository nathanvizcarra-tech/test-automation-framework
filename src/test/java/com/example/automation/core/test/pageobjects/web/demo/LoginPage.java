package com.example.automation.core.test.pageobjects.web.demo;

import com.example.automation.core.page.BasePage;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;

/** Login form at https://the-internet.herokuapp.com/login */
public class LoginPage extends BasePage {

    @FindBy(id = "username")
    private WebElement txtUsername;

    @FindBy(id = "password")
    private WebElement txtPassword;

    @FindBy(css = "button[type='submit']")
    private WebElement btnLogin;

    @FindBy(id = "flash")
    private WebElement lblFlash;

    @FindBy(css = "a[href='/logout']")
    private WebElement btnLogout;

    public LoginPage loginAs(String username, String password) {
        waitForElementVisible(txtUsername).clear();
        txtUsername.sendKeys(username);
        txtPassword.clear();
        txtPassword.sendKeys(password);
        clickOnElement(btnLogin);
        return this;
    }

    /** Text of the green/red banner shown after submitting the form, without the close "×". */
    public String getFlashMessage() {
        return waitForElementVisible(lblFlash).getText().replace("×", "").trim();
    }

    public boolean isLogoutButtonDisplayed() {
        return waitForElementVisible(btnLogout).isDisplayed();
    }

    public void logout() {
        clickOnElement(btnLogout);
    }
}
