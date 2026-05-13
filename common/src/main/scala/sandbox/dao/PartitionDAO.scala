package sandbox.dao

import sandbox.metadata.partition.Partition

/**
 * Data access object for persistent partition storage
 */
trait PartitionDAO {
  /**
   * Reads a partition
   *
   * @param partitionType type of analyzer we want a partition for
   * @param status        should always be "available"
   * @return next (least recent) partition to analyze for given type and stauts if one exists
   */
  def read(partitionType: String, status: String): Option[Partition]

  /**
   * Inserts given partition
   *
   * @param p a partition
   */
  def write(p: Partition): Unit

  /**
   * Sets status of a partition by id
   *
   * @param id     of partition to update status on
   * @param status new status
   */
  def updateStatus(id: String, status: String): Unit
}

object PartitionDAO {

  /**
   * Default instance
   */
  lazy val default = new PostgresPartitionDao(
    "jdbc:postgresql://localhost:5433/postgres",
    "postgres",
    "postgres",
  )

  //constants:

  val type_sentiment = "sentiment"
  val type_product = "product"

  val status_available = "available"
  val status_working   = "working"
  val status_complete  = "complete"
}
