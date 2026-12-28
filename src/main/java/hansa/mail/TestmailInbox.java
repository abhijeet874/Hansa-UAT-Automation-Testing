package hansa.mail;

import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.time.Duration;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.openqa.selenium.json.Json;

public class TestmailInbox {

    private static final String BASE = "https://api.testmail.app/api/json";
    private static final Pattern LINK = Pattern.compile("https?://[^\\s\"<>]+");

    private final HttpClient http = HttpClient.newHttpClient();
    private final Json json = new Json();
    private final String namespace;
    private final String apiKey;
    private final String tag;
    private final long createdAt = System.currentTimeMillis();

    private TestmailInbox(String namespace, String apiKey, String tag) {
        this.namespace = namespace;
        this.apiKey = apiKey;
        this.tag = tag;
    }

    public static TestmailInbox create() {
        Properties properties = load();
        String namespace = properties.getProperty("testmail.namespace");
        String apiKey = System.getenv("TESTMAIL_API_KEY") != null ? System.getenv("TESTMAIL_API_KEY") : properties.getProperty("testmail.apikey");
        if (namespace == null || apiKey == null || apiKey.startsWith("PASTE_")) {
            throw new IllegalStateException("Set testmail.namespace and testmail.apikey in config/testmail.properties");
        }
        String tag = "c" + System.currentTimeMillis() + new SecureRandom().nextInt(1000);
        return new TestmailInbox(namespace, apiKey, tag);
    }

    public static TestmailInbox forTag(String tag) {
        Properties properties = load();
        String apiKey = System.getenv("TESTMAIL_API_KEY") != null ? System.getenv("TESTMAIL_API_KEY") : properties.getProperty("testmail.apikey");
        return new TestmailInbox(properties.getProperty("testmail.namespace"), apiKey, tag);
    }

    public String address() {
        return namespace + "." + tag + "@inbox.testmail.app";
    }

    public Map<String, Object> waitForMessage(String subject, int seconds) {
        long end = System.currentTimeMillis() + seconds * 1000L;
        while (System.currentTimeMillis() < end) {
            for (Object item : emails()) {
                Map<String, Object> email = cast(item);
                if (subject.equals(email.get("subject"))) {
                    Map<String, Object> message = new HashMap<>(email);
                    Object attachments = email.get("attachments");
                    message.put("hasAttachments", attachments instanceof List && !((List<?>) attachments).isEmpty());
                    return message;
                }
            }
            sleep(5000);
        }
        return null;
    }

    public String linkIn(Map<String, Object> message) {
        Matcher matcher = LINK.matcher(String.valueOf(message.get("text")));
        return matcher.find() ? matcher.group() : null;
    }

    public boolean hasAttachment(Map<String, Object> message) {
        return Boolean.TRUE.equals(message.get("hasAttachments"));
    }

    public String textOf(Map<String, Object> message) {
        return String.valueOf(message.get("text"));
    }

    private List<Object> emails() {
        String url = BASE + "?apikey=" + encode(apiKey) + "&namespace=" + encode(namespace) + "&tag=" + encode(tag)
                + "&timestamp_from=" + (createdAt - 60000);
        HttpRequest request = HttpRequest.newBuilder(URI.create(url)).timeout(Duration.ofSeconds(30)).GET().build();
        try {
            HttpResponse<String> response = http.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() != 200) {
                return List.of();
            }
            Map<String, Object> body = json.toType(response.body(), Json.MAP_TYPE);
            Object emails = body.get("emails");
            return emails instanceof List ? cast(emails) : List.of();
        } catch (IOException e) {
            throw new IllegalStateException(e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException(e);
        }
    }

    private static Properties load() {
        Properties properties = new Properties();
        try (InputStream stream = TestmailInbox.class.getClassLoader().getResourceAsStream("config/testmail.properties")) {
            if (stream != null) {
                properties.load(stream);
            }
        } catch (IOException e) {
            throw new IllegalStateException(e);
        }
        return properties;
    }

    private static String encode(String value) {
        return URLEncoder.encode(value, StandardCharsets.UTF_8);
    }

    @SuppressWarnings("unchecked")
    private <T> T cast(Object value) {
        return (T) value;
    }

    private static void sleep(long millis) {
        try {
            Thread.sleep(millis);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
