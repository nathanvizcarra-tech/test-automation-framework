package com.example.automation.core.helper;

import org.passay.CharacterData;
import org.passay.CharacterRule;
import org.passay.EnglishCharacterData;
import org.passay.PasswordGenerator;

import java.math.BigDecimal;
import java.security.SecureRandom;
import java.text.DecimalFormat;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.passay.LengthComplexityRule.ERROR_CODE;

public class StringUtils {

    public static final String FLEXIBLE_SECTION = "{}";
    public static final int REGEX_STARTS_WITH = 1;
    public static final int REGEX_ENDS_WITH = 2;
    public static final int REGEX_MATCH_ALL = 3;
    private static final LogHelper logger = LogHelper.getInstance();

    private StringUtils() {
    }

    /**
     * Generate an new email base on exist email.
     * For ex:
     * exist email: test@yahoo.com
     * new email:   test_{random character}@yahoo.com
     *
     * @param email
     * @return new email with random character
     */
    public static String generateEmail(String email) {
        String delimeter = "@";
        List<String> value = Arrays.asList(email.split(delimeter));
        //get random string for email
        String string1 = value.get(0) + "+" + randomString(10);
        return string1 + delimeter + value.get(1);
    }

    /**
     * Generates a new email based on an existing email and a provided random part.
     *
     * @param email      The existing email to generate a new one from.
     * @param randomPart The specified random part to include in the new email.
     * @return A new email with the specified random part.
     */
    public static String generateEmail(String email, String randomPart) {
        // Split the email using the "@" delimiter
        String delimiter = "@";
        List<String> value = Arrays.asList(email.split(delimiter));

        // Combine the original email and the provided random part to create a new email
        String newEmail = value.get(0) + "+" + randomPart + delimiter + value.get(1);

        return newEmail;
    }

    public static String generateRandomPassword(int length) {
        PasswordGenerator gen = new PasswordGenerator();
        CharacterData lowerCaseChars = EnglishCharacterData.LowerCase;
        CharacterRule lowerCaseRule = new CharacterRule(lowerCaseChars);
        lowerCaseRule.setNumberOfCharacters(2);

        CharacterData upperCaseChars = EnglishCharacterData.UpperCase;
        CharacterRule upperCaseRule = new CharacterRule(upperCaseChars);
        upperCaseRule.setNumberOfCharacters(2);

        CharacterData digitChars = EnglishCharacterData.Digit;
        CharacterRule digitRule = new CharacterRule(digitChars);
        digitRule.setNumberOfCharacters(2);

        CharacterData specialChars = new CharacterData() {
            static final String SPECIAL_CHARS = "!@#$%^&*()_+";

            public String getErrorCode() {
                return ERROR_CODE;
            }

            public String getCharacters() {
                return SPECIAL_CHARS;
            }
        };
        CharacterRule splCharRule = new CharacterRule(specialChars);
        splCharRule.setNumberOfCharacters(2);

        String password = gen.generatePassword(length, splCharRule, lowerCaseRule,
                upperCaseRule, digitRule);
        logger.info(password);
        return password;
    }

    public static List<String> getDataFromString(String input, String spliter) {
        return Arrays.asList(input.split(spliter));
    }

    public static String generateEmailAliasAddress(String emailAddress, String suffixString) {
        String outEmailAddress = emailAddress.split("@")[0];
        outEmailAddress = outEmailAddress + "+" + suffixString + "@";
        outEmailAddress = outEmailAddress + emailAddress.split("@")[1];

        return outEmailAddress;
    }

    public static String updateUrlBaseEnv(String baseUrl, String regex, String replaceString) {
        return baseUrl.replaceAll(regex, replaceString);
    }

    public static List<String> convertToList(String inputString, String delimiter) {
        if (inputString.equals("")) {
            return Collections.emptyList();
        }
        return new LinkedList<>(Arrays.asList(inputString.split("\\s?" + delimiter + "\\s?", -1)));
    }

    public static List<String> convertToList(String inputString) {
        return convertToList(inputString, "\\r?\\n");
    }

