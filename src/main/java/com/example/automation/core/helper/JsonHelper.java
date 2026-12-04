package com.example.automation.core.helper;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.json.JsonMapper;
import org.testng.asserts.SoftAssert;

import java.util.HashSet;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;

public class JsonHelper {

    private JsonHelper() {
    }

    /** Shared, thread-safe mapper that ignores JSON fields the target class does not declare. */
    private static final ObjectMapper MAPPER = JsonMapper.builder()
            .disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES)
            .build();

    public static ObjectMapper objectMapper() {
        return MAPPER;
    }

    /**
     * Compares two JSON nodes and asserts their equality using a SoftAssert.
     *
     * @param actualNode   the first JSON node to compare
     * @param expectedNode the second JSON node to compare
     * @param path         the current JSON path being compared (used for error reporting)
     * @param softAssert   the SoftAssert instance used to collect assertion failures
     */
    public static void compareJson(JsonNode actualNode, JsonNode expectedNode, String path, SoftAssert softAssert) {
        // Check if the node types are different
        if (actualNode.getNodeType() != expectedNode.getNodeType()) {
            softAssert.fail("Type mismatch at path: " + path);
            return;
        }

        // If both nodes are JSON objects, compare them as objects
        if (actualNode.isObject()) {
            compareJsonObjects(actualNode, expectedNode, path, softAssert);
        }
        // If both nodes are JSON arrays, compare them as arrays
        else if (actualNode.isArray()) {
            compareJsonArrays(actualNode, expectedNode, path, softAssert);
        }
        // If both nodes are leaf values, compare their values
        else if (!actualNode.equals(expectedNode)) {
            compareJsonLeafValues(actualNode, expectedNode, path, softAssert);
        }
    }

    /**
     * Compares two JSON nodes and returns true if they are equal, false otherwise.
     *
     * @param actualNode   the first JSON node to compare
     * @param expectedNode the second JSON node to compare
     * @param path         the current JSON path being compared (used for error reporting)
     * @return true if the JSON nodes are equal, false otherwise
     */
    private static boolean compareJson(JsonNode actualNode, JsonNode expectedNode, String path) {
        try {
            SoftAssert softAssert = new SoftAssert();
            compareJson(actualNode, expectedNode, path, softAssert);
            softAssert.assertAll();
            return true;
        } catch (AssertionError ignored) {
            return false;
        }
    }

    /**
     * Compares the fields of two JSON objects and asserts their equality using a SoftAssert.
     *
     * @param actualNode   the first JSON object node to compare
     * @param expectedNode the second JSON object node to compare
     * @param path         the current JSON path being compared (used for error reporting)
     * @param softAssert   the SoftAssert instance used to collect assertion failures
     */
    private static void compareJsonObjects(JsonNode actualNode, JsonNode expectedNode, String path, SoftAssert softAssert) {
        Iterator<Map.Entry<String, JsonNode>> fields1 = actualNode.fields();
        Iterator<Map.Entry<String, JsonNode>> fields2 = expectedNode.fields();

        // Compare fields in the first object
        while (fields1.hasNext()) {
            Map.Entry<String, JsonNode> field1 = fields1.next();
            JsonNode field2 = expectedNode.get(field1.getKey());
            String currentPath = buildPath(path, field1.getKey());

            if (field2 == null) {
                softAssert.fail("Field " + currentPath + " exists in the first JSON but not in the second.");
            } else {
                compareJson(field1.getValue(), field2, currentPath, softAssert);
            }
        }

        // Compare fields in the second object (to detect any extra fields not in the first object)
        while (fields2.hasNext()) {
            Map.Entry<String, JsonNode> field2 = fields2.next();
            JsonNode field1 = actualNode.get(field2.getKey());
            String currentPath = buildPath(path, field2.getKey());

            if (field1 == null) {
                softAssert.fail("Field " + currentPath + " exists in the second JSON but not in the first.");
            }
        }
    }

    /**
     * Compares the elements of two JSON arrays and asserts their equality using a SoftAssert.
     *
     * @param actualNode   the first JSON array node to compare
     * @param expectedNode the second JSON array node to compare
     * @param path         the current JSON path being compared (used for error reporting)
     * @param softAssert   the SoftAssert instance used to collect assertion failures
     */
    private static void compareJsonArrays(JsonNode actualNode, JsonNode expectedNode, String path, SoftAssert softAssert) {
        if (actualNode.size() != expectedNode.size()) {
            softAssert.fail("Array size mismatch at path: " + (path.isEmpty() ? "root" : path));
            return;
        }

        Set<Integer> matchedIndices = new HashSet<>();

        for (int i = 0; i < actualNode.size(); i++) {
            JsonNode actualElement = actualNode.get(i);
            boolean matched = false;

            for (int j = 0; j < expectedNode.size(); j++) {
                if (matchedIndices.contains(j)) continue;

                if (compareJson(actualElement, expectedNode.get(j), path)) {
                    matchedIndices.add(j);
                    matched = true;
                    break;
                }
            }

            handleUnmatchedElement(matched, actualElement, path, i, softAssert);
        }
    }

    /**
     * Handles the case where an element in the actual JSON array does not match any element in the expected JSON array.
     *
     * @param matched       indicates whether a matching element was found
     * @param actualElement the actual JSON element that was compared
     * @param path          the current JSON path being compared (used for error reporting)
     * @param index         the index of the actual element in the array
     * @param softAssert    the SoftAssert instance used to collect assertion failures
     */
    private static void handleUnmatchedElement(boolean matched, JsonNode actualElement, String path, int index, SoftAssert softAssert) {
        if (!matched) {
            String language = actualElement.get("language") == null ? "null" : actualElement.get("language").asText();
            softAssert.fail("No matching element found in expected array for element at " + path + "[" + index + "] with language " + language);
        }
    }

    /**
     * Compares the leaf values of two JSON nodes and asserts their equality using a SoftAssert.
     *
     * @param actualNode   the first JSON leaf node to compare
     * @param expectedNode the second JSON leaf node to compare
     * @param path         the current JSON path being compared (used for error reporting)
     * @param softAssert   the SoftAssert instance used to collect assertion failures
     */
    private static void compareJsonLeafValues(JsonNode actualNode, JsonNode expectedNode, String path, SoftAssert softAssert) {
        if (!actualNode.equals(expectedNode)) {
            softAssert.fail("Difference at path: " + path + "\nValue in ACTUAL JSON: " + actualNode.asText() + "\nValue in EXPECTED JSON: " + expectedNode.asText());
        }
    }

    /**
     * Helper method to build JSON paths dynamically.
     *
     * @param basePath the base path to which the key will be appended
     * @param key      the key to append to the base path
     * @return the combined path
     */
    private static String buildPath(String basePath, String key) {
        if (basePath == null || basePath.isEmpty()) {
            return key;  // If basePath is empty or null, start the path with the key.
        }
        return basePath + "/" + key;  // Default path-building logic, can be customized.
    }
}
