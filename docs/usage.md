# Usage

```
risk-tests rank <modules.csv> [--format json|md]
```

Run it with `sbt "runMain io.github.trysac.risk_based_test_strategy.Main rank modules.csv"`.

## Input

A comma separated file without quoting. Blank lines and lines starting with `#` are ignored. The first remaining line is the header and must start with `module,impact,likelihood,tests,changes`; an optional sixth column `kinds` lists test kinds separated by `;`: `unit`, `contract`, `e2e`, `regression`, `error`, `boundary`, `lines` (line coverage only, no behaviour tests).

Limits: 1048576 characters, 10000 rows, 4096 characters per line. Exceeding one is a usage error (exit 2) with a stable code: `too_large`, `too_many_rows`, `line_too_long`, `empty_input`, `bad_header`.

## Output

`--format json` (default) prints `{"ranking":[...],"findings":[...]}`; `--format md` prints a table and a findings list. Ranking is by score (impact x likelihood) descending, then changes descending, then tests ascending, then name. Findings are ordered by line, rule and module. The output is identical across runs.

## Exit codes

| Code | Meaning |
|---|---|
| 0 | no findings |
| 1 | findings |
| 2 | usage error, unreadable file or invalid input |
