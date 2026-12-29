# subscribing-to-named-event-feeds

Explicit subscriptions exclude orders while prices/news retain their own order; the sources show cached-history configuration.

Java 21; Mongoose/plugins 1.4.0; Fluxtion BOM 1.1.0. Versions are set in the root POM.

**No sign-in or model-service calls are needed for this example.**

From the repository root:

```sh
mvn -pl how-to/subscribing-to-named-event-feeds -am package
mvn -pl how-to/subscribing-to-named-event-feeds exec:exec
```

The ordinary build runs service-free checks. See [the catalogue](../../EXAMPLES.md) and [source](src/main/java/com/telamin/mongoose/example/howto/SubscribingToNamedEventFeedsExample.java).

## Flow Diagram

The following diagram illustrates the flow of events through the system:

```mermaid
flowchart TD
    %% Event Sources
    prices["InMemoryEventSource<br>(prices)"]
    orders["InMemoryEventSource<br>(orders)"]
    news["InMemoryEventSource<br>(news)"]

    %% Agents
    pricesAgent["prices-agent<br>(BusySpinIdleStrategy)"]
    ordersAgent["orders-agent<br>(BusySpinIdleStrategy)"]
    newsAgent["news-agent<br>(BusySpinIdleStrategy)"]

    %% Handler
    filterHandler["NamedFeedsFilterHandler<br>(Subscribes to: prices, news)"]

    %% Sink
    memSink["InMemoryMessageSink"]

    %% Events
    p1["Event: p1"]
    p2["Event: p2"]
    o1["Event: o1"]
    o2["Event: o2"]
    n1["Event: n1"]
    n2["Event: n2"]

    %% Connections
    prices --> pricesAgent
    orders --> ordersAgent
    news --> newsAgent

    pricesAgent --> filterHandler
    newsAgent --> filterHandler
    ordersAgent -.-> |"Not subscribed<br>(events ignored)"| filterHandler

    filterHandler --> memSink

    %% Event flow
    p1 --> prices
    p2 --> prices
    o1 --> orders
    o2 --> orders
    n1 --> news
    n2 --> news

    %% Styling
    classDef source fill:#f9f,stroke:#333,stroke-width:2px
    classDef agent fill:#bbf,stroke:#333,stroke-width:1px
    classDef handler fill:#bfb,stroke:#333,stroke-width:2px
    classDef sink fill:#fbb,stroke:#333,stroke-width:2px
    classDef event fill:#fffacd,stroke:#333,stroke-width:1px

    class prices,orders,news source
    class pricesAgent,ordersAgent,newsAgent agent
    class filterHandler handler
    class memSink sink
    class p1,p2,o1,o2,n1,n2 event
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

- Creating multiple named in-memory event sources
- Implementing a filter handler that only processes events from specific named feeds
- Subscribing to specific named feeds during handler initialization using getContext().subscribeToNamedFeed()
- Configuring multiple feed agents with their own idle strategies
- Using an in-memory sink to collect and display the filtered messages
- Demonstrating that events from non-subscribed feeds are ignored

## Key Concepts

### Named Event Feeds

- Event feeds are given names using `EventFeedConfig.builder().name("feedName")`
- Multiple feeds can have different names and run on different agents
- Feed names are used for selective subscription

### Selective Subscription

- Processors can subscribe to specific feeds by name using `getContext().subscribeToNamedFeed("feedName")`
- Only events from subscribed feeds are delivered to the processor
- Non-subscribed feeds are automatically ignored
- Subscription happens during the `start()` lifecycle method

### Event Flow Control

- This pattern allows for fine-grained control over which events reach which processors
- Useful for building systems that need to handle different types of events from different sources
- Enables event routing and filtering at the infrastructure level
