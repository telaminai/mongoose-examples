package com.telamin.mongoose.example.messagesink;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;

class MessageSinkExampleTest {
    @Test @Timeout(20)
    void exampleProducesExpectedOutput() throws Exception {
        var bytes = new ByteArrayOutputStream();
        var original = System.out;
        try (var capture = new PrintStream(bytes, true, StandardCharsets.UTF_8)) {
            System.setOut(capture);
            MessageSinkExample.main(new String[0]);
        } finally { System.setOut(original); }
        String output = bytes.toString(StandardCharsets.UTF_8);
        var messages = output.lines().filter(l -> l.contains("] MONGOOSE-EVENT: ")).toList();
        assertEquals(4, messages.size(), output);
        for (String line : messages) assertTrue(line.matches("\\[\\d{2}:\\d{2}:\\d{2}\\.\\d{3}\\] MONGOOSE-EVENT: .+"), line);
        assertEquals(List.of("Hello, Mongoose!", "This is a test message", "Custom message sink example", "Events are formatted with timestamps"),
                messages.stream().map(l -> l.substring(l.indexOf("MONGOOSE-EVENT: ") + 16)).toList());
    }
}
