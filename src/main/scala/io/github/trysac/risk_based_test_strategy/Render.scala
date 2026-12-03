package io.github.trysac.risk_based_test_strategy

/** Deterministic renderers of a [[Report]]. */
object Render {

  /** Renders the report as one compact JSON document ending with a newline. */
  def json(report: Report): String = {
    val ranking = report.ranking.map { r =>
      obj(
        "rank" -> r.rank.toString,
        "module" -> quote(r.module.name),
        "impact" -> r.module.impact.toString,
        "likelihood" -> r.module.likelihood.toString,
        "score" -> r.module.score.toString,
        "tests" -> r.module.tests.toString,
        "changes" -> r.module.changes.toString,
        "explanation" -> quote(r.explanation),
      )
    }
    val findings = report.findings.map { f =>
      obj(
        "rule" -> quote(f.rule),
        "module" -> quote(f.module),
        "line" -> f.line.toString,
        "message" -> quote(f.message),
      )
    }
    obj(
      "ranking" -> ranking.mkString("[", ",", "]"),
      "findings" -> findings.mkString("[", ",", "]"),
    ) + "\n"
  }

  /** Renders the report as Markdown ending with a newline. */
  def markdown(report: Report): String = {
    val rows = report.ranking.map { r =>
      val m = r.module
      s"| ${r.rank} | ${cell(m.name)} | ${m.score} | ${m.tests} | ${m.changes} | ${r.explanation} |"
    }
    val findings =
      if (report.findings.isEmpty) List("No findings.")
      else
        report.findings.map { f =>
          val where = if (f.line == 0) cell(f.module) else s"${cell(f.module)} (line ${f.line})"
          s"- ${f.rule} $where: ${f.message}"
        }
    val lines = List(
      "# Risk-based test strategy",
      "",
      "## Ranking",
      "",
      "| Rank | Module | Score | Tests | Changes | Why |",
      "|---|---|---|---|---|---|",
    ) ++ rows ++ List("", "## Findings", "") ++ findings
    lines.mkString("", "\n", "\n")
  }

  private def cell(s: String): String = s.replace("|", "\\|")

  private def obj(fields: (String, String)*): String =
    fields.map { case (k, v) => quote(k) + ":" + v }.mkString("{", ",", "}")

  private def quote(s: String): String = {
    val sb = new StringBuilder("\"")
    s.foreach {
      case '"'          => sb.append("\\\"")
      case '\\'         => sb.append("\\\\")
      case '\n'         => sb.append("\\n")
      case '\r'         => sb.append("\\r")
      case '\t'         => sb.append("\\t")
      case c if c < ' ' => sb.append("\\u" + "%04x".format(c.toInt))
      case c            => sb.append(c)
    }
    sb.append('"').toString
  }
}
