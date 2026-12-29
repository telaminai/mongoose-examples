# performance-monitoring

The operational feed-published counter is exactly 1000.

Java 21; Mongoose/plugins 1.4.0; Fluxtion BOM 1.1.0. Versions are set in the root POM.

**No sign-in or model-service calls are needed for this example.**

From the repository root:

```sh
mvn -pl how-to/performance-monitoring -am package
mvn -pl how-to/performance-monitoring exec:exec
```

The ordinary build runs service-free checks. See [the catalogue](../../EXAMPLES.md) and [source](src/main/java/com/telamin/mongoose/example/howto/PerformanceMonitoringExample.java).
