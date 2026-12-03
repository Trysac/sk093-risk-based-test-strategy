package io.github.trysac.risk_based_test_strategy

/** Scoring, ranking and the SK093 rules. */
object Rules {

  /** Impact from which a module counts as critical. */
  val HighImpact: Int = 4

  /** Risk score from which a module counts as high risk. */
  val HighScore: Int = 12

  /** Number of recent changes from which a module counts as frequently changed. */
  val FrequentChanges: Int = 5

  /** Impact up to which a module counts as low impact. */
  val LowImpact: Int = 2

  /** Parses `text` and returns the ranking and the sorted findings.
    *
    * @throws RiskTestsException
    *   on input the parser rejects
    */
  def analyze(text: String): Report = {
    val (invalid, modules) = Inventory.parse(text)
    val all = invalid ++ modules.flatMap(check) ++ concentration(modules)
    Report(rank(modules), all.sortBy(f => (f.line, f.rule, f.module)))
  }

  /** Ranks modules by score, then changes (more first), then tests (fewer first), then name. */
  def rank(modules: List[Module]): List[Ranked] =
    modules
      .sortBy(m => (-m.score, -m.changes, m.tests, m.name, m.line))
      .zipWithIndex
      .map { case (m, i) => Ranked(i + 1, m, explain(m)) }

  private def explain(m: Module): String =
    s"impact ${m.impact} x likelihood ${m.likelihood} = ${m.score}; ${m.tests} tests; ${m.changes} changes"

  private def check(m: Module): List[Finding] = {
    def finding(rule: String, message: String): Finding = Finding(rule, m.name, m.line, message)
    val missing = List("error", "boundary").filterNot(m.kinds.contains)
    List(
      Option.when(m.impact >= HighImpact && m.tests == 0)(
        finding("SK093-R01", s"impact ${m.impact} module has no tests"),
      ),
      Option.when(m.score >= HighScore && m.tests > 0 && m.kinds == Set("lines"))(
        finding("SK093-R02", s"risk score ${m.score} is covered by line coverage only"),
      ),
      Option.when(m.changes >= FrequentChanges && !m.kinds.contains("regression"))(
        finding("SK093-R03", s"${m.changes} recent changes and no regression tests"),
      ),
      Option.when(m.impact >= HighImpact && m.tests > 0 && missing.nonEmpty)(
        finding("SK093-R05", s"critical module lacks ${missing.mkString(" and ")} tests"),
      ),
    ).flatten
  }

  private def concentration(modules: List[Module]): List[Finding] = {
    val total = modules.map(_.tests.toLong).sum
    val low = modules.filter(_.impact <= LowImpact).map(_.tests.toLong).sum
    if (total > 0 && low * 2 > total)
      List(
        Finding(
          "SK093-R04",
          "(portfolio)",
          0,
          s"$low of $total tests sit in modules of impact $LowImpact or lower",
        ),
      )
    else Nil
  }
}
