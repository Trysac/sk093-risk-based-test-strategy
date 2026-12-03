# risk-based-test-strategy

Build a risk-based test strategy: score modules by impact and likelihood, compare with existing tests and rank what to test first instead of chasing a coverage percentage.

Teams are often asked for a fixed coverage percentage, which does not show whether the code that matters is protected. This repository holds the `risk-tests` command line (Scala 3), a lite agent skill under `skill/` that works without building (POSIX sh and awk), and the documentation. The CLI is deterministic, reads only the file you pass, uses no network, reads no environment variables and never runs the analysed code. See [docs/SECURITY.md](docs/SECURITY.md).

## Install

Requires a JDK 21 and sbt.

```sh
sbt compile
sbt "runMain io.github.trysac.risk_based_test_strategy.Main rank modules.csv"
```

The lite skill needs no build: `sh skill/risk-based-test-strategy/scripts/rank.sh modules.csv`.

## Usage

`risk-tests rank <modules.csv> [--format json|md]` (default `json`). Columns: `module,impact,likelihood,tests,changes[,kinds]`; impact and likelihood are 1-5; `kinds` is a `;` separated list of unit, contract, e2e, regression, error, boundary, lines.

```
module,impact,likelihood,tests,changes,kinds
payments,5,4,0,6,
search,2,2,10,1,unit
```

Running `rank modules.csv --format md` prints:

```
# Risk-based test strategy

## Ranking

| Rank | Module | Score | Tests | Changes | Why |
|---|---|---|---|---|---|
| 1 | payments | 20 | 0 | 6 | impact 5 x likelihood 4 = 20; 0 tests; 6 changes |
| 2 | search | 4 | 10 | 1 | impact 2 x likelihood 2 = 4; 10 tests; 1 changes |

## Findings

- SK093-R04 (portfolio): 10 of 10 tests sit in modules of impact 2 or lower
- SK093-R01 payments (line 2): impact 5 module has no tests
- SK093-R03 payments (line 2): 6 recent changes and no regression tests
```

See `docs/usage.md` and `docs/rules.md`.

## Exit codes

| Code | Meaning |
|---|---|
| 0 | no findings |
| 1 | at least one finding |
| 2 | usage error, unreadable file or invalid input |

## Security

See [docs/SECURITY.md](docs/SECURITY.md) for the threat model and its limits.
