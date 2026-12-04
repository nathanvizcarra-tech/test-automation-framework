# Test Automation Framework — Selenium · Appium · REST Assured · TestNG

[![CI](https://github.com/nathanvizcarra-tech/test-automation-framework/actions/workflows/ci.yml/badge.svg)](https://github.com/nathanvizcarra-tech/test-automation-framework/actions/workflows/ci.yml)
![Java 21](https://img.shields.io/badge/Java-21-blue)
![Selenium 4](https://img.shields.io/badge/Selenium-4-43B02A)
![License: MIT](https://img.shields.io/badge/License-MIT-yellow)

One Java framework for **web, mobile and API** test automation, built on TestNG. It covers the plumbing that
every test suite needs (thread-safe driver management, page objects, data-driven tests, retries, reporting, CI)
so test code stays short and readable.

## Highlights

| Area | What's included |
|---|---|
| **Web** | Chrome, Firefox, Edge, Safari; runs locally (Selenium Manager fetches drivers) or on a Selenium Grid |
| **Mobile** | Android & iOS native apps and mobile browsers via Appium, on local devices or a device cloud (Kobiton) |
| **API** | REST Assured service wrappers with request/response logging |
| **Design** | Page Object Model, thread-local driver pool for parallel runs, explicit waits, WebDriver event listeners |
| **Data-driven** | TestNG data providers, plus an Excel/JSON-indexed provider keyed by test-case id |
| **Reliability** | Automatic retry of failed tests (`maxRetry`), screenshots on failure |
| **Reporting** | TestNG/Surefire reports, ReportPortal integration (results, logs, screenshots), S3 upload helper |
| **Helpers** | Excel, PDF, e-mail (IMAP), Google Sheets, JSON, string/number/date utilities |
| **CI** | GitHub Actions (unit, API and headless web jobs + nightly run), Jenkins pipeline examples |

## Quick start

Requirements: **JDK 21**, **Maven 3.9+**, and Chrome for the web demo.

```bash
git clone https://github.com/nathanvizcarra-tech/test-automation-framework.git
cd test-automation-framework

# 1. Framework unit tests (offline, ~5 s)
mvn test

# 2. API demo against https://jsonplaceholder.typicode.com
mvn test -DsuiteXmlFile=src/test/resources/testsuites/demo/demo-api.xml

# 3. Web demo against https://the-internet.herokuapp.com (headless Chrome)
mvn test -DsuiteXmlFile=src/test/resources/testsuites/demo/demo-web.xml "-DbrowserName=chrome (headless)"
```

Reports are written to `target/surefire-reports/` (open `index.html`).

### Run on a Selenium Grid

```bash
docker compose up -d                       # Selenium standalone Chrome on :4444 (live view: http://localhost:7900)
mvn test -DsuiteXmlFile=src/test/resources/testsuites/demo/demo-web.xml -DseleniumServer=http://localhost:4444
```

### Useful options

| Property | Default | Meaning |
|---|---|---|
| `suiteXmlFile` | unit tests | TestNG suite to run |
| `browserName` | `chrome` | `chrome`, `firefox`, `edge`, `safari`, `chrome (headless)`, `firefox (headless)` |
| `seleniumServer` | `local` | `local`, or a Grid URL such as `http://localhost:4444` |
| `profile` | `staging.properties` | Environment profile in `src/test/resources/profiles/` |
| `isAPITest` | `false` | `true` skips starting a browser (also settable as a suite parameter) |
| `maxRetry` | `0` | Re-run failed tests up to N times |
| `rp.enable` | `false` | Send results to ReportPortal |

## How it fits together

```
 Test class (extends BaseTest)                 Suite XML  ──►  profile (URLs, data)
   │  @Test methods use page objects / services
   ▼
 Page objects (extend BasePage)   Service wrappers (extend ApiServices)
   │  locators + actions             │  REST Assured requests
   ▼                                 ▼
 AbstractBasePage: explicit waits, clicks, typing, scrolling, frames, windows, …
   │
   ▼
 WebDriverPool / MobileDriverPool: one driver per thread, created by browser/device factories,
                                   local or remote, decorated with WebDriver event listeners
   │
   ▼
 Listeners: retry, screenshots on failure, ReportPortal, logging
```

### Example: page object + test

```java
public class LoginPage extends BasePage {
    @FindBy(id = "username") private WebElement txtUsername;
    @FindBy(id = "password") private WebElement txtPassword;
    @FindBy(css = "button[type='submit']") private WebElement btnLogin;
    @FindBy(id = "flash") private WebElement lblFlash;

    public LoginPage loginAs(String username, String password) {
        waitForElementVisible(txtUsername).sendKeys(username);
        txtPassword.sendKeys(password);
        clickOnElement(btnLogin);
        return this;
    }

    public String getFlashMessage() {
        return waitForElementVisible(lblFlash).getText().replace("×", "").trim();
    }
}

public class LoginTest extends WebBaseTest {
    private final LoginPage loginPage = new LoginPage();   // initialised automatically

    @DataProvider
    public Object[][] invalidCredentials() {
        return new Object[][]{
                {"wronguser", "SuperSecretPassword!", "Your username is invalid!"},
                {"tomsmith", "wrong-password", "Your password is invalid!"},
        };
    }

    @Test(dataProvider = "invalidCredentials")
    public void invalidCredentialsShowError(String user, String password, String expectedError) {
        navigateToUrl(profile(BASE_URL) + "/login");
        loginPage.loginAs(user, password);
        Assert.assertEquals(loginPage.getFlashMessage(), expectedError);
    }
}
```

The full demo tests live in
[`testcases/demo`](src/test/java/com/example/automation/core/test/testcases/demo) and
[`pageobjects/web/demo`](src/test/java/com/example/automation/core/test/pageobjects/web/demo).

## Project layout

| Path | Purpose |
|---|---|
| `src/main/java/.../core` | The framework: driver pools and factories, base pages, base tests, listeners, helpers |
| `src/test/java/.../core/test` | Page objects, service wrappers and test cases (demo, samples, unit tests) |
| `src/test/resources/profiles` | Environment profiles (`demo`, `staging`, `production`) |
| `src/test/resources/testsuites` | TestNG suites (`unit`, `demo`, `sample`) |
| `src/test/resources/data`, `testdatanew` | Excel test data and the test-case-id → sheet index |
| `.github/workflows/ci.yml` | GitHub Actions pipeline |
| `*.JenkinsFile` | Jenkins pipeline examples (web, mobile, API) |

See [AutomationNewStructure.md](AutomationNewStructure.md) for the full tree.

## Excel-driven tests

Name the method `TC_<priority>_<PROJECT>_<AREA>_<MODULE>_<NUMBER>_<Description>` and use the `excelData` provider:

```java
@Test(dataProvider = "excelData", dataProviderClass = DataProviderFactory.class)
public void TC_T1_SAMPLE_WEB_HOME_001_VerifyHomePageIsDisplayed(Map<String, String> data) { ... }
```

The provider looks up `SAMPLE_WEB_HOME_001` in `src/test/resources/data/TestDataNew.json`, which points to an Excel
file and sheet; each row becomes one test run. See the `sample` suites for working examples.

## Mobile

Set `mobileRunType` (`native_Android`, `native_iOS`, `chrome_Android`, `safari_iOS`) and `mobileRunMode`
(`Local` or `Kobiton`) in `profiles/default.properties`. Local runs start an Appium 2 server automatically; device ids
come from environment variables (see [Secrets](#secrets)). Mobile suites need real devices or emulators, so they are
not part of CI.

## Reporting with ReportPortal

The TestNG listener and a Logback appender send results, logs and screenshots to ReportPortal when
`-Drp.enable=true`. Configure the endpoint and project in `src/main/resources/reportportal.properties` and pass the
API key on the command line (`-Drp.uuid=...`). After a run, the launch URL is written to `report.txt` for CI
notifications.

## Secrets

Nothing secret is committed; values come from the environment or the command line.

| Secret | How to provide it |
|---|---|
| AWS S3 upload | `AWS_ACCESS_KEY_ID`, `AWS_SECRET_ACCESS_KEY`, `AWS_REGION`, `AWS_S3_BUCKET` |
| Local devices | `IOS_DEVICE_UDID`, `ANDROID_DEVICE_UDID`, `ANDROID_DEVICE_NAME`, `XCODE_ORG_ID` |
| Kobiton | Copy `src/test/resources/kobiton/Credential.example.json` to `Credential.json` (git-ignored) |
| Google Sheets | Service-account key at `src/test/resources/data/google-sheet-credentials.json` (git-ignored) |
| ReportPortal | `-Drp.uuid=<api key>` |
| Jenkins → MS Teams | Jenkins credential exposed as `TEAMS_WEBHOOK_URL` |

## Tech stack

Java 21 · Maven · TestNG 7 · Selenium 4 · Appium Java client 10 · REST Assured 7 · Logback · ReportPortal ·
Apache POI · AWS SDK v2 · GitHub Actions · Docker

## License

[MIT](LICENSE)
