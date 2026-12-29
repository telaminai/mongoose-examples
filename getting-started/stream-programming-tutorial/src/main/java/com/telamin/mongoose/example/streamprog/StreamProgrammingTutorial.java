package com.telamin.mongoose.example.streamprog;

import com.telamin.fluxtion.builder.DataFlowBuilder;
import com.telamin.fluxtion.runtime.DataFlow;
import com.telamin.mongoose.MongooseServer;
import com.telamin.mongoose.config.EventFeedConfig;
import com.telamin.mongoose.config.EventProcessorConfig;
import com.telamin.mongoose.config.MongooseServerConfig;
import com.telamin.mongoose.connector.memory.InMemoryEventSource;
import org.agrona.concurrent.BusySpinIdleStrategy;


/**
 * A tutorial demonstrating stream processing capabilities in Mongoose using DataFlow API.
 * Shows how to set up a simple event processing pipeline that subscribes to a named feed,
 * transforms data, and outputs to console.
 */
// docs:start example-stream-programming-tutorial
public class StreamProgrammingTutorial {

    /**
     * Entry point that demonstrates:
     * <ul>
     *   <li>Building a data stream processor with DataFlow API</li>
     *   <li>Configuring an event processor with subscription to "prices" feed</li>
     *   <li>Setting up an in-memory event source</li>
     *   <li>Booting a Mongoose server with the configured components</li>
     *   <li>Publishing test data to the event stream</li>
     * </ul>
     *
     * @param args Command line arguments (not used)
     */
    public static void main(String[] args) throws InterruptedException {
        //build data stream processor subscribing to prices feed, with a simple map function and console output
        DataFlow processor = DataFlowBuilder.subscribeToFeed("prices", String.class)
                .map(String::toUpperCase)
                .console("Hello, {}")
                .sink("hello-out")
                .build();

        EventProcessorConfig<DataFlow> eventProcessorConfig = EventProcessorConfig.builder()
                .name("filter-processor")
                .handler(processor)
                .build();

        // Build EventFeed configs with name: 'prices'
        InMemoryEventSource<String> prices = new InMemoryEventSource<>();
        EventFeedConfig<?> pricesFeed = EventFeedConfig.builder()
                .instance(prices)
                .name("prices")
                .wrapWithNamedEvent(true)
                .agent("prices-agent", new BusySpinIdleStrategy())
                .build();

        var results = new com.telamin.mongoose.connector.memory.InMemoryMessageSink();
        // build server config
        MongooseServerConfig mongooseServerConfig = MongooseServerConfig.builder()
                .addProcessor("processor-agent", eventProcessorConfig)
                .addEventFeed(pricesFeed)
                .addEventSink(com.telamin.mongoose.config.EventSinkConfig.builder().instance(results).name("hello-out").build())
                .build();

        //boot server
        var server = MongooseServer.bootServer(mongooseServerConfig);
        try {
            prices.offer("World!!");
            long deadline = System.nanoTime() + java.util.concurrent.TimeUnit.SECONDS.toNanos(5);
            while (results.getMessages().isEmpty() && System.nanoTime() < deadline) Thread.sleep(5);
            if (!results.getMessages().equals(java.util.List.of("WORLD!!"))) throw new IllegalStateException("Expected WORLD!! at the sink");
        } finally { server.stop(); }
    }
}
// docs:end example-stream-programming-tutorial
