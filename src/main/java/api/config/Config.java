package api.config;

import java.io.IOException;
import java.io.InputStream;
import java.time.Duration;
import java.util.Properties;

public class Config {
    private static final Properties props = new Properties();

    static {
        try (InputStream is = Config.class.getClassLoader().getResourceAsStream("config.properties")) {
            if (is != null) {
                props.load(is);
            } else {
                throw new RuntimeException("application.properties not found in classpath");
            }
        } catch (IOException e) {
            throw new RuntimeException("Failed to load application.properties", e);
        }
    }

    public static String baseUrl() {
        return props.getProperty("base.url", "http://localhost");
    }

    public static Duration connectTimeout() {
        int seconds = Integer.parseInt(props.getProperty("http.connect.timeout.seconds", "10"));
        return Duration.ofSeconds(seconds);
    }

    public static java.time.Duration requestTimeout() {
        int seconds = Integer.parseInt(props.getProperty("http.request.timeout.seconds", "20"));
        return java.time.Duration.ofSeconds(seconds);
    }
}