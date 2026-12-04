# Automation Structure

```
|__/main/java/com/example/automation/core      (framework - reuse as is)
   |__/aws               S3 upload/delete helpers (AWS SDK v2)
   |__/common            CommonActions, EmailServices (IMAP)
   |__/controls          Table/drop-down helpers
   |__/entity            DeviceInfo, EnvironmentInfo
   |__/helper            Constants, Excel/JSON/PDF/String/Date helpers, LogHelper, ...
   |__/mobiledriver
   |   |__AppiumCapabilities        Appium capability names
   |   |__AppiumServer
   |   |__Kobiton
   |   |__MobileCapabilities
   |   |__MobileDriverPool          one Appium session per run type per thread, with start-up retries
   |__/page
   |   |__AbstractBasePage
   |   |__BasePage
   |   |__MobileBasePage
   |   |__NativeBasePage
   |__/testng
   |   |__AbstractBaseTest
   |   |__AnnotationTransformer      (retry support)
   |   |__BaseTest
   |   |__DataProviderFactory        ("excelData" data provider)
   |   |__MobileBaseTest
   |   |__MobileNativeBaseTest
   |   |__TestExecutionListener
   |   |__TestHelper
   |__/webdriver
   |   |__BrowserOptions             browser configurations by name
   |   |__DriverLauncher             starts sessions locally or on a Selenium Grid
   |   |__WebDriverPool              one driver per thread, event-listener decoration
   |__/ws
       |__WebServicesBase
|__/test
   |__/java/com/example/automation/core/test   (your project code)
       |__/listener                   WebDriver event listeners
       |__/ws
       |   |__ApiServices             generic REST Assured helpers
       |   |__PostsApiServices        demo: jsonplaceholder /posts
       |   |__SampleApiServices       one class per API under test
       |__/pageobjects
       |   |__web
       |       |__demo
       |       |   |__LoginPage
       |       |   |__DynamicLoadingPage
       |       |__sample
       |       |   |__ExampleHomePage
       |       |__<area>
       |           |__<Page Object>
       |__/testcases
           |__base
           |   |__WebBaseTest         shared helpers for your web tests
           |__demo                    runnable demos against public practice sites
           |   |__web                 LoginTest, DynamicLoadingTest
           |   |__api                 PostsApiTest
           |__sample                  Excel-driven examples
           |   |__web
           |   |   |__TS_T1_SAMPLE_WEB_HOME_001_VerifyHomePageIsDisplayed
           |   |__api
           |       |__TS_T1_SAMPLE_API_STATUS_001_VerifyBaseUrlReturnsExpectedStatus
           |__unit                    offline tests of framework helpers
           |__<area>
               |__web
                   |__<module>
   |__/resources
       |__/data
       |   |__TestDataNew.json        test-case-id -> Excel file/sheet (UI tests)
       |   |__TestDataAPI.json        test-case-id -> Excel file/sheet (API tests)
       |__/profiles
       |   |__default.properties
       |   |__demo.properties
       |   |__production.properties
       |   |__staging.properties
       |__/testdatanew
       |   |__sample
       |       |__web/SAMPLE_WEB_Data.xlsx
       |       |__api/SAMPLE_API_Data.xlsx
       |   |__<area>
       |       |__web/<AREA>_<MODULE>_Data.xlsx
       |__/testsuites
           |__unit/unit-tests.xml
           |__demo/demo-web.xml
           |__demo/demo-api.xml
           |__sample/sample-web.xml
           |__sample/sample-api.xml
           |__<area>/<module>-web-full-regression.xml
           |__<area>/<module>-web-baseline.xml
```
