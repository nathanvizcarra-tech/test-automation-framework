package com.example.automation.core.helper;

/**
 * Unchecked wrapper for checked exceptions raised during test set-up, so set-up code can fail fast
 * without declaring {@code throws} everywhere.
 */
public class CustomException extends RuntimeException {

    public CustomException(String message) {
        super(message);
    }

    public CustomException(String message, Throwable cause) {
        super(message, cause);
    }

    /**
     * Returns {@code e} as an unchecked exception: runtime exceptions are returned unchanged, anything else
     * is wrapped. Use as {@code throw CustomException.wrap(e);}.
     */
    public static RuntimeException wrap(Exception e) {
        if (e instanceof RuntimeException runtime) {
            return runtime;
        }
        LogHelper.getLogger().debug("Wrapping {}", e.toString());
        return new CustomException(e.getClass().getSimpleName() + ": " + e.getMessage(), e);
    }
}
