package com.example.automation.core.test.testcases.unit;

import com.example.automation.core.helper.NumberUtils;
import org.testng.Assert;
import org.testng.annotations.Test;

public class NumberUtilsTest {

    private static final double DELTA = 0.01;

    @Test
    public void unitConversionsRoundTrip() {
        Assert.assertEquals(NumberUtils.convertMetersToFeet(10), 32.808, DELTA);
        Assert.assertEquals(NumberUtils.convertFeetToMeters(NumberUtils.convertMetersToFeet(18)), 18, DELTA);
        Assert.assertEquals(NumberUtils.convertCelsiusToFahrenheit(100), 212, DELTA);
        Assert.assertEquals(NumberUtils.convertFahrenheitToCelsius(32), 0, DELTA);
        Assert.assertEquals(NumberUtils.convertPoundsToKilograms(NumberUtils.convertKilogramsToPounds(5)), 5, DELTA);
    }

    @Test
    public void parsing() {
        Assert.assertEquals(NumberUtils.stringToInteger("42"), 42);
        Assert.assertEquals(NumberUtils.stringToDouble("2.5"), 2.5, DELTA);
        Assert.assertEquals(NumberUtils.doubleToString(2.5), "2.5");
    }

    @Test
    public void randomNumberInRangeStaysInRange() {
        for (int i = 0; i < 50; i++) {
            int value = NumberUtils.getRandomNumberInRange(3, 7);
            Assert.assertTrue(value >= 3 && value <= 7, "Out of range: " + value);
        }
    }

    @Test
    public void randomNumberExcludingNeverReturnsExcluded() {
        for (int i = 0; i < 50; i++) {
            Assert.assertNotEquals(NumberUtils.getRandomNumberInRangeExcludingNumber(1, 3, 2), 2);
        }
    }

    @Test(expectedExceptions = IllegalArgumentException.class)
    public void randomNumberExcludingRejectsInvalidRange() {
        NumberUtils.getRandomNumberInRangeExcludingNumber(5, 5, 5);
    }
}
