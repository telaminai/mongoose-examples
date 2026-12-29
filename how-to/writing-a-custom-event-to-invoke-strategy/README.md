# writing-a-custom-event-to-invoke-strategy

Uppercase strings, doubled numeric values and two enriched events reach their selected processors: eight sink messages.

Java 21; Mongoose/plugins 1.4.0; Fluxtion BOM 1.1.0. Versions are set in the root POM.

**No sign-in or model-service calls are needed for this example.**

From the repository root:

```sh
mvn -pl how-to/writing-a-custom-event-to-invoke-strategy -am package
mvn -pl how-to/writing-a-custom-event-to-invoke-strategy exec:exec
```

The ordinary build runs service-free checks. See [the catalogue](../../EXAMPLES.md) and [source](src/main/java/com/telamin/mongoose/example/howto/WritingCustomEventToInvokeStrategyExample.java).

## Flow Diagram

The following diagram illustrates the custom event dispatch strategy:

```mermaid
flowchart TD
    %% Event Source
    eventSource["InMemoryEventSource<br>(Mixed Event Types)"]
    
    %% Custom Strategy
    customStrategy["CustomEventToInvokeStrategy<br>(Filters, Routes & Transforms)"]
    
    %% Processors with Marker Interfaces
    stringProcessor["StringProcessorImpl<br>(implements StringProcessor)"]
    numberProcessor["NumberProcessorImpl<br>(implements NumberProcessor)"]
    genericProcessor["GenericProcessorImpl<br>(implements GenericProcessor)"]
    
    %% Event Types
    stringEvents["String Events<br>('hello', 'world', 'custom strategy')"]
    numberEvents["Number Events<br>(42, 3.14, 100L)"]
    customEvents["CustomEvent Objects<br>(custom-event-1, custom-event-2)"]
    otherEvents["Other Events<br>(Object, ArrayList)"]
    
    %% Transformed Events
    uppercaseStrings["Uppercase Strings<br>('HELLO', 'WORLD', 'CUSTOM STRATEGY')"]
    doubledNumbers["Doubled Numbers<br>(84.0, 6.28, 200.0)"]
    enrichedEvents["EnrichedCustomEvent<br>(with timestamp & status)"]
    
    %% Strongly-typed Callbacks
    onString["onString(String)"]
    onNumber["onNumber(double)"]
    onCustomEvent["onCustomEvent(EnrichedCustomEvent)"]
    
    %% Sink
    sink["InMemoryMessageSink<br>(Collects processed events)"]
    
    %% Event flow
    eventSource --> customStrategy
    
    %% Event type routing
    stringEvents --> customStrategy
    numberEvents --> customStrategy
    customEvents --> customStrategy
    otherEvents --> customStrategy
    
    %% Strategy processing
    customStrategy --> |"Transform & Route"| uppercaseStrings
    customStrategy --> |"Transform & Route"| doubledNumbers
    customStrategy --> |"Transform & Route"| enrichedEvents
    customStrategy --> |"Filter Out"| otherEvents
    
    %% Processor routing
    uppercaseStrings --> onString
    doubledNumbers --> onNumber
    enrichedEvents --> onCustomEvent
    
    %% Callback to processors
    onString --> stringProcessor
    onNumber --> numberProcessor
    onCustomEvent --> genericProcessor
    
    %% Output to sink
    stringProcessor --> sink
    numberProcessor --> sink
    genericProcessor --> sink
    
    %% Styling
    classDef source fill:#f9f,stroke:#333,stroke-width:2px
    classDef strategy fill:#fbf,stroke:#333,stroke-width:2px
    classDef processor fill:#bfb,stroke:#333,stroke-width:2px
    classDef event fill:#fffacd,stroke:#333,stroke-width:1px
    classDef transformed fill:#e6ffe6,stroke:#333,stroke-width:1px
    classDef callback fill:#cceeff,stroke:#333,stroke-width:1px
    classDef sink fill:#fbb,stroke:#333,stroke-width:2px
    classDef filtered fill:#ffcccc,stroke:#333,stroke-width:1px,stroke-dasharray: 5 5
    
    class eventSource source
    class customStrategy strategy
    class stringProcessor,numberProcessor,genericProcessor processor
    class stringEvents,numberEvents,customEvents event
    class otherEvents filtered
    class uppercaseStrings,doubledNumbers,enrichedEvents transformed
    class onString,onNumber,onCustomEvent callback
    class sink sink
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

- Creating custom EventToInvokeStrategy by extending AbstractEventToInvocationStrategy
- Implementing event filtering using isValidTarget() to accept only specific processor types
- Transforming events before delivery (uppercase strings, doubled numbers, enriched objects)
- Using strongly-typed callbacks (onString, onNumber, onCustomEvent) instead of generic onEvent
- Registering custom strategies via MongooseServerConfig.onEventInvokeStrategy()
- Event routing based on both event type and processor type
- Centralized dispatch logic that reduces boilerplate in individual processors

## Key concepts

- **EventToInvokeStrategy**: Interface that controls how events are dispatched to processors
- **AbstractEventToInvocationStrategy**: Convenience base class that handles processor registration and context management
- **dispatchEvent()**: Method where custom routing and transformation logic is implemented
- **isValidTarget()**: Method that filters which processors can receive events
- **Marker Interfaces**: Interfaces that processors implement to receive strongly-typed callbacks
- **Event Transformation**: Modifying events before delivery (uppercase, doubling, enrichment)
- **Event Filtering**: Silently dropping events that don't match any processor
- **Strongly-Typed Callbacks**: Using specific method signatures instead of generic onEvent()
