package ru.lachin.ui;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.time.Duration;
import java.util.Properties;

public final class Config {
    private static final Properties defaults = new Properties();

    static {
        try (var stream = Config.class.getResourceAsStream("/config.properties")) {
            defaults.load(stream);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    private Config() {}

    public static String get(String key) {
        return System.getProperty(key, defaults.getProperty(key));
    }

    public static Duration timeout() {
        return Duration.ofSeconds(Long.parseLong(get("timeout.seconds")));
    }
}
