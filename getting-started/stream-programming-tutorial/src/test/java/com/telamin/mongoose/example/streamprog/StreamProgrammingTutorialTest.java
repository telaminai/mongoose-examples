package com.telamin.mongoose.example.streamprog;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;

@org.junit.jupiter.api.Tag("runtime-graphs")
class StreamProgrammingTutorialTest {
    @Test @Timeout(20)
    void exampleProducesExpectedOutput() throws Exception {
        var bytes = new ByteArrayOutputStream();
        var original = System.out;
        try (var capture = new PrintStream(bytes, true, StandardCharsets.UTF_8)) {
            System.setOut(capture);
            StreamProgrammingTutorial.main(new String[0]);
        } finally { System.setOut(original); }
        String output = bytes.toString(StandardCharsets.UTF_8);
        assertEquals(List.of("Hello, WORLD!!"), output.lines().filter(l -> l.startsWith("Hello,")).toList());
    }
}
