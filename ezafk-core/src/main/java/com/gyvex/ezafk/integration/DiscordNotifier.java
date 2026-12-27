package com.gyvex.ezafk.integration;

import com.gyvex.ezafk.bootstrap.Registry;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

/** Posts AFK events to a Discord webhook. Sends asynchronously and never logs the URL. */
public final class DiscordNotifier {
    private HttpClient client;

    public void send(String webhookUrl, String content) {
        try {
            URI uri = URI.create(webhookUrl.trim());
            if (!"https".equalsIgnoreCase(uri.getScheme())) {
                Registry.get().getLogger().warning("discord.webhook.url must be an https URL.");
                return;
            }
            if (client == null) {
                client = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(5)).build();
            }
            HttpRequest request = HttpRequest.newBuilder(uri)
                    .timeout(Duration.ofSeconds(10))
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(payload(content)))
                    .build();
            client.sendAsync(request, HttpResponse.BodyHandlers.discarding())
                    .whenComplete((response, error) -> {
                        if (error != null || response.statusCode() >= 300) {
                            Registry.get().getLogger().fine("Discord webhook message was not delivered"
                                    + (error == null ? " (HTTP " + response.statusCode() + ")" : ""));
                        }
                    });
        } catch (IllegalArgumentException e) {
            Registry.get().getLogger().warning("discord.webhook.url is not a valid URL.");
        }
    }

    /** JSON body with mentions disabled, so player names can never ping anyone. */
    static String payload(String content) {
        StringBuilder json = new StringBuilder("{\"content\":\"");
        for (int i = 0; i < content.length(); i++) {
            char c = content.charAt(i);
            if (c == '"' || c == '\\') {
                json.append('\\').append(c);
            } else if (c < 0x20) {
                json.append(String.format("\\u%04x", (int) c));
            } else {
                json.append(c);
            }
        }
        return json.append("\",\"allowed_mentions\":{\"parse\":[]}}").toString();
    }
}
