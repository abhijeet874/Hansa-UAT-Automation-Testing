package hansa.mail;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.security.SecureRandom;
import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.openqa.selenium.json.Json;

public class MailTmInbox {

    private static final String BASE = "https://api.mail.tm";
    private static final Pattern LINK = Pattern.compile("https?://[^\\s\"<>]+");

    private final HttpClient http = HttpClient.newHttpClient();
    private final Json json = new Json();
    private final String address;
    private final String token;

    private MailTmInbox(String address, String token) {
        this.address = address;
        this.token = token;
    }

    public static MailTmInbox create() {
        MailTmInbox helper = new MailTmInbox(null, null);
        String domain = helper.firstDomain();
        SecureRandom random = new SecureRandom();
        String password = "Pw" + Long.toString(Math.abs(random.nextLong()), 36) + "!9";
        for (int attempt = 0; attempt < 8; attempt++) {
            String address = "hc" + (100000000 + random.nextInt(900000000)) + "@" + domain;
            HttpResponse<String> created = helper.send("POST", "/accounts", "{\"address\":\"" + address + "\",\"password\":\"" + password + "\"}", null);
            if (created.statusCode() == 201) {
                sleep(2000);
                HttpResponse<String> auth = helper.send("POST", "/token", "{\"address\":\"" + address + "\",\"password\":\"" + password + "\"}", null);
                if (auth.statusCode() == 200) {
                    return new MailTmInbox(address, helper.map(auth.body()).get("token").toString());
                }
            }
            sleep(4000);
        }
        throw new IllegalStateException("Could not create a mail.tm inbox");
    }

    public String address() {
        return address;
    }

    public Map<String, Object> waitForMessage(String subject, int seconds) {
        long end = System.currentTimeMillis() + seconds * 1000L;
        while (System.currentTimeMillis() < end) {
            HttpResponse<String> list = send("GET", "/messages", null, token);
            if (list.statusCode() == 200) {
                for (Object item : members(map(list.body()))) {
                    Map<String, Object> summary = cast(item);
                    if (subject.equals(summary.get("subject"))) {
                        return map(send("GET", "/messages/" + summary.get("id"), null, token).body());
                    }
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

    private String firstDomain() {
        HttpResponse<String> response = send("GET", "/domains", null, null);
        return cast(members(map(response.body())).get(0)).get("domain").toString();
    }

    private HttpResponse<String> send(String method, String path, String body, String bearer) {
        HttpRequest.Builder builder = HttpRequest.newBuilder(URI.create(BASE + path)).timeout(Duration.ofSeconds(30));
        if (bearer != null) {
            builder.header("Authorization", "Bearer " + bearer);
        }
        if (body != null) {
            builder.header("Content-Type", "application/json").method(method, HttpRequest.BodyPublishers.ofString(body));
        } else {
            builder.method(method, HttpRequest.BodyPublishers.noBody());
        }
        try {
            return http.send(builder.build(), HttpResponse.BodyHandlers.ofString());
        } catch (IOException e) {
            throw new IllegalStateException(e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException(e);
        }
    }

    private Map<String, Object> map(String body) {
        return json.toType(body, Json.MAP_TYPE);
    }

    @SuppressWarnings("unchecked")
    private Map<String, Object> cast(Object value) {
        return (Map<String, Object>) value;
    }

    @SuppressWarnings("unchecked")
    private List<Object> members(Map<String, Object> collection) {
        return (List<Object>) collection.get("hydra:member");
    }

    private static void sleep(long millis) {
        try {
            Thread.sleep(millis);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
