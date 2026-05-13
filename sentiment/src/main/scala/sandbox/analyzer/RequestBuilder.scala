package sandbox.analyzer

object RequestBuilder {

  /**
   * Categories to group transcripts into
   */
  val defaultCategories: Seq[String] = Seq(
    "Customer Support",
    "Sales / Renewal",
    "Compliance / Audit",
    "Incident Response",
    "Product Planning"
  )

  /**
   * Categories to group transcripts into
   */
  val defaultProducts: Seq[String] = Seq(
    "Detect",
    "Protect",
    "Identity",
    "Comply (v1/v2)",
  )
}

/**
 * Generates raw request and response schema for an LLM request
 */
trait RequestBuilder {
  /**
   * LLM request
   *
   * @param transcripts that we will analyze in this request
   * @return
   */
  def request(transcripts: Seq[String]): String

  /**
   * LLM response schema
   */
  def schema: String
}