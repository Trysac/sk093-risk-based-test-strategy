# Rule-based risk ranking over a flat CSV inventory

Status: accepted (generated, pending human review)

## Context

The factory needs a deterministic, dependency-free CLI that ranks modules by risk and flags test gaps without measuring coverage or running code. The ficha names the columns module, impact, likelihood, tests and changes but gives no way to express which kinds of tests exist.

## Decision

Read a comma separated modules.csv with an optional kinds column and score impact x likelihood. Six fixed rules with documented thresholds produce findings; ranking sorts by score, changes, tests and name for reproducibility. Input is bounded by named limits and reported through one typed error with stable codes; the CLI core is a pure function over an injected reader.

## Consequences

Output is reproducible and explained. Thresholds are heuristics fixed in code and documented in docs/rules.md. There is no CSV quoting. The kinds column is an addition the user must fill to get R02, R03 and R05 verdicts.
