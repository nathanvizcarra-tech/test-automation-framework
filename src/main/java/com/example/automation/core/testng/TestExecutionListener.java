package com.example.automation.core.testng;

import com.example.automation.core.helper.LogHelper;
import com.example.automation.core.mobiledriver.AppiumServer;
import com.example.automation.core.mobiledriver.MobileDriverPool;
import com.example.automation.core.webdriver.WebDriverPool;
import org.openqa.selenium.remote.RemoteWebDriver;
import org.testng.IExecutionListener;
import org.testng.IHookCallBack;
import org.testng.IHookable;
import org.testng.ITestContext;
import org.testng.ITestListener;
import org.testng.ITestResult;
import org.testng.SkipException;

import java.util.Map;

/**
 * Framework-wide TestNG hooks (registered through META-INF/services):
 * <ul>
 *   <li>skips data rows whose {@code executeTest} column is {@code skip};</li>
 *   <li>captures a screenshot when a UI test fails;</li>
 *   <li>reports a retried test once, using its last result;</li>
 *   <li>closes every browser, device session and the local Appium server when the run ends.</li>
 * </ul>
 */
public class TestExecutionListener implements IExecutionListener, ITestListener, IHookable {

    private static final LogHelper logger = LogHelper.getInstance();
    private static final String EXECUTE_COLUMN = "executeTest";

    @Override
    public void run(IHookCallBack callBack, ITestResult result) {
        if (isMarkedToSkip(callBack.getParameters())) {
            String reason = "Skipped: the data row has " + EXECUTE_COLUMN + "=skip";
            logger.info(reason);
            result.setThrowable(new SkipException(reason));
            result.setStatus(ITestResult.SKIP);
            return;
        }
        callBack.runTestMethod(result);
    }

    private static boolean isMarkedToSkip(Object[] parameters) {
        return parameters != null && parameters.length > 0
                && parameters[0] instanceof Map<?, ?> row
                && "skip".equalsIgnoreCase(String.valueOf(row.get(EXECUTE_COLUMN)));
    }

    @Override
    public synchronized void onTestFailure(ITestResult result) {
        if (!(result.getInstance() instanceof AbstractBaseTest test) || test.isAPITest()) {
            return;
        }
        String method = result.getMethod().getMethodName().trim();
        RemoteWebDriver driver = test.getRemoteWebDriver();
        if (driver == null) {
            logger.info("{} failed before a browser was started; no screenshot", method);
            return;
        }
        TestHelper.takeScreenShot(method, driver);
    }

    @Override
    public void onFinish(ITestContext context) {
        // With retries a test can fail several times or fail and later pass; keep only its final outcome.
        context.getFailedTests().getAllResults().removeIf(failure -> {
            var method = failure.getMethod();
            return context.getFailedTests().getResults(method).size() > 1
                    || !context.getPassedTests().getResults(method).isEmpty();
        });
    }

    @Override
    public void onExecutionFinish() {
        logger.info("Run finished: closing browsers and devices");
        MobileDriverPool.get().quitAll();
        AppiumServer.quitAppiumLocalService();
        WebDriverPool.get().quitAll();
    }
}
