package com.example.automation.core.testng;

import org.testng.IRetryAnalyzer;
import org.testng.ITestResult;

public class Retry implements IRetryAnalyzer {
    private int count = 0;
    private static String MAX_RETRY = "0";

    @Override
    public boolean retry(ITestResult iTestResult) {
        String maxRetryValue = System.getProperty("maxRetry", MAX_RETRY);
        int maxRetry = Integer.parseInt(maxRetryValue);

        if (!iTestResult.isSuccess()) {
            if (count < maxRetry) {
                count++;
                iTestResult.setStatus(ITestResult.FAILURE);
                return true;
            } else {
                iTestResult.setStatus(ITestResult.FAILURE);
            }
        } else {
            iTestResult.setStatus(ITestResult.SUCCESS);
        }
        return false;
    }
}
