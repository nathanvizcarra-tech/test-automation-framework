package com.example.automation.core.test.testcases.sample.web;

import com.example.automation.core.test.pageobjects.web.sample.ExampleHomePage;
import com.example.automation.core.test.testcases.base.WebBaseTest;
import com.example.automation.core.testng.DataProviderFactory;
import org.testng.annotations.Test;

import java.util.Map;

/**
 * Sample data-driven UI test.
 * <p>
 * Naming convention: {@code TC_<priority>_<PROJECT>_<AREA>_<MODULE>_<NUMBER>_<Description>}. The
 * "excelData" data provider uses parts 2-5 of the method name ({@code SAMPLE_WEB_HOME_001}) as the key
 * in src/test/resources/data/TestDataNew.json, which points to the Excel file and sheet holding the rows.
 */
public class TS_T1_SAMPLE_WEB_HOME_001_VerifyHomePageIsDisplayed extends WebBaseTest {

    private final ExampleHomePage exampleHomePage = new ExampleHomePage();

    @Test(dataProvider = "excelData", dataProviderClass = DataProviderFactory.class)
    public void TC_T1_SAMPLE_WEB_HOME_001_VerifyHomePageIsDisplayed(Map<String, String> data) {
        this.loadUrl(BASE_URL);

        exampleHomePage.verifyPageTitle(data.get("expectedTitle"));
        exampleHomePage.verifyHeadingText(data.get("expectedHeading"));
    }
}
