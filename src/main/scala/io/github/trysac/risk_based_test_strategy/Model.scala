package io.github.trysac.risk_based_test_strategy

/** One valid inventory row. */
final case class Module(
    name: String,
    impact: Int,
    likelihood: Int,
    tests: Int,
    changes: Int,
    kinds: Set[String],
    line: Int,
) {

  /** Risk score: impact multiplied by likelihood. */
  def score: Int = impact * likelihood
}

/** A rule violation; `line` is 0 for portfolio-level findings. */
final case class Finding(rule: String, module: String, line: Int, message: String)

/** A module with its position in the ranking and the explanation of its score. */
final case class Ranked(rank: Int, module: Module, explanation: String)

/** Ranking plus findings of one analysis. */
final case class Report(ranking: List[Ranked], findings: List[Finding])
