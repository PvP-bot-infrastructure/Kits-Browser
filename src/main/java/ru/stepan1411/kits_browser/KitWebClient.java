package ru.stepan1411.kits_browser;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;

/** Talks to the stepan1411 site (/api/auth and /api/kits). */
final class KitWebClient {
    private static final HttpClient CLIENT = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(10))
            .build();

    private KitWebClient() {
    }

    /** What the server said, or why the call failed. */
    static final class Failure extends Exception {
        Failure(String message) {
            super(message);
        }
    }

    static JsonObject get(String site, String pathAndQuery, String token) throws Failure {
        return send("GET", site, pathAndQuery, token, null);
    }

    static JsonObject post(String site, String path, String token, JsonObject body) throws Failure {
        return send("POST", site, path, token, body == null ? "{}" : body.toString());
    }

    private static JsonObject send(String method, String site, String path, String token, String body)
            throws Failure {
        String base = site == null || site.isBlank() ? KitWebConfig.DEFAULT_SITE : site;
        while (base.endsWith("/")) {
            base = base.substring(0, base.length() - 1);
        }
        URI uri;
        try {
            uri = URI.create(base + path);
        } catch (IllegalArgumentException exception) {
            throw new Failure("bad site URL: " + base);
        }
        HttpRequest.Builder request = HttpRequest.newBuilder(uri)
                .timeout(Duration.ofSeconds(20))
                .header("Accept", "application/json")
                .header("User-Agent", "KitsBrowser/" + KitsBrowser.VERSION);
        if (token != null && !token.isEmpty()) {
            request.header("Authorization", "Bearer " + token);
        }
        if ("POST".equals(method)) {
            request.header("Content-Type", "application/json; charset=utf-8");
            request.POST(HttpRequest.BodyPublishers.ofString(body, StandardCharsets.UTF_8));
        } else {
            request.GET();
        }

        HttpResponse<String> response;
        try {
            response = CLIENT.send(request.build(), HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
        } catch (IOException exception) {
            throw new Failure("cannot reach " + base + " (" + exception.getClass().getSimpleName() + ")");
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            throw new Failure("interrupted");
        }

        JsonObject parsed = null;
        String text = response.body();
        if (text != null && !text.isBlank()) {
            try {
                if (JsonParser.parseString(text).isJsonObject()) {
                    parsed = JsonParser.parseString(text).getAsJsonObject();
                }
            } catch (RuntimeException ignored) {
                // Non-JSON body: the status below is all we need.
            }
        }
        if (response.statusCode() >= 400) {
            String message = parsed != null && parsed.has("error")
                    ? parsed.get("error").getAsString() : "HTTP " + response.statusCode();
            throw new Failure(message);
        }
        return parsed == null ? new JsonObject() : parsed;
    }
}
