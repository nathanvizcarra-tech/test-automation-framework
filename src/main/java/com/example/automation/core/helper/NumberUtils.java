package com.example.automation.core.helper;

import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.Date;

public class NumberUtils {

    private NumberUtils() {
    }

    public static double stringToDouble(String text) {
        return Double.parseDouble(text);
    }

    public static String doubleToString(double number) {
        return String.valueOf(number);
    }

    public static double convertMetersToFeet(double meters) {
        // ft = m * 3.2808
        return meters * 3.2808;
    }

    public static double convertFeetToMeters(double feet) {
        // m = ft / 3.2808
        return feet / 3.2808;
    }

    public static double convertCelsiusToFahrenheit(double celsius) {
        // °F =°C * 1.8000+ 32.00
        return celsius * 1.8 + 32.0;
    }

    public static double convertFahrenheitToCelsius(double fahrenheit) {
        // °C = (°F - 32) / 1.8000
        return (fahrenheit - 32.0) / 1.8000;
    }

    public static double convertKilogramsToPounds(double kilograms) {
        // lb = kg * 2.2046
        return kilograms * 2.2046;
    }

    public static double convertPoundsToKilograms(double pounds) {
        // kg = lb / 2.2046
        return pounds / 2.2046;
    }

    public static double convertLitersToCubicFeet(double liters) {
        // ft³ = L * 0.035315
        return liters * 0.035315;
    }

    public static double convertCubicFeetToLiters(double cubeFeet) {
        // L = ft³ / 0.035315
        return cubeFeet / 0.035315;
    }

    public static double convertBarToPoundForcePerSquareInch(double bar) {
        // psi = bar * 14.504
        return bar * 14.504;
    }

    public static double convertPoundForcePerSquareInchToBar(double psi) {
        // bar = psi / 14.504
        return psi / 14.504;
    }

    public static int stringToInteger(String text) {
        return Integer.parseInt(text);
    }

    public static long randomNum() {
        return (new Date().getTime() % 100000);
    }

    /**
     * Generates a random integer number within the specified range.
     *
     * @param min The minimum value of the range (inclusive).
     * @param max The maximum value of the range (inclusive).
     * @return A random integer number within the specified range.
     */
    public static int getRandomNumberInRange(int min, int max) {
        SecureRandom random;
        try {
            random = SecureRandom.getInstanceStrong();
        } catch (NoSuchAlgorithmException e) {
            // If we can't get a strong SecureRandom instance, fall back to a less secure option.
            random = new SecureRandom();
        }

        return random.nextInt(max - min + 1) + min;
    }

    /**
     * Generates a random integer number within the specified range, excluding a specific number.
     *
     * @param min The minimum value of the range (inclusive).
     * @param max The maximum value of the range (inclusive).
     * @param exclude The number to be excluded from the range.
     * @return A random integer number within the specified range, excluding the specified number.
     */
    public static int getRandomNumberInRangeExcludingNumber(int min, int max, int exclude) {
        if (min >= max) {
            throw new IllegalArgumentException("Max must be greater than min");
        }
        if (exclude < min || exclude > max) {
            throw new IllegalArgumentException("Exclude must be within the range");
        }
        if (max - min == 1 && (min == exclude || max == exclude)) {
            throw new IllegalArgumentException("Range too small to exclude the specified number");
        }

        int randomNumber;
        do {
            randomNumber = getRandomNumberInRange(min, max);
        } while (randomNumber == exclude);

        return randomNumber;
    }

}