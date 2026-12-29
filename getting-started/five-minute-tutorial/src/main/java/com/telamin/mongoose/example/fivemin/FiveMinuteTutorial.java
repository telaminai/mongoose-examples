/*
 * SPDX-FileCopyrightText: © 2025 Gregory Higgins
 * SPDX-License-Identifier: AGPL-3.0-only
 */

package com.telamin.mongoose.example.fivemin;

import org.agrona.concurrent.BusySpinIdleStrategy;
import com.telamin.fluxtion.runtime.audit.LogRecordListener;
import com.telamin.fluxtion.runtime.output.MessageSink;
import com.telamin.mongoose.MongooseServer;
import com.telamin.mongoose.config.*;
import com.telamin.mongoose.connector.memory.InMemoryEventSource;
import com.telamin.mongoose.connector.memory.InMemoryMessageSink;

import java.util.List;
import java.util.Set;
import java.util.concurrent.TimeUnit;

/**
 * Sample showing how to subscribe to EventFeeds with different names and ignore
 * those that do not match.
 */
// docs:start example-five-minute-tutorial
public class FiveMinuteTutorial {

    public static void main(String[] args) throws Exception {
        // In-memory sink
        InMemoryMessageSink memSink = new InMemoryMessageSink();

        // Feeds: three named in-memory sources
        InMemoryEventSource<String> prices = new InMemoryEventSource<>();
        InMemoryEventSource<String> orders = new InMemoryEventSource<>();
        InMemoryEventSource<String> news = new InMemoryEventSource<>();

        // Processor that only forwards events from feeds: prices, news
        NamedFeedsFilterHandler filterHandler = new NamedFeedsFilterHandler(Set.of("prices", "news"));

        EventProcessorGroupConfig processorGroup = EventProcessorGroupConfig.builder()
                .agentName("processor-agent")
                .put("filter-processor", new EventProcessorConfig(filterHandler))
                .build();

        // Build EventFeed configs with names
        EventFeedConfig<?> pricesFeed = EventFeedConfig.builder()
                .instance(prices)
                .name("prices")
                .agent("prices-agent", new BusySpinIdleStrategy())
                .build();

        EventFeedConfig<?> ordersFeed = EventFeedConfig.builder()
                .instance(orders)
                .name("orders")
                .agent("orders-agent", new BusySpinIdleStrategy())
                .build();

        EventFeedConfig<?> newsFeed = EventFeedConfig.builder()
                .instance(news)
                .name("news")
                .agent("news-agent", new BusySpinIdleStrategy())
                .build();

        EventSinkConfig<MessageSink<?>> sinkCfg = EventSinkConfig.<MessageSink<?>>builder()
                .instance(memSink)
                .name("memSink")
                .build();

        MongooseServerConfig mongooseServerConfig = MongooseServerConfig.builder()
                .addProcessorGroup(processorGroup)
                .addEventFeed(pricesFeed)
                .addEventFeed(ordersFeed)
                .addEventFeed(newsFeed)
                .addEventSink(sinkCfg)
                .build();

        MongooseServer server = MongooseServer.bootServer(mongooseServerConfig);
        try {

            prices.offer("p1");
            prices.offer("p2");
            orders.offer("o1"); // ignored filter mismatch
            orders.offer("o2"); // ignored filter mismatch
            news.offer("n1");
            news.offer("n2");

            // Wait for sink messages; should include only p1,p2,n1,n2
            waitForMessages(memSink, 4, 5, TimeUnit.SECONDS);
        } finally {
            server.stop();
        }

        System.out.println("received:");
        waitForMessages(memSink, 4, 5, TimeUnit.SECONDS).forEach(System.out::println);

    }

    private static List<Object> waitForMessages(InMemoryMessageSink sink, int minCount, long timeout, TimeUnit unit) throws Exception {
        long end = System.nanoTime() + unit.toNanos(timeout);
        while (System.nanoTime() < end) {
            List<Object> lines = sink.getMessages();
            if (lines.size() >= minCount) {
                return lines;
            }
            Thread.sleep(50);
        }
        throw new IllegalStateException("Timed out waiting for " + minCount + " consumed messages");
    }
}
// docs:end example-five-minute-tutorial
