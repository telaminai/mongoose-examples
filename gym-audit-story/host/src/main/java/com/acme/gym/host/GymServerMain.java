package com.acme.gym.host;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.telamin.mongoose.MongooseServer;
import com.telamin.mongoose.service.audit.MongooseAuditIntrospectionService;
import java.io.StringReader;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.time.Duration;
import java.util.Map;

/** One process and a new run directory per demonstration; no restart/recovery claim. */
// docs:start gym-host-lifecycle
public final class GymServerMain implements AutoCloseable {
    private static final ObjectMapper JSON = new ObjectMapper();
    private MongooseServer server;
    private final Path run;
    private final String oldRegistry;
    private boolean closed;

    public GymServerMain(Path directory) throws Exception {
        run = directory.toAbsolutePath().normalize();
        // Refuse reuse: the in-memory membership is not a persisted checkpoint.
        Files.createDirectory(run);
        oldRegistry = System.getProperty("mongoose.servers.dir");
        System.setProperty("mongoose.servers.dir", run.resolve("registry").toString());
        try {
            try (var input = getClass().getResourceAsStream("/gym/input.txt")) {
                if (input == null) throw new IllegalStateException("missing gym input");
                Files.copy(input, run.resolve("input.txt"));
            }
            String config = resource("/gym/server.yml")
                    .replace("@INPUT@", JSON.writeValueAsString(run.resolve("input.txt").toString()))
                    .replace("@OUTPUT@", JSON.writeValueAsString(run.resolve("output.txt").toString()))
                    .replace("@AUDIT@", JSON.writeValueAsString(run.resolve("audit").toString()));
            Files.writeString(run.resolve("server.yml"), config);
            server = MongooseServer.bootServer(new StringReader(config));
            var capture = server.servicesRegistered().stream().map(s -> s.instance())
                    .filter(MongooseAuditIntrospectionService.class::isInstance)
                    .map(MongooseAuditIntrospectionService.class::cast).findFirst().orElseThrow();
            long deadline = System.nanoTime() + Duration.ofSeconds(20).toNanos();
            while (!capture.currentSinks().containsKey("processor-agent/gymProcessor")) {
                if (System.nanoTime() >= deadline) throw new IllegalStateException("audit capture not ready; input remains gated");
                Thread.sleep(10);
            }
            JsonNode registry = JSON.readTree(run.resolve("registry/gym-demo").toFile());
            URI url = URI.create(registry.path("url").asText());
            if (!"127.0.0.1".equals(url.getHost()) || url.getPort() <= 0) throw new IllegalStateException("loopback listener not ready");
            var process = ProcessHandle.current();
            Files.writeString(run.resolve("ready.json"), JSON.writeValueAsString(Map.of(
                    "url", url.toString(), "pid", process.pid(),
                    "started", process.info().startInstant().orElseThrow().toString())));
            int feeds = 0;
            for (var service : server.servicesRegistered()) {
                if (service.instance() instanceof CaptureReadyFileEventSource feed) { feed.permitRead(); feeds++; }
            }
            if (feeds != 1) throw new IllegalStateException("expected one gated input feed");
        } catch (Exception failure) {
            try { close(); } catch (Exception cleanup) { failure.addSuppressed(cleanup); }
            throw failure;
        }
    }

    private static String resource(String name) throws Exception {
        try (var input = GymServerMain.class.getResourceAsStream(name)) {
            if (input == null) throw new IllegalStateException("missing resource " + name);
            return new String(input.readAllBytes(), StandardCharsets.UTF_8);
        }
    }

    private static JsonNode running(Path run) throws Exception {
        if (Files.exists(run.resolve("stopped.txt"))) throw new IllegalStateException("this run has stopped");
        var ready = JSON.readTree(run.resolve("ready.json").toFile());
        var process = ProcessHandle.of(ready.path("pid").asLong()).filter(ProcessHandle::isAlive).orElseThrow();
        if (!process.info().startInstant().orElseThrow().toString().equals(ready.path("started").asText()))
            throw new IllegalStateException("stale run identity");
        var uri = URI.create(ready.path("url").asText());
        if (!"http".equals(uri.getScheme()) || !"127.0.0.1".equals(uri.getHost()) || uri.getPort() <= 0)
            throw new IllegalStateException("only this example's loopback endpoint is accepted");
        return ready;
    }

    public static Path export(Path run) throws Exception {
        String url = running(run).path("url").asText();
        try (var http = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(5)).build()) {
            var files = JSON.readTree(get(http, url + "/api/audit/files"));
            if (!files.isArray()) throw new IllegalStateException("expected capture list");
            JsonNode current = null;
            for (var file : files) {
                if (file.path("processorName").asText().equals("processor-agent/gymProcessor") && file.path("isLive").asBoolean()) {
                    if (current != null) throw new IllegalStateException("ambiguous live capture");
                    current = file;
                }
            }
            if (current == null) throw new IllegalStateException("no live gym capture");
            String id = URLEncoder.encode(current.path("id").asText(), StandardCharsets.UTF_8);
            String yaml = get(http, url + "/api/audit/file/" + id + "/export?format=yaml");
            // The destination is always this run's own exported evidence.
            Path output = run.resolve("audit-export.yaml");
            Files.writeString(output, yaml);
            return output;
        }
    }

    private static String get(HttpClient client, String url) throws Exception {
        var response = client.send(HttpRequest.newBuilder(URI.create(url)).timeout(Duration.ofSeconds(10)).GET().build(), HttpResponse.BodyHandlers.ofString());
        if (response.statusCode() != 200) throw new IllegalStateException("audit HTTP status " + response.statusCode());
        return response.body();
    }

    public boolean isRunning() { return server != null && server.isStarted(); }

    @Override public synchronized void close() throws Exception {
        if (closed) return;
        try {
            if (server != null) {
                var stopped = server.shutdown();
                if (!stopped.complete()) throw new IllegalStateException("shutdown incomplete: " + stopped);
                Files.writeString(run.resolve("stopped.txt"), "complete\n");
            }
            closed = true;
        } finally {
            if (oldRegistry == null) System.clearProperty("mongoose.servers.dir");
            else System.setProperty("mongoose.servers.dir", oldRegistry);
        }
    }

    public static void main(String[] args) throws Exception {
        if (args.length != 2) throw new IllegalArgumentException("start|export|stop NEW_RUN_DIRECTORY");
        Path run = Path.of(args[1]).toAbsolutePath();
        switch (args[0]) {
            case "export" -> System.out.println(export(run));
            case "stop" -> {
                running(run);
                Files.writeString(run.resolve("stop.request"), "stop\n");
                long deadline = System.nanoTime() + Duration.ofSeconds(30).toNanos();
                while (!Files.exists(run.resolve("stopped.txt"))) {
                    if (System.nanoTime() >= deadline) throw new IllegalStateException("stop not confirmed");
                    Thread.sleep(20);
                }
                System.out.println("Gym server stopped cleanly");
            }
            case "start" -> {
                try (var session = new GymServerMain(run)) {
                    Thread hook = new Thread(() -> {
                        try { session.close(); } catch (Exception e) { e.printStackTrace(); }
                    }, "gym-shutdown");
                    Runtime.getRuntime().addShutdownHook(hook);
                    try {
                        System.out.println("Gym server ready; run export or stop with the same run directory");
                        while (!Files.exists(run.resolve("stop.request"))) Thread.sleep(50);
                    } finally { Runtime.getRuntime().removeShutdownHook(hook); }
                }
            }
            default -> throw new IllegalArgumentException("expected start, export or stop");
        }
    }
}
// docs:end gym-host-lifecycle
