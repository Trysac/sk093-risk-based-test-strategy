# Rules

Thresholds: high impact is 4 or more, high risk score is 12 or more, frequent changes is 5 or more, low impact is 2 or less. Rules are heuristics over the inventory you provide.

## SK093-R01

What: a module of impact 4 or 5 has no tests. Why: the costliest failures are unprotected. Fix: add tests for its main flows first. Caveat: the test count comes from your inventory.

## SK093-R02

What: risk score 12 or more with tests that are only line coverage (`kinds` is `lines`). Why: executed lines do not assert behaviour. Fix: add unit, contract or end-to-end tests with assertions. Caveat: depends on the `kinds` column.

## SK093-R03

What: 5 or more recent changes and no `regression` kind. Why: frequently changed code regresses. Fix: pin past defects with regression tests. Caveat: changes are counted by you.

## SK093-R04

What: more than half of all tests sit in modules of impact 2 or lower (reported as `(portfolio)`). Why: effort is invested where failures are cheap. Fix: move effort to high impact modules. Caveat: needs at least one test overall.

## SK093-R05

What: a module of impact 4 or 5 with tests lacks `error` or `boundary` tests. Why: critical paths fail at limits and on errors. Fix: add failure-path and boundary tests. Caveat: modules without tests get R01 instead.

## SK093-R06

What: a row with wrong field count, empty module, impact or likelihood outside 1-5, negative or non-integer counts, or an unknown test kind. Why: the row cannot be scored. Fix: complete the row. Caveat: invalid rows are left out of the ranking.
