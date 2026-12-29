package com.telamin.mongoose.example.eventsource;

import org.agrona.concurrent.SleepingMillisIdleStrategy;
import com.telamin.fluxtion.runtime.node.ObjectEventHandlerNode;
import com.telamin.mongoose.MongooseServer;
import com.telamin.mongoose.config.EventFeedConfig;
import com.telamin.mongoose.config.EventProcessorConfig;
import com.telamin.mongoose.config.MongooseServerConfig;

// docs:start example-event-source-example
public class EventSourceExample {
    public static void main(String[] args) throws InterruptedException {
        var consumed = new java.util.concurrent.CountDownLatch(3);
        var handler = new ObjectEventHandlerNode() {
            @Override
            protected boolean handleEvent(Object event) {
                if (event instanceof HeartbeatEvent s) {
                    System.out.println("Event in: " + s);
                    consumed.countDown();
                }
                return true;
            }};

        // build the handler config
        var eventProcessorConfig = EventProcessorConfig.builder()
                .customHandler(handler)
                .name("heartBeat-handler")
                .build();

        // Build EventFeed configs with names
        EventFeedConfig<?> heartBeatFeed = EventFeedConfig.builder()
                .instance(new HeartBeatEventFeed())
                .name("heartbeatFeed")
                .agent("heartBeatFeed-agent", new SleepingMillisIdleStrategy())
                .broadcast(true)
                .build();

        // compose server from configs
        MongooseServerConfig mongooseServerConfig = MongooseServerConfig.builder()
                .addProcessor("processor-agent", eventProcessorConfig)
                .addEventFeed(heartBeatFeed)
                .build();

        // boot the MongooseServer
        var server = MongooseServer.bootServer(mongooseServerConfig);
        try {
            if (!consumed.await(10, java.util.concurrent.TimeUnit.SECONDS)) {
                throw new IllegalStateException("Timed out waiting for three heartbeats");
            }
        } finally { server.stop(); }
    }
}
// docs:end example-event-source-example
