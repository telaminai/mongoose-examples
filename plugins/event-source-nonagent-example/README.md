# event-source-nonagent-example

An executor-hosted source delivers at least three heartbeats and shuts down its scheduler on stop.

Java 21; Mongoose/plugins 1.4.0; Fluxtion BOM 1.1.0. Versions are set in the root POM.

**No sign-in or model-service calls are needed for this example.**

From the repository root:

```sh
mvn -pl plugins/event-source-nonagent-example -am package
mvn -pl plugins/event-source-nonagent-example exec:exec
```

The ordinary build runs service-free checks. See [the catalogue](../../EXAMPLES.md) and [source](src/main/java/com/telamin/mongoose/example/eventsource/EventSourceExample.java).

## Flow Diagram

The following diagram illustrates the flow of events through the system:

```mermaid
flowchart TD
    %% Event Source with internal executor
    subgraph heartBeatFeed["HeartBeatEventFeedNonAgent<br>(AbstractEventSourceService)"]
        executor["ScheduledExecutorService<br>(Internal thread management)"]
        executor -- "schedules" --> heartbeat["heartbeat() method"]
        heartbeat -- "calls" --> publish["output.publish()"]
    end
%% Handler
    handler["ObjectEventHandlerNode<br>(Anonymous implementation)"]

%% Events
    heartbeatEvent["HeartbeatEvent<br>(timestamp)"]

    
    %% Connections
    heartBeatFeed --> handler
    
    %% Event flow

    publish -- "publishes" --> heartbeatEvent
    heartbeatEvent --> handler
    
    %% Styling
    classDef source fill:#f9f,stroke:#333,stroke-width:2px
    classDef executor fill:#bbf,stroke:#333,stroke-width:1px
    classDef handler fill:#bfb,stroke:#333,stroke-width:2px
    classDef event fill:#fffacd,stroke:#333,stroke-width:1px
    classDef method fill:#ddd,stroke:#333,stroke-width:1px
    
    class heartBeatFeed source
    class executor executor
    class handler handler
    class heartbeatEvent event
    class heartbeat,publish method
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

- Creating a custom event source by extending `AbstractEventSourceService`
- Managing your own thread scheduling using a ScheduledExecutorService
- Configuring the event source without an agent
- Processing events in a simple handler

## What is a Non-Agent Service?

A non-agent service in Mongoose is a service that manages its own threading rather than relying on the Mongoose agent infrastructure. The `AbstractEventSourceService` is a base class that:

1. Handles the lifecycle of the service (start, stop, etc.)
2. Provides a mechanism for publishing events to subscribers
3. Allows you to implement your own threading strategy

By extending this class, you can create custom event sources that generate events based on your specific requirements, with complete control over the threading model. This is useful when:

- You need to integrate with existing thread pools or executors
- You want to use a specific scheduling mechanism
- You're receiving events from external callbacks
- You need more control over thread management than the agent model provides

## Comparing Agent and Non-Agent Approaches

### Agent-Based Approach (from the [Event Source Example](../event-source-example))

- Extends `AbstractAgentHostedEventSourceService`
- Implements the `doWork()` method that is called periodically by the agent thread
- Relies on the agent's idle strategy for scheduling
- Configured with an agent and idle strategy in the EventFeedConfig

### Non-Agent Approach (this example)

- Extends `AbstractEventSourceService`
- Manages its own thread scheduling using a ScheduledExecutorService
- Has complete control over the threading model
- Configured without an agent in the EventFeedConfig

## When to Use Each Approach

### Use the Agent-Based Approach When:

- You want to use Mongoose's built-in agent infrastructure
- You need consistent behavior with other agent-hosted components
- You want to use Mongoose's idle strategies for efficient CPU usage
- You're implementing a polling-based event source

### Use the Non-Agent Approach When:

- You need to integrate with existing thread pools or executors
- You want to use a specific scheduling mechanism
- You're receiving events from external callbacks
- You need more control over thread management than the agent model provides
- You're implementing an event-driven or callback-based event source
