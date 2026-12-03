package io.github.trysac.risk_based_test_strategy

import Fixtures.csv

/** End-to-end tests of the command line entry. */
class MainSuite extends munit.FunSuite {

  private def run(text: String, extra: String*): Main.Result =
    Main.run(List("rank", "modules.csv") ++ extra, _ => text)

  for ((rule, positive, negative) <- Fixtures.ruleCases) {
    test(s"$rule end to end: positive exits 1") {
      val result = run(csv(positive), "--format", "json")
      assertEquals(result.code, 1)
      assert(result.out.contains("\"rule\":\"" + rule + "\""))
    }
    test(s"$rule end to end: negative has no such finding") {
      val result = run(csv(negative), "--format", "json")
      assert(!result.out.contains("\"rule\":\"" + rule + "\""))
    }
  }

  test("balanced inventory exits 0 in both formats") {
    assertEquals(run(Fixtures.balanced).code, 0)
    val md = run(Fixtures.balanced, "--format", "md")
    assertEquals(md.code, 0)
    assert(md.out.startsWith("# Risk-based test strategy"))
  }

  test("output is byte-identical across 2 runs") {
    val text = csv("payments,5,4,0,6,", "search,2,2,10,1,unit")
    assertEquals(run(text), run(text))
    assertEquals(run(text, "--format", "md"), run(text, "--format", "md"))
  }

  test("usage errors exit 2") {
    for (
      args <- List(
        Nil,
        List("scan", "x"),
        List("rank"),
        List("rank", "a", "b"),
        List("rank", "a", "--format"),
        List("rank", "a", "--format", "xml"),
        List("rank", "a", "--verbose"),
      )
    ) {
      val result = Main.run(args, _ => Fixtures.balanced)
      assertEquals(result.code, 2)
      assert(result.err.contains(Main.Usage))
    }
  }

  test("input errors exit 2 with the error code") {
    val result = run("")
    assertEquals(result.code, 2)
    assert(result.err.startsWith("error empty_input"))
  }

  test("unreadable file exits 2") {
    val missing = Main.run(List("rank", "/nonexistent/modules.csv"), Main.readFile)
    assertEquals(missing.code, 2)
    assert(missing.err.contains("cannot read"))
    val invalid = Main.run(List("rank", "a" + 0.toChar + "b"), Main.readFile)
    assertEquals(invalid.code, 2)
  }

  test("real files are read") {
    Fixtures.withFile(Fixtures.balanced) { path =>
      assertEquals(Main.run(List("rank", path), Main.readFile).code, 0)
    }
    Fixtures.withFile(csv("payments,5,4,0,1,")) { path =>
      assertEquals(Main.run(List("rank", path, "--format", "md"), Main.readFile).code, 1)
    }
  }

  test("oversized file is rejected") {
    Fixtures.withFile("a" * (Inventory.MaxChars + 1)) { path =>
      val result = Main.run(List("rank", path), Main.readFile)
      assertEquals(result.code, 2)
      assert(result.err.contains("too_large"))
    }
  }
}
