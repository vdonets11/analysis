package sandbox.analyzer.simple

import sandbox.analyzer.RequestBuilder
import sandbox.analyzer.RequestBuilder.defaultCategories


case class SimpleRequestBuilder(
  categories: Seq[String] = defaultCategories

) extends RequestBuilder{

  private val printCategories = {
    if (categories.isEmpty)
      throw new IllegalArgumentException("empty categories")
    categories.mkString("\", \"")
  }

  /**
   * LLM request
   *
   * @param transcripts that we will analyze in this request
   * @return
   */
  def request(transcripts: Seq[String]): String = {
    if (transcripts.isEmpty)
      throw new IllegalArgumentException("empty transcripts")

    s"""
       |Categorize all TRANSCRIPTS into following categories: "$printCategories"
       |
       |Perform sentiment analysis on each TRANSCRIPT.
       |
       |----------
       |${
      transcripts.zipWithIndex.map(
        t => {
          f"""TRANSCRIPT ${t._2}:
             |
             |${t._1}
             |
             |""".stripMargin
        }
      ).mkString("----------\n")
    }""".stripMargin
  }

  /**
   * LLM response schema
   */
  lazy val schema: String =
    f"""
       |{
       |    "type": "json_schema",
       |    "json_schema": {
       |        "name": "sentiment_response",
       |        "schema": {
       |            "strict": true,
       |            "additionalProperties": false,
       |            "required": ["${printCategories}"],
       |            "type": "object",
       |            "properties": {
       |               ${categories.map(s => f""""$s": {"type": "number", "minimum": 0, "maximum": 1, "description": "sentiment score between 0 and 1. If no transcripts are available in a category, set the sentiment score to 0"}""").mkString(",\n               ")}
       |            }
       |        }
       |    }
       |}
       |""".stripMargin
}
