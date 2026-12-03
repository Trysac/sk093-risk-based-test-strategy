package io.github.trysac.risk_based_test_strategy

import java.nio.file.Files

/** Shared inert sample inventories (data only, never executed). */
object Fixtures {
  val header = "module,impact,likelihood,tests,changes,kinds"

  def csv(rows: String*): String = (header +: rows).mkString("", "\n", "\n")

  val balanced: String = csv(
    "payments,5,4,40,6,unit;contract;regression;error;boundary",
    "search,2,2,10,1,unit",
  )

  /** (rule, rows that trigger it, rows that do not). */
  val ruleCases: List[(String, String, String)] = List(
    ("SK093-R01", "payments,5,4,0,1,", "payments,5,4,10,1,unit;error;boundary;regression"),
    ("SK093-R02", "core,4,4,10,1,lines", "core,4,4,10,1,unit;error;boundary;regression"),
    ("SK093-R03", "api,2,2,3,9,unit", "api,2,2,3,9,unit;regression"),
    ("SK093-R04", "a,1,1,10,0,unit\nb,5,5,1,0,unit", "a,1,1,1,0,unit\nb,5,5,10,0,unit"),
    ("SK093-R05", "pay,5,5,3,0,unit", "pay,5,5,3,0,error;boundary;unit"),
    ("SK093-R06", "broken,5", "ok,1,1,1,0,unit"),
  )

  def withFile[A](content: String)(body: String => A): A = {
    val path = Files.createTempFile("risk-tests", ".csv")
    try {
      Files.writeString(path, content)
      body(path.toString)
    } finally {
      Files.deleteIfExists(path)
      ()
    }
  }
}
