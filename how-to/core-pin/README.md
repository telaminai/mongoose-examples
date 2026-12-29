# core-pin

All 100 high, 50 medium and 20 low-priority payloads arrive. Actual OS affinity and latency are not asserted.

Java 21; Mongoose/plugins 1.4.0; Fluxtion BOM 1.1.0. Versions are set in the root POM.

**No sign-in or model-service calls are needed for this example.**

From the repository root:

```sh
mvn -pl how-to/core-pin -am package
mvn -pl how-to/core-pin exec:exec
```

The ordinary build runs service-free checks. See [the catalogue](../../EXAMPLES.md) and [source](src/main/java/com/telamin/mongoose/example/howto/CorePinExample.java).

CPU IDs 0–5 are requested. OS support, available CPUs and permissions determine whether affinity is applied. Check affinity on the intended deployment system; delivery passing does not prove pinning.

## Flow Diagram

The following diagram illustrates the core pinning architecture:

```mermaid
flowchart TD
    %% CPU Cores
    core0["CPU Core 0<br>(High Priority Agent)"]
    core1["CPU Core 1<br>(Medium Priority Agent)"]
    core2["CPU Core 2<br>(Low Priority Agent)"]
    core3["CPU Core 3<br>(High Priority Feed Agent)"]
    core4["CPU Core 4<br>(Medium Priority Feed Agent)"]
    core5["CPU Core 5<br>(Low Priority Feed Agent)"]
    
    %% Agent Groups
    highPriorityAgent["High Priority Agent<br>(BusySpinIdleStrategy)"]
    mediumPriorityAgent["Medium Priority Agent<br>(SleepingMillisIdleStrategy 1ms)"]
    lowPriorityAgent["Low Priority Agent<br>(SleepingMillisIdleStrategy 10ms)"]
    
    %% Feed Agents
    highFeedAgent["High Priority Feed Agent<br>(BusySpinIdleStrategy)"]
    mediumFeedAgent["Medium Priority Feed Agent<br>(SleepingMillisIdleStrategy 1ms)"]
    lowFeedAgent["Low Priority Feed Agent<br>(SleepingMillisIdleStrategy 5ms)"]
    
    %% Processors
    highProcessor["High Priority Processor<br>(Minimal latency)"]
    mediumProcessor["Medium Priority Processor<br>(100μs work simulation)"]
    lowProcessor["Low Priority Processor<br>(1ms work simulation)"]
    
    %% Event Sources
    highSource["High Priority Events<br>(100 events)"]
    mediumSource["Medium Priority Events<br>(50 events)"]
    lowSource["Low Priority Events<br>(20 events)"]
    
    %% Sink
    sink["InMemoryMessageSink<br>(Collects all processed events)"]
    
    %% Core pinning
    core0 -.-> |"Pinned to"| highPriorityAgent
    core1 -.-> |"Pinned to"| mediumPriorityAgent
    core2 -.-> |"Pinned to"| lowPriorityAgent
    core3 -.-> |"Pinned to"| highFeedAgent
    core4 -.-> |"Pinned to"| mediumFeedAgent
    core5 -.-> |"Pinned to"| lowFeedAgent
    
    %% Agent to processor relationships
    highPriorityAgent --> highProcessor
    mediumPriorityAgent --> mediumProcessor
    lowPriorityAgent --> lowProcessor
    
    %% Feed to agent relationships
    highSource --> highFeedAgent
    mediumSource --> mediumFeedAgent
    lowSource --> lowFeedAgent
    
    %% Feed agents to processors
    highFeedAgent --> highProcessor
    mediumFeedAgent --> mediumProcessor
    lowFeedAgent --> lowProcessor
    
    %% Output to sink
    highProcessor --> sink
    mediumProcessor --> sink
    lowProcessor --> sink
    
    %% Styling
    classDef core fill:#ffcccc,stroke:#333,stroke-width:2px
    classDef agent fill:#ccffcc,stroke:#333,stroke-width:2px
    classDef processor fill:#ccccff,stroke:#333,stroke-width:2px
    classDef source fill:#ffffcc,stroke:#333,stroke-width:2px
    classDef sink fill:#ffccff,stroke:#333,stroke-width:2px
    
    class core0,core1,core2,core3,core4,core5 core
    class highPriorityAgent,mediumPriorityAgent,lowPriorityAgent,highFeedAgent,mediumFeedAgent,lowFeedAgent agent
    class highProcessor,mediumProcessor,lowProcessor processor
    class highSource,mediumSource,lowSource source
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
    <!-- Optional: For actual OS-level pinning -->
    <dependency>
        <groupId>net.openhft</groupId>
        <artifactId>affinity</artifactId>
        <version>3.27ea0</version>
        <optional>true</optional>
    </dependency>
</dependencies>
```

## What it demonstrates

- Configuring core pinning using ThreadConfig.coreId in MongooseServerConfig
- Setting up multiple agent groups with different priority levels and core assignments
- Using different idle strategies (BusySpinIdleStrategy vs SleepingMillisIdleStrategy) based on priority
- Demonstrating workload distribution across pinned cores
- Capturing thread information to verify pinning configuration
- Best practices for core assignment in latency-sensitive applications
- Understanding the benefits of reduced context switching and improved cache locality

## Key concepts

- **Core Pinning**: Binding agent threads to specific CPU cores to reduce context switching
- **ThreadConfig.coreId**: Zero-based CPU core index for pinning configuration
- **Idle Strategies**: Different strategies (BusySpinIdleStrategy vs SleepingMillisIdleStrategy) based on priority
- **Agent Groups**: Logical grouping of processors that can be pinned to specific cores
- **NUMA Awareness**: Considering Non-Uniform Memory Access topology for optimal performance
- **Cache Locality**: Keeping related processing on the same core for better cache utilization
- **Priority Isolation**: Separating high-priority workloads from background processing
