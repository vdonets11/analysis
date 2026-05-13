package sandbox.analyzer

import sandbox.ai.LLMClient
import sandbox.dao.PartitionDAO
import sandbox.dao.PartitionDAO.status_complete
import sandbox.metadata.partition.Partition
import sandbox.s3.BulkStorageClient

import scala.annotation.tailrec

/**
 * Performs analysis of transcripts and writes results back out to bulk storage
 *
 * @param modelClient  client for LLM that performs analysis
 * @param s3Client     bulk storage where transcripts and outputs live
 * @param partitionDao reads and marks partitions as analyzed
 * @param builder      contains request building logic
 */
abstract class Analyzer(
  modelClient:  LLMClient,
  s3Client:     BulkStorageClient,
  partitionDao: PartitionDAO,
  builder:      RequestBuilder
) {
  /**
   * Reads the next available partition for this analyzer
   *
   * @return
   */
  def nextPartition(): Option[Partition]

  def run(): Unit = {
    analyze(nextPartition())
  }

  /**
   * Analyzes partition, stores results in bulk storage, continues until no remaining partitions exist
   *
   * @param partition a partition for this analyzer
   */
  @tailrec
  private def analyze(partition: Option[Partition]): Unit = {
    if (partition.isEmpty)
      return
    val transcripts = s3Client.read(partition.get)
    if (transcripts.nonEmpty) {
      val resp = modelClient.execute(
        builder.schema,
        builder.request(transcripts)
      )
      s3Client.writeResult(partition.get, resp)
      partitionDao.updateStatus(partition.get.id, status_complete)
    }

    analyze(nextPartition())
  }
}
