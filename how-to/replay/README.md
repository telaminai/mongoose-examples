# replay

Recorded times, including backwards time, are preserved; repeated payload/time sequences agree while arrival ordinals keep increasing.

Java 21; Mongoose/plugins 1.4.0; Fluxtion BOM 1.1.0. Versions are set in the root POM.

**No sign-in or model-service calls are needed for this example.**

From the repository root:

```sh
mvn -pl how-to/replay -am package
mvn -pl how-to/replay exec:exec
```

The ordinary build runs service-free checks. See [the catalogue](../../EXAMPLES.md) and [source](src/main/java/com/telamin/mongoose/example/howto/ReplayExample.java).

## Flow Diagram

The following diagram illustrates the deterministic replay flow:

```mermaid
flowchart TD
    %% Event Source
    eventSource["InMemoryEventSource<ReplayRecord><br>(replayFeed)"]
    
    %% ReplayRecord Objects
    r1["ReplayRecord<br>event='first-event'<br>wallClockTime=1696000000000"]
    r2["ReplayRecord<br>event='second-event'<br>wallClockTime=1696000001000"]
    r3["ReplayRecord<br>event='third-event'<br>wallClockTime=1696000002500"]
    
    %% Event Processing
    processor["ReplayCaptureHandler<br>(Subscribes to replayFeed)"]
    
    %% Data-Driven Clock
    clock["Data-Driven Clock<br>getContext().getClock()"]
    
    %% Unwrapped Events
    event1["Unwrapped Event<br>'first-event'"]
    event2["Unwrapped Event<br>'second-event'"]
    event3["Unwrapped Event<br>'third-event'"]
    
    %% Clock Times
    time1["Clock Time<br>1696000000000"]
    time2["Clock Time<br>1696000001000"]
    time3["Clock Time<br>1696000002500"]
    
    %% Sink
    sink["InMemoryMessageSink<br>(Captured events with times)"]
    
    %% Connections
    r1 --> eventSource
    r2 --> eventSource
    r3 --> eventSource
    
    eventSource --> processor
    
    %% Event unwrapping and clock setting
    processor --> event1
    processor --> event2
    processor --> event3
    
    processor --> clock
    clock --> time1
    clock --> time2
    clock --> time3
    
    %% Output
    event1 --> sink
    event2 --> sink
    event3 --> sink
    time1 --> sink
    time2 --> sink
    time3 --> sink
    
    %% Reproducibility
    sink --> reproducible["Reproducible Results<br>(Same input = Same output)"]
    
    %% Styling
    classDef source fill:#f9f,stroke:#333,stroke-width:2px
    classDef record fill:#fffacd,stroke:#333,stroke-width:1px
    classDef processor fill:#bfb,stroke:#333,stroke-width:2px
    classDef clock fill:#e6f3ff,stroke:#333,stroke-width:2px
    classDef event fill:#e6ffe6,stroke:#333,stroke-width:1px
    classDef time fill:#ffe6cc,stroke:#333,stroke-width:1px
    classDef sink fill:#fbb,stroke:#333,stroke-width:2px
    classDef result fill:#f0f0f0,stroke:#333,stroke-width:2px
    
    class eventSource source
    class r1,r2,r3 record
    class processor processor
    class clock clock
    class event1,event2,event3 event
    class time1,time2,time3 time
    class sink sink
    class reproducible result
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

- Creating ReplayRecord objects with explicit wall-clock timestamps
- Publishing replay records through InMemoryEventSource for deterministic replay
- Event unwrapping: handlers receive the wrapped event, not the ReplayRecord itself
- Data-driven clock: handlers read deterministic time via getContext().getClock()
- Reproducible behavior: same ReplayRecord stream produces identical results
- Out-of-order timestamp handling: events processed in publication order with original timestamps
- Replay scenarios: basic replay, time sequences, and reproducibility testing

## Key concepts

- **ReplayRecord**: Container for events with explicit wall-clock timestamps
- **Data-Driven Clock**: getContext().getClock() returns deterministic time from ReplayRecord
- **Event Unwrapping**: Handlers receive the wrapped event, not the ReplayRecord itself
- **Deterministic Replay**: Given the same starting state and deterministic handler logic, the same recorded payload/time stream gives the same results
- **Reproducible Testing**: Critical for testing and offline analysis
- **Time Independence**: Processing order vs. timestamp order can differ
- **Event-to-Invocation Strategy**: Framework handles ReplayRecord processing automatically
