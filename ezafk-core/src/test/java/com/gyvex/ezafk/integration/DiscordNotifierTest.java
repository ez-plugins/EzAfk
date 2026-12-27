package com.gyvex.ezafk.integration;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class DiscordNotifierTest {
    @Test
    void escapesContentAndDisablesMentions() {
        assertEquals("{\"content\":\"@everyone \\\"x\\\" \\\\ \\u000a\",\"allowed_mentions\":{\"parse\":[]}}",
                DiscordNotifier.payload("@everyone \"x\" \\ \n"));
    }
}
