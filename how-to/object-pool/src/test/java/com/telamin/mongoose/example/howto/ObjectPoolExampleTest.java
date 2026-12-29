package com.telamin.mongoose.example.howto;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;

class ObjectPoolExampleTest {
    @Test @Timeout(20)
    void exampleProducesExpectedOutput() throws Exception {
        var bytes = new ByteArrayOutputStream();
        var original = System.out;
        try (var capture = new PrintStream(bytes, true, StandardCharsets.UTF_8)) {
            System.setOut(capture);
            ObjectPoolExample.main(new String[0]);
        } finally { System.setOut(original); }
        String output = bytes.toString(StandardCharsets.UTF_8);
        assertTrue(output.contains("Published 3 basic pooled messages"), output);
        assertTrue(output.contains("Processed messages: 1003"), output);
        assertTrue(output.contains("Burst publishing completed. Total processed: 5000"), output);
    }
}