    /*
     * This method receive a list as input and return a list of all possible combinations
     * For Example:
     * Input: [A, B, C]
     * Output: list with 7 combinations
     * [[C], [B], [B, C], [A], [A, C], [A, B], [A, B, C]]
     */
    public static List<List<String>> generateCombinations(List<String> listElements) {
        List<List<String>> listCombinations = new ArrayList<>();

        int totalElements = listElements.size();
        int totalCombinations = (int) Math.pow(2.0, totalElements);

        for (int i = 1; i < totalCombinations; i++) {
            List<String> combination = new ArrayList<>();
            String code = Integer.toBinaryString(totalCombinations | i).substring(1);

            for (int j = 0; j < totalElements; j++) {
                if (code.charAt(j) == '1') {
                    combination.add(listElements.get(j));
                }
            }

            listCombinations.add(combination);
        }

        return listCombinations;
    }

    public static String containsClass(String className) {
        return String.format("contains(concat(' ', normalize-space(@class), ' '), ' %s ')", className);
    }

    public static String containsClass(List<String> lstClassName) {
        List<String> resXpath = new ArrayList<>();
        for (String className : lstClassName) {
            resXpath.add(containsClass(className));
        }
        return String.join(" and ", resXpath);
    }

    public static String convertStringToDecimalNumber(String format, String number) {
        return String.format(format, new BigDecimal(number));
    }

    public static String convertStringTo2DigitNumber(String number) {
        return convertStringToDecimalNumber("%.2f", number);
    }

    public static int convertStringToInteger(String input) {
        // Define the regular expression to find digits
        Pattern pattern = Pattern.compile("\\d+");
        Matcher matcher = pattern.matcher(input);

        // Find the first occurrence of digits in the string
        if (matcher.find()) {
            // Extract the matched digits and convert to integer
            return Integer.parseInt(matcher.group());
        } else {
            // Handle the case where no digits are found
            throw new IllegalArgumentException("No digits found in the input string");
        }
    }

    public static String getRandomElementFromList(List<String> list) {
        SecureRandom rand = new SecureRandom();
        return list.get(rand.nextInt(list.size())).trim();
    }

    /**
     * Returns a random element from the given list, excluding the specified element.
     *
     * @param list    the list from which to select a random element
     * @param exclude the element to exclude from selection
     * @return a random element from the list that is not equal to the 'exclude' element
     * @throws IllegalArgumentException if no elements are available after filtering
     */
    public static String getRandomElementFromListExcluding(List<String> list, String exclude) {
        // Reuse the method that takes a list of exclusions
        return getRandomElementFromListExcluding(list, Collections.singletonList(exclude));
    }

    /**
     * Returns a random element from the given list, excluding the specified list of elements.
     *
     * @param list        the list from which to select a random element
     * @param excludeList the list of elements to exclude from selection
     * @return a random element from the list that is not in the 'excludeList'
     * @throws IllegalArgumentException if no elements are available after filtering
     */
    public static String getRandomElementFromListExcluding(List<String> list, List<String> excludeList) {
        SecureRandom rand = new SecureRandom();

        // Create a new list to avoid modifying the original list
        List<String> filteredList = new ArrayList<>(list);
        excludeList.forEach(exclude -> filteredList.removeIf(item -> item.trim().equals(exclude.trim())));

        // If the filtered list is empty, throw an exception
        if (filteredList.isEmpty()) {
            throw new IllegalArgumentException("No elements available after filtering.");
        }

        // Return a random element from the filtered list after trimming
        return filteredList.get(rand.nextInt(filteredList.size())).trim();
    }

    /**
     * Gets a list of random elements from the given list.
     *
     * @param listInput  The list to get random elements from.
     * @param totalItems The number of random elements to get.
     * @return A list of random elements from the given list.
     */
    @SuppressWarnings("java:S5413")
    public static List<String> getRandomElementsFromList(List<String> listInput, int totalItems) {
        if (listInput.isEmpty()) {
            return new ArrayList<>();
        }

        SecureRandom rand = new SecureRandom();

        List<String> list = new ArrayList<>(listInput);
        List<String> newList = new ArrayList<>();

        for (int i = 0; i < totalItems; i++) {

            // take a random index between 0 to size of given List
            int randomIndex = rand.nextInt(list.size());

            // Get the element at the random index.
            String element = list.get(randomIndex);

            // Add the element to the new list.
            newList.add(element);

            // Remove the element from the original list.
            list.remove(randomIndex);
        }

        return newList;
    }

