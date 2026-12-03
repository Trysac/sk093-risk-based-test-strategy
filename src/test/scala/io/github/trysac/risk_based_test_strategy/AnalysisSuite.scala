package io.github.trysac.risk_based_test_strategy

import Fixtures.csv

/** Unit tests of parsing, rules, ranking and rendering. */
class AnalysisSuite extends munit.FunSuite {

  private def rules(text: String): List[String] = Rules.analyze(text).findings.map(_.rule)

  for ((rule, positive, negative) <- Fixtures.ruleCases) {
    test(s"$rule fires on its positive fixture") {
      assert(rules(csv(positive)).contains(rule))
    }
    test(s"$rule stays silent on its negative fixture") {
      assert(!rules(csv(negative)).contains(rule))
    }
  }

  test("balanced inventory has no findings") {
    assertEquals(Rules.analyze(Fixtures.balanced).findings, Nil)
  }

  for (
    bad <- List(
      "x,9,1,1,1",
      "x,a,1,1,1",
      ",1,1,1,1",
      "x,1,1,1,1,bogus",
      "x,1,1,1,1,unit,extra",
      "x,1,1,-1,1",
      "x,1,1,1,1000001",
    )
  )
    test(s"invalid row is SK093-R06: $bad") {
      val report = Rules.analyze(csv(bad))
      assertEquals(report.findings.map(_.rule), List("SK093-R06"))
      assertEquals(report.ranking, Nil)
    }

  test("long module name is clipped in an R06 finding") {
    val report = Rules.analyze(csv("x" * 100 + ",5"))
    assertEquals(report.findings.head.module.length, 50)
  }

  test("comments, blank lines and CRLF are accepted, line numbers are physical") {
    val text = "# note\r\nmodule,impact,likelihood,tests,changes\r\n\r\n# c\r\na,1,1,1,0\r\n"
    val (bad, modules) = Inventory.parse(text)
    assertEquals(bad, Nil)
    assertEquals(modules.map(_.line), List(5))
  }

  test("ranking orders by score, changes, tests, name") {
    val report = Rules.analyze(csv("low,1,1,1,0,unit", "high,5,5,1,0,unit", "tie,5,5,1,3,unit"))
    assertEquals(report.ranking.map(_.module.name), List("tie", "high", "low"))
    assertEquals(report.ranking.map(_.rank), List(1, 2, 3))
  }

  test("parser errors carry stable codes") {
    def code(text: String): String = intercept[RiskTestsException](Rules.analyze(text)).code
    assertEquals(code(""), "empty_input")
    assertEquals(code("# only a comment\n"), "empty_input")
    assertEquals(code("name,impact\n"), "bad_header")
    assertEquals(code("a" * (Inventory.MaxChars + 1)), "too_large")
    assertEquals(code(csv(Seq.fill(Inventory.MaxRows + 1)("m,1,1,0,0,")*)), "too_many_rows")
    assertEquals(code(csv("m,1,1,0,0," + "u" * 5000)), "line_too_long")
  }

  test("error messages are capped at 200 characters") {
    assertEquals(new RiskTestsException("x", "y" * 500).getMessage.length, 200)
  }

  test("json rendering") {
    val out = Render.json(Rules.analyze(csv("payments,5,4,0,6,")))
    assert(out.contains("\"rank\":1"))
    assert(out.contains("\"explanation\":\"impact 5 x likelihood 4 = 20; 0 tests; 6 changes\""))
    assert(out.contains("\"rule\":\"SK093-R01\""))
    assert(out.endsWith("\n"))
    assertEquals(Render.json(Rules.analyze(csv())), "{\"ranking\":[],\"findings\":[]}\n")
  }

  test("json escapes quotes, backslashes and control characters") {
    val name = "a\"b\\c" + 1.toChar + "d\te"
    val out = Render.json(Rules.analyze(csv(name + ",1,1,1,0,unit")))
    assert(out.contains("a\\\"b\\\\c\\u0001d\\te"))
    assert(Render.json(Report(Nil, List(Finding("R", "a\nb\rc", 1, "m")))).contains("a\\nb\\rc"))
  }

  test("markdown rendering") {
    val out = Render.markdown(Rules.analyze(csv("payments,5,4,0,6,", "search,2,2,10,1,unit")))
    assert(out.startsWith("# Risk-based test strategy\n\n## Ranking\n"))
    assert(
      out.contains(
        "| 1 | payments | 20 | 0 | 6 | impact 5 x likelihood 4 = 20; 0 tests; 6 changes |",
      ),
    )
    assert(
      out.contains("- SK093-R04 (portfolio): 10 of 10 tests sit in modules of impact 2 or lower"),
    )
    assert(out.contains("- SK093-R01 payments (line 2): impact 5 module has no tests"))
    assert(Render.markdown(Rules.analyze(csv())).endsWith("No findings.\n"))
  }

  test("markdown escapes pipes in module names") {
    val out = Render.markdown(Rules.analyze(csv("a|b,1,1,1,0,unit")))
    assert(out.contains("| a\\|b |"))
  }
}
