# service-plugin-example

Eight DEMO greetings use the injected service, and the metrics worker performs a reporting cycle.

Java 21; Mongoose/plugins 1.4.0; Fluxtion BOM 1.1.0. Versions are set in the root POM.

**No sign-in or model-service calls are needed for this example.**

From the repository root:

```sh
mvn -pl plugins/service-plugin-example -am package
mvn -pl plugins/service-plugin-example exec:exec
```

The ordinary build runs service-free checks. See [the catalogue](../../EXAMPLES.md) and [source](src/main/java/com/telamin/mongoose/example/service/ServicePluginExample.java).

## Flow Diagram

The following diagram illustrates the flow of events and service interactions through the system:

```mermaid
flowchart TD
    subgraph "event-source-agent(SleepingMillisIdleStrategy)"

        %% Event Source 
        eventSource["InMemoryEventSource<br>(test-events)"]
    end
    
    
    %% Handler
    handler["ServiceAwareEventHandler<br>(Uses injected services)"]
    
    %% Services
    greetingService["GreetingService<br>(Simple Lifecycle Service)"]
    metricsService["MetricsCollectorService<br>(Worker Service)"]
    
    
    %% Events
    stringEvent["String Events<br>(Names: Alice, Bob, etc.)"]
    
    %% Connections
    eventSource --> handler
    
    %% Service injection
    greetingService -.-> |"@ServiceRegistered"| handler
    metricsService -.-> |"@ServiceRegistered"| handler
    subgraph metricsAgent["metrics-agent (SleepingMillisIdleStrategy)"]
        metricsService
    end
    
    %% Event flow
    eventSource -- "publishes" --> stringEvent
    stringEvent --> handler
    handler -- "uses" --> greetingService
    handler -- "records metrics" --> metricsService
    handler -- "outputs" --> console["Console Output<br>(Formatted greetings)"]
    
    %% Background work
    metricsService -- "periodic work" --> metricsReports["Metrics Reports<br>(Every 3 seconds)"]
    
    %% Styling
    classDef source fill:#f9f,stroke:#333,stroke-width:2px
    classDef agent fill:#bbf,stroke:#333,stroke-width:1px
    classDef handler fill:#bfb,stroke:#333,stroke-width:2px
    classDef service fill:#fbf,stroke:#333,stroke-width:2px
    classDef event fill:#fffacd,stroke:#333,stroke-width:1px
    classDef output fill:#ddd,stroke:#333,stroke-width:1px
    
    class eventSource source
    class sourceAgent,metricsAgent agent
    class handler handler
    class greetingService,metricsService service
    class stringEvent event
    class console,metricsReports output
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

- Creating a simple lifecycle-based service that implements the Lifecycle interface
- Creating a worker service that implements both Agent and Lifecycle interfaces
- Using dependency injection with @ServiceRegistered to inject services into event handlers
- Configuring services with ServiceConfig (both simple and agent-hosted)
- Registering services with MongooseServerConfig
- Service lifecycle management (init, start, stop, tearDown)
- Background work execution in worker services

## What is a Service Plugin?

A service plugin in Mongoose is a reusable component that provides functionality to other parts of the system through dependency injection. Services can be:

1. **Simple Lifecycle Services**: Implement the `Lifecycle` interface and provide methods that other components can call
2. **Worker Services**: Implement both `Agent` and `Lifecycle` interfaces and run background tasks on their own threads

Services are registered with the Mongoose server and can be injected into event handlers, processors, and other services using the `@ServiceRegistered` annotation.
