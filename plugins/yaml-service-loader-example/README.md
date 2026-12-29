# yaml-service-loader-example

A runtime-compiled YAML graph prints five events with the configured YAML prefix, after its node has started.

Java 21; Mongoose/plugins 1.4.0; Fluxtion BOM 1.1.0. Versions are set in the root POM.

**Running this example is opt-in and needs compiler sign-in and allowance: one runtime generation per run, before service caching/retries.** Default package builds exclude this runtime-graph test. Do not run it just to browse the sources.

From the repository root:

```sh
mvn -pl plugins/yaml-service-loader-example -am package
mvn -pl plugins/yaml-service-loader-example exec:exec
```

Sign in using `mvn fluxtion:login` before the run command. To include its output check explicitly: `mvn -pl plugins/yaml-service-loader-example -Pcheck-runtime-graphs test`.

The ordinary build runs service-free checks. See [the catalogue](../../EXAMPLES.md) and [source](src/main/java/com/telamin/mongoose/example/yaml/loader/YamlServiceLoaderExample.java).
