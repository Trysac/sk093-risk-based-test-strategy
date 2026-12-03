# Testing

## Running

```sh
sbt test
```

## Test files

All tests live in `src/test/scala/io/github/trysac/risk_based_test_strategy/`:

- `AnalysisSuite.scala`: unit tests of parsing, every rule with a positive and a negative fixture, ranking order, parser error codes, the 200-character error cap, JSON and Markdown rendering and escaping.
- `MainSuite.scala`: end-to-end tests of the command line: exit codes 0, 1 and 2, usage errors, unreadable and oversized files, byte-identical output across runs.
- `DocsSuite.scala`: checks of the skill and document files, the `--format` flags, and the `rank.sh` script exit codes and findings.
- `Fixtures.scala`: shared inline sample inventories; the rule cases (one positive and one negative row set per rule) are defined here.
- `RiskPropertiesSuite.scala`: ScalaCheck properties of ranking order, rendering determinism and typed-error-only failures.
- `TextPropertiesSuite.scala`: ScalaCheck properties of `Text.normalize` (idempotence, no surrounding whitespace).
- `TextSuite.scala`: examples of `Text.normalize` and `BlankInputException`.

Sample inputs are built inline in the tests, and temporary files are written when a real file is needed.

## Policy

- Tests exercise the public API and assert returned values, thrown exceptions and their messages or codes.
- Property tests state invariants such as idempotence and deterministic output.
- Tests are deterministic: no network, no dependence on test order.
