package com.telamin.mongoose.example.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;

class ServicePluginExampleTest {
    @Test @Timeout(20)
    void exampleProducesExpectedOutput() throws Exception {
        var bytes = new ByteArrayOutputStream();
        var original = System.out;
        try (var capture = new PrintStream(bytes, true, StandardCharsets.UTF_8)) {
            System.setOut(capture);
            ServicePluginExample.main(new String[0]);
        } finally { System.setOut(original); }
        String output = bytes.toString(StandardCharsets.UTF_8);
        assertEquals(java.util.stream.IntStream.rangeClosed(1, 8).mapToObj(i -> "Event processed: Welcome DEMO-" + i + "!!! from Mongoose!").toList(), output.lines().filter(l -> l.startsWith("Event processed:")).toList());
        assertTrue(output.contains("Final message count: 8"), output);
        assertTrue(output.contains("Metrics worker reported: true"), output);
    }
}