    public static String randomEmail(String userEmail, String emailDomain, long randomNum) {
        return userEmail + randomNum + emailDomain;
    }

    public static String xpathExpression(String value) {
        if (!value.contains("'"))
            return '\'' + value + '\'';
        else if (!value.contains("\""))
            return '"' + value + '"';
        else
            return "concat('" + value.replace("'", "',\"'\",'") + "')";
    }

    public static String generateRandomPhoneNumberString() {
        SecureRandom rand = new SecureRandom();
        int num1 = (rand.nextInt(7) + 1) * 100 + (rand.nextInt(8) * 10) + rand.nextInt(8);
        int num2 = rand.nextInt(743);
        int num3 = rand.nextInt(10000);

        DecimalFormat df3 = new DecimalFormat("000"); // 3 zeros
        DecimalFormat df4 = new DecimalFormat("0000"); // 4 zeros

        String phoneNumber = df3.format(num1) + df3.format(num2) + df4.format(num3);
        logger.info(String.format("Generate phone number %s", phoneNumber));
        return phoneNumber;
    }

    private static String randomString(int count, boolean letters, boolean numbers) {
        String numberChrs = "0123456789";
        String alphabetChrs = "abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ";
        String chrs = "";
        chrs = numbers ? chrs + numberChrs : chrs;
        chrs = letters ? chrs + alphabetChrs : chrs;
        SecureRandom secureRandom = new SecureRandom();
        return secureRandom.ints(count, 0, chrs.length()).mapToObj(chrs::charAt)
                .collect(StringBuilder::new, StringBuilder::append, StringBuilder::append).toString();
    }

    public static String randomString(int count) {
        return randomString(count, true, true);
    }

    public static String randomNumberic(int count) {
        return randomString(count, false, true);
    }

    public static String randomAlphabetic(int count) {
        return randomString(count, true, false);
    }

    public static String scrollToId(String id) {
        return String.format("new UiScrollable(new UiSelector().scrollable(true)).scrollIntoView(new UiSelector().resourceIdMatches(\"%s\"))", id);
    }

    public static String scrollToVisibleText(String text, boolean isExact) {
        return String.format("new UiScrollable(new UiSelector().scrollable(true)).scrollIntoView(new UiSelector().%s(\"%s\"))", isExact ? "text" : "textContains", text);
    }

    public static String scrollForward() {
        return "new UiScrollable(new UiSelector().scrollable(true).instance(0)).scrollToEnd(2)";
    }

    public static String scrollForward(boolean isVertical, int steps) {
        if (isVertical)
            return String.format("new UiScrollable(new UiSelector().scrollable(true)).setAsVerticalList().scrollToEnd(%s)", steps);
        else
            return String.format("new UiScrollable(new UiSelector().scrollable(true)).setAsHorizontalList().scrollToEnd(%s)", steps);
    }

    /**
     * Counts the number of times a substring appears in another string.
     *
     * @param mainString The string in which to search for occurrences.
     * @param subString  The substring to count.
     * @return The count of occurrences of the substring in the main string.
     */
    public static int countSubstringOccurrences(String mainString, String subString) {
        int count = 0;
        int index = 0;
        while ((index = mainString.indexOf(subString, index)) != -1) {
            count++;
            index += subString.length();
        }
        return count;
    }

    public static String scrollToVisibleText(String text) {
        return scrollToVisibleText(text, false);
    }

    public static String scrollToIdChildText(String id, String text) {
        return String.format("new UiScrollable(new UiSelector().scrollable(true)).scrollIntoView(new UiSelector().resourceIdMatches(\"%s\").childSelector(text(\"%s\")))", id, text);
    }

    public static String scrollToIdAndText(String id, String text) {
        return String.format("new UiScrollable(new UiSelector().scrollable(true)).scrollIntoView(new UiSelector().resourceIdMatches(\"%s\").text(\"%s\"))", id, text);
    }

    public static String scrollToIdHorizontalChildText(String id, String text) {
        return String.format("new UiScrollable(new UiSelector().resourceIdMatches(\"%s\").scrollable(true)).setAsHorizontalList().scrollIntoView(new UiSelector().text(\"%s\"))", id, text);
    }

