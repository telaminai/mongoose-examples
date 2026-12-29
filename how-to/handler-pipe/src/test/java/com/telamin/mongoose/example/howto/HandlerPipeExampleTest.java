package com.telamin.mongoose.example.howto;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;

class HandlerPipeExampleTest {
    @Test @Timeout(20)
    void exampleProducesExpectedOutput() throws Exception {
        var bytes = new ByteArrayOutputStream();
        var original = System.out;
        try (var capture = new PrintStream(bytes, true, StandardCharsets.UTF_8)) {
            System.setOut(capture);
            HandlerPipeExample.main(new String[0]);
        } finally { System.setOut(original); }
        String output = bytes.toString(StandardCharsets.UTF_8);
        var orders = output.lines().filter(l -> l.startsWith("PROCESSED_ORDER[")).toList();
        var notices = output.lines().filter(l -> l.startsWith("PROCESSED_NOTIFICATION[")).toList();
        assertEquals(List.of("PROCESSED_ORDER[1]: early-order-1", "PROCESSED_ORDER[2]: order-123", "PROCESSED_ORDER[3]: order-456", "PROCESSED_ORDER[4]: coordinator-order-1", "PROCESSED_ORDER[5]: coordinator-order-2"), orders);
        assertEquals(List.of("PROCESSED_NOTIFICATION[1]: NOTIFICATION: EARLY-NOTIFICATION-1", "PROCESSED_NOTIFICATION[2]: NOTIFICATION: USER-LOGIN", "PROCESSED_NOTIFICATION[3]: NOTIFICATION: PAYMENT-RECEIVED", "PROCESSED_NOTIFICATION[4]: NOTIFICATION: COORDINATOR-NOTIFICATION-1", "PROCESSED_NOTIFICATION[5]: NOTIFICATION: COORDINATOR-NOTIFICATION-2"), notices);
    }
}
