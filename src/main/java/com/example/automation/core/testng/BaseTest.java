package com.example.automation.core.testng;

import com.example.automation.core.helper.Constants;
import org.openqa.selenium.WebDriver;
import org.testng.ITestContext;
import org.testng.ITestResult;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.BeforeTest;

public abstract class BaseTest extends AbstractBaseTest {

    protected WebDriver webDriver;

    // TestNG 7.11+ no longer injects ITestContext/ISuite into @BeforeSuite, so suite setup runs per <test>.
    @BeforeTest(alwaysRun = true)
    public void loadProfile(ITestContext context) {
        getProfileProperties(context.getSuite());
    }

    @BeforeMethod
    @Override
    public void beforeTest(ITestContext context, ITestResult result) {
        loadTestParameters(context);
        setTestBrowser();
        setSeleniumServer();
        getIsAPITestFromProperty();
        if (isAPITest()) {
            return; // API tests need no browser
        }

        String browser = parametersTest.get(Constants.BROWSER_NAME_PARAMETER);
        String server = parametersTest.get(Constants.SELENIUM_SERVER_PARAMETER);
        webDriver = TestHelper.getDriver(browser, server);
        remoteWebDriver = TestHelper.getRemoteDriver(browser, server);
        logger.info("{} session {} ready", browser, remoteWebDriver.getSessionId());

        if (!browser.contains("headless")) {
            webDriver.manage().window().maximize();
        }
        initPages();
    }
}

