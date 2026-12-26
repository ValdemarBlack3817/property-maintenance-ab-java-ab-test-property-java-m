package com.example.propertyab;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class InfraiClient {
    private static final String BASE_URL = "https://api.infrai.cc";
    private final String key;
    private final HttpClient http;

    public InfraiClient(String key) {
        if (key == null || key.isBlank()) throw new IllegalArgumentException("INFRAI_API_KEY is required");
        this.key = key;
        this.http = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(10)).build();
    }

    public String flagValue(String flagKey, String userId, String defaultValue) throws IOException, InterruptedException {
        String path = "/v1/flags/get_value/" + encode(flagKey) + "?user_id=" + encode(userId) + "&default_value=" + encode(defaultValue);
        return call("GET", path).value("value", defaultValue);
    }

    public String user(String userId) throws IOException, InterruptedException {
        return call("GET", "/v1/auth/user/get/" + encode(userId)).value("id", userId);
    }

    private Envelope call(String method, String path) throws IOException, InterruptedException {
        for (int attempt = 0; attempt < 4; attempt++) {
            HttpRequest request = HttpRequest.newBuilder(URI.create(BASE_URL + path))
                    .timeout(Duration.ofSeconds(20)).header("Authorization", "Bearer " + key)
                    .header("Accept", "application/json").method(method, HttpRequest.BodyPublishers.noBody()).build();
            HttpResponse<String> response = http.send(request, HttpResponse.BodyHandlers.ofString());
            Envelope envelope = new Envelope(response.body());
            if (response.statusCode() == 429) {
                long wait = retryAfter(response, attempt);
                Thread.sleep(wait);
                continue;
            }
            if (!envelope.ok()) throw new InfraiException(envelope.error());
            return envelope;
        }
        throw new IOException("retry budget exhausted");
    }

    private static long retryAfter(HttpResponse<String> response, int attempt) {
        return response.headers().firstValue("Retry-After").map(v -> Long.parseLong(v) * 1000L)
                .orElse(250L * (1L << attempt));
    }

    private static String encode(String value) { return java.net.URLEncoder.encode(value, java.nio.charset.StandardCharsets.UTF_8); }

    public static final class InfraiException extends IOException {
        public InfraiException(String message) { super(message); }
    }

    static final class Envelope {
        private final String json;
        Envelope(String json) { this.json = json == null ? "" : json; }
        boolean ok() { return json.matches("(?s).*\\\"ok\\\"\\s*:\\s*true.*"); }
        String error() { return field("message", "Infrai request rejected"); }
        String value(String name, String fallback) { return field(name, fallback); }
        private String field(String name, String fallback) {
            Matcher m = Pattern.compile("\\\"" + Pattern.quote(name) + "\\\"\\s*:\\s*\\\"([^\\\"]*)\\\"").matcher(json);
            return m.find() ? m.group(1) : fallback;
        }
    }
}
