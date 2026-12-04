package com.example.automation.core.test.testcases.demo.web;

import com.example.automation.core.test.pageobjects.web.demo.LoginPage;
import com.example.automation.core.test.testcases.base.WebBaseTest;
import org.testng.Assert;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

/** Demo UI tests against https://the-internet.herokuapp.com/login (profile: demo.properties). */
public class LoginTest extends WebBaseTest {

    private final LoginPage loginPage = new LoginPage();

    @Test(description = "A valid user can log in and log out")
    public void validUserCanLogInAndOut() {
        navigateToUrl(profile(BASE_URL) + "/login");

        loginPage.loginAs(profile("DEMO_USERNAME"), profile("DEMO_PASSWORD"));

        Assert.assertTrue(loginPage.getFlashMessage().startsWith("You logged into a secure area!"),
                "Unexpected message after a valid login: " + loginPage.getFlashMessage());
        Assert.assertTrue(loginPage.isLogoutButtonDisplayed(), "Logout button is not displayed");

        loginPage.logout();
        Assert.assertTrue(loginPage.getFlashMessage().startsWith("You logged out of the secure area!"),
                "Unexpected message after logging out: " + loginPage.getFlashMessage());
    }

    @DataProvider(name = "invalidCredentials")
    public Object[][] invalidCredentials() {
        return new Object[][]{
                {"wronguser", "SuperSecretPassword!", "Your username is invalid!"},
                {"tomsmith", "wrong-password", "Your password is invalid!"},
                {"", "", "Your username is invalid!"},
        };
    }

    @Test(dataProvider = "invalidCredentials", description = "Invalid credentials show the right error")
    public void invalidCredentialsShowError(String username, String password, String expectedError) {
        navigateToUrl(profile(BASE_URL) + "/login");

        loginPage.loginAs(username, password);

        Assert.assertEquals(loginPage.getFlashMessage(), expectedError);
    }
}
