package com.example.automation.core.helper;

import java.util.UUID;

public class GeneratorHelper {
    private GeneratorHelper() {
        // Do nothing
    }
    
    public static String generateUniqueValue() {
        return UUID.randomUUID().toString();
    }
}
