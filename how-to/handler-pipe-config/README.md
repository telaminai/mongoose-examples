# handler-pipe-config

Three start-time order values cross the declarative pipe; startup caching prevents loss before the subscriber starts.

Java 21; Mongoose/plugins 1.4.0; Fluxtion BOM 1.1.0. Versions are set in the root POM.

**No sign-in or model-service calls are needed for this example.**

From the repository root:

```sh
mvn -pl how-to/handler-pipe-config -am package
mvn -pl how-to/handler-pipe-config exec:exec
```

The ordinary build runs service-free checks. See [the catalogue](../../EXAMPLES.md) and [source](src/main/java/com/telamin/mongoose/example/howto/HandlerPipeConfigExample.java).

The default run binds no port and exits after three values. To inspect the web UI, choose an unused port and pass it as the only main argument; the optional UI mode runs for five minutes. Do not reuse a port belonging to another application.

## When to use this shape

The companion `how-to/handler-pipe` example builds the same shape
programmatically — it constructs a `HandlerPipe.of(...)`, wraps the
source side as an `EventFeedConfig`, and adds it via
`addEventFeed(...)`. That works, but it's ~20 lines of plumbing per
pipe and the sink side is implicit.

`HandlerPipeConfig` collapses that to one builder call that registers
**both halves** of the pipe under the same logical name:

See the linked Java source for the current implementation.

After boot:
- Subscribers reach the pipe via `subscribeToNamedFeed("orders")`.
- Publishers receive the sink via `@ServiceRegistered void onSink(MessageSink, String name)`
  with `name = "orders.sink"` (default `.sink` suffix; configurable via
  `sinkName(...)` on the builder).

## Cross-thread story

`HandlerPipe` is backed by an `InMemoryEventSource` which extends
`AbstractAgentHostedEventSourceService`. Publishing into the sink
enqueues; a dedicated agent thread drains and dispatches into subscriber
read queues. Producer and consumer can sit on independent agent groups
with no explicit synchronization — verified end-to-end by the
`HandlerPipeConfigIntegrationTest` suite in `mongoose` proper.
