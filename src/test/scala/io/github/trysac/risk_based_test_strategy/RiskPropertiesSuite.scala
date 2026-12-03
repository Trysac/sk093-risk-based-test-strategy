package io.github.trysac.risk_based_test_strategy

import org.scalacheck.Prop.forAll
import org.scalacheck.{Gen, Prop}

import scala.util.Try

/** Property tests of ranking invariants. */
class RiskPropertiesSuite extends munit.ScalaCheckSuite {

  private val rowGen: Gen[String] = for {
    i <- Gen.choose(1, 5)
    l <- Gen.choose(1, 5)
    t <- Gen.choose(0, 20)
    c <- Gen.choose(0, 20)
  } yield s"m,$i,$l,$t,$c,unit"

  property("ranking is complete and sorted by descending score") {
    forAll(Gen.listOf(rowGen)) { rows =>
      val ranking = Rules.analyze(Fixtures.csv(rows*)).ranking
      val scores = ranking.map(_.module.score)
      Prop.propBoolean(
        ranking.length == rows.length && scores == scores.sorted(using Ordering[Int].reverse),
      )
    }
  }

  property("rendering is deterministic") {
    forAll(Gen.listOf(rowGen)) { rows =>
      val text = Fixtures.csv(rows*)
      Prop.propBoolean(
        Render.json(Rules.analyze(text)) == Render.json(Rules.analyze(text)) &&
          Render.markdown(Rules.analyze(text)) == Render.markdown(Rules.analyze(text)),
      )
    }
  }

  property("arbitrary text only fails with the typed error") {
    forAll { (s: String) =>
      val ok = Try(Rules.analyze(s)).fold(
        {
          case _: RiskTestsException => true
          case _                     => false
        },
        _ => true,
      )
      Prop.propBoolean(ok)
    }
  }
}
