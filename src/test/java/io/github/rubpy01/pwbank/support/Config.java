package io.github.rubpy01.pwbank.support;

import java.time.Duration;

/** Test settings. A JVM property (-Dname=value) wins over the default. */
public final class Config {

    private Config() {
    }

    private static String get(String key, String defaultValue) {
        String value = System.getProperty(key);
        return value == null || value.isBlank() ? defaultValue : value.trim();
    }

    public static String baseUrl() {
        String url = get("base.url", "https://parabank.parasoft.com/parabank");
        return url.endsWith("/") ? url.substring(0, url.length() - 1) : url;
    }

    /** Headless by default; run with -Dheadless=false to watch the browser. */
    public static boolean headless() {
        return Boolean.parseBoolean(get("headless", "true"));
    }

    /** Slows every action down (milliseconds). Handy together with -Dheadless=false. */
    public static double slowMo() {
        return Double.parseDouble(get("slowmo", "0"));
    }

    public static double timeoutMs() {
        return Duration.ofSeconds(Long.parseLong(get("timeout.seconds", "15"))).toMillis();
    }
}
