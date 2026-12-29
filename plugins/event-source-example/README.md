# event-source-example

An agent-hosted source delivers at least three heartbeats with increasing timestamps, then stops.

Java 21; Mongoose/plugins 1.4.0; Fluxtion BOM 1.1.0. Versions are set in the root POM.

**No sign-in or model-service calls are needed for this example.**

From the repository root:

```sh
mvn -pl plugins/event-source-example -am package
mvn -pl plugins/event-source-example exec:exec
```

The ordinary build runs service-free checks. See [the catalogue](../../EXAMPLES.md) and [source](src/main/java/com/telamin/mongoose/example/eventsource/EventSourceExample.java).

## Flow Diagram

The following diagram illustrates the flow of events through the system:

```mermaid
flowchart TD
    subgraph heartBeatAgent["heartBeatFeed-agent<br>(SleepingMillisIdleStrategy)"]
        %% Event Source
        heartBeatFeed["HeartBeatEventFeed<br>(AbstractAgentHostedEventSourceService)"]
    end

%% Handler
    handler["ObjectEventHandlerNode<br>(Anonymous implementation)"]
%% Events
    heartbeatEvent["HeartbeatEvent<br>(timestamp)"]
%% Connections
    heartBeatFeed --> heartBeatAgent
    heartBeatAgent --> handler
%% Event flow
    heartBeatFeed -- " publishes " --> heartbeatEvent
    heartbeatEvent --> handler
%% Styling
    classDef source fill: #f9f, stroke: #333, stroke-width: 2px
    classDef agent fill: #bbf, stroke: #333, stroke-width: 1px
    classDef handler fill: #bfb, stroke: #333, stroke-width: 2px
    classDef event fill: #fffacd, stroke: #333, stroke-width: 1px
    class heartBeatFeed source
    class heartBeatAgent agent
    class handler handler
    class heartbeatEvent event
```

Mongoose maven dependency:

```xml
<dependencies>
    <dependency>
        <groupId>com.telamin</groupId>
        <artifactId>mongoose</artifactId>
        <version>${mongoose.version}</version>
    </dependency>
</dependencies>
```

## What it demonstrates

- Creating a custom event source by extending `AbstractAgentHostedEventSourceService`
- Implementing the `doWork()` method to generate events at regular intervals
- Configuring an agent with a specific idle strategy for the event source
- Processing events in a simple handler
- Tracking and reporting message rates

## What is an Agent-Hosted Service?

An agent-hosted service in Mongoose is a service that runs on a dedicated agent thread. The `AbstractAgentHostedEventSourceService` is a base class that:

1. Provides the infrastructure for running a service on an agent thread
2. Handles the lifecycle of the service (start, stop, etc.)
3. Provides a mechanism for publishing events to subscribers
4. Calls the `doWork()` method periodically based on the agent's idle strategy

By extending this class, you can create custom event sources that generate events based on your specific requirements, without having to worry about the threading and lifecycle management details.
