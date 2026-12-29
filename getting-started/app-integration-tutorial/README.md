# app-integration-tutorial

The deterministic file-feed case values 100 EUR at 1.2 USD and -110 USD: total 10 USD, with both trade legs retained.

Java 21; Mongoose/plugins 1.4.0; Fluxtion BOM 1.1.0. Versions are set in the root POM.

**Running this example is opt-in and needs compiler sign-in and allowance: one model construction per run, before service caching/retries.** Default package builds exclude this runtime-graph test. Do not run it just to browse the sources.

From the repository root:

```sh
mvn -pl getting-started/app-integration-tutorial -am package
mvn -pl getting-started/app-integration-tutorial exec:exec -Dexec.args="--add-opens java.base/jdk.internal.misc=ALL-UNNAMED -cp %classpath com.telamin.mongoose.example.pnl.server.PnlExampleMain --demo target/pnl-demo"
```

Sign in using `mvn fluxtion:login` before the run command. To include its output check explicitly: `mvn -pl getting-started/app-integration-tutorial -Pcheck-runtime-graphs test`.

The ordinary build runs service-free checks. See [the catalogue](../../EXAMPLES.md) and [source](src/main/java/com/telamin/mongoose/example/pnl/server/PnlExampleMain.java).

Use a new, empty demo directory for each run; an existing non-empty directory is refused. With no main arguments the original random generator and calculator keep running until shutdown. The optional Docker stack is separate and is not needed for this check. This is a fresh-run arithmetic example, not an exactly-once or crash-recovery demonstration: the saved trade pointer is not a snapshot of accumulated positions.
