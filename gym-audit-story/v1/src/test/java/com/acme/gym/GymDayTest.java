package com.acme.gym;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.acme.gym.node.Door.Decision;
import com.acme.gym.generated.GymProcessor;
import com.acme.gym.host.AppLineMapper;
import com.telamin.fluxtion.runtime.output.SinkRegistration;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

/** Runs the day in data/gym-day.txt through the generated processor; expected values written before the first run. */
class GymDayTest {

    // action, member, paid, inside, decision, reason: one row per door event of the day
    static final String[][] EXPECTED = {
        {"ENTER", "m3", "false", "0", "REFUSED", "not paid"},
        {"ENTER", "m1", "true", "1", "ADMITTED", "paid and room inside"},
        {"ENTER", "m1", "true", "2", "ADMITTED", "paid and room inside"},   // v1: a second tap is let in and counted again
        {"ENTER", "m2", "true", "2", "REFUSED", "full: 2 of 2 inside"},
        {"ENTER", "m3", "true", "2", "REFUSED", "full: 2 of 2 inside"},
        {"LEAVE", "m1", "true", "1", "LEFT", "member left"},
        {"ENTER", "m3", "true", "2", "ADMITTED", "paid and room inside"},
    };

    @Test
    void theDay() throws Exception {
        List<Object> out = new ArrayList<>();
        GymProcessor processor = new GymProcessor();
        processor.init();
        processor.onEvent(SinkRegistration.sink("output", out::add));
        processor.start();
        AppLineMapper mapper = new AppLineMapper();
        for (String line : new String(getClass().getResourceAsStream("/gym/input.txt").readAllBytes(), java.nio.charset.StandardCharsets.UTF_8).lines().toList()) {
            if (!line.isBlank()) processor.onEvent(mapper.apply(line));
        }
        List<String> actual = new ArrayList<>();
        for (Object o : out) {
            Decision d = (Decision) o;
            actual.add(String.join("|", d.action(), d.member(), "" + d.paid(), "" + d.inside(), d.decision(), d.reason()));
        }
        List<String> expected = new ArrayList<>();
        for (String[] row : EXPECTED) expected.add(String.join("|", row));
        try { assertEquals(expected, actual); } finally { processor.stop(); processor.tearDown(); }
    }
    @Test void unknownEntryAndUnmatchedLeaveAreExplicit() {
        var processor = new GymProcessor();
        List<Decision> out = new ArrayList<>();
        processor.init();
        processor.onEvent(SinkRegistration.sink("output", (Object value) -> out.add((Decision)value)));
        processor.start();
        try {
            processor.onEvent(new com.acme.gym.event.Enter("unknown"));
            assertEquals("not a member", out.getLast().reason());
            processor.onEvent(new com.acme.gym.event.Join("m1", "DEMO-A"));
            processor.onEvent(new com.acme.gym.event.Pay("m1"));
            processor.onEvent(new com.acme.gym.event.Enter("m1"));
            processor.onEvent(new com.acme.gym.event.Leave("unknown"));
            assertEquals("LEFT", out.getLast().decision());
            assertEquals(0, out.getLast().inside());
            processor.onEvent(new com.acme.gym.event.Leave("unknown"));
            assertEquals(0, out.getLast().inside());
        } finally { processor.stop(); processor.tearDown(); }
    }
}
