package com.telamin.mongoose.example.pnl.server;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.io.TempDir;
import java.nio.file.*;
import static org.junit.jupiter.api.Assertions.*;

@Tag("runtime-graphs")
class PnlExampleMainTest {
    @TempDir Path directory;
    @Test void filePipelineValuesADemoTradeInDollars() throws Exception {
        PnlExampleMain.main(new String[]{"--demo", directory.toString()});
        var lines = Files.readAllLines(directory.resolve("data-out/pnl-summary.jsonl"));
        assertFalse(lines.isEmpty());
        var json = com.telamin.mongoose.example.pnl.helper.DataMappers.objectMapper.readTree(lines.getLast());
        assertEquals("USD", json.path("mtmInstrument").path("instrumentName").asText());
        assertEquals(10.0, json.path("pnl").asDouble(), 1e-9, "100 EUR * 1.2 - 110 USD");
        assertEquals(2, json.path("mtmAssetMap").size(), "both trade legs remain in the portfolio");
        assertThrows(IllegalArgumentException.class, () -> PnlExampleMain.main(new String[]{"--demo", directory.toString()}), "never overwrite an existing example directory");
    }
}
