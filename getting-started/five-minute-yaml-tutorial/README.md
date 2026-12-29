# Five-minute YAML tutorial

Java 21; Mongoose 1.4.0, runtime 1.2.0. No sign-in or model-service allowance is needed: the YAML wires a handwritten handler. The file-feed check reads the shipped config in an isolated directory and verifies three news plus three price lines, excluding orders.

From the repository root:

```sh
mvn -pl getting-started/five-minute-yaml-tutorial -am package
bash getting-started/five-minute-yaml-tutorial/run/runMongooseServer.sh
```

The launcher builds the jar if absent, changes to its own run directory, and keeps watching the input files until Ctrl-C. Results append to `run/data-out/processed-events`; committed read pointers prevent a subsequent run from starting as a fresh one. The automated test uses a fresh directory each time. No cleanup script runs automatically.

[Configuration](run/appConfig.yml) · [Handler](src/main/java/com/telamin/mongoose/example/fivemin/NamedFeedsFilterHandler.java) · [Catalogue](../../EXAMPLES.md)

## Flow Diagram

The following diagram illustrates the flow of events through the system:

```mermaid
flowchart TD
    %% Event Sources (Files)
    newsFile["File: news-events"]
    priceFile["File: price-events"]
    orderFile["File: order-events"]

    %% Event Sources
    newsFeed["FileEventSource<br>(news-Feed)"]
    priceFeed["FileEventSource<br>(price-Feed)"]
    orderFeed["FileEventSource<br>(order-Feed)"]

    %% Agent
    fileAgent["file-source-agent<br>(Polls files for changes)"]

    %% Handler
    filterHandler["NamedFeedsFilterHandler<br>(Subscribes to: news-Feed, price-Feed)"]

    %% Sink
    fileSink["FileMessageSink<br>(processed-events)"]

    %% Connections
    newsFile --> newsFeed
    priceFile --> priceFeed
    orderFile --> orderFeed

    newsFeed --> fileAgent
    priceFeed --> fileAgent
    orderFeed --> fileAgent

    fileAgent --> filterHandler

    filterHandler --> fileSink

    %% Event flow with subscriptions
    fileAgent -- "news-Feed events" --> filterHandler
    fileAgent -- "price-Feed events" --> filterHandler
    fileAgent -. "order-Feed events<br>(ignored by filter)" .-> filterHandler

    %% Styling
    classDef file fill:#f9f,stroke:#333,stroke-width:2px
    classDef source fill:#f9f,stroke:#333,stroke-width:2px
    classDef agent fill:#bbf,stroke:#333,stroke-width:1px
    classDef handler fill:#bfb,stroke:#333,stroke-width:2px
    classDef sink fill:#fbb,stroke:#333,stroke-width:2px
    classDef event fill:#fffacd,stroke:#333,stroke-width:1px

    class newsFile,priceFile,orderFile file
    class newsFeed,priceFeed,orderFeed source
    class fileAgent agent
    class filterHandler handler
    class fileSink sink
    class n1,n2,n3,p1,p2,p3,o1,o2,o3 event
```

## What it demonstrates

- Configuring a Mongoose Server using YAML configuration
- Using file-based event sources that read from text files
- Using file-based message sinks that write to text files
- Implementing a filter handler that only processes events from specific named feeds
- Running a long-running application that monitors input files for changes
