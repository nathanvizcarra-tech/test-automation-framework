package com.example.automation.core.test.testcases.sample.api;

import com.example.automation.core.helper.Constants;
import com.example.automation.core.test.ws.SampleApiServices;
import com.example.automation.core.testng.BaseTest;
import com.example.automation.core.testng.DataProviderFactory;
import io.restassured.response.Response;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.util.Map;

/**
 * Sample data-driven API test. Run with -DisAPITest=true (or set isAPITest=true in
 * profiles/default.properties) so that no browser is started.
 * Test data: src/test/resources/data/TestDataAPI.json -> testdatanew/sample/api/SAMPLE_API_Data.xlsx
 */
public class TS_T1_SAMPLE_API_STATUS_001_VerifyBaseUrlReturnsExpectedStatus extends BaseTest {

    @Test(dataProvider = "excelData", dataProviderClass = DataProviderFactory.class)
    public void TC_T1_SAMPLE_API_STATUS_001_VerifyBaseUrlReturnsExpectedStatus(Map<String, String> data) {
        String url = profile(Constants.API_BASE_URL) + data.get("path");

        Response response = SampleApiServices.getResource(url);

        Assert.assertEquals(response.getStatusCode(), Integer.parseInt(data.get("expectedStatus")),
                "Unexpected status code for " + url);
    }
}
