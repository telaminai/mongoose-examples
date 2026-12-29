# scheduler-processAsNewEventCycle

Five re-entrant receipts, countdown 10 to 0 and blast-off, then two bursts of three receipts.

Java 21; Mongoose/plugins 1.4.0; Fluxtion BOM 1.1.0. Versions are set in the root POM.

**No sign-in or model-service calls are needed for this example.**

From the repository root:

```sh
mvn -pl how-to/scheduler-processAsNewEventCycle -am package
mvn -pl how-to/scheduler-processAsNewEventCycle exec:exec
```

The ordinary build runs service-free checks. See [the catalogue](../../EXAMPLES.md) and [source](src/main/java/com/telamin/mongoose/example/howto/SchedulerProcessAsNewEventCycleExample.java).

## Flow Diagram

The following diagram illustrates the re-entrant publishing flow:

```mermaid
flowchart TD
    %% Handlers
    basicHandler["BasicReEntrantHandler<br>(Periodic re-entrant publishing)"]
    countdownHandler["CountdownHandler<br>(Countdown sequence)"]
    burstHandler["BurstPublisher<br>(Burst publishing pattern)"]
    
    %% Scheduler Service
    scheduler["SchedulerService<br>(Schedules callbacks)"]
    
    %% Event Cycles
    eventCycle1["Event Cycle 1<br>processAsNewEventCycle()"]
    eventCycle2["Event Cycle 2<br>processAsNewEventCycle()"]
    eventCycle3["Event Cycle N<br>processAsNewEventCycle()"]
    
    %% Scheduled Actions
    periodicAction["Periodic Action<br>(Every 100ms)"]
    countdownAction["Countdown Action<br>(Every 150ms)"]
    burstAction["Burst Action<br>(Variable timing)"]
    
    %% Event Processing
    eventProcessor["Event Processor<br>(Handles re-entrant events)"]
    
    %% Connections
    basicHandler --> scheduler
    countdownHandler --> scheduler
    burstHandler --> scheduler
    
    %% Re-entrant flow
    basicHandler --> eventCycle1
    countdownHandler --> eventCycle2
    burstHandler --> eventCycle3
    
    %% Scheduled callbacks
    scheduler --> periodicAction
    scheduler --> countdownAction
    scheduler --> burstAction
    
    %% Callback triggers new cycles
    periodicAction --> eventCycle1
    countdownAction --> eventCycle2
    burstAction --> eventCycle3
    
    %% Event processing
    eventCycle1 --> eventProcessor
    eventCycle2 --> eventProcessor
    eventCycle3 --> eventProcessor
    
    %% Self-sustaining loops
    eventProcessor -.-> |"Triggers next cycle"| basicHandler
    eventProcessor -.-> |"Triggers next cycle"| countdownHandler
    eventProcessor -.-> |"Triggers next cycle"| burstHandler
    
    %% Styling
    classDef handler fill:#bfb,stroke:#333,stroke-width:2px
    classDef scheduler fill:#fbf,stroke:#333,stroke-width:2px
    classDef eventCycle fill:#fffacd,stroke:#333,stroke-width:1px
    classDef action fill:#e6ffe6,stroke:#333,stroke-width:1px
    classDef processor fill:#bbf,stroke:#333,stroke-width:2px
    
    class basicHandler,countdownHandler,burstHandler handler
    class scheduler scheduler
    class eventCycle1,eventCycle2,eventCycle3 eventCycle
    class periodicAction,countdownAction,burstAction action
    class eventProcessor processor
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

- Using getContext().processAsNewEventCycle() to inject events into the processing cycle
- Combining SchedulerService callbacks with processAsNewEventCycle for timed re-entry
- Creating self-sustaining event loops that continue until termination conditions are met
- Different re-entrant patterns: periodic publishing, countdown sequences, and burst generation
- Proper termination handling to prevent infinite loops in tests and demos
- Event flow where re-entrant events are processed just like external inputs

## Key concepts

- **processAsNewEventCycle()**: Injects events back into the processing cycle as if they came from external sources
- **Re-entrant Publishing**: Handlers can publish events that they themselves will process
- **Scheduled Callbacks**: Use SchedulerService to create timed re-entry points
- **Self-sustaining Loops**: Event loops that continue until termination conditions are met
- **Termination Control**: Important to prevent infinite loops in production and test scenarios
- **Event Flow**: Re-entrant events flow through the same mapping and dispatching path as external events
