package com.example.automation.core.helper;

import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.Duration;

/** Small HTTP utilities for checks that do not need a browser (link status, file downloads). */
public final class HttpHelper {

    private static final LogHelper logger = LogHelper.getInstance();
    private static final Duration TIMEOUT = Duration.ofSeconds(60);
    private static final HttpClient CLIENT = HttpClient.newBuilder()
            .connectTimeout(TIMEOUT)
            .followRedirects(HttpClient.Redirect.NORMAL)
            .build();

    private HttpHelper() {
    }

    /**
     * Returns {@code true} when {@code url} answers {@code method} (e.g. {@code GET}, {@code HEAD}) with HTTP 200.
     */
    public static boolean isLinkActive(String url, String method) {
        HttpRequest request = HttpRequest.newBuilder(URI.create(url))
                .timeout(TIMEOUT)
                .method(method, HttpRequest.BodyPublishers.noBody())
                .build();
        try {
            int status = CLIENT.send(request, HttpResponse.BodyHandlers.discarding()).statusCode();
            if (status != 200) {
                logger.info("{} {} returned HTTP {}", method, url, status);
            }
            return status == 200;
        } catch (IOException e) {
            logger.info("{} {} failed: {}", method, url, e.getMessage());
            return false;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return false;
        }
    }

    /**
     * Downloads {@code url} to {@code path}, optionally sending a {@code Cookie} header (e.g. copied from the
     * browser session so authenticated downloads work).
     */
    public static void saveFile(String url, String path, String cookie) {
        HttpRequest.Builder request = HttpRequest.newBuilder(URI.create(url)).timeout(TIMEOUT).GET();
        if (cookie != null && !cookie.isEmpty()) {
            request.header("Cookie", cookie);
        }
        try {
            HttpResponse<InputStream> response = CLIENT.send(request.build(), HttpResponse.BodyHandlers.ofInputStream());
            try (InputStream body = response.body()) {
                Files.copy(body, Path.of(path), StandardCopyOption.REPLACE_EXISTING);
            }
            logger.info("Saved {} (HTTP {}) to {}", url, response.statusCode(), path);
        } catch (IOException e) {
            logger.fail("Download of " + url + " failed: " + e.getMessage());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            logger.fail("Download of " + url + " was interrupted");
        }
    }

    /** Returns {@code scheme://host} for a full URL, e.g. {@code https://example.com} for {@code https://example.com/a/b}. */
    public static String getDomainNameFromUrl(String url) {
        try {
            URI uri = URI.create(url);
            if (uri.getScheme() == null || uri.getHost() == null) {
                throw new IllegalArgumentException("missing scheme or host");
            }
            return uri.getScheme() + "://" + uri.getHost();
        } catch (IllegalArgumentException e) {
            logger.fail("Invalid URL: " + url);
            return "";
        }
    }
}
