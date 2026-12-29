package com.telamin.mongoose.example.howto;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;

class PerformanceMonitoringExampleTest {
    @Test @Timeout(20)
    void exampleProducesExpectedOutput() throws Exception {
        var bytes = new ByteArrayOutputStream();
        var original = System.out;
        try (var capture = new PrintStream(bytes, true, StandardCharsets.UTF_8)) {
            System.setOut(capture);
            PerformanceMonitoringExample.main(new String[0]);
        } finally { System.setOut(original); }
        String output = bytes.toString(StandardCharsets.UTF_8);
        assertTrue(output.contains("Counters (operational=true)"), output);
        assertEquals(1, output.lines().filter(l -> l.trim().matches("feed\\.ticker-feed\\.published\\s+1000")).count(), output);
    }
}
