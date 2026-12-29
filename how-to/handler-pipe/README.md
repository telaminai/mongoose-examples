# handler-pipe

Five order messages and five mapped notifications stay on their own named pipes, preserving per-pipe order.

Java 21; Mongoose/plugins 1.4.0; Fluxtion BOM 1.1.0. Versions are set in the root POM.

**No sign-in or model-service calls are needed for this example.**

From the repository root:

```sh
mvn -pl how-to/handler-pipe -am package
mvn -pl how-to/handler-pipe exec:exec
```

The ordinary build runs service-free checks. See [the catalogue](../../EXAMPLES.md) and [source](src/main/java/com/telamin/mongoose/example/howto/HandlerPipeExample.java).

## Flow Diagram

The following diagram illustrates the HandlerPipe communication flow:

```mermaid
flowchart TD
    %% Pipes
    ordersPipe["HandlerPipe<String><br>(ordersPipe)"]
    notificationsPipe["HandlerPipe<String><br>(notificationsPipe)"]
    
    %% Pipe Components
    ordersSink["Orders Sink<br>(publish side)"]
    ordersSource["Orders Source<br>(receive side)"]
    notificationsSink["Notifications Sink<br>(publish side)"]
    notificationsSource["Notifications Source<br>(receive side)"]
    
    %% Processors
    coordinator["MessageCoordinator<br>(publishes to pipes)"]
    orderProcessor["OrderProcessor<br>(subscribes to orders)"]
    notificationProcessor["NotificationProcessor<br>(subscribes to notifications)"]
    
    %% Data Mapping
    dataMapper["Data Mapper<br>(NOTIFICATION: + toUpperCase())"]
    
    %% Sink
    sink["InMemoryMessageSink"]
    
    %% Messages
    orderMsg["Order Messages<br>(order-123, coordinator-order-1)"]
    notificationMsg["Notification Messages<br>(user-login, payment-received)"]
    
    %% Pipe structure
    ordersPipe --> ordersSink
    ordersPipe --> ordersSource
    notificationsPipe --> notificationsSink
    notificationsPipe --> notificationsSource
    
    %% Data mapping
    notificationsPipe --> dataMapper
    dataMapper --> notificationsSource
    
    %% Publishing
    coordinator --> ordersSink
    coordinator --> notificationsSink
    orderMsg --> ordersSink
    notificationMsg --> notificationsSink
    
    %% Subscribing
    ordersSource --> orderProcessor
    notificationsSource --> notificationProcessor
    
    %% Output
    orderProcessor --> sink
    notificationProcessor --> sink
    
    %% Caching flow
    ordersSink -.-> |"Cache before startComplete"| ordersSource
    notificationsSink -.-> |"Cache before startComplete"| notificationsSource
    
    %% Styling
    classDef pipe fill:#fbf,stroke:#333,stroke-width:2px
    classDef component fill:#e6f3ff,stroke:#333,stroke-width:1px
    classDef processor fill:#bfb,stroke:#333,stroke-width:2px
    classDef sink fill:#fbb,stroke:#333,stroke-width:2px
    classDef message fill:#fffacd,stroke:#333,stroke-width:1px
    classDef mapper fill:#ffe6cc,stroke:#333,stroke-width:1px
    
    class ordersPipe,notificationsPipe pipe
    class ordersSink,ordersSource,notificationsSink,notificationsSource component
    class coordinator,orderProcessor,notificationProcessor processor
    class sink sink
    class orderMsg,notificationMsg message
    class dataMapper mapper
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

- Creating HandlerPipe instances with cacheEventLog for lifecycle-aware dispatch
- Using the sink side (pipe.sink()) to publish messages from anywhere in the JVM
- Using the source side (pipe.getSource()) to integrate with Mongoose's event flow
- Subscribing to pipe feeds using getContext().subscribeToNamedFeed()
- Data mapping with pipe.dataMapper() to transform messages before dispatch
- Coordinating multiple pipes for different message types
- Lifecycle semantics: caching events before startComplete and replaying them

## Key concepts

- **HandlerPipe**: Lightweight in-VM pipe coupling a MessageSink (publish side) and InMemoryEventSource (receive side)
- **Lifecycle-aware Caching**: With caching enabled, values published before startComplete are retained for startup; retention after start is a separate opt-in
- **Data Mapping**: When registering through EventFeedConfig, put the mapper on that configuration; its mapper replaces a source-level setting
- **Named Feed Subscription**: Processors subscribe to pipe feeds by name using getContext().subscribeToNamedFeed()
- **In-VM Communication**: No external IO required, all communication happens within the same JVM
- **Broadcast Support**: Multiple processors can subscribe to the same pipe feed
