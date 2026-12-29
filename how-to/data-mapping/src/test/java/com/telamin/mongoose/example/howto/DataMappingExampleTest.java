package com.telamin.mongoose.example.howto;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;

class DataMappingExampleTest {
    @Test @Timeout(20)
    void exampleProducesExpectedOutput() throws Exception {
        var bytes = new ByteArrayOutputStream();
        var original = System.out;
        try (var capture = new PrintStream(bytes, true, StandardCharsets.UTF_8)) {
            System.setOut(capture);
            DataMappingExample.main(new String[0]);
        } finally { System.setOut(original); }
        String output = bytes.toString(StandardCharsets.UTF_8);
        var values = output.lines().filter(l -> l.startsWith("Processed mapped event:")).map(l -> l.substring(l.indexOf("transformedMessage=") + 19, l.indexOf(", timestamp="))).toList();
        assertEquals(List.of("MAPPED: HELLO WORLD", "MAPPED: DATA MAPPING", "MAPPED: MONGOOSE EXAMPLE"), values);
        assertTrue(output.contains("Total events processed: 3"), output);
    }
}
