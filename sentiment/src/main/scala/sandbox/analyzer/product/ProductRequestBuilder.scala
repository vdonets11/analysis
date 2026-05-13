package sandbox.analyzer.product

import sandbox.analyzer.RequestBuilder
import sandbox.analyzer.RequestBuilder.{defaultCategories, defaultProducts}


case class ProductRequestBuilder(
  categories: Seq[String] = defaultCategories,
  products:   Seq[String] = defaultProducts

) extends RequestBuilder {

  private val printCategories = {
    if (categories.isEmpty)
      throw new IllegalArgumentException("empty categories")
    categories.mkString("\", \"")
  }

  private val printProducts = {
    if (products.isEmpty)
      throw new IllegalArgumentException("empty products")
    products.mkString("\", \"")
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
       |Categorize transcripts further by product: $printProducts
       |
       |Perform sentiment analysis on each TRANSCRIPT split by internal and customer individuals.
       |
       |List significant causes for both internal and external person's sentiment score. Limit to at most 4 per list.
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

  private def printCategory(category: String): String = {
    f"""
       |"$category": {
       |  "type": "object",
       |  "properties": {
       |    "type": "object",
       |    "required": ["internal", "customer"],
       |    "internal": $productsStructure,
       |    "customer": $productsStructure
       |  }
       |}
       |""".stripMargin
  }

  private lazy val productsStructure: String = {
    f"""
       |{
       |            "type": "object",
       |            "required": ["${products.mkString("\", \"")}"],
       |            "properties": {
       |              ${
      products.map(
        s => {
          f"\"$s\": $elementStructure"
        }
      ).mkString("\n,")
    }
       |            }
       |}
       |""".stripMargin
  }

private lazy val elementStructure =
  """
    |{
    |            "type": "object",
    |            "required": ["sentiment", "strengths", "weaknesses"],
    |            "properties": {
    |              "sentiment": {
    |                "type": "number",
    |                "minimum": 0,
    |                "maximum": 1,
    |                "description": "sentiment score between 0 and 1. If no transcripts are available in a category, set the sentiment score to 0"
    |              },
    |              "strengths": {
    |                "type": "array",
    |                "items": {
    |                  "type": "string",
    |                  "description": "items influencing sentiment positively. Leave empty if none."
    |                }
    |              },
    |              "weaknesses": {
    |                "type": "array",
    |                "items": {
    |                  "type": "string",
    |                  "description": "items influencing sentiment negatively. Leave empty if none."
    |                }
    |              }
    |            }
    |          }
    |""".stripMargin
/**
 * LLM response schema
 */
lazy    val schema: String   =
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
     |               ${categories.map(printCategory).mkString(",\n")}
     |            }
     |        }
     |    }
     |}
     |""".stripMargin
}
