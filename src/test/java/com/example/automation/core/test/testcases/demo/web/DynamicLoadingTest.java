package com.example.automation.core.test.testcases.demo.web;

import com.example.automation.core.test.pageobjects.web.demo.DynamicLoadingPage;
import com.example.automation.core.test.testcases.base.WebBaseTest;
import org.testng.Assert;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

/** Demo UI test: waits for content that is rendered asynchronously. */
public class DynamicLoadingTest extends WebBaseTest {

    private final DynamicLoadingPage dynamicLoadingPage = new DynamicLoadingPage();

    @DataProvider(name = "examples")
    public Object[][] examples() {
        return new Object[][]{
                {"1"}, // element is on the page but hidden
                {"2"}, // element is added to the DOM after loading
        };
    }

    @Test(dataProvider = "examples", description = "Text appears once loading finishes")
    public void textAppearsAfterLoading(String example) {
        navigateToUrl(profile(BASE_URL) + "/dynamic_loading/" + example);

        String result = dynamicLoadingPage.start().waitForResultText();

        Assert.assertEquals(result, "Hello World!");
    }
}
