package com.telamin.mongoose.example.howto;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;

class SchedulerProcessAsNewEventCycleExampleTest {
    @Test @Timeout(20)
    void exampleProducesExpectedOutput() throws Exception {
        var bytes = new ByteArrayOutputStream();
        var original = System.out;
        try (var capture = new PrintStream(bytes, true, StandardCharsets.UTF_8)) {
            System.setOut(capture);
            SchedulerProcessAsNewEventCycleExample.main(new String[0]);
        } finally { System.setOut(original); }
        String output = bytes.toString(StandardCharsets.UTF_8);
        assertEquals(java.util.stream.IntStream.range(0,5).mapToObj(i -> "BasicReEntrantHandler received: Re-Entrant Event [" + i + "]").toList(), output.lines().filter(l -> l.startsWith("BasicReEntrantHandler received:")).toList());
        var countdown = new ArrayList<String>();
        for (int i=10; i>=0; i--) countdown.add("CountdownHandler: Countdown: " + i);
        countdown.add("CountdownHandler: Countdown: BLAST OFF! 🚀");
        assertEquals(countdown, output.lines().filter(l -> l.startsWith("CountdownHandler:")).toList());
        var bursts = new ArrayList<String>();
        for (int b=1; b<=2; b++) for (int i=1; i<=3; i++) bursts.add("BurstPublisher: Burst " + b + " Event " + i);
        assertEquals(bursts, output.lines().filter(l -> l.startsWith("BurstPublisher:")).toList());
    }
}
