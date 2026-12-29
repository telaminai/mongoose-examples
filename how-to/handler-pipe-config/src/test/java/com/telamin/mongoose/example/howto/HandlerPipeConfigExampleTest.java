package com.telamin.mongoose.example.howto;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;

class HandlerPipeConfigExampleTest {
    @Test @Timeout(20)
    void exampleProducesExpectedOutput() throws Exception {
        var bytes = new ByteArrayOutputStream();
        var original = System.out;
        try (var capture = new PrintStream(bytes, true, StandardCharsets.UTF_8)) {
            System.setOut(capture);
            HandlerPipeConfigExample.main(new String[0]);
        } finally { System.setOut(original); }
        String output = bytes.toString(StandardCharsets.UTF_8);
        assertEquals(List.of("Subscriber: received 'first-order' (#1)", "Subscriber: received 'second-order' (#2)", "Subscriber: received 'third-order' (#3)"), output.lines().filter(l -> l.startsWith("Subscriber: received")).toList());
        assertTrue(output.contains("Subscriber received 3 event(s)."), output);
        assertFalse(output.contains("Admin web up"), "default run binds no web port");
    }
}