    public static String removeSpecialCharacters(String text) {
        return text.replaceAll("[^a-zA-Z0-9]", "");
    }

    /**
     * Removes non-number characters from a string.
     *
     * @param input The input string from which to remove non-number characters.
     * @return A new string with all non-number characters removed.
     */
    public static String removeNonNumberCharsFromString(String input) {
        // Use regular expression to remove non-numeric characters
        return input.replaceAll("\\D", "");
    }

    /**
     * Removes non-number characters from a string, except for the dot (".").
     *
     * @param input The input string from which to remove non-number characters.
     * @return A new string with all non-number characters removed, except for the dot.
     */
    public static String removeNonNumberCharsExceptDot(String input) {
        // Use regular expression to remove non-numeric characters except for the dot
        return input.replaceAll("[^\\d.]", "");
    }

    public static String substringBetween(String str, String open, String close) {
        if (str != null && open != null && close != null) {
            int start = str.indexOf(open);
            if (start != -1) {
                int end = str.indexOf(close, start + open.length());
                if (end != -1) {
                    return str.substring(start + open.length(), end);
                }
            }

            return null;
        } else {
            return null;
        }
    }

    /**
     * Extracts the substring after a specified pattern from an input string.
     *
     * @param pattern the pattern to search for in the input string
     * @param input   the input string from which to extract the substring
     * @return the substring found after the pattern, or an empty string if the pattern is not found or the substring is empty
     */

    public static String extractSubstringAfter(String pattern, String input) {
        String substring = "";
        int index = input.indexOf(pattern);

        if (index != -1 && index + pattern.length() < input.length()) {
            substring = input.substring(index + pattern.length()).trim();
        }

        return substring;
    }

    public static String processParameter(String input, Properties stringProperties) {
        return processParameter(input, stringProperties, (i) -> i);
    }

    public static String processParameterWithUpperCaseValue(String input, Properties stringProperties) {
        return processParameter(input, stringProperties, String::toUpperCase);
    }

    /**
     * Processes a given input string by replacing all occurrences of {trans_key:propertyName} with
     * the corresponding property value from the given Properties object.
     *
     * @param input            The input string to process.
     * @param stringProperties The Properties object containing the property values.
     * @return The processed string with all property values replaced.
     * @throws IllegalArgumentException If a property name is found in the input string that does not have a corresponding value in the Properties object.
     */
    public static String processParameter(String input, Properties stringProperties, StringTransformer transformer) {
        Pattern p = Pattern.compile("\\{trans_key:(.+?)\\}");
        Matcher m = p.matcher(input);
        String result = input;
        while (m.find()) {
            String fullMatch = m.group();
            String propName = m.group(1);
            String propValue = stringProperties.getProperty(propName);
            if (propValue == null) {
                throw new IllegalArgumentException("Cannot find property: " + propName);
            }
            String transformedPropValue = transformer.transform(propValue);
            result = result.replace(fullMatch, transformedPropValue);
        }
        return result;
    }

    /**
     * Checks if the input string is empty or null.
     *
     * @param input The string to be checked.
     * @return True if the input string is empty or null, otherwise false.
     */
    public static boolean isEmpty(String input) {
        return input == null || input.isEmpty();
    }

    public static boolean isEmpty(List<String> input) {
        return input == null || input.isEmpty();
    }

    /**
     * Sorts the given collection of strings in descending order (DESC) while ignoring case sensitivity.
     *
     * @param inputCollection The collection of strings to be sorted.
     * @return A new collection containing the sorted strings in descending order.
     */
    public static Collection<String> sortCollectionDESCIgnoreCaseDesc(List<String> inputCollection) {
        List<String> sortedCollection = new ArrayList<>(inputCollection);

        // Sort the copy of the collection in descending order while ignoring case sensitivity
        sortedCollection.sort((s1, s2) -> s2.compareToIgnoreCase(s1));

        return sortedCollection;
    }

    /**
     * Sorts the given collection of strings in ascending order (ASC) while ignoring case sensitivity.
     *
     * @param inputCollection The collection of strings to be sorted.
     * @return A new collection containing the sorted strings in ascending order.
     */
    public static Collection<String> sortCollectionASCIgnoreCaseDesc(List<String> inputCollection) {
        List<String> sortedCollection = new ArrayList<>(inputCollection);

        // Sort the copy of the collection in ascending order while ignoring case sensitivity
        sortedCollection.sort((s1, s2) -> s1.compareToIgnoreCase(s2));

        return sortedCollection;
    }

