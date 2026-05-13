package simple

import com.fasterxml.jackson.core.`type`.TypeReference
import com.fasterxml.jackson.databind.ObjectMapper
import org.scalatest.flatspec.AnyFlatSpec
import org.scalatest.matchers.should.Matchers
import sandbox.analyzer.product.ProductRequestBuilder
import com.fasterxml.jackson.module.scala.DefaultScalaModule

import java.nio.charset.StandardCharsets
import java.nio.file.{Files, Paths}

class ProductRequestBuilderSpec extends AnyFlatSpec with Matchers {

  val builder: ProductRequestBuilder = ProductRequestBuilder()


  "Builder" should "build schema" in {
    val path = Paths.get("sentiment/src/test/resources/expected.json")
    val expected = new String(Files.readAllBytes(path), StandardCharsets.UTF_8)
    val mapper = new ObjectMapper()
    mapper.registerModule(DefaultScalaModule)
    val expectedMap = mapper.readValue(expected, new TypeReference[Map[String, Any]] {})
    val resultMap = mapper.readValue(builder.schema, new TypeReference[Map[String, Any]] {})
    assert(resultMap == expectedMap)
  }

  it  should "build request" in {
    val expected = """
                     |Categorize all TRANSCRIPTS into following categories: "Customer Support", "Sales / Renewal", "Compliance / Audit", "Incident Response", "Product Planning"
                     |
                     |Perform sentiment analysis on each TRANSCRIPT split by internal and customer individuals.
                     |
                     |List significant causes for both internal and external person's sentiment score.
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
