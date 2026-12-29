# data-mapping

Three input messages become MAPPED uppercase payloads; timestamps are variable.

Java 21; Mongoose/plugins 1.4.0; Fluxtion BOM 1.1.0. Versions are set in the root POM.

**No sign-in or model-service calls are needed for this example.**

From the repository root:

```sh
mvn -pl how-to/data-mapping -am package
mvn -pl how-to/data-mapping exec:exec
```

The ordinary build runs service-free checks. See [the catalogue](../../EXAMPLES.md) and [source](src/main/java/com/telamin/mongoose/example/howto/DataMappingExample.java).

## Flow Diagram

The following diagram illustrates the flow of events through the data mapping system:

```mermaid
flowchart TD
    %% Event Source
    eventSource["InMemoryEventSource<br>(TestEvent_In)"]
    
    %% Value Mapper
    mapper["TestDataMapper<br>(Function<TestEvent_In, Object>)"]
    
    %% Feed with Mapper
    feed["EventFeed<br>(data-mapping-feed)"]
    
    %% Processor
    processor["TestEventProcessor<br>(Subscribes to mapped events)"]
    
    %% Sink
    sink["InMemoryMessageSink"]
    
    %% Input Events
    input1["TestEvent_In('Hello World')"]
    input2["TestEvent_In('Data Mapping')"]
    input3["TestEvent_In('Mongoose Example')"]
    
    %% Mapped Events
    mapped1["TestEvent('MAPPED: HELLO WORLD', timestamp)"]
    mapped2["TestEvent('MAPPED: DATA MAPPING', timestamp)"]
    mapped3["TestEvent('MAPPED: MONGOOSE EXAMPLE', timestamp)"]
    
    %% Connections
    eventSource --> feed
    feed --> mapper
    mapper --> processor
    processor --> sink
    
    %% Event flow
    input1 --> eventSource
    input2 --> eventSource
    input3 --> eventSource
    
    mapper --> mapped1
    mapper --> mapped2
    mapper --> mapped3
    
    %% Styling
    classDef source fill:#f9f,stroke:#333,stroke-width:2px
    classDef mapper fill:#fbf,stroke:#333,stroke-width:2px
    classDef feed fill:#bbf,stroke:#333,stroke-width:2px
    classDef processor fill:#bfb,stroke:#333,stroke-width:2px
    classDef sink fill:#fbb,stroke:#333,stroke-width:2px
    classDef inputEvent fill:#fffacd,stroke:#333,stroke-width:1px
    classDef mappedEvent fill:#e6ffe6,stroke:#333,stroke-width:1px
    
    class eventSource source
    class mapper mapper
    class feed feed
    class processor processor
    class sink sink
    class input1,input2,input3 inputEvent
    class mapped1,mapped2,mapped3 mappedEvent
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

- Creating input and target event types (TestEvent_In and TestEvent)
- Implementing a value mapper that transforms input events to target types
- Configuring an EventFeed with a value mapper using .valueMapper()
- Subscribing to mapped events from a processor using getContext().subscribeToNamedFeed()
- Processing transformed events in downstream handlers
- Demonstrating that the processor receives the mapped type, not the original input type

## Key concepts

- **Value Mapping**: Transform events at the feed boundary before they reach processors
- **Type Safety**: Processors work with the target type, not the original input type
- **Feed Configuration**: Use .valueMapper() to attach transformation logic to feeds
- **Named Feed Subscription**: Processors subscribe to feeds by name to receive mapped events
- **Transformation Logic**: Mappers can perform validation, enrichment, filtering, or type conversion
