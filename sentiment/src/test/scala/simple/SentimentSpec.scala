package simple

import org.scalatest.flatspec.AnyFlatSpec
import org.scalatest.matchers.should.Matchers
import sandbox.ai.LLMClient
import sandbox.analyzer.simple.{SentimentAnalyzer, SimpleRequestBuilder}
import sandbox.dao.PartitionDAO
import sandbox.dao.PartitionDAO.type_sentiment
import sandbox.initializer.Initializer
import sandbox.s3.BulkStorageClient

import java.nio.file.Paths

class SentimentSpec extends AnyFlatSpec with Matchers {

  val builder: SimpleRequestBuilder = SimpleRequestBuilder()

  Initializer.init(
    Paths.get("sentiment/src/test/resources/sentiment/").toAbsolutePath.toString,
    type_sentiment
  )

  "Sentiment" should "analyze sentiment" in {
    new SentimentAnalyzer(
      new LLMClient() {
        override def execute(jsonSchema: String, message: String): String = {
          "placeholder response"
        }
      },
      BulkStorageClient.default,
      PartitionDAO.default,
      SimpleRequestBuilder()
    ).run()

    val output = BulkStorageClient.default.read(
      "s3://sandbox/results/2026-02-03/output.json"
    )

    assert(output == "placeholder response")
  }
}
