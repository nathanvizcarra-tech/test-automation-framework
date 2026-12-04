package com.example.automation.core.helper;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.testng.Assert;

import java.io.File;
import java.util.Base64;

/**
 * Thin logging facade used by pages and tests.
 * <p>
 * Every call is logged under the name of the class that made it, so log lines show where they came from
 * without each class declaring its own logger. Console, TestNG-report and ReportPortal output is configured
 * in {@code logback.xml}.
 */
public final class LogHelper {

    /** Logger name that the ReportPortal appender treats as binary attachments (see logback.xml). */
    private static final String ATTACHMENT_LOGGER = "binary_data_logger";

    private static final StackWalker WALKER = StackWalker.getInstance(StackWalker.Option.RETAIN_CLASS_REFERENCE);

    private static final LogHelper INSTANCE = new LogHelper();

    private LogHelper() {
    }

    public static LogHelper getInstance() {
        return INSTANCE;
    }

    /** Returns a logger named after the class that called this method. */
    public static Logger getLogger() {
        return LoggerFactory.getLogger(callerOutside(LogHelper.class));
    }

    private static Class<?> callerOutside(Class<?> self) {
        return WALKER.walk(frames -> frames
                .map(StackWalker.StackFrame::getDeclaringClass)
                .filter(type -> type != self)
                .findFirst()
                .orElse(self));
    }

    private static Logger callerLogger() {
        return LoggerFactory.getLogger(callerOutside(LogHelper.class));
    }

    public void debug(String format, Object... args) {
        callerLogger().debug(format, args);
    }

    public void info(String format, Object... args) {
        callerLogger().info(format, args);
    }

    public void warn(String format, Object... args) {
        callerLogger().warn(format, args);
    }

    public void error(String format, Object... args) {
        callerLogger().error(format, args);
    }

    /** Logs the message as an error and fails the current test with it. */
    public void fail(String format, Object... args) {
        callerLogger().error(format, args);
        Assert.fail(format);
    }

    /** Attaches a file (e.g. a screenshot on disk) to the current ReportPortal test item. */
    public void logFile(File file, String message) {
        callerLogger().info("RP_MESSAGE#FILE#{}#{}", file.getAbsolutePath(), message);
    }

    /** Attaches in-memory image bytes to the current ReportPortal test item. */
    public void logScreenshot(byte[] bytes, String message) {
        LoggerFactory.getLogger(ATTACHMENT_LOGGER)
                .info("RP_MESSAGE#BASE64#{}#{}", Base64.getEncoder().encodeToString(bytes), message);
    }
}
