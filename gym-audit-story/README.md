# A gym door: find the wrong decision, then check the correction

Java 21, Maven, Mongoose/plugins 1.4.0 and Fluxtion runtime 1.2.0. **No sign-in, compiler allowance or hosted service is needed to build, test or run the shipped processors.** The tests start temporary loopback-only admin servers on ports selected by the operating system. Nothing binds a fixed port.

`v1` is deliberately wrong: it counts admissions rather than distinct members. `v2` keeps a membership set. They are separate modules with the same class names, so never put both variants on one classpath. The `host` module supplies their common launcher, mapper, event types and server configuration.

Each version reads the same 13 events and makes seven door decisions. At decision 3, v1 admits DEMO-A twice; v2 refuses the repeat with “already inside”. At decision 4, v1 incorrectly refuses DEMO-B as full; v2 admits them. Only those two decision lines change. Later equal counts do not prove equal membership: the original count included the same person twice.

## Build and run

From the repository root:

```sh
mvn -f gym-audit-story/pom.xml clean package
mvn -f gym-audit-story/pom.xml package
bash gym-audit-story/run-server.sh v2 gym-audit-story/v2/target/demo-run
```

The last command stays in the foreground. The run directory must not already exist, and its parent must exist. In another terminal, from the same repository root:

```sh
bash gym-audit-story/export-audit.sh v2 gym-audit-story/v2/target/demo-run
bash gym-audit-story/stop-server.sh v2 gym-audit-story/v2/target/demo-run
```

Read `output.txt` for the seven JSON decisions and `audit-export.yaml` for analyser-readable evidence. Export does not stop the application: it asks the running server for its active gym capture. A very early export may contain only part of the day; after the seven decisions are complete it contains 13 business records plus the capture-control record. `stopped.txt` is written only after Mongoose confirms complete shutdown. Ctrl-C also invokes shutdown. The directory contains a local `ready.json` receipt, generated server descriptor and isolated registry; the scripts never search the user's global server registry or signal a PID from a file.

Use `v1` and a different new run directory to see the original mistake. No script deletes a previous run. There is intentionally no resume command: membership is not persisted, so resuming a file pointer would not restore the application state.

## Source and checks

- Each variant's `src/main/resources/gym/input.txt` holds editable DEMO names and the day; `expected-output.txt` holds its seven independently specified JSON decisions. Keep both input files identical when changing the story.
- `node/Door.java` holds decision wording, `node/Occupancy.java` holds the counting policy, and `node/Members.java` holds membership/payment state. The capacity is two.
- `GymDayTest` checks all seven decisions through the generated processor. It also pins unknown-member entry and unmatched/repeated leave behaviour. Unknown entry is refused. A leave is still labelled LEFT even when no member was inside; v1 may wrongly lower the count, while v2 leaves its set unchanged. This is the original demonstration's limited policy, not a recommendation for a production access system.
- `GymServerTest` runs the real YAML descriptor, verifies all seven JSON outputs, exports while the server is alive, then checks complete stop and registry removal. It refuses run-directory reuse and stale live export.
- Documentation ranges and links are in [EXAMPLES.md](../EXAMPLES.md).

The file source is gated until this processor's audit capture is installed. That is an initial-start check, not a promise that capture cannot fail later. File feeds use PAUSE on overload. This example does not claim exactly-once, crash recovery, authentication for a remotely exposed admin service, or performance bounds. The admin endpoint is local only.

## Changing the graph

The generated Java, GraphML and matching request stamps ship together. Ordinary builds reuse them; they do not regenerate silently. A changed graph requires an explicit signed-in generation step (`mvn -f gym-audit-story/pom.xml -Pregen package`) and can consume two generations, one per variant. Changing only a node's method body can preserve the graph and generated source; output tests remain necessary. Never edit generated Java by hand.

The example supplies `ClosingWebAdminService`: Mongoose 1.4.0 calls `stop()` on ordinary services, but this plugin closes its HTTP listener in `tearDown()`. The adapter invokes both. Tests check that the endpoint is unreachable after stop, and the shell check requires the server JVM to exit. This is an example-local workaround, not a product lifecycle change.
