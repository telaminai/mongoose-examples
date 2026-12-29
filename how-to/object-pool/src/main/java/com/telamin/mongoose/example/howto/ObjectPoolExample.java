package com.telamin.mongoose.example.howto;

import com.telamin.fluxtion.runtime.annotations.runtime.ServiceRegistered;
import com.telamin.fluxtion.runtime.node.ObjectEventHandlerNode;
import com.telamin.fluxtion.runtime.output.MessageSink;
import com.telamin.mongoose.MongooseServer;
import com.telamin.mongoose.config.*;
import com.telamin.mongoose.connector.memory.InMemoryMessageSink;
import com.telamin.mongoose.service.extension.AbstractEventSourceService;
import com.telamin.mongoose.service.pool.impl.BasePoolAware;
import com.telamin.mongoose.service.pool.ObjectPool;
import com.telamin.mongoose.service.pool.ObjectPoolsRegistry;

import java.lang.management.GarbageCollectorMXBean;
import java.lang.management.ManagementFactory;
import java.util.concurrent.TimeUnit;

/**
 * Example demonstrating how to use Object Pool for pooled event publishing.
 * 
 * This example shows:
 * - Creating pooled message types that extend BasePoolAware
 * - Using ObjectPoolsRegistry to create and manage object pools
 * - Publishing pooled events with automatic reference counting
 * - Pooled event processing; allocation and GC depend on the application
 * - Performance monitoring with GC and memory statistics
 */
// docs:start example-object-pool
public class ObjectPoolExample {

    public static void main(String[] args) throws Exception {
        int sampleSize = args.length == 0 ? 1000 : Integer.parseInt(args[0]);
        if (sampleSize < 1 || sampleSize > 1_000_000) throw new IllegalArgumentException("Choose 1 to 1000000 messages");
        System.out.println("Object Pool Example Started");
        System.out.println("Demonstrating pooled event publishing...");

        // Create the pooled event source
        PooledEventSource eventSource = new PooledEventSource();

        // Create processor that handles pooled events
        PooledMessageProcessor processor = new PooledMessageProcessor();

        // Create sink to collect processed events
        InMemoryMessageSink sink = new InMemoryMessageSink();

        // Configure and start the server using the simpler API
        MongooseServerConfig serverConfig = new MongooseServerConfig()
                .addProcessor("pool-processor", processor, "pool-processor-agent")
                .addEventSource(eventSource, "pooled-event-source", true);

        MongooseServer server = MongooseServer.bootServer(serverConfig);

        try {
            // Wait for system to initialize


            System.out.println("\nStarting high-rate publishing demonstration...");

            // Demonstrate different publishing patterns
            demonstrateBasicPooling(eventSource);
            await(() -> processor.getProcessedCount() == 3);
            demonstrateHighRatePublishing(eventSource, processor, sampleSize);
            demonstrateBurstPublishing(eventSource, processor);

        } finally {
            server.stop();
        }

        System.out.println("\nObject Pool Example Completed");
    }

    private static void demonstrateBasicPooling(PooledEventSource eventSource) throws InterruptedException {
        System.out.println("\n=== Basic Pooling Demo ===");

        // Publish a few messages to show basic pooling
        eventSource.publish("basic-message-1");
        eventSource.publish("basic-message-2");
        eventSource.publish("basic-message-3");

        Thread.sleep(100);
        System.out.println("Published 3 basic pooled messages");
    }

    private static void demonstrateHighRatePublishing(PooledEventSource eventSource, PooledMessageProcessor processor, int messageCount) throws InterruptedException {
        System.out.println("\n=== High-Rate Publishing Demo ===");

        long startTime = System.nanoTime();
        long startGcCount = getTotalGcCount();
        long startMemory = getUsedMemoryMB();

        long before = processor.getProcessedCount();

        for (int i = 0; i < messageCount; i++) {
            eventSource.publish("high-rate-message-");

            // Small pause to prevent overwhelming the system
            if (i % 10_000 == 0 && i > 0) {
                Thread.sleep(1);
            }
        }

        // Wait for processing to complete
        await(() -> processor.getProcessedCount() == before + messageCount);

        long endTime = System.nanoTime();
        long endGcCount = getTotalGcCount();
        long endMemory = getUsedMemoryMB();

        long durationMs = TimeUnit.NANOSECONDS.toMillis(endTime - startTime);
        long messagesPerSecond = (messageCount * 1000L) / Math.max(durationMs, 1);

        System.out.println("Published " + messageCount + " messages in " + durationMs + " ms");
        System.out.println("Rate: " + messagesPerSecond + " messages/second");
        System.out.println("GC count increase: " + (endGcCount - startGcCount));
        System.out.println("Memory change: " + (endMemory - startMemory) + " MB");
        System.out.println("Processed messages: " + processor.getProcessedCount());
    }

