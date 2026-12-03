package io.github.trysac.risk_based_test_strategy

/** Base error of the library; `code` is a stable machine-readable identifier. */
final class RiskTestsException(val code: String, message: String)
    extends IllegalArgumentException(RiskTestsException.clip(message))

/** Helpers of [[RiskTestsException]]. */
object RiskTestsException {

  /** Maximum number of characters kept in an error message. */
  val MaxMessage: Int = 200

  private def clip(text: String): String = text.take(MaxMessage)
}
