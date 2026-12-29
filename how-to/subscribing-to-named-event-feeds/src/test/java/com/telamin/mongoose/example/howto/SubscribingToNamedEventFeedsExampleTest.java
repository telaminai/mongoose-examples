package com.telamin.mongoose.example.howto;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;

class SubscribingToNamedEventFeedsExampleTest {
    @Test @Timeout(20)
    void exampleProducesExpectedOutput() throws Exception {
        var bytes = new ByteArrayOutputStream();
        var original = System.out;
        try (var capture = new PrintStream(bytes, true, StandardCharsets.UTF_8)) {
            System.setOut(capture);
            SubscribingToNamedEventFeedsExample.main(new String[0]);
        } finally { System.setOut(original); }
        String output = bytes.toString(StandardCharsets.UTF_8);
        var messages = output.lines().filter(l -> l.matches("[pon][12]")).toList();
        assertEquals(4, messages.size(), "four selected-feed messages, without duplicates");
        assertEquals(Set.of("p1", "p2", "n1", "n2"), new HashSet<>(messages), "orders feed is excluded");
        assertTrue(messages.indexOf("p1") < messages.indexOf("p2"), "prices retain their own order");
        assertTrue(messages.indexOf("n1") < messages.indexOf("n2"), "news retain their own order");
    }
}
