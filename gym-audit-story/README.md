# A gym door: find the mistake, then check the correction

Ana (`m1`), Ben (`m2`) and Cleo (`m3`) visit a gym with room for two. Ana taps in twice: the first version counts her twice and wrongly refuses Ben; the corrected version recognises that Ana is already inside.

These are fictional names from [From words to a system](https://telaminai.github.io/fluxtion/from-words-to-system/). Both versions follow the same thirteen events and produce seven decisions.

## Run it

Use Java 21, Maven and Bash. The included processors need no compiler sign-in. From the repository root:

```sh
mvn -f gym-audit-story/pom.xml clean package
bash gym-audit-story/run-server.sh v1 gym-audit-story/v1/target/demo-run
```

The server stays in that terminal. In another terminal, from the same repository root, read the decisions and export the audit while it is running:

```sh
cat gym-audit-story/v1/target/demo-run/output.txt
bash gym-audit-story/export-audit.sh v1 gym-audit-story/v1/target/demo-run
```

Wait for all seven decision lines before exporting the whole day. To stop:

```sh
bash gym-audit-story/stop-server.sh v1 gym-audit-story/v1/target/demo-run
```

Repeat those commands with `v2` to see the correction. Each start needs a new run directory whose parent exists; choose another name if you have already used `demo-run`.

## What to look at

| Place | What you will see |
| --- | --- |
| Decision 3 | v1 admits Ana again; v2 refuses her with “already inside”. |
| Decision 4 | v1 refuses Ben as full; v2 admits him. |
| `output.txt` | The seven JSON decisions; only decisions 3 and 4 differ between versions. |
| `audit-export.yaml` | The exported audit, ready to open in the Analyser. |
| Each variant's `src/main/resources/gym/input.txt` | The same thirteen events, with Ana's second tap at event 9 and Ben at event 10. |
| Each variant's `node/Occupancy.java` | v1 counts admissions; v2 keeps the set of members inside. |

## Open the audit in the Analyser

Open `gym-audit-story/v1/target/demo-run/audit-export.yaml` in the Fluxtion Audit Log Analyser, together with its matching graph:

```text
gym-audit-story/v1/src/main/resources/com/acme/gym/generated/GymProcessor.graphml
```

Use both `v2` paths for the corrected run. Compare record 9, Ana's second tap, with record 10, Ben's entry. Analyser record indexes start at zero; one control record precedes the thirteen business events, so those indexes match the event numbers here. The full export has fourteen records.

With an assistant connected to the Analyser and this repository available, ask: **“Start the gym server, export its audit log and open it in the Analyser.”** Then ask why Ben was refused, and compare the corrected version. [Connect an assistant](https://telaminai.github.io/fluxtionauditlog-analyser/connect-an-llm/).

## Change the example

Names and inputs live in `input.txt`; expected decisions are in `expected-output.txt`. `Door.java` contains the decision wording, `Members.java` the payment state, and `Occupancy.java` the counting rule. Keep the two input files identical when changing the story. Run the tests after each change.

Ordinary builds reuse the generated Java and request stamps. If you change the graph, sign in before building; generating both variants can use two generations. Do not edit generated Java by hand. The host's `ClosingWebAdminService` closes the local web listener when the server stops.

## Limits

This is a local demonstration, not a production access system: unknown entry is refused, but an unmatched leave still says LEFT. There is no saved membership state, restart recovery or exactly-once guarantee. The admin listener is loopback-only; no remote authentication or performance claim is made. The versions have identical class names and must run separately.
