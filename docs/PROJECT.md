# Project record

## Objective

Teams and QA leads are asked to reach a coverage percentage that does not show whether the code that matters is protected. The objective is to prioritise what to test by criticality: score each module by impact and likelihood, compare the score with existing tests and recent changes, and rank the modules.

## Scope

- In scope: the `risk-tests rank` command with `--format json` or `--format md`, rules SK093-R01 to SK093-R06, the public API documented in [README.md](../README.md), and the lite skill under `skill/` (POSIX sh and awk, no build).
- Out of scope: measuring coverage, running tests, defining business targets, reading source code directories, and any network or I/O beyond reading the one file passed.

## Timeline

| Date | Event |
|---|---|
| 2026 | Repository created from the factory utility template. |

## Effort metrics

Measured values only; a value that has not been measured stays "pending measurement".

| Metric | Value |
|---|---|
| Tokens (input / output) | 688650 / 60226 |
| Hours (human) | pending measurement |
| Cost (USD) | 0.8357 |

## Factory run sk093 (measured from API usage)

| Date (UTC) | Phase | Model | Batch | Input | Output | Cache write | Cache read | Cost (USD) |
|---|---|---|---|---|---|---|---|---|
| 2026-12-03 | generation | claude-sonnet-5-5 | yes | 4578 | 42454 | 6514 | 0 | 0.2299 |
| 2026-12-03 | fix-1 | claude-sonnet-5-5 | no | 12 | 913 | 10467 | 104274 | 0.0779 |
| 2026-12-03 | fix-2 | claude-sonnet-5-5 | no | 12 | 1801 | 11499 | 107121 | 0.1074 |
| 2026-12-03 | audit | claude-sonnet-5-5 | no | 14 | 6877 | 29337 | 164933 | 0.1586 |
| 2026-12-03 | fix-3 | claude-sonnet-5-5 | no | 14 | 2725 | 13600 | 134310 | 0.1366 |
| 2026-12-03 | fix-4 | claude-sonnet-5-5 | no | 12 | 921 | 10266 | 104188 | 0.0844 |
| 2026-12-03 | threat-model | claude-sonnet-5-5 | no | 6 | 537 | 10618 | 44806 | 0.0364 |
| 2026-12-03 | docs | claude-haiku-5-5 | no | 24370 | 3998 | 0 | 0 | 0.0044 |

Total: $0.8357. Prices: Anthropic list prices. Providers serve the current version of each model id, so the date tells which version answered; versions, launch stages and price sources per line are in the factory's model register (docs/MODELS.md).
