# stream-programming-tutorial

A named-feed DSL maps World!! to WORLD!! and prints Hello, WORLD!!.

Java 21; Mongoose/plugins 1.4.0; Fluxtion BOM 1.1.0. Versions are set in the root POM.

**Running this example is opt-in and needs compiler sign-in and allowance: one model construction per run, before service caching/retries.** Default package builds exclude this runtime-graph test. Do not run it just to browse the sources.

From the repository root:

```sh
mvn -pl getting-started/stream-programming-tutorial -am package
mvn -pl getting-started/stream-programming-tutorial exec:exec
```

Sign in using `mvn fluxtion:login` before the run command. To include its output check explicitly: `mvn -pl getting-started/stream-programming-tutorial -Pcheck-runtime-graphs test`.

The ordinary build runs service-free checks. See [the catalogue](../../EXAMPLES.md) and [source](src/main/java/com/telamin/mongoose/example/streamprog/StreamProgrammingTutorial.java).

## What it demonstrates

- Building a dataflow graph with Fluxtion DataFlow API (subscribe → transform → sink)
- Subscribing to a named feed ("prices") directly from the stream using subscribeToFeed
- Automatic lifecycle and subscription integration when running inside Mongoose
- Programmatic configuration of a Mongoose server with an in-memory event feed
- Simple transformation and console output from the dataflow

## Flow diagram

```mermaid
flowchart TD
    %% Event Source
    prices["InMemoryEventSource<br>(prices)"]

    %% Agent
    pricesAgent["prices-agent<br>(BusySpinIdleStrategy)"]

    %% DataFlow Processor
    df["DataFlow<br>.subscribeToFeed('prices',String.class)<br>.map(String::toUpperCase)<br>.console('Hello, {}')"]

    %% Connections
    prices --> pricesAgent
    pricesAgent --> df

    %% Example event
    ev1["Event: World!!"] --> prices

    %% Styling
    classDef source fill:#f9f,stroke:#333,stroke-width:2px
    classDef agent fill:#bbf,stroke:#333,stroke-width:1px
    classDef handler fill:#bfb,stroke:#333,stroke-width:2px
    class prices source
    class pricesAgent agent
    class df handler

    %% Force wider DataFlow Processor box
    style df width:320px, text-align:left
```

## How this differs from the Five Minute tutorials

- Five Minute examples show selective processing with a custom handler subscribing to named feeds.
- This stream programming tutorial shows the native Fluxtion DataFlow integration where the stream graph itself
  subscribes to the feed, and Mongoose manages lifecycle and subscriptions automatically.
