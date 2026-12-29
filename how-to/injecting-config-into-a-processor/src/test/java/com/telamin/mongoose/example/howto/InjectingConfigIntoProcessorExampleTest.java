package com.telamin.mongoose.example.howto;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;

class InjectingConfigIntoProcessorExampleTest {
    @Test @Timeout(20)
    void exampleProducesExpectedOutput() throws Exception {
        var bytes = new ByteArrayOutputStream();
        var original = System.out;
        try (var capture = new PrintStream(bytes, true, StandardCharsets.UTF_8)) {
            System.setOut(capture);
            InjectingConfigIntoProcessorExample.main(new String[0]);
        } finally { System.setOut(original); }
        String output = bytes.toString(StandardCharsets.UTF_8);
        var lines = output.lines().filter(l -> l.startsWith("Processed: ")).toList();
        assertEquals(6, lines.size(), output);
        for (int i = 1; i <= 6; i++) assertEquals("Processed: Hello from Config - event" + i + " (count: " + i + ", multiplied: " + (i * 2.5) + ")", lines.get(i - 1));
        assertEquals(1, output.lines().filter(l -> l.equals("*** THRESHOLD REACHED! Processed 5 events ***")).count());
        assertTrue(output.contains("Threshold reached: true"), output);
    }
}
