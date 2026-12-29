# object-pool

Three basic, 1000 sample and 5000 burst messages are consumed. These are functional counts, not a GC or throughput guarantee.

Java 21; Mongoose/plugins 1.4.0; Fluxtion BOM 1.1.0. Versions are set in the root POM.

**No sign-in or model-service calls are needed for this example.**

From the repository root:

```sh
mvn -pl how-to/object-pool -am package
mvn -pl how-to/object-pool exec:exec
```

The ordinary build runs service-free checks. See [the catalogue](../../EXAMPLES.md) and [source](src/main/java/com/telamin/mongoose/example/howto/ObjectPoolExample.java).

The default sample is 1000 messages plus the basic and burst cases. Pass a count from 1 to 1000000 as the main argument to vary it. Console/management work allocates; this is not a zero-GC benchmark.

## Flow Diagram

The following diagram illustrates the object pooling flow:

```mermaid
flowchart TD
    %% Pool Registry
    registry["ObjectPoolsRegistry<br>(Injected Service)"]
    
    %% Object Pool
    pool["ObjectPool<PooledMessage><br>(Created by Registry)"]
    
    %% Event Source
    eventSource["PooledEventSource<br>(Uses ObjectPool)"]
    
    %% Processor
    processor["PooledMessageProcessor<br>(Handles pooled events)"]
    
    %% Pooled Objects
    pooledObj1["PooledMessage #1<br>(Acquired from pool)"]
    pooledObj2["PooledMessage #2<br>(Acquired from pool)"]
    pooledObj3["PooledMessage #3<br>(Acquired from pool)"]
    
    %% Pool Operations
    acquire["pool.acquire()<br>(Get object from pool)"]
    publish["output.publish()<br>(Framework manages references)"]
    autoReturn["Automatic Return<br>(When all references released)"]
    
    %% Performance Monitoring
    gcMonitor["GC Monitoring<br>(Zero GC collections)"]
    memoryMonitor["Memory Monitoring<br>(Stable heap usage)"]
    rateMonitor["Rate Monitoring<br>(High throughput)"]
    
    %% Connections
    registry --> pool
    pool --> eventSource
    eventSource --> processor
    
    %% Pool lifecycle
    pool --> acquire
    acquire --> pooledObj1
    acquire --> pooledObj2
    acquire --> pooledObj3
    
    pooledObj1 --> publish
    pooledObj2 --> publish
    pooledObj3 --> publish
    
    publish --> autoReturn
    autoReturn --> pool
    
    %% Monitoring
    processor --> gcMonitor
    processor --> memoryMonitor
    processor --> rateMonitor
    
    %% Styling
    classDef registry fill:#fbf,stroke:#333,stroke-width:2px
    classDef pool fill:#e6f3ff,stroke:#333,stroke-width:2px
    classDef source fill:#f9f,stroke:#333,stroke-width:2px
    classDef processor fill:#bfb,stroke:#333,stroke-width:2px
    classDef pooledObj fill:#fffacd,stroke:#333,stroke-width:1px
    classDef operation fill:#ffe6cc,stroke:#333,stroke-width:1px
    classDef monitor fill:#e6ffe6,stroke:#333,stroke-width:1px
    
    class registry registry
    class pool pool
    class eventSource source
    class processor processor
    class pooledObj1,pooledObj2,pooledObj3 pooledObj
    class acquire,publish,autoReturn operation
    class gcMonitor,memoryMonitor,rateMonitor monitor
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

- Creating pooled message types that extend BasePoolAware for automatic pool management
- Using ObjectPoolsRegistry service injection to create and configure object pools
- Publishing pooled events with automatic reference counting across threads
- Pooled event processing at high rates (demonstrated with 100,000+ messages)
- Performance monitoring with GC count, memory usage, and throughput metrics
- Burst publishing patterns and high-rate sustained publishing
- Framework-managed object lifecycle (acquire, publish, automatic return)

## Key concepts

- **BasePoolAware**: Base class for pooled objects with automatic reference counting
- **ObjectPoolsRegistry**: Service for creating and managing per-class object pools
- **Pooled Publishing**: Reusing messages can reduce allocation; this example does not establish zero GC
- **Automatic Reference Counting**: Objects returned to pool when all references released
- **Measurement**: Measure throughput and allocation on the deployment workload
- **Thread Safety**: Pool operations are thread-safe across multiple agents
- **Performance Monitoring**: Built-in metrics for GC, memory usage, and throughput

## Important constraints

- **Publisher constraint**: Do not use pooled objects after publishing them
- **Receiver constraint**: Do not retain pooled objects beyond the event cycle
- **Manual reference management**: If passing objects to long-lived components, use acquireReference()/releaseReference()
- **Pool capacity**: Consider increasing capacity/partitions for high fan-out scenarios
