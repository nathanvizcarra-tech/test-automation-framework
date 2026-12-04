package com.example.automation.core.helper;

import java.security.SecureRandom;
import java.text.DateFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Month;
import java.time.Period;
import java.time.format.DateTimeFormatter;
import java.time.format.TextStyle;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class DateTimeHelper {

    private static final LogHelper logger = LogHelper.getInstance();
    private static final int DEFAULT_MIN_DAYS = 1;
    private static final int DEFAULT_MAX_DAYS = 365;

    private DateTimeHelper() {
        // Do nothing
    }

    public static String getTimeStamp(String format) {
        SimpleDateFormat sdf = new SimpleDateFormat(format);
        return sdf.format(new Date());
    }

    public static long getCurrentTimeInMillis() {
        return new Date().getTime() / 10000;
    }

    public static String getTimeStamp() {
        return getTimeStamp("yyyyMMddHHmmss").trim()
                .replace("/", "")
                .replace(":", "")
                .replace(" ", "");
    }

    public static boolean validateTime(String time) {
        Pattern p = Pattern.compile("(1[012]|[0-9]):[0-5][0-9](\\s)?(?i)(AM|PM)");
        Matcher m = p.matcher(time);
        return m.matches();
    }

    public static String generateUniqueString() {
        return new SimpleDateFormat("yyyyMMddHHmmss").format(new Date());
    }

    public static int calculateAge(String year, String month, String day) {
        LocalDate birthDate = LocalDate.of(Integer.parseInt(year), Integer.parseInt(month), Integer.parseInt(day));
        LocalDate now = LocalDate.now();
        return Period.between(birthDate, now).getYears();
    }

    public static Date getYesterday() {
        final Calendar cal = Calendar.getInstance();
        cal.add(Calendar.DATE, -1);
        return cal.getTime();
    }

    public static Date getTomorrow() {
        final Calendar cal = Calendar.getInstance();
        cal.add(Calendar.DATE, 1);
        return cal.getTime();
    }

    public static String getDateTimeFormat(String format, String timezone) {
        Date date = new Date();
        DateFormat df = new SimpleDateFormat(format);
        df.setTimeZone(TimeZone.getTimeZone(timezone));
        return df.format(date);
    }

    private static int randBetween(int start, int end) {
        SecureRandom rand = new SecureRandom();
        return start + rand.nextInt((end - start) + 1);
    }

    public static GregorianCalendar randomDateOfBirth() {
        GregorianCalendar gregorianCalendar = new GregorianCalendar();
        int year = randBetween(1900, 2010);
        gregorianCalendar.set(Calendar.YEAR, year);
        int dayOfYear = randBetween(1, gregorianCalendar.getActualMaximum(Calendar.DAY_OF_YEAR));
        gregorianCalendar.set(Calendar.DAY_OF_YEAR, dayOfYear);
        logger.info((gregorianCalendar.get(Calendar.MONTH) + 1) + "-" + gregorianCalendar.get(Calendar.DAY_OF_MONTH) + "-" + gregorianCalendar.get(Calendar.YEAR));
        return gregorianCalendar;
    }

    public static String convertMonthToText(int month) {
        return Month.of(month).getDisplayName(TextStyle.FULL, Locale.US);
    }

    public static int convertMonthToNumber(String month) {
        try {
            Date date = new SimpleDateFormat("MMMM").parse(month);
            Calendar cal = Calendar.getInstance();
            cal.setTime(date);
            return cal.get(Calendar.MONTH);
        } catch (ParseException e) {
            logger.fail(e.getMessage());
            return -1;
        }
    }

    public static String getCurrentDateWithFormat(String format) {
        DateTimeFormatter dtf = DateTimeFormatter.ofPattern(format);
        LocalDate localDate = LocalDate.now();
        return dtf.format(localDate);
    }

    /**
     * Returns a formatted date string for a past date based on the provided format and a random number of days to subtract.
     *
     * @param format            the desired date format (e.g., "yyyy-MM-dd")
     * @param maxDaysToSubtract the maximum number of days to subtract
     * @return the formatted past date as a string
     */
    public static String getPastDateWithFormat(String format, int maxDaysToSubtract) {
        DateTimeFormatter dtf = DateTimeFormatter.ofPattern(format);
        int daysToSubtract = NumberUtils.getRandomNumberInRange(DEFAULT_MIN_DAYS, maxDaysToSubtract);
        LocalDate pastDate = LocalDate.now().minusDays(daysToSubtract);
        return dtf.format(pastDate);
    }

    /**
     * Returns a formatted date string for a past date based on the provided format and a default range of 1 to 365 days.
     *
     * @param format the desired date format (e.g., "yyyy-MM-dd")
     * @return the formatted past date as a string
     */
    public static String getPastDateWithFormat(String format) {
        return getPastDateWithFormat(format, DEFAULT_MAX_DAYS);
    }

    /**
     * Returns a formatted date string for a future date based on the provided format and a random number of days to add.
     *
     * @param format       the desired date format (e.g., "yyyy-MM-dd")
     * @param maxDaysToAdd the maximum number of days to add
     * @return the formatted future date as a string
     */
    public static String getFutureDateWithFormat(String format, int maxDaysToAdd) {
        DateTimeFormatter dtf = DateTimeFormatter.ofPattern(format);
        int daysToAdd = NumberUtils.getRandomNumberInRange(DEFAULT_MIN_DAYS, maxDaysToAdd);
        LocalDate futureDate = LocalDate.now().plusDays(daysToAdd);
        return dtf.format(futureDate);
    }

    /**
     * Returns a formatted date string for a future date based on the provided format and a default range of 1 to 365 days.
     *
     * @param format the desired date format (e.g., "yyyy-MM-dd")
     * @return the formatted future date as a string
     */
    public static String getFutureDateWithFormat(String format) {
        return getFutureDateWithFormat(format, DEFAULT_MAX_DAYS);
    }

    public static String getUTCDateTimeWithFormat(String format) {
        TimeZone tz = TimeZone.getTimeZone("UTC");
        DateFormat df = new SimpleDateFormat(format);
        df.setTimeZone(tz);
        return df.format(new Date());
    }

    public static String getUTCDateTimeInISO8601() {
        return getUTCDateTimeWithFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'");
    }

    public static int getCurrentYear() {
        LocalDate date = LocalDate.now();
        return date.getYear();
    }

    /**
     * Calculates the next date by adding a given number of months to the input date.
     *
     * @param inputDate   The input date in the specified date format.
     * @param monthsToAdd The number of months to add to the input date.
     * @param dateFormat  The format of the input date (e.g., "yyyy-MM-dd").
     * @return The next date after adding the specified number of months.
     */
    public static String getNextDateByMonthsWithFormat(String inputDate, int monthsToAdd, String dateFormat) {
        // Parse the input date using a formatter
        DateTimeFormatter dtf = DateTimeFormatter.ofPattern(dateFormat);
        LocalDate startDate = LocalDate.parse(inputDate, dtf);

        // Calculate the next date
        LocalDate nextDate = startDate.plus(monthsToAdd, ChronoUnit.MONTHS);

        return dtf.format(nextDate);
    }

    /**
     * Converts a date string from one format to another.
     *
     * @param dateString   The date string to convert.
     * @param sourceFormat The format of the input date string.
     * @param targetFormat The desired format for the converted date string.
     * @return The converted date string in the target format.
     */
    public static String convertDateFormat(String dateString, String sourceFormat, String targetFormat) {
        DateTimeFormatter sourceFormatter = DateTimeFormatter.ofPattern(sourceFormat);
        DateTimeFormatter targetFormatter = DateTimeFormatter.ofPattern(targetFormat);

        LocalDate date = LocalDate.parse(dateString, sourceFormatter);
        return date.format(targetFormatter);
    }

    /**
     * Converts a given date-time string from one format to another.
     *
     * @param dateTimeString The date-time string to be converted.
     * @param sourceFormat   The format of the input date-time string.
     * @param targetFormat   The desired format for the output date-time string.
     * @return The converted date-time string in the target format.
     */
    public static String convertDateTimeFormat(String dateTimeString, String sourceFormat, String targetFormat) {
        DateTimeFormatter sourceFormatter = DateTimeFormatter.ofPattern(sourceFormat);
        DateTimeFormatter targetFormatter = DateTimeFormatter.ofPattern(targetFormat);

        LocalDateTime dateTime = LocalDateTime.parse(dateTimeString, sourceFormatter);
        return dateTime.format(targetFormatter);
    }

    public static LocalDate convertStringToDate(String dateString, String sourceFormat) {
        DateTimeFormatter sourceFormatter = DateTimeFormatter.ofPattern(sourceFormat);
        return LocalDate.parse(dateString, sourceFormatter);
    }

    /**
     * Get formatted date parts (date and time) from a given date string in given format param after parsed to "dd MMMM yyyy".
     * Example: "25 Dec 2023" -> ["25", "December", "2023"]
     *
     * @param date   The input date string.
     * @param format The source format of the input date string.
     * @return An array containing the formatted date and time parts.
     */
    public static String[] getFormattedDateParts(String date, String format) {
        String formattedDate = convertDateFormat(date, format, Constants.UI_FULL_DATETIME_FORMAT);
        return formattedDate.split(" ");
    }

    /**
     * Get formatted date parts (date and time) from a given date string in format UI_DATETIME_FORMAT ("dd MMM yyyy").
     * Example: "25 Dec 2023" -> ["25", "December", "2023"]
     *
     * @param date The input date string.
     * @return An array containing the formatted date and time parts.
     */
    public static String[] getFormattedDate(String date) {
        return getFormattedDateParts(date, Constants.UI_DATETIME_FORMAT);
    }

    /**
     * Get last 2 characters of a year string
     * 
     * @param year is the year string
     * @return last 2 characters of the year string as String.
     * If the year string has less than 2 characters, return the original year string.
     */
    public static String getYear2Chars(String year) {
        return year.length() >= 2 ? year.substring(year.length() - 2) : year;
    }
}

