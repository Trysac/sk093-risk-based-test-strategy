# Architecture

## Purpose

`io.github.trysac:risk-based-test-strategy` is a small, dependency-free Scala 3 library and command line. It scores modules by impact times likelihood, compares the score with the existing test counts and change counts, and ranks what to test first.

## Shape

```text
Main (CLI: rank, --format)
   |
   +-- Inventory.parse   CSV rows -> Module values, invalid rows -> SK093-R06 findings
   +-- Rules.analyze     ranking and rules SK093-R01..R05 over the valid modules
   +-- Render            deterministic JSON and Markdown output

Text.normalize           independent helper: trim and lower-case, throws BlankInputException
```

- **Public API**: the declarations of package `io.github.trysac.risk_based_test_strategy`, including `Inventory`, `Rules`, `Render`, `Main`, `Text`, the model case classes and the exceptions.
- **Errors**: `RiskTestsException` carries a stable `code` (`empty_input`, `bad_header`, `too_large`, `too_many_rows`, `line_too_long`) and messages capped at 200 characters. `BlankInputException` is thrown by `Text.normalize`. The library itself does not print or exit; `Main` does.
- **Side effects**: only `Main.readFile` reads a file, and `Main.main` writes to the console and exits.

## Quality contract

The build runs munit suites and ScalaCheck properties. See [TESTING.md](TESTING.md).

## Decisions

Architecture decisions are recorded in [decisions/](decisions/) as numbered ADRs.
