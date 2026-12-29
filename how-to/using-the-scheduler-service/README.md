# using-the-scheduler-service

One delayed action, one scheduled-time action, three periodic executions and an observed periodic stop.

Java 21; Mongoose/plugins 1.4.0; Fluxtion BOM 1.1.0. Versions are set in the root POM.

**No sign-in or model-service calls are needed for this example.**

From the repository root:

```sh
mvn -pl how-to/using-the-scheduler-service -am package
mvn -pl how-to/using-the-scheduler-service exec:exec
```

The ordinary build runs service-free checks. See [the catalogue](../../EXAMPLES.md) and [source](src/main/java/com/telamin/mongoose/example/howto/UsingTheSchedulerServiceExample.java).

## Flow Diagram

The following diagram illustrates the scheduler service patterns:

```mermaid
flowchart TD
    %% Event Source
    eventSource["InMemoryEventSource<br>(scheduler-source)"]
    
    %% Processors
    processor["SchedulerDemoProcessor<br>(Demonstrates scheduler patterns)"]
    trigger["HeartbeatTrigger<br>(ScheduledTriggerNode)"]
    
    %% Scheduler Service
    scheduler["SchedulerService<br>(Injected via @ServiceRegistered)"]
    
    %% Scheduled Actions
    oneShot["One-shot Action<br>(1 second delay)"]
    specificTime["Specific Time Action<br>(2 seconds from now)"]
    periodic["Periodic Job<br>(Every 1.5 seconds)"]
    heartbeat["Heartbeat Trigger<br>(Every 2 seconds)"]
    
    %% Sink
    sink["InMemoryMessageSink"]
    
    %% Connections
    eventSource --> processor
    processor --> sink
    trigger --> sink
    
    %% Scheduler injection
    scheduler -.-> |"@ServiceRegistered"| processor
    scheduler -.-> |"Built-in"| trigger
    
    %% Scheduled actions
    processor --> oneShot
    processor --> specificTime
    processor --> periodic
    trigger --> heartbeat
    
    %% Time flow
    oneShot --> |"After 1s"| processor
    specificTime --> |"At specific time"| processor
    periodic --> |"Every 1.5s"| processor
    heartbeat --> |"Every 2s"| trigger
    
    %% Styling
    classDef source fill:#f9f,stroke:#333,stroke-width:2px
    classDef processor fill:#bfb,stroke:#333,stroke-width:2px
    classDef scheduler fill:#fbf,stroke:#333,stroke-width:2px
    classDef action fill:#fffacd,stroke:#333,stroke-width:1px
    classDef sink fill:#fbb,stroke:#333,stroke-width:2px
    
    class eventSource source
    class processor,trigger processor
    class scheduler scheduler
    class oneShot,specificTime,periodic,heartbeat action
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

- Injecting SchedulerService into processors using @ServiceRegistered annotation
- One-shot delayed actions with scheduleAfterDelay()
- Scheduling actions at specific wall-clock times with scheduleAtTime()
- Implementing periodic jobs using the rescheduling pattern
- Using ScheduledTriggerNode for event cycle triggers
- Time helpers for consistent time measurement
- Proper cancellation patterns using volatile flags
- Threading considerations for scheduler actions

## Key concepts

- **Service Injection**: SchedulerService is automatically injected into processors and services
- **One-shot Actions**: Use scheduleAfterDelay() or scheduleAtTime() for single execution
- **Periodic Jobs**: Implement using rescheduling pattern within the action
- **Threading Model**: Actions execute on scheduler's agent thread, not processor thread
- **Cancellation**: Use volatile flags to stop periodic jobs gracefully
- **Time Helpers**: Use scheduler's time methods for consistent time measurement
- **ScheduledTriggerNode**: Convenient base class for triggering event cycles
