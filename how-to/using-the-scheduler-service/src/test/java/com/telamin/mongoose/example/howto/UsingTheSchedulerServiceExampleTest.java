package com.telamin.mongoose.example.howto;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;

class UsingTheSchedulerServiceExampleTest {
    @Test @Timeout(20)
    void exampleProducesExpectedOutput() throws Exception {
        var bytes = new ByteArrayOutputStream();
        var original = System.out;
        try (var capture = new PrintStream(bytes, true, StandardCharsets.UTF_8)) {
            System.setOut(capture);
            UsingTheSchedulerServiceExample.main(new String[0]);
        } finally { System.setOut(original); }
        String output = bytes.toString(StandardCharsets.UTF_8);
        assertEquals(1, output.lines().filter(l -> l.contains("One-shot action executed!")).count(), output);
        assertEquals(1, output.lines().filter(l -> l.contains("Scheduled time action executed!")).count(), output);
        assertTrue(output.contains("Periodic job execution #3 "), output);
        assertTrue(output.contains("Periodic job stopped"), output);
    }
}
