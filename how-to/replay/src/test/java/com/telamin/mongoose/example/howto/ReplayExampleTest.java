package com.telamin.mongoose.example.howto;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;

class ReplayExampleTest {
    @Test @Timeout(20)
    void exampleProducesExpectedOutput() throws Exception {
        var bytes = new ByteArrayOutputStream();
        var original = System.out;
        try (var capture = new PrintStream(bytes, true, StandardCharsets.UTF_8)) {
            System.setOut(capture);
            ReplayExample.main(new String[0]);
        } finally { System.setOut(original); }
        String output = bytes.toString(StandardCharsets.UTF_8);
        var captured = output.lines().filter(l -> l.startsWith("Captured: event[")).map(l -> l.substring(l.indexOf("]=") + 2)).toList();
        assertEquals(List.of("first-event, clock_time=1696000000000", "second-event, clock_time=1696000001000", "third-event, clock_time=1696000002500", "event-at-T+3000, clock_time=1700000003000", "event-at-T+1000, clock_time=1700000001000", "event-at-T+5000, clock_time=1700000005000", "event-at-T+2000, clock_time=1700000002000", "event-at-T+0, clock_time=1700000000000", "reproducible-event-1, clock_time=1650000000100", "reproducible-event-2, clock_time=1650000000200", "reproducible-event-3, clock_time=1650000000300", "reproducible-event-1, clock_time=1650000000100", "reproducible-event-2, clock_time=1650000000200", "reproducible-event-3, clock_time=1650000000300"), captured);
        assertTrue(output.contains("Replay runs are identical: true"), output);
    }
}