    private static void demonstrateBurstPublishing(PooledEventSource eventSource, PooledMessageProcessor processor) throws InterruptedException {
        System.out.println("\n=== Burst Publishing Demo ===");

        long before = processor.getProcessedCount();

        // Publish in bursts
        for (int burst = 0; burst < 5; burst++) {
            System.out.println("Publishing burst " + (burst + 1) + "...");

            for (int i = 0; i < 1000; i++) {
                eventSource.publish("burst-message-");
            }

            Thread.sleep(100); // Pause between bursts
        }

        await(() -> processor.getProcessedCount() == before + 5000);
        System.out.println("Burst publishing completed. Total processed: " + (processor.getProcessedCount() - before));
    }

    private static long getTotalGcCount() {
        return ManagementFactory.getGarbageCollectorMXBeans().stream()
                .mapToLong(GarbageCollectorMXBean::getCollectionCount)
                .sum();
    }

    private static long getUsedMemoryMB() {
        Runtime runtime = Runtime.getRuntime();
        return (runtime.totalMemory() - runtime.freeMemory()) / (1024 * 1024);
    }

    /**
     * Pooled message type that extends BasePoolAware for automatic pool management
     */
    public static class PooledMessage extends BasePoolAware {
        public String value;
        public long timestamp;
        public int sequenceNumber;

        @Override
        public String toString() {
            return "PooledMessage{value='" + value + "', timestamp=" + timestamp + ", seq=" + sequenceNumber + '}';
        }
    }

    /**
     * Event source that publishes pooled messages using ObjectPool
     */
    public static class PooledEventSource extends AbstractEventSourceService<PooledMessage> {
        private ObjectPool<PooledMessage> pool;
        private int sequenceCounter = 0;

        public PooledEventSource() {
            super("pooled-event-source");
        }

        @ServiceRegistered
        public void setObjectPoolsRegistry(ObjectPoolsRegistry objectPoolsRegistry, String name) {
            System.out.println("ObjectPoolsRegistry injected into PooledEventSource");

            // Create object pool with factory and reset function
            this.pool = objectPoolsRegistry.getOrCreate(
                    PooledMessage.class,
                    PooledMessage::new,  // Factory function
                    pm -> {              // Reset function
                        pm.value = null;
                        pm.timestamp = 0;
                        pm.sequenceNumber = 0;
                    }
            );

            System.out.println("ObjectPool created for PooledMessage");
        }

        /**
         * Publish a message value. The framework acquires and releases references as the
         * message passes through queues and consumers; the object is returned to the pool
         * automatically at end-of-cycle once all references are released.
         */
        public void publish(String value) {
            if (pool == null) {
                throw new IllegalStateException("Pool not initialized yet");
            }

            PooledMessage msg = pool.acquire();
            msg.value = value;
            msg.timestamp = System.currentTimeMillis();
            msg.sequenceNumber = ++sequenceCounter;

            output.publish(msg);
            // No manual release needed; the framework manages references after publish
        }
    }

    /**
     * Processor that handles pooled messages
     */
    public static class PooledMessageProcessor extends ObjectEventHandlerNode {
        private MessageSink<String> sink;
        private volatile long processedCount = 0;
        private volatile long lastReportTime = System.currentTimeMillis();
        private volatile long lastReportCount = 0;
        private final StringBuilder sb = new StringBuilder();

        @ServiceRegistered
        public void wire(MessageSink<String> sink, String name) {
            this.sink = sink;
        }

        @Override
        protected boolean handleEvent(Object event) {
            if (event instanceof PooledMessage pooledMessage) {
                processedCount++;


                // Report progress every 10,000 messages
                if (processedCount % 10_000 == 0) {
                    long currentTime = System.currentTimeMillis();
                    long timeDiff = currentTime - lastReportTime;
                    long countDiff = processedCount - lastReportCount;

                    if (timeDiff > 0) {
                        long rate = (countDiff * 1000) / timeDiff;
                        sb.append("Processed ").append(processedCount).append(" messages, rate: ").append(rate)
                                .append(" msg/s, heap: ").append(getUsedMemoryMB()).append(" MB, GC: ")
                                .append(getTotalGcCount());
                        System.out.println(sb);
                        sb.setLength(0);
                    }

                    lastReportTime = currentTime;
                    lastReportCount = processedCount;
                }

                if (sink != null && processedCount <= 10) {
                    String processedMessage = "PROCESSED: " + pooledMessage.toString();
                    // Only send first few messages to sink to avoid overwhelming it
                    sink.accept(processedMessage);
                }
            }

            return true;
        }

        public long getProcessedCount() {
            return processedCount;
        }

        public void resetCounters() {
            processedCount = 0;
            lastReportTime = System.currentTimeMillis();
            lastReportCount = 0;
        }
    }

    private static void await(java.util.function.BooleanSupplier complete) throws InterruptedException {
        long deadline = System.nanoTime() + java.util.concurrent.TimeUnit.SECONDS.toNanos(10);
        while (!complete.getAsBoolean() && System.nanoTime() < deadline) Thread.sleep(5);
        if (!complete.getAsBoolean()) throw new IllegalStateException("Timed out waiting for consumed events");
    }
}
// docs:end example-object-pool
