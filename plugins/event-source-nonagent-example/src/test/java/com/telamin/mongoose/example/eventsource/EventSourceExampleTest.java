package com.telamin.mongoose.example.eventsource;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;

class EventSourceExampleTest {
    @Test @Timeout(20)
    void exampleProducesExpectedOutput() throws Exception {
        var bytes = new ByteArrayOutputStream();
        var original = System.out;
        try (var capture = new PrintStream(bytes, true, StandardCharsets.UTF_8)) {
            System.setOut(capture);
            EventSourceExample.main(new String[0]);
        } finally { System.setOut(original); }
        String output = bytes.toString(StandardCharsets.UTF_8);
        var events = output.lines().filter(l -> l.startsWith("Event in:")).toList();
        assertTrue(events.size() >= 3, output);
        long previous = 0;
        for (String event : events) {
            var match = java.util.regex.Pattern.compile("timestamp=(\\d+)").matcher(event);
            assertTrue(match.find(), event);
            long timestamp = Long.parseLong(match.group(1));
            assertTrue(timestamp > previous, "each heartbeat has its own increasing timestamp");
            previous = timestamp;
        }
    }
}
