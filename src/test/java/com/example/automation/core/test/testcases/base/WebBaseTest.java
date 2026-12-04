package com.example.automation.core.test.testcases.base;

import com.example.automation.core.helper.Constants;
import com.example.automation.core.testng.BaseTest;
import org.testng.Assert;

import java.util.HashMap;
import java.util.Map;

/**
 * Project-level base class for web tests. Put helpers shared by all of your web test cases here
 * (sign-in flows, common navigation, environment-specific data lookups, ...).
 */
public class WebBaseTest extends BaseTest {

    /** Profile key of the application's base URL (see src/test/resources/profiles/*.properties). */
    public static final String BASE_URL = Constants.BASE_URL;

    /**
     * Returns {@code <key>Production} or {@code <key>Staging} from the data map depending on the
     * active profile, falling back to {@code <key>}.
     */
    public String getDataValueByEnvironment(Map<String, String> data, String key) {
        String keyByEnvironment = String.format("%s%s", key, isProductionEnv() ? "Production" : "Staging");
        if (data.containsKey(keyByEnvironment)) {
            return data.get(keyByEnvironment);
        } else if (data.containsKey(key)) {
            return data.get(key);
        }
        Assert.fail(key + " is not provided in the data map.");
        return null; // unreachable
    }

    public Map<String, String> getDataValuesByEnvironment(Map<String, String> rawData, String[] attributes) {
        Map<String, String> data = new HashMap<>();
        for (String attribute : attributes) {
            data.put(attribute, getDataValueByEnvironment(rawData, attribute));
        }
        return data;
    }
}
