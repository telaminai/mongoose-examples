package com.telamin.mongoose.example.yaml.loader;

import com.telamin.mongoose.plugin.loader.yaml.EventHandlerLoader;
import com.telamin.mongoose.plugin.loader.yaml.EventHandlerLoader.EventLoadAtStartup;
import com.telamin.mongoose.MongooseServer;
import com.telamin.mongoose.config.EventFeedConfig;
import com.telamin.mongoose.config.MongooseServerConfig;
import com.telamin.mongoose.config.ServiceConfig;
import com.telamin.mongoose.connector.memory.InMemoryEventSource;
import org.agrona.concurrent.SleepingMillisIdleStrategy;

import java.net.URISyntaxException;
import java.net.URL;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Set;

/**
 * Boots a Mongoose server that loads an event-processor topology from a YAML
 * file using svc-loader-yaml, then publishes a few events from an in-memory
 * feed so the processor (a {@link YamlLogHandler}) can log them.
 *
 * <p>The feed is named {@code yamlLoader} to match the loader's default
 * processor group; with {@code broadcast=true} it would reach every group
 * regardless, but matching the name keeps the wiring obvious.
 */
// docs:start example-yaml-service-loader-example
public class YamlServiceLoaderExample {

    private static final String YAML_RESOURCE = "/yaml/log-processor.yaml";

    public static void main(String[] args) throws Exception {
        Path yamlPath = locateYaml();
        System.out.println("Using YAML config from: " + yamlPath);

        EventLoadAtStartup loadConfig = new EventLoadAtStartup();
        loadConfig.setYamlFile(yamlPath.toString());
        loadConfig.setCompile(true);

        EventHandlerLoader yamlLoader = new EventHandlerLoader();
        yamlLoader.setLoadAtStartup(Set.of(loadConfig));
        yamlLoader.setGeneratedSourceDir("target/runtime-generated/java");
        yamlLoader.setGeneratedResourcesDir("target/runtime-generated/resources");

        InMemoryEventSource<String> eventSource = new InMemoryEventSource<>();
        EventFeedConfig<?> feedConfig = EventFeedConfig.builder()
                .instance(eventSource)
                .name("yamlLoader")
                .agent("producer-agent", new SleepingMillisIdleStrategy(1))
                .broadcast(true)
                .build();

        ServiceConfig<EventHandlerLoader> loaderService = ServiceConfig.<EventHandlerLoader>builder()
                .service(yamlLoader)
                .serviceClass(EventHandlerLoader.class)
                .name("yamlLoaderService")
                .build();

        MongooseServerConfig serverConfig = MongooseServerConfig.builder()
                .addEventFeed(feedConfig)
                .addService(loaderService)
                .build();

        MongooseServer server = MongooseServer.bootServer(serverConfig);
        try {
            YamlLogHandler handler = null;
            long startDeadline = System.nanoTime() + java.util.concurrent.TimeUnit.SECONDS.toNanos(10);
            while (System.nanoTime() < startDeadline) {
                var loaded = server.registeredProcessors().values().stream().flatMap(java.util.Collection::stream).findFirst();
                if (loaded.isPresent()) {
                    handler = loaded.get().eventProcessor().getNodeById("logHandler");
                    if (handler.isStarted()) break;
                }
                Thread.sleep(5);
            }
            if (handler == null || !handler.isStarted()) throw new IllegalStateException("Loaded processor did not start; check generation/sign-in errors");
            System.out.println("Sending events...");
            for (int i = 0; i < 5; i++) {
                eventSource.offer("Event #" + i);

            }
            long deadline = System.nanoTime() + java.util.concurrent.TimeUnit.SECONDS.toNanos(5);
            while (handler.getReceived() < 5 && System.nanoTime() < deadline) Thread.sleep(5);
            if (handler.getReceived() != 5) throw new IllegalStateException("Expected five loaded-handler events");
        } finally {
            server.stop();
        }
    }

    private static Path locateYaml() throws Exception {
        URL url = YamlServiceLoaderExample.class.getResource(YAML_RESOURCE);
        if (url == null) {
            throw new IllegalStateException("Could not find classpath resource " + YAML_RESOURCE);
        }
        // toURI handles spaces and non-ASCII characters correctly; new File(url.getPath()) does not.
        if (url.getProtocol().equals("file")) return Paths.get(url.toURI());
        java.nio.file.Files.createDirectories(Path.of("target"));
        Path copy = java.nio.file.Files.createTempFile(Path.of("target"), "loaded-example-", ".yaml");
        try (var in = url.openStream()) {
            java.nio.file.Files.copy(in, copy, java.nio.file.StandardCopyOption.REPLACE_EXISTING);
        }
        copy.toFile().deleteOnExit();
        return copy;
    }
}
// docs:end example-yaml-service-loader-example
