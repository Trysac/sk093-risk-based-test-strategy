package io.github.trysac.risk_based_test_strategy

import java.util.Locale

/** Parser of the `modules.csv` inventory (no quoting, comma separated, `#` comments). */
object Inventory {

  /** Maximum number of characters accepted. */
  val MaxChars: Int = 1048576

  /** Maximum number of data rows accepted. */
  val MaxRows: Int = 10000

  /** Maximum length of one line. */
  val MaxLineLength: Int = 4096

  /** Test kinds understood in the `kinds` column. */
  val KnownKinds: Set[String] =
    Set("unit", "contract", "e2e", "regression", "error", "boundary", "lines")

  private val header = List("module", "impact", "likelihood", "tests", "changes")
  private val maxCount = 1000000

  /** Parses `text`; returns the SK093-R06 findings of invalid rows and the valid modules.
    *
    * @throws RiskTestsException
    *   when the input is too large, empty, or has a wrong header
    */
  def parse(text: String): (List[Finding], List[Module]) = {
    if (text.length > MaxChars)
      throw new RiskTestsException("too_large", s"input exceeds $MaxChars characters")
    val numbered = text
      .split("\r?\n", -1)
      .toList
      .zipWithIndex
      .filter { case (l, _) =>
        val t = l.trim
        t.nonEmpty && !t.startsWith("#")
      }
    numbered match {
      case Nil               => throw new RiskTestsException("empty_input", "no header row found")
      case (head, _) :: rows =>
        checkHeader(head)
        if (rows.length > MaxRows)
          throw new RiskTestsException("too_many_rows", s"more than $MaxRows rows")
        rows.find(_._1.length > MaxLineLength).foreach { case (_, i) =>
          throw new RiskTestsException("line_too_long", s"line ${i + 1} is too long")
        }
        rows.map { case (l, i) => parseRow(l, i + 1) }.partitionMap(identity)
    }
  }

  private def checkHeader(head: String): Unit = {
    val cols = head.split(",", -1).toList.map(_.trim.toLowerCase(Locale.ROOT))
    if (cols.take(5) != header)
      throw new RiskTestsException("bad_header", "header must start with " + header.mkString(","))
  }

  private def parseRow(raw: String, line: Int): Either[Finding, Module] = {
    val f = raw.split(",", -1).toList.map(_.trim)
    def bad(why: String): Either[Finding, Module] = {
      val name = if (f.head.isEmpty) "(row)" else f.head.take(50)
      Left(Finding("SK093-R06", name, line, s"incomplete or invalid row: $why"))
    }
    if (f.length < 5 || f.length > 6) bad("expected 5 or 6 fields")
    else {
      val kinds = f.lift(5).map(splitKinds).getOrElse(Set.empty[String])
      (rate(f(1)), rate(f(2)), count(f(3)), count(f(4))) match {
        case _ if f.head.isEmpty                  => bad("module name is empty")
        case (Some(i), Some(l), Some(t), Some(c)) =>
          if (kinds.subsetOf(KnownKinds)) Right(Module(f.head, i, l, t, c, kinds, line))
          else bad("unknown test kind")
        case _ => bad("impact and likelihood are 1-5, tests and changes are counts")
      }
    }
  }

  private def rate(s: String): Option[Int] = s.toIntOption.filter(v => v >= 1 && v <= 5)

  private def count(s: String): Option[Int] =
    s.toIntOption.filter(v => v >= 0 && v <= maxCount)

  private def splitKinds(s: String): Set[String] =
    s.split(";").toList.map(_.trim.toLowerCase(Locale.ROOT)).filter(_.nonEmpty).toSet
}
