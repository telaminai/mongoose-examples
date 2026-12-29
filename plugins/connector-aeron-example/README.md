# connector-aeron-example

Three strings travel through an isolated embedded Aeron IPC driver once and in order; producer and consumer subscribe to different feeds.

Java 21; Mongoose/plugins 1.4.0; Fluxtion BOM 1.1.0. Versions are set in the root POM.

**No sign-in or model-service calls are needed for this example.**

From the repository root:

```sh
mvn -pl plugins/connector-aeron-example -am package
mvn -pl plugins/connector-aeron-example exec:exec
```

The ordinary build runs service-free checks. See [the catalogue](../../EXAMPLES.md) and [source](src/main/java/com/telamin/mongoose/example/aeron/AeronRoundTripExample.java).

## Wire diagram

```
  InMemoryEventSource "producer"
          │ String events
          ▼
  ProducerHandler ──► AeronMessageSink ───┐
                                           │ aeron:ipc, stream 10
                                           ▼
                           AeronArchiveEventSource (LIVE)
                                           │
                                           ▼
                                   ConsumerHandler  ──► System.out
```

The example maps the sink’s `stop()` to `tearDown()` so its Aeron client closes before the embedded driver. In 1.4.0, ordinary service shutdown calls `stop()`, while this plugin releases its client in `tearDown()`.
