package com.example.automation.core.webdriver;

import com.example.automation.core.helper.LogHelper;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebDriverException;
import org.openqa.selenium.remote.RemoteWebDriver;
import org.openqa.selenium.support.events.EventFiringDecorator;
import org.openqa.selenium.support.events.WebDriverListener;
import org.slf4j.Logger;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Keeps one browser session per browser name <em>per thread</em>, so tests can run in parallel without sharing
 * a driver. Sessions are reused by later tests on the same thread and closed by {@link #quitAll()} at the end
 * of the run.
 */
public final class WebDriverPool {

    // Browser names, kept here for existing callers; see BrowserOptions.
    public static final String CHROME = BrowserOptions.CHROME;
    public static final String CHROME_HEADLESS = BrowserOptions.CHROME_HEADLESS;
    public static final String FIREFOX = BrowserOptions.FIREFOX;
    public static final String FIREFOX_HEADLESS = BrowserOptions.FIREFOX_HEADLESS;
    public static final String EDGE = BrowserOptions.EDGE;
    public static final String SAFARI = BrowserOptions.SAFARI;
    public static final String INTERNET_EXPLORER = BrowserOptions.INTERNET_EXPLORER;

    private static final Logger logger = LogHelper.getLogger();
    private static final WebDriverPool INSTANCE = new WebDriverPool();

    /** A started session: the raw driver plus the listener-decorated view handed to tests. */
    private record Session(RemoteWebDriver raw, WebDriver decorated) {
        boolean isOpen() {
            return raw.getSessionId() != null;
        }
    }

    private final ThreadLocal<Map<String, Session>> sessionsOfThread = ThreadLocal.withInitial(HashMap::new);
    private final Queue<Session> openSessions = new ConcurrentLinkedQueue<>();
    private final List<WebDriverListener> listeners = new CopyOnWriteArrayList<>();

    private WebDriverPool() {
    }

    public static WebDriverPool get() {
        return INSTANCE;
    }

    /** Adds a listener (clicks, navigation, ...) to every session started from now on. */
    public void addListener(WebDriverListener listener) {
        listeners.add(listener);
    }

    /** The driver to use in tests: decorated with the registered listeners. */
    public WebDriver getDriver(String browserName, String seleniumServer) {
        return sessionFor(browserName, seleniumServer).decorated();
    }

    /** The undecorated driver, for APIs that need a {@link RemoteWebDriver} (screenshots, session id, ...). */
    public RemoteWebDriver getRemoteDriver(String browserName, String seleniumServer) {
        return sessionFor(browserName, seleniumServer).raw();
    }

    private Session sessionFor(String browserName, String seleniumServer) {
        Map<String, Session> mine = sessionsOfThread.get();
        Session existing = mine.get(browserName);
        if (existing != null && existing.isOpen()) {
            return existing;
        }
        if (existing != null) {
            openSessions.remove(existing);
        }
        logger.info("Starting '{}' ({})", browserName,
                DriverLauncher.isLocal(seleniumServer) ? "local" : "grid " + seleniumServer);
        RemoteWebDriver raw = DriverLauncher.launch(BrowserOptions.forBrowser(browserName), seleniumServer);
        Session created = new Session(raw, decorate(raw));
        mine.put(browserName, created);
        openSessions.add(created);
        return created;
    }

    private WebDriver decorate(RemoteWebDriver raw) {
        if (listeners.isEmpty()) {
            return raw;
        }
        return new EventFiringDecorator<WebDriver>(listeners.toArray(WebDriverListener[]::new)).decorate(raw);
    }

    /** Closes every session started by any thread. */
    public void quitAll() {
        Session session;
        while ((session = openSessions.poll()) != null) {
            try {
                session.raw().quit();
            } catch (WebDriverException e) {
                logger.warn("Ignoring error while closing a browser: {}", e.getMessage());
            }
        }
        sessionsOfThread.remove();
    }

    /** Forgets the current thread's sessions without closing them. */
    public void destroy() {
        sessionsOfThread.remove();
    }
}