    /**
     * Converts a given text into a URL-friendly path format.
     *
     * @param textToConvert The input text to be converted.
     * @return The URL path formatted version of the input text.
     */
    public static String convertStringToURLPath(String textToConvert) {
        Pattern pattern = Pattern.compile("[^a-zA-Z0-9 ]");
        Matcher matcher = pattern.matcher(textToConvert);
        String result = matcher.replaceAll("");
        result = result.replaceAll("\\s+", " ");
        return result.toLowerCase().replace(" ", "-");
    }

    /**
     * Converts an RGB color string to hexadecimal format.
     *
     * @param color The RGB color string to be converted.
     * @return The color in hexadecimal format.
     */
    public static String convertRGBToHex(String color) {
        // Remove "rgba(" or "rgb(" and ")" from the color string and split the RGB values
        String[] rgb = color.replace("rgba(", "").replace("rgb(", "").replace(")", "").split(",");

        // Parse the RGB values as integers
        int r = Integer.parseInt(rgb[0].trim());
        int g = Integer.parseInt(rgb[1].trim());
        int b = Integer.parseInt(rgb[2].trim());

        // Format the RGB values as a hexadecimal string and return it
        return String.format("#%02x%02x%02x", r, g, b);
    }

    public static String capitalize(String input) {
        return org.apache.commons.lang3.StringUtils.capitalize(input);
    }

    /**
     * Handles single quotes in a text to be used in an XPath expression.
     * If the text contains a single quote, it is properly escaped using the 'concat' function.
     * If the text does not contain a single quote, it is formatted as a string with single quotes.
     *
     * @param input The original text that may contain single quotes.
     * @return A formatted string suitable for use in an XPath expression.
     */
    public static String handleQuotesForXPath(String input) {
        String convertedText = "";
        if (input.contains("'")) {
            convertedText = input.replace("'", "', \"'\", '");
            convertedText = String.format("concat('%s')", convertedText);
        } else {
            convertedText = String.format("'%s'", input);
        }
        return convertedText;
    }

    /**
     * Capitalizes the first letter of the input string.
     * If the input string is null or empty, returns the same string.
     *
     * @param str the input string
     * @return the input string with the first letter capitalized,
     * or the same string if it is null or empty
     */
    public static String capitalizeFirstLetter(String str) {
        if (str == null || str.isEmpty()) {
            return str;
        }
        return Character.toUpperCase(str.charAt(0)) + str.substring(1);
    }

    /**
     * Capitalizes the first letter of each word in the given sentence.
     *
     * @param sentence The input sentence.
     * @return A new sentence with the first letter of each word capitalized.
     */
    public static String capitalizeFirstLetters(String sentence) {
        // Check if the sentence is null or empty
        if (sentence == null || sentence.isEmpty()) {
            return sentence;
        }

        // Split the sentence into words using whitespace as the delimiter
        String[] words = sentence.split("\\s+");
        // StringBuilder to construct the capitalized sentence
        StringBuilder capitalizedSentence = new StringBuilder();

        // Loop through each word
        for (String word : words) {
            if (!word.isEmpty()) {
                // Capitalize the first character and append the rest of the word in lowercase
                capitalizedSentence.append(Character.toUpperCase(word.charAt(0)))
                        .append(word.substring(1).toLowerCase())
                        .append(" ");
            }
        }

        // Convert StringBuilder to String and remove the trailing space
        return capitalizedSentence.toString().trim();
    }

    /**
     * Extracts the numeric value from a given price string.
     *
     * @param price The price string from which to extract the numeric value.
     * @return The extracted numeric value as a string.
     */
    public static String extractNumericValue(String price) {
        // Define a regular expression pattern to match the numeric value
        Pattern pattern = Pattern.compile("\\d+(\\.\\d+)?");
        Matcher matcher = pattern.matcher(price);

        // Find the first match
        if (matcher.find()) {
            return matcher.group(); // Return the matched numeric value
        }

        return ""; // Return empty string if no numeric value found
    }

