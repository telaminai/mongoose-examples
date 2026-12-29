package com.telamin.mongoose.example.spring.loader;

import com.telamin.mongoose.plugin.loader.spring.SpringEventHandlerLoader;
import com.telamin.mongoose.plugin.loader.spring.SpringEventHandlerLoader.EventSpringFile;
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
 * Boots a Mongoose server that loads an event-processor topology from a Spring
 * XML bean graph using svc-loader-spring, then publishes a few events from an
 * in-memory feed so the loaded processor (a {@link SpringLogHandler}) can log
 * them.
 *
 * <p>The feed is named {@code springLoader} to match the loader's default
 * processor group; with {@code broadcast=true} it would reach every group
 * regardless, but matching the name keeps the wiring obvious.
 */
// docs:start example-spring-service-loader-example
public class SpringServiceLoaderExample {

    private static final String SPRING_RESOURCE = "/spring/log-processor.xml";

    public static void main(String[] args) throws Exception {
        Path springPath = locateXml();
        System.out.println("Using Spring XML from: " + springPath);

        EventSpringFile loadConfig = new EventSpringFile();
        loadConfig.setSpringFile(springPath.toString());
        loadConfig.setCompile(true);
        loadConfig.setAddEventAuditor(false);

        SpringEventHandlerLoader springLoader = new SpringEventHandlerLoader();
        springLoader.setLoadAtStartup(Set.of(loadConfig));
        springLoader.setGeneratedSourceDir("target/runtime-generated/java");
        springLoader.setGeneratedResourcesDir("target/runtime-generated/resources");

        InMemoryEventSource<String> eventSource = new InMemoryEventSource<>();
        EventFeedConfig<?> feedConfig = EventFeedConfig.builder()
                .instance(eventSource)
                .name("springLoader")
                .agent("producer-agent", new SleepingMillisIdleStrategy(1))
                .broadcast(true)
                .build();

        ServiceConfig<SpringEventHandlerLoader> loaderService = ServiceConfig.<SpringEventHandlerLoader>builder()
                .service(springLoader)
                .serviceClass(SpringEventHandlerLoader.class)
                .name("springLoaderService")
                .build();

        MongooseServerConfig serverConfig = MongooseServerConfig.builder()
                .addEventFeed(feedConfig)
                .addService(loaderService)
                .build();

        MongooseServer server = MongooseServer.bootServer(serverConfig);
        try {
            SpringLogHandler handler = null;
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

    private static Path locateXml() throws Exception {
        URL url = SpringServiceLoaderExample.class.getResource(SPRING_RESOURCE);
        if (url == null) {
            throw new IllegalStateException("Could not find classpath resource " + SPRING_RESOURCE);
        }
        if (url.getProtocol().equals("file")) return Paths.get(url.toURI());
        java.nio.file.Files.createDirectories(Path.of("target"));
        Path copy = java.nio.file.Files.createTempFile(Path.of("target"), "loaded-example-", ".xml");
        try (var in = url.openStream()) {
            java.nio.file.Files.copy(in, copy, java.nio.file.StandardCopyOption.REPLACE_EXISTING);
        }
        copy.toFile().deleteOnExit();
        return copy;
    }
}
// docs:end example-spring-service-loader-example
