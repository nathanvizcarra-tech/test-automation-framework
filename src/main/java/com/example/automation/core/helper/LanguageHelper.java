package com.example.automation.core.helper;

import com.google.gson.Gson;
import org.openqa.selenium.json.TypeToken;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.lang.reflect.Type;
import java.util.HashMap;
import java.util.Map;

public class LanguageHelper {
    private static final LogHelper logger = LogHelper.getInstance();

    private LanguageHelper() {
        // Prevent instantiation
    }

    /**
     * Reads a JSON file from the classpath and converts it to a Map.
     *
     * @param websiteTranslationFilePath the path to the JSON file, with a placeholder for the language code
     * @param languageCode               the language code to replace in the file path: en-US | fr-FR | es-ES | de-DE | it-IT | ja-JP | zh-CN
     * @return a Map representing the JSON content
     */
    public static Map<String, Object> getTranslationsAsMap(String websiteTranslationFilePath, String languageCode) {
        Map<String, Object> translations = new HashMap<>();
        String resourcePath = String.format(websiteTranslationFilePath, languageCode);
        try (InputStream is = LanguageHelper.class.getClassLoader().getResourceAsStream(resourcePath)) {
            if (is == null) {
                throw new IllegalArgumentException("File not found: " + resourcePath);
            }
            Gson gsonParser = new Gson();
            Type hashMap = new TypeToken<Map<String, Object>>(){}.getType();
            translations = gsonParser.fromJson(new InputStreamReader(is), hashMap);
        } catch (Exception e) {
            logger.info("[LanguageHelper] Language translation not found: {}. Used default: en-US." + Constants.LANGUAGE_EN_US);
            if (!languageCode.equals(Constants.LANGUAGE_EN_US)) {
                return getTranslationsAsMap(websiteTranslationFilePath, Constants.LANGUAGE_EN_US);
            }
        }

        return translations;
    }

    /**
     * Reads a JSON file from the classpath and converts it to a Map with String values.
     *
     * @param websiteTranslationFilePath the path to the JSON file, with a placeholder for the language code
     * @param languageCode               the language code to replace in the file path: en-US | fr-FR | es-ES | de-DE | it-IT | ja-JP | zh-CN
     * @return a Map with String values representing the JSON content
     */
    public static Map<String, String> getTranslationsAsString(String websiteTranslationFilePath , String languageCode) {// your source map
        Map<String, String> stringMaResult = new HashMap<>();
        Map<String, Object> objectMap = getTranslationsAsMap(websiteTranslationFilePath ,languageCode);
        for (Map.Entry<String, Object> entry : objectMap.entrySet()) {
            Object value = entry.getValue();
            stringMaResult.put(entry.getKey(), value != null ? value.toString() : "");
        }
        return stringMaResult;
    }

    /**
     * Retrieves a specific translation string from a JSON file based on the provided key.
     *
     * @param websiteTranslationFilePath the path to the JSON file, with a placeholder for the language code
     * @param languageCode               the language code to replace in the file path: en-US | fr-FR | es-ES | de-DE | it-IT | ja-JP | zh-CN
     * @param key                        the key for which to retrieve the translation string
     * @return the translation string corresponding to the provided key, or an empty string if not found
     */
    public static String getTranslationStringValue(String websiteTranslationFilePath, String languageCode, String key) {// your source map
        Object value = getTranslationsAsMap(websiteTranslationFilePath, languageCode).get(key);
        return value != null ? value.toString() : "";
    }
}
