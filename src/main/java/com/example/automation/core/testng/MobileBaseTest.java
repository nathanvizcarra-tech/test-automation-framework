package com.example.automation.core.testng;

import com.example.automation.core.common.CommonActions;
import com.example.automation.core.helper.Constants;
import com.example.automation.core.helper.CustomException;
import com.example.automation.core.mobiledriver.MobileCapabilities;
import com.example.automation.core.mobiledriver.MobileDriverPool;
import com.example.automation.core.page.MobileBasePage;
import io.appium.java_client.AppiumDriver;
import io.appium.java_client.InteractsWithApps;
import org.openqa.selenium.WebDriverException;
import org.testng.Assert;
import org.testng.ITestContext;
import org.testng.ITestResult;
import org.testng.annotations.AfterSuite;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.BeforeTest;

import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.util.ArrayList;
import java.util.List;


public abstract class MobileBaseTest extends AbstractBaseTest {

    protected AppiumDriver mobileDriver;

    // TestNG 7.11+ no longer injects ITestContext/ISuite into @BeforeSuite, so suite setup runs per <test>.
    @BeforeTest(alwaysRun = true)
    public void initMobileSuite(ITestContext context) {
        initMobileTest(context.getSuite());
    }

    @BeforeMethod
    @Override
    public void beforeTest(ITestContext context, ITestResult result) {
        try {
            loadTestParameters(context);
            mobileDriver = startMobileWebApplication(runType, appiumServerName);
            initBeforeTest(mobileDriver);
            initPages();

            if (remoteWebDriver == null) {
                remoteWebDriver = mobileDriver;
            }
        } catch (ArrayIndexOutOfBoundsException e) {
            logger.error("The format of the testcase is not correct. Please help to check.");
            throw CustomException.wrap(e);
        } catch (Exception e) {
            throw CustomException.wrap(e);
        }
    }

    @Override
    protected void initPages() {
        initPagesOfType(MobileBasePage.class, page -> page.init(mobileDriver));
    }

    @AfterSuite
    public void afterSuite() {
    }

    @Override
    public void loadUrl(String url) {
        mobileDriver.get(profile(url));
    }

    @Override
    public void navigateToUrl(String url) {
        mobileDriver.navigate().to(url);
    }

    public AppiumDriver startMobileWebApplication(String name, String appiumServer) {
        MobileDriverPool driverPool = MobileDriverPool.get();

        if (Constants.getInstance().getRunmode().equalsIgnoreCase(Constants.KOBITON)) {
            if (driverPool.getAllDrivers().isEmpty()) {
                mobileDriver = TestHelper.getMobileDriver(name, appiumServer);
            } else {
                mobileDriver = driverPool.getAllDrivers().get(driverPool.getAllDrivers().size() - 1);
                CommonActions.holdOn(Constants.TIMEOUT_5S);
            }
        } else {
            mobileDriver = TestHelper.getMobileDriver(name, appiumServer);
        }

        if (mobileDriver == null) {
            Assert.fail("MobileDriver is not created successfully");
        }
        return mobileDriver;
    }

    public void terminateApp(AppiumDriver driver) {
        logger.info("Terminate App");
        InteractsWithApps interactsWithApps = (InteractsWithApps) driver;
        try {
            interactsWithApps.terminateApp(MobileCapabilities.startApp);
        } catch (WebDriverException ignored) {
            logger.error("Error when terminating app");
            CommonActions.holdOn(Constants.TIMEOUT_30S);
        }
    }

    public void activateApp(AppiumDriver driver) {
        InteractsWithApps interactsWithApps = (InteractsWithApps) driver;
        interactsWithApps.activateApp(MobileCapabilities.startApp);
    }

    public boolean isIOS(AppiumDriver driver) {
        return getPlatformName(driver).equalsIgnoreCase(Constants.IOS);
    }

    public boolean isKobiton(AppiumDriver driver) {
        return getKobitonSessionId(driver) != null;
    }

    public String getPlatformName(AppiumDriver driver) {
        return driver.getCapabilities().getCapability("platformName").toString();
    }

    public String getKobitonSessionId(AppiumDriver driver) {
        try {
            return driver.getCapabilities().getCapability("appium:kobitonSessionId").toString();
        } catch (NullPointerException ignored) {
            return null;
        }
    }
}
