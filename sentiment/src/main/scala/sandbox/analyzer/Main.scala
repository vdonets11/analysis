package sandbox.analyzer

import sandbox.analyzer.product.ProductAnalyzer
import sandbox.analyzer.simple.SentimentAnalyzer
import sandbox.dao.PartitionDAO.{type_product, type_sentiment}
import sandbox.initializer.Initializer

import java.nio.file.Paths

object Main {

  def main(args: Array[String]): Unit = {
    Initializer.init(
      Paths.get("/Users/admin/workspace/aegis/test_data/").toAbsolutePath.toString,
      type_product
    )
    ProductAnalyzer.default.run()
  }
}
