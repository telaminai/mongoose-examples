package com.telamin.mongoose.example.spring.loader;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;

@org.junit.jupiter.api.Tag("runtime-graphs")
class SpringServiceLoaderExampleTest {
    @Test @Timeout(20)
    void exampleProducesExpectedOutput() throws Exception {
        var bytes = new ByteArrayOutputStream();
        var original = System.out;
        try (var capture = new PrintStream(bytes, true, StandardCharsets.UTF_8)) {
            System.setOut(capture);
            SpringServiceLoaderExample.main(new String[0]);
        } finally { System.setOut(original); }
        String output = bytes.toString(StandardCharsets.UTF_8);
        assertEquals(java.util.stream.IntStream.range(0, 5).mapToObj(i -> "SPRING-LOADED-HANDLER: Event #" + i).toList(), output.lines().filter(l -> l.startsWith("SPRING-LOADED-HANDLER: Event #")).toList());
    }
}
