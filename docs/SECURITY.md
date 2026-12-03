# Security notes

## Threat model

`io.github.trysac:risk-based-test-strategy` is a pure library plus a command line. Its only I/O is reading the one modules file passed to `rank`, and writing the report to standard output.

Defended:

- **Oversized input**: files above 1048576 bytes are rejected before reading (`too_large`); more than 10000 data rows (`too_many_rows`) or lines longer than 4096 characters (`line_too_long`) are rejected.
- **Malformed input**: wrong header, empty input, wrong field count, out-of-range values (impact and likelihood outside 1-5, negative or above 1000000 counts) and unknown test kinds become `SK093-R06` findings or typed errors; no input is evaluated.
- **Output injection**: the JSON renderer escapes quotes, backslashes and control characters; the Markdown renderer escapes pipes in module names. Error messages are capped at 200 characters and module names in findings are cut at 50 characters.
- **Determinism**: output order is fixed, so repeated runs on the same input are byte-identical.

Not defended:

- **Content of the inventory**: the tool trusts the numbers in the CSV; it cannot check that they reflect reality.
- **Large but valid files**: a file within the limits can still take noticeable time and memory, because parsing is in memory.
- **Supply chain**: a compromised dependency, sbt plugin or Scala toolchain. Mitigation in this repository: the library has no runtime dependencies, and build plugins are pinned in `project/plugins.sbt`.
- **File system exposure**: the CLI reads any path it is given; restricting which files it may read is the caller's responsibility.

## Publishing

Releases are git tags; publishing to Maven Central needs a namespace account and a signing key, which are never stored in the repository.

To report a vulnerability, see [SECURITY.md](../SECURITY.md).
