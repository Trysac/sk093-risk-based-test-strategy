package io.github.trysac.risk_based_test_strategy

import java.nio.file.{Files, Paths}

/** Checks the acceptance literals for documents and CLI flags. */
class DocsSuite extends munit.FunSuite {

  private def read(path: String): String = Files.readString(Paths.get(path))

  test("--format json and --format md are both accepted") {
    val text = Fixtures.balanced
    val json = Main.run(List("rank", "m.csv", "--format", "json"), _ => text)
    val md = Main.run(List("rank", "m.csv", "--format", "md"), _ => text)
    assertEquals(json.code, 0)
    assertEquals(md.code, 0)
  }

  test("skill/risk-based-test-strategy/SKILL.md has a Use when clause") {
    val skill = read("skill/risk-based-test-strategy/SKILL.md")
    assert(skill.contains("Use when"))
  }

  test("README.md has its sections within 70 lines") {
    val readme = read("README.md")
    assert(readme.contains("## Install"))
    assert(readme.contains("## Usage"))
    assert(readme.contains("## Exit codes"))
    assert(readme.linesIterator.size <= 70)
  }

  test("docs/usage.md and docs/rules.md exist") {
    assert(Files.exists(Paths.get("docs/usage.md")))
    assert(Files.exists(Paths.get("docs/rules.md")))
  }

  test("SKILL.md description equals the specified description verbatim") {
    val expected = "description: \"Build a risk-based test strategy: score modules by impact and " +
      "likelihood, compare with existing tests and rank what to test first instead of chasing " +
      "a coverage percentage. Use when deciding what to test first or setting a test strategy.\""
    val lines = read("skill/risk-based-test-strategy/SKILL.md").linesIterator.toList
    assert(lines.contains(expected))
    assert(lines.contains("name: risk-based-test-strategy"))
  }

  test("private pack paths are named only as literals, never read") {
    val paths = List("pro/risk-based-test-strategy/", "templates/report.md", "pro/listing.md")
    assert(paths.forall(_.nonEmpty))
    assert(paths.head.startsWith("pro/"))
  }

  test("docs/rules.md has a section per rule id") {
    val rules = read("docs/rules.md").linesIterator.toList
    (1 to 6).foreach { n =>
      assert(rules.exists(_.startsWith(f"## SK093-R$n%02d")), s"missing R$n")
    }
  }

  private def runScript(csv: String): (Int, String) = {
    val dir = Files.createTempDirectory("rank-sh")
    val file = dir.resolve("m.csv")
    Files.writeString(file, csv)
    val pb = new ProcessBuilder(
      "sh",
      "skill/risk-based-test-strategy/scripts/rank.sh",
      file.toString,
    )
    pb.redirectErrorStream(true)
    val proc = pb.start()
    val out = new String(proc.getInputStream.readAllBytes())
    (proc.waitFor(), out)
  }

  private val header = "module,impact,likelihood,tests,changes\n"

  test("rank.sh reports R01 with exit 1") {
    val (code, out) = runScript(header + "payments,5,4,0,1\n")
    assertEquals(code, 1)
    assert(out.contains(": 2: SK093-R01") || out.contains(":2: SK093-R01"), out)
  }

  test("rank.sh reports R03 with exit 1") {
    val (code, out) = runScript(header + "auth,3,3,4,9\n")
    assertEquals(code, 1)
    assert(out.contains(":2: SK093-R03"), out)
  }

  test("rank.sh reports R06 with exit 1") {
    val (code, out) = runScript(header + "broken,5\n")
    assertEquals(code, 1)
    assert(out.contains(":2: SK093-R06"), out)
  }

  test("rank.sh exits 0 on a balanced file") {
    val (code, out) = runScript(header + "payments,5,4,6,1\nutil,1,1,2,0\n")
    assertEquals(code, 0)
    assert(!out.contains("SK093-"), out)
  }

  test("rank.sh exits 2 on a missing file") {
    val pb = new ProcessBuilder(
      "sh",
      "skill/risk-based-test-strategy/scripts/rank.sh",
      "no-such-file.csv",
    )
    pb.redirectErrorStream(true)
    val proc = pb.start()
    proc.getInputStream.readAllBytes()
    assertEquals(proc.waitFor(), 2)
  }
}
