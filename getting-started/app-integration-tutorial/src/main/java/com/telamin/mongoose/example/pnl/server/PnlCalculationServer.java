/*
 * SPDX-FileCopyrightText: © 2024 Gregory Higgins
 * SPDX-License-Identifier: AGPL-3.0-only
 */

package com.telamin.mongoose.example.pnl.server;

import com.telamin.fluxtion.runtime.DataFlow;
import com.telamin.fluxtion.runtime.output.MessageSink;
import com.telamin.mongoose.MongooseServer;
import com.telamin.mongoose.config.*;
import com.telamin.mongoose.connector.file.FileEventSource;
import com.telamin.mongoose.connector.file.FileMessageSink;
import com.telamin.mongoose.connector.memory.InMemoryEventSource;
import com.telamin.mongoose.example.pnl.PnlCalculationProcessor;
import com.telamin.mongoose.example.pnl.events.MidPrice;
import com.telamin.mongoose.example.pnl.events.MtmInstrument;
import com.telamin.mongoose.example.pnl.events.Trade;
import com.telamin.mongoose.example.pnl.helper.DataMappers;
import org.agrona.concurrent.SleepingMillisIdleStrategy;

import static com.telamin.mongoose.example.pnl.server.PnlExampleMain.*;


public class PnlCalculationServer {
    private static InMemoryEventSource<MtmInstrument> mtmFeed;

    public MongooseServer startPnlCalculationServer() {
        return startPnlCalculationServer(java.nio.file.Path.of("."));
    }

    public MongooseServer startPnlCalculationServer(java.nio.file.Path directory) {
        var mongooseConfigBuilder = MongooseServerConfig.builder();

        buildHandlerLogic(mongooseConfigBuilder, directory);
        buildFeeds(mongooseConfigBuilder, directory);
        buildSinks(mongooseConfigBuilder, directory);
        return MongooseServer.bootServer(mongooseConfigBuilder.build());
    }

    private static void buildHandlerLogic(MongooseServerConfig.Builder mongooseConfigBuilder, java.nio.file.Path directory) {
        var logic = new PnlCalculationProcessor();
        logic.setPointerFileName(directory.resolve("data-in/tradesIn.readPointer").toString());
        EventProcessorConfig<DataFlow> eventProcessorConfig = EventProcessorConfig.builder()
                .name("pnl-processor")
                .handlerBuilder(logic)
                .build();

        var threadConfig = ThreadConfig.builder()
                .agentName("pnl-agent")
                .idleStrategy(new SleepingMillisIdleStrategy(1))
                .build();

        mongooseConfigBuilder.addProcessor("pnl-agent", eventProcessorConfig);
        mongooseConfigBuilder.addThread(threadConfig);
    }

    private static void buildFeeds(MongooseServerConfig.Builder mongooseServerConfig, java.nio.file.Path directory) {
        FileEventSource priceFeed = new FileEventSource();
        priceFeed.setFilename(directory.resolve("data-in/midRate.jsonl").toString());
        priceFeed.setReadStrategy(ReadStrategy.EARLIEST);
        EventFeedConfig<?> pricesFeedConfig = EventFeedConfig.<String>builder()
                .instance(priceFeed)
                .valueMapper(row -> DataMappers.toObject(row, MidPrice.class))
                .broadcast(true)
                .name("prices")
                .agent("feeds-agent", new SleepingMillisIdleStrategy())
                .build();

        FileEventSource tradesFeed = new FileEventSource();
        tradesFeed.setFilename(directory.resolve("data-in/trades.jsonl").toString());
        tradesFeed.setReadStrategy(ReadStrategy.EARLIEST);

        EventFeedConfig<?> tradesFeedConfig = EventFeedConfig.<String>builder()
                .instance(tradesFeed)
                .valueMapper(row -> DataMappers.toObject(row, Trade.class))
                .broadcast(true)
                .name("trades")
                .agent("feeds-agent", new SleepingMillisIdleStrategy())
                .build();

        mtmFeed = new InMemoryEventSource<>();
        EventFeedConfig<?> mtmFeedConfig = EventFeedConfig.builder()
                .instance(mtmFeed)
                .broadcast(true)
                .name("mtmFeed")
                .agent("feeds-agent", new SleepingMillisIdleStrategy())
                .build();

        mongooseServerConfig
                .addEventFeed(pricesFeedConfig)
                .addEventFeed(tradesFeedConfig)
                .addEventFeed(mtmFeedConfig);
    }

    private static void buildSinks(MongooseServerConfig.Builder mongooseServerConfig, java.nio.file.Path directory) {
        FileMessageSink fileSink = new FileMessageSink();
        fileSink.setFilename(directory.resolve("data-out/pnl-summary.jsonl").toString());

        EventSinkConfig<MessageSink<?>> sinkConfig = EventSinkConfig.<MessageSink<?>>builder()
                .instance(fileSink)
                .valueMapper(DataMappers::toJson)
                .name("pnl-sink")
                .build();

        mongooseServerConfig.addEventSink(sinkConfig);
    }

}