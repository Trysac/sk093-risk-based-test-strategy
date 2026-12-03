package io.github.trysac.risk_based_test_strategy

import java.io.IOException
import java.nio.charset.StandardCharsets
import java.nio.file.{Files, InvalidPathException, Paths}
import scala.annotation.tailrec

/** The `risk-tests` command line: `rank <modules.csv> [--format json|md]`. */
object Main {

  /** Usage line printed on usage errors. */
  val Usage: String = "usage: risk-tests rank <modules.csv> [--format json|md]"

  /** Outcome of a run: exit code, standard output and standard error text. */
  final case class Result(code: Int, out: String, err: String)

  /** Reads a UTF-8 file of at most [[Inventory.MaxChars]] bytes. */
  def readFile(path: String): String = {
    val p = Paths.get(path)
    if (Files.size(p) > Inventory.MaxChars.toLong)
      throw new RiskTestsException("too_large", s"file exceeds ${Inventory.MaxChars} bytes")
    new String(Files.readAllBytes(p), StandardCharsets.UTF_8)
  }

  /** Runs the command: exit 0 without findings, 1 with findings, 2 on usage or input errors. */
  def run(args: List[String], read: String => String): Result =
    parseArgs(args) match {
      case Left(problem)         => Result(2, "", s"$problem\n$Usage\n")
      case Right((path, format)) =>
        try {
          val report = Rules.analyze(read(path))
          val out = if (format == "md") Render.markdown(report) else Render.json(report)
          Result(if (report.findings.isEmpty) 0 else 1, out, "")
        } catch {
          case e: RiskTestsException => Result(2, "", s"error ${e.code}: ${e.getMessage}\n")
          case _: IOException => Result(2, "", "error unreadable: cannot read the modules file\n")
          case _: InvalidPathException => Result(2, "", "error unreadable: invalid path\n")
        }
    }

  private def parseArgs(args: List[String]): Either[String, (String, String)] = {
    @tailrec
    def go(
        rest: List[String],
        path: Option[String],
        fmt: String,
    ): Either[String, (String, String)] =
      rest match {
        case Nil                     => path.toRight("missing modules file").map(p => (p, fmt))
        case "--format" :: v :: tail =>
          if (v == "json" || v == "md") go(tail, path, v) else Left("unknown format")
        case "--format" :: Nil                 => Left("--format needs a value")
        case flag :: _ if flag.startsWith("-") => Left(s"unknown option ${flag.take(50)}")
        case p :: tail => if (path.isEmpty) go(tail, Some(p), fmt) else Left("unexpected argument")
      }
    args match {
      case "rank" :: rest => go(rest, None, "json")
      case _              => Left("expected the rank command")
    }
  }

  /** Entry point. */
  def main(args: Array[String]): Unit = {
    val result = run(args.toList, readFile)
    Console.out.print(result.out)
    Console.err.print(result.err)
    sys.exit(result.code)
  }
}
