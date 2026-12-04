package com.example.automation.core.testng;

import org.testng.IAlterSuiteListener;
import org.testng.xml.XmlSuite;
import org.testng.xml.XmlTest;

import java.util.List;

public class ThreadCountChanger implements IAlterSuiteListener {
    @Override
    public void alter(List<XmlSuite> suites) {
        int count = Integer.parseInt(System.getProperty("threadCount", "-1"));
        if (count <= 0) {
            return;
        }
        for (XmlSuite suite : suites) {
            suite.setThreadCount(count);
            for (XmlTest text : suite.getTests()) {
                text.setThreadCount(count);
            }
        }
    }
}
