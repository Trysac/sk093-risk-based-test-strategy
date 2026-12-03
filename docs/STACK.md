# Stack

## Used

| Tool | Why |
|---|---|
| Scala 3 (JVM 21) | Language of the library and the `risk-tests` command line. |
| sbt | Standard Scala build; `build.sbt` and `project/plugins.sbt`. |
| munit + ScalaCheck | Example-based suites and property-based tests (`munit.ScalaCheckSuite`). |
| POSIX sh and awk | The lite skill scripts under `skill/risk-based-test-strategy/scripts/`, which run without building. |

## Discarded

| Tool | Why not |
|---|---|
| ScalaTest | munit is smaller and integrates ScalaCheck. |
| Runtime dependencies | The library uses the Scala and Java standard libraries only. |
