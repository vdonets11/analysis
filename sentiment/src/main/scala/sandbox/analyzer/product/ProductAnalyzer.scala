package sandbox.analyzer.product

import sandbox.ai.LLMClient
import sandbox.analyzer.Analyzer
import sandbox.dao.PartitionDAO
import sandbox.dao.PartitionDAO.{status_available, status_working, type_product}
import sandbox.metadata.partition.Partition
import sandbox.s3.BulkStorageClient

/**
 * Performs product level sentiment analysis
 *
 * @param modelClient  client for LLM that performs analysis
 * @param s3Client     bulk storage where transcripts and outputs live
 * @param partitionDao reads and marks partitions as analyzed
 * @param builder      contains request building logic
 */
class ProductAnalyzer(
  modelClient:  LLMClient,
  s3Client:     BulkStorageClient,
  partitionDao: PartitionDAO,
  builder:      ProductRequestBuilder
) extends Analyzer(modelClient, s3Client, partitionDao, builder) {

  /**
   * Reads the next available partition for this analyzer
   *
   * @return
   */
  override def nextPartition(): Option[Partition] = {
    val partition = partitionDao.read(type_product, status_available)
    partition.foreach(
      p => {
        partitionDao.updateStatus(p.id, status_working)
      }
    )
    partition
  }
}

object ProductAnalyzer {

  lazy val default: ProductAnalyzer = {
    new ProductAnalyzer(
      LLMClient.default,
      BulkStorageClient.default,
      PartitionDAO.default,
      ProductRequestBuilder()
    )
  }
}