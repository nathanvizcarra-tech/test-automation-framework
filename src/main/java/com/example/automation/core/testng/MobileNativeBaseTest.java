package com.example.automation.core.testng;

import com.example.automation.core.common.CommonActions;
import com.example.automation.core.helper.Constants;
import com.example.automation.core.helper.CustomException;
import com.example.automation.core.mobiledriver.MobileDriverPool;
import com.example.automation.core.page.NativeBasePage;
import io.appium.java_client.AppiumDriver;
import org.openqa.selenium.support.ui.ExpectedCondition;
import io.appium.java_client.remote.SupportsContextSwitching;
import org.openqa.selenium.WebDriverException;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.ITestContext;
import org.testng.ITestResult;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.AfterSuite;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.BeforeTest;

import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

public abstract class MobileNativeBaseTest extends MobileBaseTest {

    protected AppiumDriver mobileNativeDriver;

    private static final String NATIVE_APP_VIEW = "NATIVE_APP";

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
            mobileNativeDriver = startNativeApplication(runType, appiumServerName);
            launchApplication();
            initBeforeTest(mobileNativeDriver);
            initPages();
        } catch (ArrayIndexOutOfBoundsException e) {
            logger.error("The format of the testcase is not correct. Please help to check.");
            throw CustomException.wrap(e);
        } catch (Exception e) {
            throw CustomException.wrap(e);
        }
    }

    @Override
    protected void initPages() {
        initPagesOfType(NativeBasePage.class, page -> page.init(mobileNativeDriver));
    }

    @AfterMethod(alwaysRun = true)
    @Override
    public synchronized void afterMethod(ITestResult result) {
        closeNativeApplication();
    }

    @AfterSuite
    public void afterSuite() {
    }

    @Override
    public void loadUrl(String url) {
        mobileNativeDriver.get(profile(url));
    }

    public void closeNativeApplication() {
        MobileDriverPool driverPool = MobileDriverPool.get();
        driverPool.quitAll();
    }

    public void launchApplication() {
        logger.info("Launch App");
        activateApp(mobileNativeDriver);
    }

    public void restartApplication() {
        logger.info("Terminate App App");
        terminateApp(mobileNativeDriver);

        logger.info("Launch App");
        activateApp(mobileNativeDriver);
    }

    public AppiumDriver startNativeApplication(String name, String appiumServer) {
        MobileDriverPool driverPool = MobileDriverPool.get();

        if (Constants.getInstance().getRunmode().equalsIgnoreCase(Constants.KOBITON)) {
            if (driverPool.getAllDrivers().isEmpty()) {
                return TestHelper.getMobileDriver(name, appiumServer);
            } else {
                mobileNativeDriver = driverPool.getAllDrivers().get(driverPool.getAllDrivers().size() - 1);
                launchApplication();
                CommonActions.holdOn(Constants.TIMEOUT_5S);
                //switch to Native context after launch app
                ((SupportsContextSwitching) mobileNativeDriver).context(NATIVE_APP_VIEW);
                return mobileNativeDriver;
            }
        } else {
            return TestHelper.getMobileDriver(name, appiumServer);
        }
    }
}

