package com.example.automation.core.test.testcases.unit;

import com.example.automation.core.helper.StringUtils;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Properties;

/**
 * Offline unit tests for framework helpers. They need no browser, device or network and run with
 * the unit-tests suite: mvn test -Dmaven.test.skip=false -Dsurefire.suiteXmlFiles=src/test/resources/testsuites/unit/unit-tests.xml
 */
public class StringUtilsTest {

    @Test
    public void generateEmailAliasAddressAddsSuffix() {
        Assert.assertEquals(StringUtils.generateEmailAliasAddress("qa.user@example.com", "run42"),
                "qa.user+run42@example.com");
    }

    @Test
    public void randomEmailConcatenatesParts() {
        Assert.assertEquals(StringUtils.randomEmail("qa.user", "@example.com", 123L), "qa.user123@example.com");
    }

    @Test
    public void updateUrlBaseEnvReplacesEnvironment() {
        Assert.assertEquals(StringUtils.updateUrlBaseEnv("https://staging.example.com/app", "staging", "www"),
                "https://www.example.com/app");
    }

    @Test
    public void convertToListSplitsOnDelimiterAndTrimsSingleSpaces() {
        Assert.assertEquals(StringUtils.convertToList("a, b,c", ","), Arrays.asList("a", "b", "c"));
        Assert.assertEquals(StringUtils.convertToList("line1\nline2"), Arrays.asList("line1", "line2"));
        Assert.assertEquals(StringUtils.convertToList("", ","), Collections.emptyList());
    }

    @Test
    public void generateCombinationsReturnsAllNonEmptySubsets() {
        List<List<String>> combinations = StringUtils.generateCombinations(Arrays.asList("A", "B", "C"));
        Assert.assertEquals(combinations.size(), 7);
        Assert.assertTrue(combinations.contains(Arrays.asList("A", "B", "C")));
    }

    @Test
    public void numberConversions() {
        Assert.assertEquals(StringUtils.convertStringTo2DigitNumber("3.14159"), "3.14");
        Assert.assertEquals(StringUtils.convertStringToInteger("Total: 42 items"), 42);
        Assert.assertEquals(StringUtils.removeNonNumberCharsFromString("$1,234.50"), "123450");
        Assert.assertEquals(StringUtils.removeNonNumberCharsExceptDot("$1,234.50"), "1234.50");
    }

    @Test(expectedExceptions = IllegalArgumentException.class)
    public void convertStringToIntegerFailsWithoutDigits() {
        StringUtils.convertStringToInteger("no digits");
    }

    @Test
    public void xpathExpressionQuotesSafely() {
        Assert.assertEquals(StringUtils.xpathExpression("plain"), "'plain'");
        Assert.assertEquals(StringUtils.xpathExpression("it's"), "\"it's\"");
        Assert.assertEquals(StringUtils.xpathExpression("it's \"quoted\""), "concat('it',\"'\",'s \"quoted\"')");
    }

    @Test
    public void substringHelpers() {
        Assert.assertEquals(StringUtils.substringBetween("id=[123]", "[", "]"), "123");
        Assert.assertNull(StringUtils.substringBetween("no brackets", "[", "]"));
        Assert.assertEquals(StringUtils.extractSubstringAfter("Order:", "Order: 98765"), "98765");
        Assert.assertEquals(StringUtils.extractSubstringAfter("Missing:", "Order: 98765"), "");
        Assert.assertEquals(StringUtils.removeSpecialCharacters("a-b_c d!1"), "abcd1");
    }

    @Test
    public void randomStringsHaveRequestedLength() {
        Assert.assertEquals(StringUtils.randomString(12).length(), 12);
        Assert.assertTrue(StringUtils.randomNumberic(8).matches("\\d{8}"));
        Assert.assertTrue(StringUtils.randomAlphabetic(6).matches("[A-Za-z]{6}"));
    }

    @Test
    public void processParameterReplacesTranslationKeys() {
        Properties strings = new Properties();
        strings.setProperty("greeting", "Hello");
        Assert.assertEquals(StringUtils.processParameter("{trans_key:greeting} world", strings), "Hello world");
    }
}
