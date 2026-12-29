package com.telamin.mongoose.example.aeron;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;

class AeronRoundTripExampleTest {
    @Test @Timeout(20)
    void stopClosesTheClientBeforeItsDriver() throws Exception {
        var before = Thread.getAllStackTraces().keySet();
        java.nio.file.Files.createDirectories(java.nio.file.Path.of("target"));
        var directory = java.nio.file.Files.createTempDirectory(java.nio.file.Path.of("target"), "aeron-cleanup-");
        try (var driver = io.aeron.driver.MediaDriver.launchEmbedded(new io.aeron.driver.MediaDriver.Context()
                .aeronDirectoryName(directory.toAbsolutePath().toString()).dirDeleteOnShutdown(true))) {
            var sink = new AeronRoundTripExample.ClosingAeronSink();
            sink.setAeronDirectoryName(driver.aeronDirectoryName());
            try {
                sink.init();
                var clients = Thread.getAllStackTraces().keySet().stream()
                        .filter(t -> !before.contains(t) && t.getName().equals("aeron-client-conductor")).toList();
                assertFalse(clients.isEmpty(), "control must observe the sink's client thread");
                sink.stop();
                for (Thread client : clients) client.join(1000);
                assertTrue(clients.stream().noneMatch(Thread::isAlive), "stop must close the sink's Aeron client before the driver");
            } finally { sink.tearDown(); }
        }
    }

    @Test @Timeout(20)
    void exampleProducesExpectedOutput() throws Exception {
        var bytes = new ByteArrayOutputStream();
        var original = System.out;
        try (var capture = new PrintStream(bytes, true, StandardCharsets.UTF_8)) {
            System.setOut(capture);
            AeronRoundTripExample.main(new String[0]);
        } finally { System.setOut(original); }
        String output = bytes.toString(StandardCharsets.UTF_8);
        assertEquals(List.of("PRODUCED: hello", "PRODUCED: aeron", "PRODUCED: world"), output.lines().filter(l -> l.startsWith("PRODUCED:")).toList());
        assertEquals(List.of("CONSUMED: hello", "CONSUMED: aeron", "CONSUMED: world"), output.lines().filter(l -> l.startsWith("CONSUMED:")).toList());
    }
}