    /**
     * Formats the numeric value with two decimal places.
     *
     * @param numericValue The numeric value to format.
     * @return The formatted numeric value as a string with two decimal places.
     */
    public static String formatNumericValue(String numericValue) {
        // Format the numeric value with two decimal places
        DecimalFormat df = new DecimalFormat("#0.00");
        return df.format(Double.parseDouble(numericValue));
    }

    /**
     * Attempts to parse the given string as a double. If parsing fails due to a
     * {@link NumberFormatException}, it returns 0.
     *
     * @param text the string to be parsed as a double
     * @return the parsed double value, or 0 if the string cannot be parsed as a double
     */
    public static double tryParseDouble(String text) {
        try {
            // Try to parse the input string as a double
            return Double.parseDouble(text);
        } catch (NumberFormatException ignored) {
            // Return 0 if parsing fails
            return 0;
        }
    }

    /**
     * Removes HTML tags from the given string.
     *
     * @param text the string containing HTML tags
     * @return the string with HTML tags removed
     */
    public static String removeHTMLTags(String text) {
        return text.replaceAll("<[^>]*>", "");
    }


    /**
     * Some iOS string use   as space.
     * In order to verify text from iOS, need to convert space to  .
     *
     * @param text the string need to convert from space to  
     * @return the string uses   as space
     */
    @SuppressWarnings("java:S2479")
    public static String convertSpaceiOS(String text) {
        return text.replace(" ", " ");
    }



    private interface StringTransformer {
        String transform(String input);
    }

    /**
     * Extracts the language code in the format "/ss-ss/" or "/ss-SS/" from the given URL.
     * The format consists of two letters (either lowercase or uppercase), a hyphen, and two more letters,
     * enclosed between forward slashes (e.g., "/en-us/", "/EN-US/", "/it-IT/").
     *
     * The method returns only the "ss-ss" part, excluding the surrounding slashes.
     *
     * @param url the URL string from which the language code is to be extracted
     * @return the extracted language code (without slashes) if found, or null if no matching pattern is found
     */
    public static String extractLanguageCode(String url) {
        // Define a regex pattern that matches a forward slash, followed by two letters (lowercase or uppercase),
        // a hyphen, and two more letters (lowercase or uppercase), ending with another forward slash.
        Pattern pattern = Pattern.compile("/([a-zA-Z]{2}-[a-zA-Z]{2})/");

        // Create a matcher object to search for the pattern in the provided URL string
        Matcher matcher = pattern.matcher(url);

        // If the pattern is found in the string, return the matched language code (without the slashes)
        if (matcher.find()) {
            return matcher.group(1); // Return the language code without the surrounding slashes
        }

        // If no match is found, return null
        return null;
    }

    /**
     * Removes the currency symbol from a price string.
     * The method uses a regular expression to match and remove the currency symbol,
     * which is expected to be enclosed in double quotes (e.g., "\"$\"").
     *
     * @param price The price string containing the currency symbol.
     * @return The price string with the currency symbol removed.
     */
    public static String removeCurrencySymbol(String price) {
        Pattern pattern = Pattern.compile("\\d+(\\.\\d+)?");
        Matcher matcher = pattern.matcher(price);
        if (matcher.find()) {
            return matcher.group();
        }
        return price;
    }

    /**
     * Check if the string starts with a number and does not end with a number.
     *
     * @param str the string to check
     * @return true if the string starts with a number and does not end with a number, false otherwise
     */
    public static boolean startsWithNumberAndNotEndsWithNumber(String str) {
        if (str == null || str.isEmpty()) return false;
        return str.matches("^(\\d+)\\s+([A-Za-z ]+)$");
    }

    /**
     * Parse given value to Integer number
     *
     * @param value in String
     * @return corresponding value in integer
     */
    public static int parseInt(String value){
        return (int) Double.parseDouble(value);
    }

    /**
     * Parse given value to Integer number
     *
     * @param value in String
     * @return corresponding value in integer or 0 if value is null or empty
     */
    public static int parseIntOrEmpty(String value){
        try {
            return (int) Double.parseDouble(value);
        } catch (NumberFormatException | NullPointerException e) {
            return 0;
        }
    }

