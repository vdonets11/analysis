package simple

import org.scalatest.Ignore
import org.scalatest.flatspec.AnyFlatSpec
import org.scalatest.matchers.should.Matchers
import sandbox.ai.LLMClient
import sandbox.analyzer.product.{ProductAnalyzer, ProductRequestBuilder}
import sandbox.analyzer.simple.{SentimentAnalyzer, SimpleRequestBuilder}
import sandbox.dao.PartitionDAO
import sandbox.dao.PartitionDAO.{type_product, type_sentiment}
import sandbox.initializer.Initializer
import sandbox.s3.BulkStorageClient

import java.nio.file.Paths

@Ignore
class ProductSpec extends AnyFlatSpec with Matchers {

  val builder: SimpleRequestBuilder = SimpleRequestBuilder()

  Initializer.init(
    Paths.get("sentiment/src/test/resources/product/").toAbsolutePath.toString,
    type_product
  )

  "Product" should "analyze sentiment" in {
    new ProductAnalyzer(
      LLMClient.default,
      BulkStorageClient.default,
      PartitionDAO.default,
      ProductRequestBuilder()
    ).run()

    val output = BulkStorageClient.default.read(
      "s3://sandbox/results/2026-02-19/output.json"
    )
    print("*****out = ")
    println(output)
  }
}
