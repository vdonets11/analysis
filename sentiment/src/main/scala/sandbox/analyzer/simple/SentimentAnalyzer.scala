package sandbox.analyzer.simple

import sandbox.ai.LLMClient
import sandbox.analyzer.{Analyzer, RequestBuilder}
import sandbox.dao.PartitionDAO
import sandbox.dao.PartitionDAO.{status_available, status_working, type_sentiment}
import sandbox.metadata.partition.Partition
import sandbox.s3.BulkStorageClient

/**
 * Simple sentiment analyzer that calculates sentiment for each batch of transcripts.
 * Produces sentiment score grouped by transcript category in format:
 *
 * <pre>
 * {
 * "type": "json_schema",
 * "json_schema": {
 * "name": "sentiment_response",
 * "schema": {
 * "strict": true,
 * "additionalProperties": false,
 * "required": ["Customer Support", "Sales / Renewal", "Compliance / Audit", "Incident Response", "Internal Planning"],
 * "type": "object",
 * "properties": {
 * "Customer Support": {"type": "number", "minimum": 0, "maximum": 1, "description": "sentiment score between 0 and 1. If no transcripts are available in a category, set the sentiment score to 0"},
 * "Sales / Renewal": {"type": "number", "minimum": 0, "maximum": 1, "description": "sentiment score between 0 and 1. If no transcripts are available in a category, set the sentiment score to 0"},
 * "Compliance / Audit": {"type": "number", "minimum": 0, "maximum": 1, "description": "sentiment score between 0 and 1. If no transcripts are available in a category, set the sentiment score to 0"},
 * "Incident Response": {"type": "number", "minimum": 0, "maximum": 1, "description": "sentiment score between 0 and 1. If no transcripts are available in a category, set the sentiment score to 0"},
 * "Internal Planning": {"type": "number", "minimum": 0, "maximum": 1, "description": "sentiment score between 0 and 1. If no transcripts are available in a category, set the sentiment score to 0"}
 * }
 * }
 * }
 * }
 * </pre>
 *
 * Example:
 *
 * <pre>
 * {
 * "Customer Support": 0.43,
 * "Sales / Renewal": 0,
 * "Compliance / Audit": 0,
 * "Incident Response": 0.22,
 * "Internal Planning": 0.64
 * }
 * </pre>
 *
 * @param modelClient  client for LLM that performs analysis
 * @param s3Client     bulk storage where transcripts and outputs live
 * @param partitionDao reads and marks partitions as analyzed
 * @param builder      contains request building logic
 * @see [[SimpleRequestBuilder.schema]]
 */
class SentimentAnalyzer(
  modelClient:  LLMClient,
  s3Client:     BulkStorageClient,
  partitionDao: PartitionDAO,
  builder:      SimpleRequestBuilder
) extends Analyzer(modelClient, s3Client, partitionDao, builder) {


  /**
   * Reads the next available partition for this analyzer
   *
   * @return
   */
  override def nextPartition(): Option[Partition] = {
    val partition = partitionDao.read(type_sentiment, status_available)
    partition.foreach(
      p => {
        partitionDao.updateStatus(p.id, status_working)
      }
    )
    partition
  }

}


object SentimentAnalyzer {

  lazy val default: SentimentAnalyzer = {
    new SentimentAnalyzer(
      LLMClient.default,
      BulkStorageClient.default,
      PartitionDAO.default,
      SimpleRequestBuilder()
    )
  }
}