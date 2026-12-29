# message-sink-example

Four messages are written in order with the configured prefix and timestamp format.

Java 21; Mongoose/plugins 1.4.0; Fluxtion BOM 1.1.0. Versions are set in the root POM.

**No sign-in or model-service calls are needed for this example.**

From the repository root:

```sh
mvn -pl plugins/message-sink-example -am package
mvn -pl plugins/message-sink-example exec:exec
```

The ordinary build runs service-free checks. See [the catalogue](../../EXAMPLES.md) and [source](src/main/java/com/telamin/mongoose/example/messagesink/MessageSinkExample.java).

## Flow Diagram

The following diagram illustrates the flow of events through the system:

```mermaid
flowchart TD
    %% Event Source
    eventSource["InMemoryEventSource<br>(test-events)"]
    
    %% Agent
    sourceAgent["event-source-agent<br>(SleepingMillisIdleStrategy)"]
    
    %% Handler
    handler["ObjectEventHandlerNode<br>(Anonymous implementation)"]
    
    %% Sink
    consoleSink["ConsoleMessageSink<br>(Custom implementation)"]
    
    %% Events
    stringEvent["String Events<br>(Test messages)"]
    
    %% Connections
    eventSource --> sourceAgent
    sourceAgent --> handler
    handler --> consoleSink
    
    %% Event flow
    eventSource -- "publishes" --> stringEvent
    stringEvent --> handler
    handler -- "forwards to" --> consoleSink
    consoleSink -- "formats and prints to" --> console["Console Output<br>(with timestamp and prefix)"]
    
    %% Styling
    classDef source fill:#f9f,stroke:#333,stroke-width:2px
    classDef agent fill:#bbf,stroke:#333,stroke-width:1px
    classDef handler fill:#bfb,stroke:#333,stroke-width:2px
    classDef sink fill:#fbb,stroke:#333,stroke-width:2px
    classDef event fill:#fffacd,stroke:#333,stroke-width:1px
    classDef output fill:#ddd,stroke:#333,stroke-width:1px
    
    class eventSource source
    class sourceAgent agent
    class handler handler
    class consoleSink sink
    class stringEvent event
    class console output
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

- Creating a custom message sink by extending `AbstractMessageSink`
- Implementing the `Lifecycle` interface for proper resource management
- Configuring the sink with customizable properties
- Formatting messages before output
- Wiring the sink to an event handler
- Configuring and registering the sink with a Mongoose Server

## What is a Message Sink?

A message sink in Mongoose is a component that receives processed events and forwards them to an external system or output. The `AbstractMessageSink` is a base class that:

1. Provides the infrastructure for receiving events via the `accept(Object)` method
2. Handles the lifecycle of the sink (init, start, stop, tearDown)
3. Applies optional value mapping before sending to the sink
4. Delegates the actual output to the `sendToSink(T)` method implemented by subclasses

By extending this class, you can create custom sinks that output events to various destinations such as files, databases, message queues, or in this example, the console with custom formatting.
