package com.telamin.mongoose.example.fivemin;

import com.telamin.mongoose.MongooseServer;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import java.io.StringReader;
import java.nio.file.*;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;

class YamlLaunchTest {
    @TempDir Path work;
    @Test void publishedYamlFiltersTheRealFileFeeds() throws Exception {
        Path input = Files.createDirectories(work.resolve("data-in"));
        for (String file : List.of("news-events", "price-events", "order-events"))
            Files.copy(Path.of("run/data-in", file), input.resolve(file));
        Path output = work.resolve("data-out/processed-events");
        String config = Files.readString(Path.of("run/appConfig.yml"))
                .replace("filename: data-in/", "filename: " + input.toAbsolutePath() + "/")
                .replace("filename: data-out/processed-events", "filename: " + output.toAbsolutePath());
        var server = MongooseServer.bootServer(new StringReader(config));
        try {
            long deadline = System.nanoTime() + java.util.concurrent.TimeUnit.SECONDS.toNanos(5);
            while ((!Files.exists(output) || Files.readAllLines(output).size() < 6) && System.nanoTime() < deadline) Thread.sleep(5);
        } finally { server.stop(); }
        var lines = Files.readAllLines(output);
        assertEquals(6, lines.size(), "only the two selected file feeds reach the sink");
        assertEquals(Set.of("news 1", "news 2", "news 3", "price-1", "price-2", "price-3"), new HashSet<>(lines));
        assertEquals(List.of("news 1", "news 2", "news 3"), lines.stream().filter(l -> l.startsWith("news")).toList());
        assertEquals(List.of("price-1", "price-2", "price-3"), lines.stream().filter(l -> l.startsWith("price")).toList());
    }
}
