package com.example.automation.core.test.listener;

import com.example.automation.core.webdriver.WebDriverPool;
import org.testng.IExecutionListener;

public class EventListener implements IExecutionListener {
    @Override
    public void onExecutionStart() {
        WebDriverPool webDriverPool = WebDriverPool.get();
        webDriverPool.addListener(new WebDriverEventListener());
    }

    @Override
    public void onExecutionFinish() {
//        Do nothing
    }
}
