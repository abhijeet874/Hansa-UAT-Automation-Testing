package hansa.config;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public final class Config {

    private static final Properties PROPS = new Properties();

    static {
        String env = System.getProperty("env", "prod");
        String path = "config/" + env + ".properties";
        try (InputStream in = Config.class.getClassLoader().getResourceAsStream(path)) {
            if (in == null) {
                throw new IllegalStateException("Missing " + path + ". Copy " + path + ".example and fill it in.");
            }
            PROPS.load(in);
        } catch (IOException e) {
            throw new IllegalStateException(e);
        }
    }

    private Config() {
    }

    public static String get(String key) {
        String override = System.getProperty(key);
        return override != null ? override : PROPS.getProperty(key, "");
    }

    public static boolean getBoolean(String key) {
        return Boolean.parseBoolean(get(key));
    }
}
