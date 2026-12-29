# injecting-config-into-a-processor

Six greetings use injected values and multiplier 2.5; the threshold notice fires once at event five.

Java 21; Mongoose/plugins 1.4.0; Fluxtion BOM 1.1.0. Versions are set in the root POM.

**No sign-in or model-service calls are needed for this example.**

From the repository root:

```sh
mvn -pl how-to/injecting-config-into-a-processor -am package
mvn -pl how-to/injecting-config-into-a-processor exec:exec
```

The ordinary build runs service-free checks. See [the catalogue](../../EXAMPLES.md) and [source](src/main/java/com/telamin/mongoose/example/howto/InjectingConfigIntoProcessorExample.java).

## Flow Diagram

The following diagram illustrates the configuration injection flow:

```mermaid
flowchart TD
    %% Configuration Source
    config["EventProcessorConfig<br>putConfig() calls"]
    
    %% Configuration Map
    configMap["ConfigMap<br>(Type-safe config container)"]
    
    %% Processor
    processor["ConfigAwareProcessor<br>(implements ConfigListener)"]
    
    %% Event Source
    eventSource["InMemoryEventSource<br>(config-feed)"]
    
    %% Sink
    sink["InMemoryMessageSink"]
    
    %% Configuration Values
    greeting["greeting: 'Hello from Config'"]
    threshold["threshold: 5"]
    enabled["enabled: true"]
    multiplier["multiplier: 2.5"]
    
    %% Boot Process
    boot["Server Boot Process"]
    
    %% Connections
    config --> configMap
    configMap --> processor
    boot --> processor
    eventSource --> processor
    processor --> sink
    
    %% Configuration flow
    greeting --> config
    threshold --> config
    enabled --> config
    multiplier --> config
    
    %% Boot sequence
    boot -.-> |"1. initialConfig()"| processor
    boot -.-> |"2. start()"| processor
    boot -.-> |"3. Ready for events"| eventSource
    
    %% Styling
    classDef config fill:#fbf,stroke:#333,stroke-width:2px
    classDef processor fill:#bfb,stroke:#333,stroke-width:2px
    classDef source fill:#f9f,stroke:#333,stroke-width:2px
    classDef sink fill:#fbb,stroke:#333,stroke-width:2px
    classDef value fill:#fffacd,stroke:#333,stroke-width:1px
    classDef process fill:#e6f3ff,stroke:#333,stroke-width:1px
    
    class config,configMap config
    class processor processor
    class eventSource source
    class sink sink
    class greeting,threshold,enabled,multiplier value
    class boot process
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

- Creating processors that implement ConfigListener interface
- Using ConfigMap.getOrDefault() with ConfigKey for type-safe configuration access
- Configuring processors using EventProcessorConfig.builder().putConfig()
- How configuration is delivered during server boot before event processing starts
- Using configuration values to control processor behavior (enabled/disabled, thresholds, etc.)
- Mixing different configuration types (String, Integer, Boolean, Double)

## Key concepts

- **ConfigListener Interface**: Processors implement this to receive initial configuration
- **ConfigMap**: Type-safe container for configuration values
- **ConfigKey**: Type-safe keys for configuration lookup with default values
- **Boot-time Injection**: Configuration is delivered before event processing starts
- **EventProcessorConfig.putConfig()**: Fluent API for setting configuration values
- **Type Safety**: ConfigKey ensures type safety for configuration access
