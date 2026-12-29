/*
 * SPDX-FileCopyrightText: © 2025 Gregory Higgins
 * SPDX-License-Identifier: AGPL-3.0-only
 */
package com.telamin.mongoose.example.aeron;

import com.telamin.mongoose.plugin.connector.aeron.AeronArchiveEventSource;
import com.telamin.mongoose.plugin.connector.aeron.AeronMessageSink;
import com.telamin.fluxtion.runtime.annotations.runtime.ServiceRegistered;
import com.telamin.fluxtion.runtime.node.ObjectEventHandlerNode;
import com.telamin.fluxtion.runtime.output.MessageSink;
import com.telamin.mongoose.MongooseServer;
import com.telamin.mongoose.config.EventFeedConfig;
import com.telamin.mongoose.config.EventProcessorConfig;
import com.telamin.mongoose.config.EventSinkConfig;
import com.telamin.mongoose.config.MongooseServerConfig;
import com.telamin.mongoose.connector.memory.InMemoryEventSource;
import org.agrona.concurrent.SleepingMillisIdleStrategy;

import java.util.concurrent.TimeUnit;

/**
 * Round-trip example: an in-memory producer feed publishes strings, a handler
 * forwards them onto an Aeron IPC channel via {@link AeronMessageSink}, and a
 * second handler reads them back from {@link AeronArchiveEventSource} in
 * {@code LIVE} mode. Both sides share an embedded Aeron {@code MediaDriver},
 * so no external infrastructure is required.
 *
 * <p>Wire diagram:
 * <pre>{@code
 *   InMemoryEventSource "producer"
 *           │ String events
 *           ▼
 *   ProducerHandler ──► AeronMessageSink ───┐
 *                                            │ aeron:ipc, stream 10
 *                                            ▼
 *                            AeronArchiveEventSource (LIVE)
 *                                            │
 *                                            ▼
 *                                    ConsumerHandler  ──► System.out
 * }</pre>
 *
 * <p>Run with: {@code mvn -pl plugins/connector-aeron-example exec:exec}, or
 * see the included integration test for the assertion shape.
 */
// docs:start example-connector-aeron-example
public final class AeronRoundTripExample {

    /** Mongoose stops ordinary services; this sink releases its Aeron client in tearDown. */
    public static class ClosingAeronSink extends AeronMessageSink {
        @Override public void stop() { tearDown(); }
    }

    public static final String CHANNEL = "aeron:ipc";
    public static final int STREAM_ID = 10;

    /** Forwards each String from the producer feed onto the Aeron sink. */
    public static class ProducerHandler extends ObjectEventHandlerNode {
        @Override public void start() { getContext().subscribeToNamedFeed("producer"); }
        @SuppressWarnings("unchecked")
        private MessageSink<String> aeronSink;

        @ServiceRegistered
        public void wire(MessageSink<?> sink, String name) {
            if ("aeron-out".equals(name)) {
                this.aeronSink = (MessageSink<String>) sink;
            }
        }

        @Override
        protected boolean handleEvent(Object event) {
            if (event instanceof String s && aeronSink != null) {
                System.out.println("PRODUCED: " + s);
                aeronSink.accept(s);
            }
            return true;
        }
    }

    /** Reads each String from the Aeron source and prints it. */
    public static class ConsumerHandler extends ObjectEventHandlerNode {
        private volatile int received;
        @Override public void start() { getContext().subscribeToNamedFeed("aeron-in"); }
        @Override
        protected boolean handleEvent(Object event) {
            if (event instanceof String s) {
                System.out.println("CONSUMED: " + s);
                received++;
            }
            return true;
        }
    }

    /** Build the server config used by both {@code main} and the test. */
    public static MongooseServerConfig buildConfig(InMemoryEventSource<String> producerFeed, String aeronDirectory, ConsumerHandler consumer) {
        AeronArchiveEventSource aeronSource = new AeronArchiveEventSource("aeron-live-feed");
        aeronSource.setMode(AeronArchiveEventSource.Mode.LIVE);
        aeronSource.setChannel(CHANNEL);
        aeronSource.setStreamId(STREAM_ID);
        aeronSource.setAeronDirectoryName(aeronDirectory);

        AeronMessageSink aeronSink = new ClosingAeronSink();
        aeronSink.setChannel(CHANNEL);
        aeronSink.setStreamId(STREAM_ID);
        aeronSink.setAeronDirectoryName(aeronDirectory);

        EventFeedConfig<?> producerCfg = EventFeedConfig.builder()
                .instance(producerFeed)
                .name("producer")
                .broadcast(false)
                .agent("producer-agent", new SleepingMillisIdleStrategy(1))
                .build();

        EventFeedConfig<?> aeronFeedCfg = EventFeedConfig.builder()
                .instance(aeronSource)
                .name("aeron-in")
                .broadcast(false)
                .agent("aeron-source-agent", new SleepingMillisIdleStrategy(1))
                .build();

        EventSinkConfig<?> aeronSinkCfg = EventSinkConfig.builder()
                .instance(aeronSink)
                .name("aeron-out")
                .build();

        EventProcessorConfig<?> producerProc = EventProcessorConfig.builder()
                .customHandler(new ProducerHandler())
                .name("producer-handler")
                .build();

        EventProcessorConfig<?> consumerProc = EventProcessorConfig.builder()
                .customHandler(consumer)
                .name("consumer-handler")
                .build();

        return MongooseServerConfig.builder()
                .addEventFeed(producerCfg)
                .addEventFeed(aeronFeedCfg)
                .addEventSink(aeronSinkCfg)
                .addProcessor("producer-processor", "producer-handler", producerProc)
                .addProcessor("consumer-processor", "consumer-handler", consumerProc)
                .build();
    }

    public static void main(String[] args) throws Exception {
        java.nio.file.Files.createDirectories(java.nio.file.Path.of("target"));
        String directory = java.nio.file.Files.createTempDirectory(java.nio.file.Path.of("target"), "aeron-example-").toAbsolutePath().toString();
        try (var driver = io.aeron.driver.MediaDriver.launchEmbedded(new io.aeron.driver.MediaDriver.Context()
                .aeronDirectoryName(directory).dirDeleteOnShutdown(true))) {
            InMemoryEventSource<String> producer = new InMemoryEventSource<>();
            ConsumerHandler consumer = new ConsumerHandler();
            MongooseServer server = MongooseServer.bootServer(buildConfig(producer, driver.aeronDirectoryName(), consumer));
            try {
                producer.offer("hello");
                producer.offer("aeron");
                producer.offer("world");
                long deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(10);
                while (consumer.received < 3 && System.nanoTime() < deadline) TimeUnit.MILLISECONDS.sleep(5);
                if (consumer.received != 3) throw new IllegalStateException("Expected three Aeron round-trip messages");
            } finally { server.stop(); }
        }
    }
}
// docs:end example-connector-aeron-example
