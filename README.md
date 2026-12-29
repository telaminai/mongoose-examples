# Mongoose examples

24 runnable/configuration cases, each with an output check: [EXAMPLES.md](EXAMPLES.md).

Requires **Java 21 and Maven 3.8+**. The root POM is the single home for release versions: Fluxtion BOM **1.1.0** (runtime **1.2.0**, compiler **1.1.0**), Mongoose **1.4.0**, plugins **1.4.0**, Maven plugin **1.3.5**. Mongoose is explicitly overridden because BOM 1.1.0 pins an older Mongoose. Dependencies are public; no private Maven repository is needed.

**The default build is signed-out and service-free.** It compiles all examples and runs their ordinary output checks. Four runtime-graph cases are excluded by default; they are not reported as passing.

```sh
mvn clean package
mvn package
```

The second build uses ordinary Maven incremental compilation. These examples use handwritten handlers or runtime graph construction, not checked-in AOT processors; runtime generation is not silently moved into the package phase.

## Run a service-free example

From this repository root:

```sh
mvn -pl getting-started/five-minute-tutorial exec:exec
```

The root exec configuration forks Java with the required module-opening flags. Module READMEs supply their exact commands. Finite examples stop after observed completion and report a timeout if the expected output never arrives. The YAML file-service launcher and optional live PnL/web modes are long-running.

## Explicit runtime-graph checks

The stream-programming and PnL cases each construct one interpreted model. The YAML and Spring loader cases each generate one processor at runtime. **Opting into all four tests can consume two model constructions and two generations per test run**, before server caching or retries. They need sign-in and allowance. Do not enable this profile merely to browse or package the repository.

```sh
mvn fluxtion:login
mvn -Pcheck-runtime-graphs test
```

The same service use applies when running those four mains. No model-service call is needed for the other examples. Generation/sign-in failures are failures, not empty successful runs.

## Scope of the checks

Expected values are explicit: selected feeds exclude orders, mappings transform payloads, replay preserves recorded times, pipes preserve their own order, and the PnL fixture values 100 EUR at 1.2 USD minus 110 USD as 10 USD. Counts do not prove exactly-once delivery across crashes. Core assignment does not prove OS affinity; the pooled example does not prove zero GC or a throughput budget. Optional Docker services and browser UI operation are separate from the default regression build.

[Fluxtion upgrade guide](https://telaminai.github.io/fluxtion/release-notes/upgrade-1.2.0/) · [Mongoose documentation](https://telaminai.github.io/mongoose/)