    /**
     * Parse given value to Integer number and return as String
     *
     * @param s in String
     * @return corresponding value in String or empty string if value is not a number
     */
    public static String getIntValueAsString(String s) {
        try {
            return String.valueOf(parseInt(s));
        } catch (NumberFormatException e) {
            return "";
        }
    }

    /**
     * Parse given value to Integer number
     * Example: The value in Excel's cell is 6234. After reading, it is "6234.0" in String.
     * This will incorrect the entered data with data type required an integer number: Postal Code, House number, ID number, ..etc.
     * Therefore, This function will format this number as string with corresponding number type 6234 to "6234", 61234.5 to "61234.5"
     * In cases the value is not a number, it will return the original string.
     *
     * @param value in String
     * @return corresponding value in String with correct number format if it is a number, otherwise return the original string.
     */
    public static String formatNumberString(String value) {
        if (value == null || value.trim().isEmpty()) {
            return "";
        }

        try {
            double number = Double.parseDouble(value.trim());
            // If it's a whole number, return without decimal
            if (number == Math.floor(number)) {
                return String.valueOf((long) number);
            } else {
                // Keep decimal if it's not a whole number
                return String.valueOf(number);
            }
        } catch (NumberFormatException e) {
            // Not a number, return the original string
            return value.trim();
        }
    }

    /**
     * Converts a "yes"/"no" or "TRUE"/"FALSE" string to a boolean value.
     *
     * @param value The input string, expected to be "yes", "no", "y", "n", "true", or "false" (case-insensitive).
     * @return true if the input string is "yes" or "y" (case-insensitive), false otherwise.
     */
    public static boolean parseBoolean(String value) {
        return value != null && (value.equalsIgnoreCase("yes") || value.equalsIgnoreCase("y") || value.equalsIgnoreCase("true"));
    }

    /**
     * Converts a boolean value to a "yes" or "no" string.
     *
     * @param value The boolean value to convert.
     * @return "yes" if the value is true, "no" if the value is false.
     */
    public static String booleanToYesNo(boolean value) {
        return value ? "Yes" : "No";
    }

    /**
     * Converts a boolean value to a "Checked" or "Unchecked" string.
     *
     * @param value The boolean value to convert.
     * @return "Checked" if the value is true, "Unchecked" if the value is false.
     */
    public static String booleanToCheckboxState(boolean value) {
        return value ? "[✔] Checked" : "[ ] Unchecked";
    }

    /**
     * Converts a URL pattern with wildcards into a regular expression.
     * The wildcard is represented by the specified separator.
     *
     * @param pattern   The URL pattern containing wildcards (wildcards is optional).
     * @param flexibleSection The custom separator representing the wildcard in the pattern. Default: @${{}}.
     * @return A regular expression string that matches the URL pattern.
     */
    public static String convertUrlPatternToRegex(String pattern, String flexibleSection) {
        // 1️⃣ Escape all regex special characters
        String escaped = Pattern.quote(pattern);

        // Replace every % with a path-segment wildcard
        if(!pattern.isEmpty()){
            escaped = escaped.replace(flexibleSection, "\\E[^/]+\\Q");
        }

        // Add start/end anchors, allow optional trailing slash
        return escaped;
    }

    /**
     * Converts a URL pattern with wildcards into a regular expression with specified matching type.
     * The wildcard is represented by the specified separator.
     *
     * @param urlPattern The URL pattern containing wildcards (wildcards is optional).
     * @param flexibleSection  The custom separator representing the wildcard in the pattern. Default: @${{}}.
     * @param regexType  The type of regex matching to apply (starts with, ends with, match all).
     * @return A regular expression string that matches the URL pattern with the specified matching type.
     */
    public static String convertUrlPatternToRegex(String urlPattern, String flexibleSection, int regexType) {
        String wildcard = (flexibleSection == null || flexibleSection.isEmpty()) ? StringUtils.FLEXIBLE_SECTION : flexibleSection;
        String urlRegex = convertUrlPatternToRegex(urlPattern, wildcard);

        // Add start/end anchors, allow optional trailing slash
        switch (regexType) {
            case REGEX_STARTS_WITH:
                return "^" + urlRegex;
            case REGEX_ENDS_WITH:
                return urlRegex + "$";
            case REGEX_MATCH_ALL:
                return "^" + urlRegex + "$";
            default:
                return urlRegex;
        }
    }
}