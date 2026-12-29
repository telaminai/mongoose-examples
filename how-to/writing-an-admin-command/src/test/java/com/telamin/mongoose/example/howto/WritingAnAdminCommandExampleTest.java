package com.telamin.mongoose.example.howto;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;

class WritingAnAdminCommandExampleTest {
    @Test @Timeout(20)
    void exampleProducesExpectedOutput() throws Exception {
        var bytes = new ByteArrayOutputStream();
        var original = System.out;
        try (var capture = new PrintStream(bytes, true, StandardCharsets.UTF_8)) {
            System.setOut(capture);
            WritingAnAdminCommandExample.main(new String[0]);
        } finally { System.setOut(original); }
        String output = bytes.toString(StandardCharsets.UTF_8);
        assertTrue(output.contains("Output: pong from processor"), output);
        assertTrue(output.contains("Output: Echo from processor: Hello from admin command"), output);
        assertTrue(output.contains("Output: Cache size: 5"), output);
        assertTrue(output.contains("Output: Cache cleared"), output);
        assertTrue(output.contains("Output: Cache size: 0"), output);
        assertEquals(List.of("  Processed: Hello World (count: 1)", "  Processed: 42 (count: 2)", "  Processed: Admin Command Example (count: 3)", "  Processed: 3.14 (count: 4)"), output.lines().filter(l -> l.startsWith("  Processed:")).toList());
    }
}
