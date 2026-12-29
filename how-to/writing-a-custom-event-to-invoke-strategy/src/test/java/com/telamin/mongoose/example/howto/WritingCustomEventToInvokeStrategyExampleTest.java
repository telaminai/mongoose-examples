package com.telamin.mongoose.example.howto;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;

class WritingCustomEventToInvokeStrategyExampleTest {
    @Test @Timeout(20)
    void exampleProducesExpectedOutput() throws Exception {
        var bytes = new ByteArrayOutputStream();
        var original = System.out;
        try (var capture = new PrintStream(bytes, true, StandardCharsets.UTF_8)) {
            System.setOut(capture);
            WritingCustomEventToInvokeStrategyExample.main(new String[0]);
        } finally { System.setOut(original); }
        String output = bytes.toString(StandardCharsets.UTF_8);
        assertTrue(output.contains("Processed strings: [HELLO, WORLD, CUSTOM STRATEGY]"), output);
        assertTrue(output.contains("Processed numbers: [84.0, 6.28, 200.0]"), output);
        assertTrue(output.contains("Total messages in sink: 8"), output);
        assertTrue(output.contains("custom-event-1"), output);
        assertTrue(output.contains("custom-event-2"), output);
    }
}
