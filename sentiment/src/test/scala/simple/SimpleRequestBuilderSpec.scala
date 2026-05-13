package simple

import org.scalatest.flatspec.AnyFlatSpec
import org.scalatest.matchers.should.Matchers
import sandbox.analyzer.simple.SimpleRequestBuilder

class SimpleRequestBuilderSpec extends AnyFlatSpec with Matchers {

  val builder: SimpleRequestBuilder = SimpleRequestBuilder()

  "Builder" should "build schema" in {
    val expected = """
                      |{
                      |    "type": "json_schema",
                      |    "json_schema": {
                      |        "name": "sentiment_response",
                      |        "schema": {
                      |            "strict": true,
                      |            "additionalProperties": false,
                      |            "required": ["Customer Support", "Sales / Renewal", "Compliance / Audit", "Incident Response", "Product Planning"],
                      |            "type": "object",
                      |            "properties": {
                      |               "Customer Support": {"type": "number", "minimum": 0, "maximum": 1, "description": "sentiment score between 0 and 1. If no transcripts are available in a category, set the sentiment score to 0"},
                      |               "Sales / Renewal": {"type": "number", "minimum": 0, "maximum": 1, "description": "sentiment score between 0 and 1. If no transcripts are available in a category, set the sentiment score to 0"},
                      |               "Compliance / Audit": {"type": "number", "minimum": 0, "maximum": 1, "description": "sentiment score between 0 and 1. If no transcripts are available in a category, set the sentiment score to 0"},
                      |               "Incident Response": {"type": "number", "minimum": 0, "maximum": 1, "description": "sentiment score between 0 and 1. If no transcripts are available in a category, set the sentiment score to 0"},
                      |               "Product Planning": {"type": "number", "minimum": 0, "maximum": 1, "description": "sentiment score between 0 and 1. If no transcripts are available in a category, set the sentiment score to 0"}
                      |            }
                      |        }
                      |    }
                      |}
                      |""".stripMargin

    assert(builder.schema == expected)
  }

  it  should "build request" in {
    val expected = """
                     |Categorize all TRANSCRIPTS into following categories: "Customer Support", "Sales / Renewal", "Compliance / Audit", "Incident Response", "Product Planning"
                     |
                     |Perform sentiment analysis on each TRANSCRIPT.
                     |
                     |----------
                     |TRANSCRIPT 0:
                     |
                     |text 1
                     |
                     |----------
                     |TRANSCRIPT 1:
                     |
                     |text 2
                     |
                     |""".stripMargin

    assert(expected == builder.request(Seq("text 1", "text 2")))
  }
}
